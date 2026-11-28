package com.estacionamento.model;

import com.estacionamento.service.Tarifa;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "tarifas")
public class TabelaPreco {

    @Id
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 15)
    private TipoVeiculo tipo;

    @Column(name = "valor_fracao", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorFracao;

    @Column(name = "minutos_fracao", nullable = false)
    private int minutosFracao;

    @Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;

    protected TabelaPreco() {
    }

    public TabelaPreco(TipoVeiculo tipo, String valorFracao, int minutosFracao, String valorDiaria) {
        this.tipo = tipo;
        this.valorFracao = new BigDecimal(valorFracao);
        this.minutosFracao = minutosFracao;
        this.valorDiaria = new BigDecimal(valorDiaria);
    }

    public TipoVeiculo getTipo() {
        return tipo;
    }

    public Tarifa paraTarifa() {
        return new Tarifa(valorFracao, minutosFracao, valorDiaria);
    }
}
