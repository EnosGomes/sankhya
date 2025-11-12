package com.vidya.integracao_sankhya.controller.dto;

import java.util.Date;

public record ErrorResponseDTO(
        Date timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
