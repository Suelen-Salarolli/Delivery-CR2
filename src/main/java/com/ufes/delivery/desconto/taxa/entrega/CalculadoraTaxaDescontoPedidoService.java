package com.ufes.delivery.desconto.taxa.entrega;

import com.ufes.delivery.model.CupomDescontoEntrega;
import com.ufes.delivery.model.Pedido;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ufes.br.log.LogException;
import ufes.br.log.LogService;
import ufes.br.util.UsuarioLogadoService;

public class CalculadoraTaxaDescontoPedidoService {

    private List<IFormaDescontoTaxaEntrega> metodosDeDesconto;
    private LogService logService;

    public CalculadoraTaxaDescontoPedidoService(LogService logService) {
        this.logService = Objects.requireNonNull(logService,
                "LogService nao pode ser nulo");

        metodosDeDesconto = new ArrayList<>();
        metodosDeDesconto.add(new FormaDescontoTaxaPorBairro());
        metodosDeDesconto.add(new FormaDescontoTaxaPorTipoCliente());
        metodosDeDesconto.add(new FormaDescontoTipoItem());
        metodosDeDesconto.add(new FormaDescontoValorPedido());
    }

    public void calcularDesconto(Pedido pedido) {
        pedido.limparCuponsDescontoEntrega();

        double limiteAplicavel = pedido.getTaxaEntrega();

        for (IFormaDescontoTaxaEntrega formaDescontoTaxaEntrega : metodosDeDesconto) {
            double totalDescontos = pedido.getTotalDescontosTaxaEntrega();

            if (formaDescontoTaxaEntrega.seAplica(pedido) && totalDescontos < limiteAplicavel) {
                try {
                    CupomDescontoEntrega cupom = formaDescontoTaxaEntrega.calcularDesconto(pedido);
                    double limiteRestante = limiteAplicavel - totalDescontos;
                    double valorAplicado = Math.min(cupom.getValorDesconto(), limiteRestante);
                    cupom.aplicar(valorAplicado);

                    if (cupom.getValorDesconto() > 0) {
                        pedido.adicionarCupomDescontoEntrega(cupom);
                    }
                } catch (RuntimeException ex) {
                    // Log de falha operacional no cálculo de desconto na taxa de entrega
                    registrarLog(pedido,
                            "Calculo do valor total do pedido (calcularDesconto) - ERRO: " + ex.getMessage());
                    throw ex;
                }
            }
        }

        // Log de sucesso após cálculo dos descontos na taxa de entrega
        registrarLog(pedido, "Calculo do valor total do pedido (calcularDesconto)");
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
