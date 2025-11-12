package com.vidya.integracao_sankhya.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.vidya.integracao_sankhya.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ReceitaWSClient {

    private final RestTemplate restTemplate;

    @Value("${receitaws.api.base-url}")
    private String baseUrl;

    public ReceitaWSClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Busca informações de um CNPJ na API ReceitaWS.
     * @param cnpj O CNPJ a ser consultado (somente números).
     * @return O JsonNode com a resposta da API.
     */
    public JsonNode buscarPorCnpj(String cnpj) {
        try {
            String url = baseUrl + "/" + cnpj;
            return restTemplate.getForObject(url, JsonNode.class);
        } catch (Exception e) {
            throw new ResourceNotFoundException("Erro ao buscar CNPJ na ReceitaWS: " + e.getMessage(), e);
        }
    }
}
