package com.vidya.integracao_sankhya.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record RegistroDTO(
        @NotBlank
        String login,
        @NotBlank
        String senha
) {
}
