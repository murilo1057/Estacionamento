package com.estacionamento.controller;

import com.estacionamento.dto.EntradaRequest;
import com.estacionamento.dto.FotoRequest;
import com.estacionamento.dto.SaidaRequest;
import com.estacionamento.dto.TicketResponse;
import com.estacionamento.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketApiController {

    private final TicketService service;

    public TicketApiController(TicketService service) {
        this.service = service;
    }

    @GetMapping
    public List<TicketResponse> todos() {
        return service.listarTodos();
    }

    @PostMapping("/entrada")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse entrada(@Valid @RequestBody EntradaRequest request) {
        return service.registrarEntrada(request);
    }

    @GetMapping("/{codigo}")
    public TicketResponse consultar(@PathVariable("codigo") String codigo) {
        return service.consultar(codigo);
    }

    @GetMapping("/abertos")
    public List<TicketResponse> abertos() {
        return service.listarAbertos();
    }

    @PostMapping("/{codigo}/saida")
    public TicketResponse saida(@PathVariable("codigo") String codigo,
                                @Valid @RequestBody SaidaRequest request) {
        return service.registrarSaida(codigo, request);
    }

    @PutMapping("/{codigo}/foto")
    public TicketResponse atualizarFoto(@PathVariable("codigo") String codigo,
                                      @Valid @RequestBody FotoRequest request) {
        return service.atualizarFoto(codigo, request);
    }
}