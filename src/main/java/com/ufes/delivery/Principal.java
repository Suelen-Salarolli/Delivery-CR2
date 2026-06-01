package com.ufes.delivery;

import com.ufes.delivery.desconto.pedido.AplicadorCupomPedidoService;
import com.ufes.delivery.desconto.taxa.entrega.CalculadoraTaxaDescontoPedidoService;
import com.ufes.delivery.model.Cliente;
import com.ufes.delivery.model.CupomDescontoPedido;
import com.ufes.delivery.model.Item;
import com.ufes.delivery.model.Pedido;
import com.ufes.delivery.repository.CupomRepositoryEmMemoria;
import java.time.LocalDateTime;
import ufes.br.log.CsvLogService;
import ufes.br.log.JsonlLogService;
import ufes.br.log.LogService;
import ufes.br.log.XmlLogService;


public class Principal {

    public static void main(String[] args) {

        // ---------------------------------------------------------------
        // Escolha do formato de log — troque para CsvLogService ou
        // XmlLogService para ver o sistema operando em outro formato.
        // Apenas UMA implementação é usada por vez (mutuamente excludente).
        // ---------------------------------------------------------------
        LogService logService = new JsonlLogService("log-auditoria.jsonl");
        // LogService logService = new CsvLogService("log-auditoria.csv");
        // LogService logService = new XmlLogService("log-auditoria.xml");

        System.out.println("=== SISTEMA DE DELIVERY – Demonstração do Módulo de Log ===\n");

        // ---------------------------------------------------------------
        // Cenário 1: pedido com sucesso completo
        // Cobre os 4 pontos de integração obrigatórios do CR2:
        //   1. calcularValorTotal()       → em Pedido
        //   2. calcularDesconto()         → em CalculadoraTaxaDescontoPedidoService
        //   3. aplicarCupom() (entrega)   → em CalculadoraTaxaDescontoPedidoService
        //   4. aplicarCupom() (pedido)    → em AplicadorCupomPedidoService
        // ---------------------------------------------------------------
        System.out.println("--- Cenário 1: Pedido com cupom válido ---");

        Cliente maria = new Cliente("Maria", "Ouro", 1,
                "Rua das Flores", "Cidade Maravilhosa", "Castelo");

        LocalDateTime dataPedido = LocalDateTime.now();
        Pedido pedido = new Pedido(dataPedido, maria, logService);

        pedido.adicionarItem(new Item("Caderno",  2, 10.50, "Educacao"));
        pedido.adicionarItem(new Item("Borracha",  5,  4.25, "Educacao"));
        pedido.adicionarItem(new Item("Biscoito",  4,  5.80, "Alimentacao"));
        pedido.adicionarItem(new Item("Pao",       2,  1.50, "Alimentacao"));
        pedido.adicionarItem(new Item("Livro",     2, 40.20, "Lazer"));
        pedido.adicionarItem(new Item("Jogo",      1, 45.90, "Lazer"));

        // Ponto 2 e 3 — desconto na taxa de entrega (log registrado aqui)
        CalculadoraTaxaDescontoPedidoService calculadora =
                new CalculadoraTaxaDescontoPedidoService(logService);
        calculadora.calcularDesconto(pedido);

        // Ponto 4 — cupom de desconto no pedido (log registrado aqui)
        CupomRepositoryEmMemoria cupomRepository = new CupomRepositoryEmMemoria();
        cupomRepository.adicionarCupom(
                new CupomDescontoPedido("PROMO15", 15.0,
                        dataPedido.minusDays(1), dataPedido.plusDays(1)));

        AplicadorCupomPedidoService aplicador =
                new AplicadorCupomPedidoService(cupomRepository, logService);

        aplicador.aplicarCupom(pedido, "PROMO15", LocalDateTime.now());

        // Ponto 1 — calcularValorTotal (log registrado aqui)
        double total = pedido.calcularValorTotal();
        System.out.printf("Valor total do pedido: R$ %.2f%n", total);
        System.out.println(pedido);

        // ---------------------------------------------------------------
        // Cenário 2: cupom inexistente — dispara exceção e log de erro
        // Cobre o ponto de integração: tratamento de exceções e falhas
        // ---------------------------------------------------------------
        System.out.println("\n--- Cenário 2: Cupom inexistente (erro esperado) ---");

        try {
            aplicador.aplicarCupom(pedido, "CUPOM_INVALIDO", LocalDateTime.now());
        } catch (IllegalArgumentException ex) {
            System.out.println("Erro capturado: " + ex.getMessage());
        }

        // ---------------------------------------------------------------
        // Cenário 3: cupom fora da validade — dispara exceção e log de erro
        // ---------------------------------------------------------------
        System.out.println("\n--- Cenário 3: Cupom fora do prazo (erro esperado) ---");

        cupomRepository.adicionarCupom(
                new CupomDescontoPedido("EXPIRADO", 10.0,
                        dataPedido.minusDays(10), dataPedido.minusDays(1)));

        try {
            aplicador.aplicarCupom(pedido, "EXPIRADO", LocalDateTime.now());
        } catch (IllegalStateException ex) {
            System.out.println("Erro capturado: " + ex.getMessage());
        }

        // ---------------------------------------------------------------
        // Demonstração da troca de formato — mesmo sistema, outro LogService
        // ---------------------------------------------------------------
        System.out.println("\n--- Demonstração de troca de formato para CSV ---");

        LogService logCsv = new CsvLogService("log-auditoria.csv");

        Cliente joao = new Cliente("Joao", "Prata", 2,
                "Av. Brasil", "Centro", "Cidade Nova");
        Pedido pedido2 = new Pedido(LocalDateTime.now(), joao, logCsv);
        pedido2.adicionarItem(new Item("Caneta", 3, 2.50, "Educacao"));

        CalculadoraTaxaDescontoPedidoService calculadora2 =
                new CalculadoraTaxaDescontoPedidoService(logCsv);
        calculadora2.calcularDesconto(pedido2);

        double total2 = pedido2.calcularValorTotal();
        System.out.printf("Valor total pedido2 (log CSV): R$ %.2f%n", total2);

        System.out.println("\n=== Logs gravados com sucesso. Verifique os arquivos gerados. ===");
    }
}
