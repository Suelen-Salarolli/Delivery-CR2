# CR2 - Log de Auditoria
### Componentes do grupo: Maria Clara Gueler Feitani e Suelen Salarolli Bisi

## Descrição
### O projeto do Sistema de Delivery realiza o gerenciamento de pedidos, cálculo de descontos na taxa de entrega, aplicação de cupons promocionais e registro de auditoria das operações realizadas. O sistema foi estruturado utilizando princípios de orientação a objetos e padrões de projeto, visando garantir alta coesão e baixo acoplamento.

## Funcionalidades
### -> Cadastro de clientes e pedidos.
### -> Adição de itens ao pedido.
### -> Cálculo do valor total do pedido.
### -> Aplicação de descontos na taxa de entrega.
### -> Aplicação de cupons de desconto no valor do pedido.
### -> Tratamento de exceções e validações de regras de negócio.
### -> Registro de auditoria das operações realizadas.

## Change Request 2 – Módulo de Log
### Foi implementado um módulo de auditoria capaz de registrar operações em diferentes formatos de arquivo: JSON, CSV e XML. O sistema utiliza apenas um formato de log por vez, definido por meio da implementação escolhida da interface de log.

## Pré-Requisitos
### Para executar o projeto é necessário possuir:
### -> Java 21 ou superior
### -> Apache Maven

## Compilar
### mvn clean compile

## Executar 
### mvn exec:java

## Repositório
### 
