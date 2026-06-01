package com.ufes.delivery.desconto.pedido;

import com.ufes.delivery.model.CupomDescontoPedido;
import com.ufes.delivery.model.Pedido;
import com.ufes.delivery.repository.ICupomRepository;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import ufes.br.log.LogException;
import ufes.br.log.LogService;
import ufes.br.util.UsuarioLogadoService;

public class AplicadorCupomPedidoService {

    private ICupomRepository cupomRepository;
    private LogService logService;

    public AplicadorCupomPedidoService(ICupomRepository cupomRepository, LogService logService) {
        this.cupomRepository = Objects.requireNonNull(cupomRepository,
                "Repositorio de cupons nao pode ser nulo");
        this.logService = Objects.requireNonNull(logService,
                "LogService nao pode ser nulo");
    }

    public void aplicarCupom(Pedido pedido, String codigoCupom, LocalDateTime dataHoraAplicacao) {
        Objects.requireNonNull(pedido, "Pedido nao pode ser nulo");
        Objects.requireNonNull(dataHoraAplicacao, "Data e hora de aplicacao nao podem ser nulas");

        if (codigoCupom == null || codigoCupom.isBlank()) {
            throw new IllegalArgumentException("Codigo do cupom nao pode ser vazio");
        }

        Optional<CupomDescontoPedido> cupomEncontrado = cupomRepository.buscarCupom(codigoCupom);

        if (cupomEncontrado.isEmpty()) {
            IllegalArgumentException ex = new IllegalArgumentException("Cupom inexistente: " + codigoCupom);
            registrarLog(pedido, "Calculo do valor total do pedido (aplicarCupom) - ERRO: " + ex.getMessage());
            throw ex;
        }

        CupomDescontoPedido cupom = cupomEncontrado.get();

        if (dataHoraAplicacao.isBefore(cupom.getDataHoraInicio())
                || dataHoraAplicacao.isAfter(cupom.getDataHoraFim())) {
            IllegalStateException ex = new IllegalStateException(
                    "O pedido nao esta dentro da validade do cupom");
            registrarLog(pedido, "Calculo do valor total do pedido (aplicarCupom) - ERRO: " + ex.getMessage());
            throw ex;
        }

        Optional<CupomDescontoPedido> cupomAtual = pedido.getCupomAplicado();

        if (cupomAtual.isPresent()) {
            if (cupom.getPercentual() <= cupomAtual.get().getPercentual()) {
                IllegalStateException ex = new IllegalStateException(
                        "O cupom " + codigoCupom + " nao tem um percentual maior que o cupom atual");
                registrarLog(pedido, "Calculo do valor total do pedido (aplicarCupom) - ERRO: " + ex.getMessage());
                throw ex;
            }
        }

        pedido.setCupomAplicado(cupom);

        // Log de sucesso após aplicação do cupom de desconto no pedido
        registrarLog(pedido, "Calculo do valor total do pedido (aplicarCupom)");
    }

    private void registrarLog(Pedido pedido, String nomeOperacao) {
        try {
            logService.registrar(
                    UsuarioLogadoService.getNomeUsuario(),
                    pedido.getData().toString(),
                    nomeOperacao,
                    pedido.getCliente().getNome()
            );
        } catch (LogException e) {
            System.err.println("Falha ao registrar log: " + e.getMessage());
        }
    }
}
