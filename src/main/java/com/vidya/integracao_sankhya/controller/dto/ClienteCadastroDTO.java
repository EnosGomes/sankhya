package com.vidya.integracao_sankhya.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClienteCadastroDTO(
        @NotBlank
        String nomeParc,

        @NotBlank
        String cgcCpf,

        @NotBlank
        String razaoSocial,

        @NotNull
        Long codCid,

        @NotBlank
        String tipPessoa,

        @NotBlank
        String classifIcms
) {
}