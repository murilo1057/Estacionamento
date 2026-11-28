package com.estacionamento.controller;

import com.estacionamento.config.EstacionamentoProperties;
import com.estacionamento.exception.TicketNaoEncontradoException;
import com.estacionamento.service.TicketService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class TicketPageController {

    private final TicketService service;
    private final EstacionamentoProperties props;

    public TicketPageController(TicketService service, EstacionamentoProperties props) {
        this.service = service;
        this.props = props;
    }

    @GetMapping("/ticket/{codigo}")
    public String ticket(@PathVariable("codigo") String codigo, Model model, HttpServletResponse response) {
        model.addAttribute("nome", props.nome());
        try {
            model.addAttribute("t", service.consultar(codigo));
        } catch (TicketNaoEncontradoException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
        return "ticket";
    }
}
