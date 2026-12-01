package com.estacionamento.service;

import com.estacionamento.config.EstacionamentoProperties;
import com.estacionamento.dto.EntradaRequest;
import com.estacionamento.dto.FotoRequest;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class TicketService {

    private static final Path PASTA_FOTOS = Paths.get("uploads", "tickets");
    private static final String PREFIXO_UPLOAD = "/uploads/tickets/";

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

        String padrao = fotoPadrao(tipo);
        Ticket ticket = new Ticket(placa, tipo, request.modelo().trim(), padrao, agora());
        Ticket salvo = repository.save(ticket);

        String caminhoFoto = salvarFotoSeExistir(request.fotoBase64(), salvo.getCodigo(), padrao);
        if (!padrao.equals(caminhoFoto)) {
            salvo.setFoto(caminhoFoto);
            salvo = repository.save(salvo);
        }
        return montar(salvo);
    }

    public TicketResponse atualizarFoto(String codigo, FotoRequest request) {
        if (request == null || request.fotoBase64() == null || request.fotoBase64().isBlank()) {
            throw new RegraNegocioException("Foto é obrigatória.");
        }
        Ticket ticket = buscar(codigo);
        String caminhoFoto = salvarFotoSeExistir(request.fotoBase64(), ticket.getCodigo(), null);
        if (caminhoFoto == null) {
            throw new RegraNegocioException("Imagem inválida para o ticket.");
        }
        ticket.setFoto(caminhoFoto);
        Ticket salvo = repository.save(ticket);
        return montar(salvo);
    }

    @Transactional(readOnly = true)
    public TicketResponse consultar(String codigo) {
        return montar(buscar(codigo));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listarTodos() {
        return repository.findAll().stream()
                .map(this::montar).toList();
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

        if (request.valorConfirmado().compareTo(valor) != 0) {
            throw new RegraNegocioException("O valor mudou para R$ " + valor + ". Consulte o ticket novamente.");
        }
        ticket.pagar(forma, valor, saida);
        return montar(ticket);
    }

    private static String fotoPadrao(TipoVeiculo tipo) {
        return switch (tipo) {
            case MOTO -> "/images/moto_padrao.PNG";
            case CARRO -> "/images/carro_padrao.PNG";
            case CAMINHONETE -> "/images/caminhonete_padrao.PNG";
            case CAMINHAO -> "/images/caminhao_padrao.PNG";
        };
    }

    private String resolverFoto(Ticket t) {
        String foto = t.getFoto();
        if (foto != null && foto.startsWith(PREFIXO_UPLOAD)) {
            return foto;
        }
        return fotoPadrao(t.getTipo());
    }

    private String salvarFotoSeExistir(String fotoBase64, String codigo, String fotoPadrao) {
        if (fotoBase64 == null || fotoBase64.isBlank() || codigo == null || codigo.isBlank()) {
            return fotoPadrao;
        }
        try {
            String limpa = fotoBase64.contains(",")
                    ? fotoBase64.substring(fotoBase64.indexOf(',') + 1)
                    : fotoBase64;
            byte[] bytes = Base64.getDecoder().decode(limpa);
            if (bytes.length == 0) {
                return fotoPadrao;
            }
            Files.createDirectories(PASTA_FOTOS);
            String nomeArquivo = codigo + ".jpg";
            Files.write(PASTA_FOTOS.resolve(nomeArquivo), bytes);
            return PREFIXO_UPLOAD + nomeArquivo;
        } catch (Exception e) {
            return fotoPadrao;
        }
    }

    private Ticket buscar(String codigo) {
        if (codigo != null && codigo.matches("\\d+")) {
            return repository.findById(Long.parseLong(codigo))
                    .orElseGet(() -> repository.findByCodigo(codigo)
                            .orElseThrow(TicketNaoEncontradoException::new));
        }
        return repository.findByCodigo(codigo)
                .orElseThrow(TicketNaoEncontradoException::new);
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
                props.baseUrl() + resolverFoto(t),
                t.getEntrada(), t.getSaida(),
                Duration.between(t.getEntrada(), fim).toMinutes(),
                pago ? t.getValorPago() : calcular(t, fim),
                t.getStatus(), t.getFormaPagamento(),
                props.baseUrl() + "/ticket/" + t.getCodigo());
    }

    /** Aceita também os nomes usados na placa de preços, "SUV" e variações com/sem acento. */
    private static TipoVeiculo converterTipo(String valor) {
        return switch (valor.trim().toUpperCase(Locale.ROOT)) {
            case "MOTOCICLETA" -> TipoVeiculo.MOTO;
            case "AUTOMÓVEL", "AUTOMOVEL", "SUV" -> TipoVeiculo.CARRO;
            case "CAMINHONETE", "PICAPE" -> TipoVeiculo.CAMINHONETE;
            case "CAMINHÃO", "CAMINHAO" -> TipoVeiculo.CAMINHAO;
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