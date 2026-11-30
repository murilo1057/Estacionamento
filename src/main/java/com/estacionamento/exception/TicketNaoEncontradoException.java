package com.estacionamento.exception;

public class TicketNaoEncontradoException extends RuntimeException {
    public TicketNaoEncontradoException() {
        super("Ticket não encontrado");
    }
}
