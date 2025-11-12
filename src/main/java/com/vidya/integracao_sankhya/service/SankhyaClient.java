package com.vidya.integracao_sankhya.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vidya.integracao_sankhya.exception.SankhyaIntegrationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class SankhyaClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private String jsessionid;

    @Value("${sankhya.api.base-url}")
    private String sankhyaBaseUrl;

    @Value("${sankhya.auth.username}")
    private String username;

    @Value("${sankhya.auth.password}")
    private String password;

    @Value("${sankhya.api.output-type}")
    private String outputType;

    @Value("${sankhya.api.login-service}")
    private String loginService;

    @Value("${sankhya.api.crud-service}")
    private String crudService;

    @Value("${sankhya.api.save-service}")
    private String saveService;

    @Value("${sankhya.api.page-size:50}")
    private int pageSize;

    /**
     * Construtor para injeção de dependências.
     *
     * @param restTemplate RestTemplate para chamadas HTTP
     * @param objectMapper ObjectMapper para serialização/desserialização JSON
     */
    public SankhyaClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Realiza o login na API Sankhya e armazena o jsessionid.
     *
     * <p>O processo de login inclui:
     * <ol>
     *   <li>Construção do payload de autenticação</li>
     *   <li>Chamada HTTP para o serviço de login</li>
     *   <li>Validação da resposta e extração do jsessionid</li>
     *   <li>Armazenamento da sessão para requisições futuras</li>
     * </ol>
     * </p>
     *
     * @return String contendo o jsessionid obtido
     * @throws SankhyaIntegrationException se a resposta for vazia, o status for diferente de "1"
     *                                     ou se não for possível obter o jsessionid
     */
    public String fazerLogin() {
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("serviceName", loginService);

            ObjectNode requestBodyContent = objectMapper.createObjectNode();
            requestBodyContent.set("NOMUSU", criarCampoNode(username));
            requestBodyContent.set("INTERNO", criarCampoNode(password));
            requestBodyContent.set("KEEPCONNECTED", criarCampoNode("N"));

            requestBody.set("requestBody", requestBodyContent);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

            String url = sankhyaBaseUrl + "?serviceName=" + loginService + "&outputType=" + outputType;

            JsonNode responseBody = restTemplate.postForObject(url, entity, JsonNode.class);

            if (responseBody == null) {
                throw new SankhyaIntegrationException("Resposta de login Sankhya vazia.");
            }

            if (!"1".equals(responseBody.path("status").asText())) {
                String errorMessage = responseBody.path("statusMessage").asText("Erro desconhecido no login Sankhya.");
                throw new SankhyaIntegrationException("Falha no login Sankhya: " + errorMessage);
            }

            String novoJsessionid = responseBody.path("responseBody").path("jsessionid").path("$").asText();

            if (novoJsessionid.isEmpty()) {
                throw new SankhyaIntegrationException("Falha ao obter jsessionid no login Sankhya.");
            }

            this.jsessionid = novoJsessionid;
            return novoJsessionid;

        } catch (SankhyaIntegrationException e) {
            throw e;
        } catch (Exception e) {
            throw new SankhyaIntegrationException("Erro ao realizar login na API Sankhya: " + e.getMessage(), e);
        }
    }

    /**
     * Cria um nó JSON no formato esperado pela API Sankhya para campos individuais.
     *
     * @param valor Valor do campo a ser encapsulado
     * @return ObjectNode no formato {"$": "valor"}
     */
    private ObjectNode criarCampoNode(String valor) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("$", valor);
        return node;
    }

    /**
     * Garante que o jsessionid esteja disponível, realizando login se necessário.
     *
     * <p>Este método é chamado automaticamente antes de cada requisição que
     * requer autenticação.</p>
     */
    private void garantirJsessionid() {
        if (this.jsessionid == null || this.jsessionid.isEmpty()) {
            fazerLogin();
        }
    }

    /**
     * Realiza uma requisição de consulta (loadRecords) à API Sankhya COM PAGINAÇÃO.
     *
     * <p>Este método é uma fachada para o método de paginação interna,
     * retornando todos os registros disponíveis.</p>
     *
     * @param entidadeRaiz Nome da entidade Sankhya a ser consultada (ex: "Parceiro", "Cidade")
     * @param criterio Critério de filtro WHERE (ex: "1 = 1", "CODPARC = 123")
     * @param listaCampos Lista de campos a serem retornados (ex: "CODPARC, NOMEPARC")
     * @return JsonNode contendo todos os registros encontrados (resposta paginada consolidada)
     * @throws SankhyaIntegrationException se ocorrer erro na comunicação com a API
     */
    public JsonNode carregarRegistros(String entidadeRaiz, String criterio, String listaCampos) {
        return carregarRegistrosComPaginacao(entidadeRaiz, criterio, listaCampos);
    }

    /**
     * Realiza uma requisição de consulta (loadRecords) à API Sankhya COM PAGINAÇÃO.
     * Busca todos os registros paginando até não ter mais resultados.
     *
     * <p>O processo de paginação:
     * <ol>
     *   <li>Inicia com offset 0</li>
     *   <li>Busca página por página</li>
     *   <li>Para quando hasMoreResult for false</li>
     *   <li>Consolida todos os resultados em uma única resposta</li>
     * </ol>
     * </p>
     *
     * @param entidadeRaiz Nome da entidade Sankhya a ser consultada
     * @param criterio Critério de filtro WHERE
     * @param listaCampos Lista de campos a serem retornados
     * @return JsonNode com resposta completa contendo todas as entidades
     */
    private JsonNode carregarRegistrosComPaginacao(String entidadeRaiz, String criterio, String listaCampos) {
        List<JsonNode> todasEntidades = new ArrayList<>();
        int paginaOffset = 0;
        boolean temMaisResultados = true;

        while (temMaisResultados) {
            JsonNode respostaPagina = carregarPaginaRegistros(entidadeRaiz, criterio, listaCampos, paginaOffset);

            JsonNode nodeEntidades = respostaPagina.path("responseBody").path("entities");
            JsonNode arrayEntidades = nodeEntidades.path("entity");

            if (arrayEntidades.isArray()) {
                for (JsonNode entidade : arrayEntidades) {
                    todasEntidades.add(entidade);
                }
            }

            temMaisResultados = "true".equals(nodeEntidades.path("hasMoreResult").asText());
            paginaOffset++;

        }

        return construirRespostaCompleta(todasEntidades);
    }

    /**
     * Carrega uma página específica de resultados da API Sankhya.
     *
     * @param entidadeRaiz Nome da entidade Sankhya
     * @param criterio Critério de filtro WHERE
     * @param listaCampos Lista de campos a serem retornados
     * @param paginaOffset Número da página (offset)
     * @return JsonNode com os registros da página solicitada
     */
    private JsonNode carregarPaginaRegistros(String entidadeRaiz, String criterio, String listaCampos, int paginaOffset) {
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("serviceName", crudService);

        ObjectNode dataSet = objectMapper.createObjectNode();
        dataSet.put("rootEntity", entidadeRaiz);
        dataSet.put("includePresentationFields", "S");
        dataSet.put("offsetPage", String.valueOf(paginaOffset));

        if (criterio != null && !criterio.trim().isEmpty()) {
            ObjectNode criteriaNode = objectMapper.createObjectNode();
            ObjectNode expressionNode = objectMapper.createObjectNode();
            expressionNode.put("$", criterio);
            criteriaNode.set("expression", expressionNode);
            dataSet.set("criteria", criteriaNode);
        }

        ObjectNode entityNode = objectMapper.createObjectNode();
        ObjectNode fieldsetNode = objectMapper.createObjectNode();
        fieldsetNode.put("list", listaCampos);
        entityNode.set("fieldset", fieldsetNode);
        dataSet.set("entity", entityNode);

        ObjectNode requestBodyWrapper = objectMapper.createObjectNode();
        requestBodyWrapper.set("dataSet", dataSet);
        requestBody.set("requestBody", requestBodyWrapper);

        return executarRequisicaoPost(requestBody);
    }

    /**
     * Constrói uma resposta completa com todas as entidades de todas as páginas.
     *
     * @param todasEntidades Lista de todas as entidades coletadas
     * @return JsonNode simulando uma resposta única do Sankhya com todos os registros
     */
    private JsonNode construirRespostaCompleta(List<JsonNode> todasEntidades) {
        ObjectNode respostaCompleta = objectMapper.createObjectNode();
        respostaCompleta.put("serviceName", crudService);
        respostaCompleta.put("status", "1");
        respostaCompleta.put("pendingPrinting", "false");
        respostaCompleta.put("transactionId", "RESPOSTA_PAGINADA");

        ObjectNode responseBody = objectMapper.createObjectNode();
        ObjectNode entities = objectMapper.createObjectNode();

        entities.put("total", String.valueOf(todasEntidades.size()));
        entities.put("hasMoreResult", "false");
        entities.put("offsetPage", "0");
        entities.put("offset", "0");

        ArrayNode arrayEntidades = objectMapper.createArrayNode();
        todasEntidades.forEach(arrayEntidades::add);
        entities.set("entity", arrayEntidades);

        responseBody.set("entities", entities);
        respostaCompleta.set("responseBody", responseBody);

        return respostaCompleta;
    }

    /**
     * Realiza uma requisição de salvamento (saveRecord) à API Sankhya.
     *
     * @param entidadeRaiz Nome da entidade Sankhya (ex: "Parceiro")
     * @param camposLocais ObjectNode contendo os campos a serem salvos no formato Sankhya
     * @param listaCampos Lista de campos a serem retornados na resposta
     * @return JsonNode com a resposta do Sankhya contendo os dados salvos
     * @throws SankhyaIntegrationException se ocorrer erro na comunicação ou se o status for diferente de "1"
     */
    public JsonNode salvarRegistro(String entidadeRaiz, ObjectNode camposLocais, String listaCampos) {
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("serviceName", saveService);

        ObjectNode dataSet = objectMapper.createObjectNode();
        dataSet.put("rootEntity", entidadeRaiz);
        dataSet.put("includePresentationFields", "S");

        ObjectNode dataRow = objectMapper.createObjectNode();
        dataRow.set("localFields", camposLocais);
        dataSet.set("dataRow", dataRow);

        ObjectNode entityNode = objectMapper.createObjectNode();
        ObjectNode fieldsetNode = objectMapper.createObjectNode();
        fieldsetNode.put("list", listaCampos);
        entityNode.set("fieldset", fieldsetNode);
        dataSet.set("entity", entityNode);

        ObjectNode requestBodyWrapper = objectMapper.createObjectNode();
        requestBodyWrapper.set("dataSet", dataSet);
        requestBody.set("requestBody", requestBodyWrapper);

        return executarRequisicaoPost(requestBody);
    }

    /**
     * Executa a requisição POST genérica para a API Sankhya.
     *
     * <p>Este método centraliza a execução de todas as requisições POST,
     * incluindo gestão de sessão, headers e tratamento de erros.</p>
     *
     * @param requestBody Corpo da requisição em formato JSON
     * @return JsonNode com a resposta da API Sankhya
     * @throws SankhyaIntegrationException se a resposta for vazia, status diferente de "1"
     *                                     ou ocorrer erro de comunicação
     */
    private JsonNode executarRequisicaoPost(JsonNode requestBody) {
        garantirJsessionid();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add(HttpHeaders.COOKIE, "JSESSIONID=" + jsessionid);
        HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

        String url = sankhyaBaseUrl + "?serviceName=" + requestBody.get("serviceName").asText() + "&outputType=" + outputType;

        try {
            ResponseEntity<JsonNode> response = restTemplate.postForEntity(url, entity, JsonNode.class);
            JsonNode jsonResponse = response.getBody();

            if (jsonResponse == null) {
                throw new SankhyaIntegrationException("Resposta vazia da API Sankhya.");
            }

            if (!"1".equals(jsonResponse.path("status").asText())) {
                String errorMessage = jsonResponse.path("statusMessage").asText("Erro desconhecido na API Sankhya.");
                throw new SankhyaIntegrationException("Falha na operação Sankhya: " + errorMessage);
            }

            return jsonResponse;
        } catch (SankhyaIntegrationException e) {
            throw e;
        } catch (Exception e) {
            throw new SankhyaIntegrationException("Erro ao comunicar com a API Sankhya: " + e.getMessage(), e);
        }
    }

    /**
     * Verifica se o cliente está autenticado com a API Sankhya.
     *
     * @return true se possui um jsessionid válido, false caso contrário
     */
    public boolean estaAutenticado() {
        return this.jsessionid != null && !this.jsessionid.isEmpty();
    }

    /**
     * Limpa a sessão atual (útil para testes e recriação de sessão).
     */
    public void limparSessao() {
        this.jsessionid = null;
    }
}