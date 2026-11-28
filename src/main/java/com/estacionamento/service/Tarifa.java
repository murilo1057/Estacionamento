package com.estacionamento.service;

import java.math.BigDecimal;

public record Tarifa(BigDecimal valorFracao, int minutosFracao, BigDecimal valorDiaria) {
}
