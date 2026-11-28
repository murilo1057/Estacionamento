package com.estacionamento.repository;

import com.estacionamento.model.StatusTicket;
import com.estacionamento.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByCodigo(String codigo);

    boolean existsByPlacaAndStatus(String placa, StatusTicket status);

    List<Ticket> findByStatusOrderByEntradaAsc(StatusTicket status);
}
