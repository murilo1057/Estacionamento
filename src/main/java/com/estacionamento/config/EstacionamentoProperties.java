package com.estacionamento.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "estacionamento")
public record EstacionamentoProperties(
        String baseUrl,
        String apiKey,
        String nome,
        String endereco,
        String telefone,
        String fuso,
        int toleranciaMinutos) {
}
