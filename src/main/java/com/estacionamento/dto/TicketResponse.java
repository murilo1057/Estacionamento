package com.estacionamento.dto;

import com.estacionamento.model.FormaPagamento;
import com.estacionamento.model.StatusTicket;
import com.estacionamento.model.TipoVeiculo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketResponse(
        Long id,
        String codigo,
        String placa,
        TipoVeiculo tipo,
        String modelo,
        String fotoUrl,
        LocalDateTime entrada,
        LocalDateTime saida,
        long minutos,
        BigDecimal valor,
        StatusTicket status,
        FormaPagamento formaPagamento,
        String ticketUrl) {
}
