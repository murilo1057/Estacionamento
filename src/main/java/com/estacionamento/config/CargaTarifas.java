package com.estacionamento.config;

import com.estacionamento.model.TabelaPreco;
import com.estacionamento.model.TipoVeiculo;
import com.estacionamento.repository.TabelaPrecoRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Insere os preços iniciais. Não sobrescreve valores já alterados no banco. */
@Component
public class CargaTarifas implements ApplicationRunner {

    private final TabelaPrecoRepository repository;

    public CargaTarifas(TabelaPrecoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<TabelaPreco> iniciais = List.of(
                new TabelaPreco(TipoVeiculo.CARRO, "4.00", 30, "40.00"),
                new TabelaPreco(TipoVeiculo.MOTO, "2.00", 30, "20.00"),
                new TabelaPreco(TipoVeiculo.CAMINHONETE, "4.00", 30, "40.00"));
        for (TabelaPreco preco : iniciais) {
            if (!repository.existsById(preco.getTipo())) {
                repository.save(preco);
            }
        }
    }
}
