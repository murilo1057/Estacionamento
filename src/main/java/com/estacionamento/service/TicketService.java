package com.estacionamento.service;

import com.estacionamento.config.EstacionamentoProperties;
import com.estacionamento.dto.EntradaRequest;
import com.estacionamento.dto.SaidaRequest;
import com.estacionamento.dto.TicketResponse;
import com.estacionamento.exception.RegraNegocioException;
import com.estacionamento.exception.TicketNaoEncontradoException;
import com.estacionamento.model.*;
import com.estacionamento.repository.TabelaPrecoRepository;
import com.estacionamento.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class TicketService {

    private static final String FOTO_PADRAO = "/images/carro_padrao.jpg";

    private final TicketRepository repository;
    private final TabelaPrecoRepository precos;
    private final EstacionamentoProperties props;
    private final Clock clock;

    public TicketService(TicketRepository repository, TabelaPrecoRepository precos,
                         EstacionamentoProperties props, Clock clock) {
        this.repository = repository;
        this.precos = precos;
        this.props = props;
        this.clock = clock;
    }

    public TicketResponse registrarEntrada(EntradaRequest request) {
        String placa = request.placa().replaceAll("[-\\s]", "").toUpperCase(Locale.ROOT);
        if (!placa.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")) {
            throw new RegraNegocioException("Placa inválida: " + request.placa());
        }
        TipoVeiculo tipo = converterTipo(request.tipo());
        if (repository.existsByPlacaAndStatus(placa, StatusTicket.ABERTO)) {
            throw new RegraNegocioException("Já existe um ticket aberto para a placa " + placa);
        }
        Ticket ticket = new Ticket(placa, tipo, request.modelo().trim(), FOTO_PADRAO, agora());
        return montar(repository.save(ticket));
    }

    @Transactional(readOnly = true)
    public TicketResponse consultar(String codigo) {
        return montar(buscar(codigo));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listarAbertos() {
        return repository.findByStatusOrderByEntradaAsc(StatusTicket.ABERTO)
                .stream().map(this::montar).toList();
    }

    public TicketResponse registrarSaida(String codigo, SaidaRequest request) {
        Ticket ticket = buscar(codigo);
        if (ticket.getStatus() == StatusTicket.PAGO) {
            throw new RegraNegocioException("Ticket já foi pago");
        }
        FormaPagamento forma = converter(FormaPagamento.class, request.formaPagamento(), "Forma de pagamento");
        LocalDateTime saida = agora();
        BigDecimal valor = calcular(ticket, saida);

        // Se o valor mudou entre a consulta e a confirmação, o operador precisa consultar de novo
        if (request.valorConfirmado().compareTo(valor) != 0) {
            throw new RegraNegocioException("O valor mudou para R$ " + valor + ". Consulte o ticket novamente.");
        }
        ticket.pagar(forma, valor, saida);
        return montar(ticket);
    }

    private Ticket buscar(String codigo) {
        return repository.findByCodigo(codigo).orElseThrow(TicketNaoEncontradoException::new);
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(clock).withNano(0);
    }

    private BigDecimal calcular(Ticket ticket, LocalDateTime fim) {
        Tarifa tarifa = precos.findById(ticket.getTipo())
                .orElseThrow(() -> new IllegalStateException("Sem tarifa cadastrada para " + ticket.getTipo()))
                .paraTarifa();
        return CalculadoraPreco.calcular(Duration.between(ticket.getEntrada(), fim), tarifa,
                props.toleranciaMinutos());
    }

    private TicketResponse montar(Ticket t) {
        boolean pago = t.getStatus() == StatusTicket.PAGO;
        LocalDateTime fim = pago ? t.getSaida() : agora();
        return new TicketResponse(
                t.getId(), t.getCodigo(), t.getPlaca(), t.getTipo(), t.getModelo(),
                props.baseUrl() + t.getFoto(),
                t.getEntrada(), t.getSaida(),
                Duration.between(t.getEntrada(), fim).toMinutes(),
                pago ? t.getValorPago() : calcular(t, fim),
                t.getStatus(), t.getFormaPagamento(),
                props.baseUrl() + "/ticket/" + t.getCodigo());
    }

    /** Aceita também os nomes usados na placa de preços e "SUV". */
    private static TipoVeiculo converterTipo(String valor) {
        return switch (valor.trim().toUpperCase(Locale.ROOT)) {
            case "AUTOMÓVEL", "AUTOMOVEL", "SUV" -> TipoVeiculo.CARRO;
            case "MOTOCICLETA" -> TipoVeiculo.MOTO;
            default -> converter(TipoVeiculo.class, valor, "Tipo de veículo");
        };
    }

    private static <E extends Enum<E>> E converter(Class<E> tipo, String valor, String campo) {
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException(campo + " inválido(a): " + valor);
        }
    }
}
