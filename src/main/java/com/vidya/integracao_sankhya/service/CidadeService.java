package com.vidya.integracao_sankhya.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.vidya.integracao_sankhya.controller.dto.CidadeDTO;
import com.vidya.integracao_sankhya.exception.BusinessException;
import com.vidya.integracao_sankhya.model.Cidade;
import com.vidya.integracao_sankhya.repository.CidadeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CidadeService {

    private final SankhyaClient sankhyaClient;
    private final CidadeRepository cidadeRepository;

    public CidadeService(SankhyaClient sankhyaClient, CidadeRepository cidadeRepository) {
        this.sankhyaClient = sankhyaClient;
        this.cidadeRepository = cidadeRepository;
    }

    /**
     * Lista cidades com paginação e ordenação.
     *
     * <p>Antes de retornar a lista, realiza uma sincronização com o Sankhya
     * para garantir que os dados estejam atualizados.</p>
     *
     * @param pageNumber Número da página (base 0)
     * @param pageSize Tamanho da página
     * @param sortBy Campo para ordenação ("codCid" ou "nomeCid", padrão: "codCid")
     * @param sortDirection Direção da ordenação ("asc" ou "desc", padrão: "asc")
     * @return Page de CidadeDTO com as cidades paginadas
     */
    @Transactional
    public Page<CidadeDTO> listarCidades(int pageNumber, int pageSize, String sortBy, String sortDirection) {
        sincronizarCidades();

        Pageable pageable = criarPageable(pageNumber, pageSize, sortBy, sortDirection);
        return cidadeRepository.findAllCidadesDTO(pageable);
    }

    /**
     * Sincroniza cidades do Sankhya para o banco de dados local.
     *
     * <p>Implementa uma sincronização inteligente que só atualiza se houver
     * diferença no número de registros, otimizando o processo e evitando
     * operações desnecessárias de delete/insert.</p>
     *
     * <p>O processo inclui:
     * <ol>
     *   <li>Buscar registros de cidades no Sankhya</li>
     *   <li>Extrair e processar os dados da resposta</li>
     *   <li>Verificar se é necessária atualização (critério: quantidade de registros)</li>
     *   <li>Salvar em lote se houver necessidade de atualização</li>
     * </ol>
     * </p>
     *
     * @throws BusinessException se a estrutura da resposta Sankhya for inválida
     *                           ou se nenhuma cidade válida for encontrada
     */
    @Transactional
    public void sincronizarCidades() {
        JsonNode response = sankhyaClient.carregarRegistros("Cidade", "1 = 1", "CODCID, NOMECID");
        List<Cidade> cidadesSankhya = extrairCidadesDaResposta(response);

        if (!cidadesSankhya.isEmpty()) {
            if (precisaAtualizar(cidadesSankhya.size())) {
                salvarCidadesEmLote(cidadesSankhya);
            }
        }
    }

    /**
     * Verifica se é necessário atualizar a base local de cidades.
     *
     * <p>Os critérios para atualização são:
     * <ul>
     *   <li>Base local está vazia (quantidadeLocal == 0)</li>
     *   <li>Número de registros local é diferente do Sankhya (quantidadeLocal != quantidadeSankhya)</li>
     * </ul>
     * </p>
     *
     * @param quantidadeSankhya Número de registros retornados pelo Sankhya
     * @return true se for necessário atualizar a base local, false caso contrário
     */
    private boolean precisaAtualizar(int quantidadeSankhya) {
        long quantidadeLocal = cidadeRepository.count();
        return quantidadeLocal == 0 || quantidadeLocal != quantidadeSankhya;
    }

    /**
     * Extrai lista de cidades da resposta da API Sankhya.
     *
     * <p>A resposta esperada do Sankhya contém os campos:
     * <ul>
     *   <li>f0: CODCID (código da cidade)</li>
     *   <li>f1: NOMECID (nome da cidade)</li>
     * </ul>
     * </p>
     *
     * @param response Resposta JSON da consulta ao Sankhya
     * @return Lista de entidades Cidade extraídas da resposta
     * @throws BusinessException se a estrutura da resposta for inválida
     *                           ou se nenhuma cidade válida for encontrada
     */
    private List<Cidade> extrairCidadesDaResposta(JsonNode response) {
        JsonNode entitiesNode = response.path("responseBody").path("entities").path("entity");

        if (!entitiesNode.isArray()) {
            throw new BusinessException("Estrutura da resposta Sankhya inválida");
        }

        List<Cidade> cidadesSankhya = new ArrayList<>();

        for (JsonNode cidadeNode : entitiesNode) {
            try {
                Long codCid = cidadeNode.path("f0").path("$").asLong();
                String nomeCid = cidadeNode.path("f1").path("$").asText();

                cidadesSankhya.add(new Cidade(codCid, nomeCid));
            } catch (Exception e) {
                // Registro inválido ignorado - processamento continua
            }
        }

        if (cidadesSankhya.isEmpty()) {
            throw new BusinessException("Nenhuma cidade válida encontrada na resposta");
        }

        return cidadesSankhya;
    }

    /**
     * Salva cidades em lote no banco de dados local.
     *
     * <p>Este método realiza uma substituição completa da base local:
     * <ol>
     *   <li>Remove todos os registros existentes</li>
     *   <li>Insere todos os registros do Sankhya</li>
     * </ol>
     * </p>
     *
     * @param cidadesSankhya Lista de cidades obtidas do Sankhya
     */
    private void salvarCidadesEmLote(List<Cidade> cidadesSankhya) {
        cidadeRepository.deleteAll();
        cidadeRepository.saveAll(cidadesSankhya);
    }

    /**
     * Cria objeto Pageable para paginação e ordenação.
     *
     * <p>Campos de ordenação suportados:
     * <ul>
     *   <li>"codCid": ordena por código da cidade</li>
     *   <li>Qualquer outro valor: ordena por nome da cidade</li>
     * </ul>
     * </p>
     *
     * @param pageNumber Número da página (base 0)
     * @param pageSize Tamanho da página
     * @param sortBy Campo para ordenação
     * @param sortDirection Direção da ordenação
     * @return Pageable configurado
     */
    private Pageable criarPageable(int pageNumber, int pageSize, String sortBy, String sortDirection) {
        String campoOrdenacao = "codCid".equals(sortBy) ? "codCid" : "nomeCid";
        Sort.Direction direcao = "desc".equalsIgnoreCase(sortDirection) ?
                Sort.Direction.DESC : Sort.Direction.ASC;

        return PageRequest.of(pageNumber, pageSize, Sort.by(direcao, campoOrdenacao));
    }
}