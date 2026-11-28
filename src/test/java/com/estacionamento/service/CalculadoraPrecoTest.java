package com.estacionamento.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraPrecoTest {

    private final Tarifa carro = new Tarifa(new BigDecimal("4.00"), 30, new BigDecimal("40.00"));

    private String preco(long segundos) {
        return CalculadoraPreco.calcular(Duration.ofSeconds(segundos), carro, 0).toPlainString();
    }

    @Test
    void cobraPorFracaoDe30MinutosComTetoDiario() {
        assertEquals("0.00", preco(0));
        assertEquals("4.00", preco(60));
        assertEquals("4.00", preco(30 * 60));
        assertEquals("8.00", preco(30 * 60 + 1));
        assertEquals("36.00", preco(270 * 60));
        assertEquals("40.00", preco(300 * 60));
        assertEquals("40.00", preco(1440 * 60));
        assertEquals("44.00", preco(1441 * 60));
    }
}
