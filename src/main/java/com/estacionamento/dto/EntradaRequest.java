package com.estacionamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntradaRequest(
        @NotBlank String placa,
        @NotBlank String tipo,
        @NotBlank @Size(max = 60) String modelo,
        String fotoBase64) {
}
