package com.vidya.integracao_sankhya.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vidya.integracao_sankhya.controller.dto.ClienteCadastroDTO;
import com.vidya.integracao_sankhya.controller.dto.ClienteResponseDTO;
import com.vidya.integracao_sankhya.exception.BusinessException;
import com.vidya.integracao_sankhya.model.Cliente;
import com.vidya.integracao_sankhya.repository.ClienteRepository;
import com.vidya.integracao_sankhya.util.ClienteMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClienteService {

    private final SankhyaClient sankhyaClient;
    private final ReceitaWSClient receitaWSClient;
    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ObjectMapper objectMapper;

    public ClienteService(SankhyaClient sankhyaClient, ReceitaWSClient receitaWSClient,
                          ClienteRepository clienteRepository, ClienteMapper clienteMapper,
                          ObjectMapper objectMapper) {
        this.sankhyaClient = sankhyaClient;
        this.receitaWSClient = receitaWSClient;
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.objectMapper = objectMapper;
    }

    /**
     * Busca informações de um cliente na Receita WS pelo CNPJ.
     *
     * @param cnpj CNPJ do cliente a ser consultado (pode conter caracteres não numéricos)
     * @return JsonNode contendo os dados retornados pela Receita WS
     * @throws BusinessException se o CNPJ não contiver exatamente 14 dígitos após limpeza
     */
    public JsonNode buscarClientePorCnpj(String cnpj) {
        String cnpjLimpo = cnpj.replaceAll("[^0-9]", "");
        if (cnpjLimpo.length() != 14) {
            throw new BusinessException("CNPJ deve conter 14 dígitos");
        }
        return receitaWSClient.buscarPorCnpj(cnpjLimpo);
    }

    /**
     * Cadastra um novo cliente no sistema local e no Sankhya.
     *
     * <p>O processo inclui:
     * <ol>
     *   <li>Salvar o cliente localmente com sincronização pendente</li>
     *   <li>Enviar cadastro para o Sankhya</li>
     *   <li>Atualizar o cliente local com o código retornado pelo Sankhya</li>
     * </ol>
     * </p>
     *
     * @param dto DTO contendo os dados do cliente a ser cadastrado
     * @return ClienteResponseDTO com os dados do cliente cadastrado
     * @throws BusinessException se falhar ao obter o CODPARC do Sankhya após o cadastro
     */
    @Transactional
    public ClienteResponseDTO cadastrarCliente(ClienteCadastroDTO dto) {
        Cliente cliente = clienteMapper.toEntity(dto);
        cliente.setCodParc(null);
        cliente.setSincronizadoSankhya(false);

        Cliente clienteSalvoLocal = clienteRepository.saveAndFlush(cliente);

        JsonNode response = enviarCadastroSankhya(dto);

        Long codParc = extrairCodparc(response);
        if (codParc == null) {
            throw new BusinessException("Falha ao obter CODPARC do Sankhya após o cadastro");
        }

        clienteSalvoLocal.setCodParc(codParc);
        clienteSalvoLocal.setSincronizadoSankhya(true);
        Cliente clienteFinal = clienteRepository.save(clienteSalvoLocal);

        return clienteMapper.toResponseDTO(clienteFinal);
    }

    /**
     * Sincroniza clientes do Sankhya para o banco de dados local.
     *
     * <p>Este método busca todos os registros de parceiros no Sankhya,
     * extrai os dados e salva/atualiza no banco de dados local.</p>
     *
     * @throws BusinessException se a resposta da API Sankhya estiver em formato inválido
     *                           ou se nenhum cliente for encontrado
     */
    @Transactional
    public void sincronizarClientes() {
        JsonNode response = sankhyaClient.carregarRegistros(
                "Parceiro",
                "1 = 1",
                "CODPARC, NOMEPARC, CGC_CPF, RAZAOSOCIAL, CODCID, TIPPESSOA, CLASSIFICMS"
        );

        List<Cliente> clientesSankhya = extrairClientesDaResposta(response);
        salvarOuAtualizarClientes(clientesSankhya);
    }

    /**
     * Lista clientes com paginação e ordenação.
     *
     * <p>Antes de retornar a lista, realiza uma sincronização com o Sankhya
     * para garantir que os dados estejam atualizados.</p>
     *
     * @param pageNumber Número da página (base 0)
     * @param pageSize Tamanho da página
     * @param sortBy Campo para ordenação (padrão: "nomeParc")
     * @param sortDirection Direção da ordenação ("asc" ou "desc", padrão: "asc")
     * @return Page de ClienteResponseDTO com os clientes paginados
     */
    @Transactional
    public Page<ClienteResponseDTO> listarClientes(int pageNumber, int pageSize, String sortBy, String sortDirection) {
        sincronizarClientes();

        Pageable pageable = criarPageable(pageNumber, pageSize, sortBy, sortDirection);
        Page<Cliente> clientesPage = clienteRepository.findAll(pageable);
        return clientesPage.map(clienteMapper::toResponseDTO);
    }

    /**
     * Envia dados de cadastro para o sistema Sankhya.
     *
     * @param dto DTO contendo os dados do cliente
     * @return JsonNode com a resposta do Sankhya
     * @throws BusinessException se algum campo obrigatório não for informado
     */
    private JsonNode enviarCadastroSankhya(ClienteCadastroDTO dto) {
        ObjectNode localFields = objectMapper.createObjectNode();

        adicionarCampo(localFields, "NOMEPARC", dto.nomeParc());
        adicionarCampo(localFields, "CGC_CPF", dto.cgcCpf());
        adicionarCampo(localFields, "RAZAOSOCIAL", dto.razaoSocial());
        adicionarCampo(localFields, "CODCID", dto.codCid().toString());
        adicionarCampo(localFields, "TIPPESSOA", dto.tipPessoa());
        adicionarCampo(localFields, "CLASSIFICMS", dto.classifIcms());

        return sankhyaClient.salvarRegistro(
                "Parceiro",
                localFields,
                "CODPARC, NOMEPARC, CGC_CPF"
        );
    }

    /**
     * Adiciona um campo ao objeto JSON para envio ao Sankhya.
     *
     * @param localFields Objeto JSON onde o campo será adicionado
     * @param campo Nome do campo
     * @param valor Valor do campo
     * @throws BusinessException se o valor for nulo (campo obrigatório)
     */
    private void adicionarCampo(ObjectNode localFields, String campo, String valor) {
        if (valor == null) {
            throw new BusinessException("Campo obrigatório '" + campo + "' não informado");
        }

        ObjectNode node = objectMapper.createObjectNode();
        node.put("$", valor);
        localFields.set(campo, node);
    }

    /**
     * Extrai o CODPARC da resposta do Sankhya.
     *
     * @param response Resposta JSON do Sankhya
     * @return Long representando o CODPARC, ou null se não encontrado
     */
    private Long extrairCodparc(JsonNode response) {
        JsonNode entityNode = response.path("responseBody").path("entities").path("entity");
        if (entityNode.isArray()) {
            entityNode = entityNode.get(0);
        }
        JsonNode codparcNode = entityNode.path("CODPARC").path("$");

        if (codparcNode.isTextual()) {
            return Long.parseLong(codparcNode.asText());
        }
        if (codparcNode.isNumber()) {
            return codparcNode.asLong();
        }
        return null;
    }

    /**
     * Extrai lista de clientes da resposta da API Sankhya.
     *
     * @param response Resposta JSON da consulta ao Sankhya
     * @return Lista de entidades Cliente extraídas da resposta
     * @throws BusinessException se o formato da resposta for inválido ou nenhum cliente for encontrado
     */
    private List<Cliente> extrairClientesDaResposta(JsonNode response) {
        List<Cliente> clientesSankhya = new ArrayList<>();

        JsonNode entitiesNode = response.path("responseBody").path("entities").path("entity");

        if (!entitiesNode.isArray()) {
            throw new BusinessException("Resposta da API Sankhya em formato inválido");
        }

        for (JsonNode entityNode : entitiesNode) {
            try {
                Long codParc = extrairCampoLongPorPosicao(entityNode, 0);
                String nomeParc = extrairCampoStringPorPosicao(entityNode, 1);
                String cgcCpf = extrairCampoStringPorPosicao(entityNode, 2);
                String razaoSocial = extrairCampoStringPorPosicao(entityNode, 3);
                Long codCid = extrairCampoLongPorPosicao(entityNode, 4);
                String tipPessoa = extrairCampoStringPorPosicao(entityNode, 5);
                String classifIcms = extrairCampoStringPorPosicao(entityNode, 6);

                Cliente cliente = new Cliente(codParc, nomeParc, cgcCpf, razaoSocial, codCid, tipPessoa, classifIcms);
                clientesSankhya.add(cliente);
            } catch (Exception e) {
                // Registro inválido ignorado
            }
        }

        if (clientesSankhya.isEmpty()) {
            throw new BusinessException("Nenhum cliente encontrado na resposta do Sankhya");
        }

        return clientesSankhya;
    }

    /**
     * Extrai campo numérico da entidade por posição.
     *
     * @param entityNode Nó da entidade JSON
     * @param posicao Posição do campo (f0, f1, f2, etc.)
     * @return Valor Long do campo, ou null se não existir ou for inválido
     */
    private Long extrairCampoLongPorPosicao(JsonNode entityNode, int posicao) {
        String fieldName = "f" + posicao;
        JsonNode campoNode = entityNode.path(fieldName).path("$");
        if (campoNode.isMissingNode() || campoNode.isNull() || campoNode.asText().isEmpty()) {
            return null;
        }
        try {
            return campoNode.asLong();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extrai campo textual da entidade por posição.
     *
     * @param entityNode Nó da entidade JSON
     * @param posicao Posição do campo (f0, f1, f2, etc.)
     * @return Valor String do campo, ou null se não existir
     */
    private String extrairCampoStringPorPosicao(JsonNode entityNode, int posicao) {
        String fieldName = "f" + posicao;
        JsonNode campoNode = entityNode.path(fieldName).path("$");
        if (campoNode.isMissingNode() || campoNode.isNull()) {
            return null;
        }
        return campoNode.asText();
    }

    /**
     * Cria objeto Pageable para paginação e ordenação.
     *
     * @param pageNumber Número da página (base 0)
     * @param pageSize Tamanho da página
     * @param sortBy Campo para ordenação
     * @param sortDirection Direção da ordenação
     * @return Pageable configurado
     */
    private Pageable criarPageable(int pageNumber, int pageSize, String sortBy, String sortDirection) {
        String campoOrdenacao = sortBy != null ? sortBy : "nomeParc";
        Sort.Direction direcao = "desc".equalsIgnoreCase(sortDirection) ?
                Sort.Direction.DESC : Sort.Direction.ASC;

        return PageRequest.of(pageNumber, pageSize, Sort.by(direcao, campoOrdenacao));
    }

    /**
     * Salva ou atualiza clientes no banco de dados local.
     *
     * <p>Para cada cliente da lista Sankhya:
     * <ul>
     *   <li>Se existir localmente, atualiza apenas se houver diferenças</li>
     *   <li>Se não existir, cria um novo registro</li>
     * </ul>
     * </p>
     *
     * @param clientesSankhya Lista de clientes obtidos do Sankhya
     */
    private void salvarOuAtualizarClientes(List<Cliente> clientesSankhya) {
        for (Cliente clienteSankhya : clientesSankhya) {
            clienteRepository.findByCodParc(clienteSankhya.getCodParc())
                    .ifPresentOrElse(
                            clienteExistente -> {
                                if (!clienteExistente.dadosIguais(clienteSankhya)) {
                                    clienteExistente.setNomeParc(clienteSankhya.getNomeParc());
                                    clienteExistente.setCgcCpf(clienteSankhya.getCgcCpf());
                                    clienteExistente.setRazaoSocial(clienteSankhya.getRazaoSocial());
                                    clienteExistente.setCodCid(clienteSankhya.getCodCid());
                                    clienteExistente.setTipPessoa(clienteSankhya.getTipPessoa());
                                    clienteExistente.setClassifIcms(clienteSankhya.getClassifIcms());
                                    clienteExistente.setSincronizadoSankhya(true);
                                    clienteRepository.save(clienteExistente);
                                }
                            },
                            () -> {
                                clienteSankhya.setSincronizadoSankhya(true);
                                clienteRepository.save(clienteSankhya);
                            }
                    );
        }
    }
}