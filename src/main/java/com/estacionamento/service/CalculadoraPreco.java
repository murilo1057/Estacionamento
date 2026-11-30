package com.estacionamento.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

/**
 * Regras:
 * - cobra cada fração de tempo iniciada (ex.: a cada 30 minutos ou fração);
 * - cada período de 24h custa no máximo o valor da diária.
 */
public final class CalculadoraPreco {

    private static final long SEGUNDOS_DIA = 24 * 60 * 60;

    private CalculadoraPreco() {
    }

    public static BigDecimal calcular(Duration permanencia, Tarifa tarifa, int toleranciaMinutos) {
        long segundos = permanencia.toSeconds();
        if (segundos <= toleranciaMinutos * 60L) {
            return BigDecimal.ZERO.setScale(2);
        }
        long dias = segundos / SEGUNDOS_DIA;
        long resto = segundos % SEGUNDOS_DIA;
        long segundosFracao = tarifa.minutosFracao() * 60L;
        long fracoes = (resto + segundosFracao - 1) / segundosFracao;

        BigDecimal parcial = tarifa.valorFracao().multiply(BigDecimal.valueOf(fracoes));
        return tarifa.valorDiaria().multiply(BigDecimal.valueOf(dias))
                .add(parcial.min(tarifa.valorDiaria()))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
