package com.estacionamento.repository;

import com.estacionamento.model.TabelaPreco;
import com.estacionamento.model.TipoVeiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TabelaPrecoRepository extends JpaRepository<TabelaPreco, TipoVeiculo> {
}
