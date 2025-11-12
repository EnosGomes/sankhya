package com.vidya.integracao_sankhya.controller.dto;

public record ClienteResponseDTO(
        Long codParc,
        String nomeParc,
        String cgcCpf,
        String razaoSocial,
        Long codCid,
        String tipPessoa,
        String classifIcms
) {
}