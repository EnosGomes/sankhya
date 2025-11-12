package com.vidya.integracao_sankhya.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
        @NotBlank
        String login,

        @NotBlank
        String senha
) {
}
