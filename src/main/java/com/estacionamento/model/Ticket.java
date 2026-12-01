package com.estacionamento.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tickets")
public class Ticket {

    /** Número impresso no ticket (1, 2, 3...). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código aleatório usado no QR Code, para ninguém adivinhar o ticket dos outros. */
    @Column(nullable = false, unique = true, length = 32)
    private String codigo;

    @Column(nullable = false, length = 7)
    private String placa;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 15)
    private TipoVeiculo tipo;

    @Column(nullable = false, length = 60)
    private String modelo;

    @Column(nullable = false)
    private String foto;

    @Column(nullable = false)
    private LocalDateTime entrada;

    private LocalDateTime saida;

    @Column(precision = 10, scale = 2)
    private BigDecimal valorPago;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 10)
    private FormaPagamento formaPagamento;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private StatusTicket status;

    /** Impede que o mesmo ticket seja pago duas vezes ao mesmo tempo. */
    @Version
    private Long versao;

    protected Ticket() {
    }

    public Ticket(String placa, TipoVeiculo tipo, String modelo, String foto, LocalDateTime entrada) {
        this.codigo = UUID.randomUUID().toString().replace("-", "");
        this.placa = placa;
        this.tipo = tipo;
        this.modelo = modelo;
        this.foto = foto;
        this.entrada = entrada;
        this.status = StatusTicket.ABERTO;
    }

    public void pagar(FormaPagamento forma, BigDecimal valor, LocalDateTime quando) {
        this.formaPagamento = forma;
        this.valorPago = valor;
        this.saida = quando;
        this.status = StatusTicket.PAGO;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getPlaca() { return placa; }
    public TipoVeiculo getTipo() { return tipo; }
    public String getModelo() { return modelo; }
    public String getFoto() { return foto; }
    public LocalDateTime getEntrada() { return entrada; }
    public LocalDateTime getSaida() { return saida; }
    public BigDecimal getValorPago() { return valorPago; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public StatusTicket getStatus() { return status; }
}