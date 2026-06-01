package com.ufes.delivery.model;

import com.ufes.delivery.configuracao.ConfiguracaoService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import ufes.br.util.UsuarioLogadoService;

import ufes.br.log.CsvLogService;
import ufes.br.log.JsonlLogService;
import ufes.br.log.LogService;
import ufes.br.log.LogException;
import ufes.br.log.XmlLogService;

public class Pedido {

    private double taxaEntrega = ConfiguracaoService.getTaxaEntregaPadrao();
    private List<Item> itens = new ArrayList<>();
    private Cliente cliente;
    private List<CupomDescontoEntrega> cuponsDescontoEntrega = new ArrayList<>();
    private LocalDateTime data;
    private CupomDescontoPedido cupomPedidoAplicado;

    // LogService injetado — permite trocar o formato sem alterar Pedido
    private LogService logService;

    public Pedido(LocalDateTime data, Cliente cliente, LogService logService) {
        if (data == null) {
            throw new IllegalArgumentException("Data do pedido deve ser informada");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente do pedido deve ser informado");
        }

        this.cliente = cliente;
        this.data = data;
        this.logService = Objects.requireNonNull(logService, "LogService nao pode ser nulo");
    }

    public void adicionarItem(Item objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("Item do pedido deve ser informado");
        }
        itens.add(objeto);
    }

    public double getValorPedido() {
        double valor = 0;
        for (Item item : itens) {
            valor += item.valorTotal();
        }
        return valor;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<Item> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public double getTaxaEntrega() {
        return taxaEntrega;
    }

    public double getTotalDescontosTaxaEntrega() {
        double desconto = 0;
        for (CupomDescontoEntrega cupom : cuponsDescontoEntrega) {
            desconto += cupom.getValorDesconto();
        }
        return desconto;
    }

    public List<CupomDescontoEntrega> getCupomDescontoEntrega() {
        return Collections.unmodifiableList(cuponsDescontoEntrega);
    }

    public void limparCuponsDescontoEntrega() {
        cuponsDescontoEntrega.clear();
    }

    public void adicionarCupomDescontoEntrega(CupomDescontoEntrega cupom) {
        if (cupom == null) {
            throw new IllegalArgumentException("Cupom de desconto da entrega deve ser informado");
        }

        double totalDescontosAposAdicionar = getTotalDescontosTaxaEntrega() + cupom.getValorDesconto();
        double limiteAplicavel = taxaEntrega;

        if (cupom.getValorDesconto() < 0) {
            throw new IllegalArgumentException("Desconto na taxa de entrega nao pode ser negativo");
        }

        if (totalDescontosAposAdicionar > limiteAplicavel) {
            throw new IllegalStateException(
                    "Desconto total na taxa de entrega nao pode ultrapassar " + limiteAplicavel);
        }

        cuponsDescontoEntrega.add(cupom);
    }

    public double getTaxaEntregaComDesconto() {
        double taxaComDesconto = taxaEntrega - getTotalDescontosTaxaEntrega();
        if (taxaComDesconto < 0) {
            return 0;
        }
        return taxaComDesconto;
    }

    /**
     * Calcula o valor total do pedido e registra log da operação.
     * Ponto de integração 3 do CR2.
     */
    public double calcularValorTotal() {
        double valorTotal = getValorPedido() + getTaxaEntregaComDesconto();
        Optional<CupomDescontoPedido> cupomAplicado = getCupomAplicado();

        if (cupomAplicado.isPresent()) {
            CupomDescontoPedido cupom = cupomAplicado.get();
            valorTotal = valorTotal - valorTotal * cupom.getPercentual() / 100;
        }

        // Log após cálculo do valor total — ponto obrigatório do CR2
        try {
            logService.registrar(
                    UsuarioLogadoService.getNomeUsuario(),
                    data.toString(),
                    "Calculo do valor total do pedido (calcularValorTotal)",
                    cliente.getNome()
            );
        } catch (LogException e) {
            System.err.println("Falha ao registrar log: " + e.getMessage());
        }

        return valorTotal;
    }

    public LocalDateTime getData() {
        return data;
    }

    public Optional<CupomDescontoPedido> getCupomAplicado() {
        return Optional.ofNullable(cupomPedidoAplicado);
    }

    public void setCupomAplicado(CupomDescontoPedido cupomPedidoAplicado) {
        if (cupomPedidoAplicado == null) {
            throw new IllegalArgumentException("Cupom do pedido deve ser informado");
        }
        this.cupomPedidoAplicado = cupomPedidoAplicado;
    }

    @Override
    public String toString() {
        return "Pedido{"
                + "data=" + data
                + ", cliente=" + cliente
                + ", itens=" + itens
                + ", taxaEntrega=" + taxaEntrega
                + ", cuponsDescontoEntrega=" + cuponsDescontoEntrega
                + ", cupomPedidoAplicado=" + cupomPedidoAplicado
                + ", valorPedido=" + getValorPedido()
                + ", totalDescontosTaxaEntrega=" + getTotalDescontosTaxaEntrega()
                + ", valorTotal=" + calcularValorTotal()
                + "}";
    }
}
