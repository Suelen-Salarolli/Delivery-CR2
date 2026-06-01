package ufes.br.log;

public interface LogService {
     void registrar(String nomeUsuario,
                   String codigoPedido,
                   String nomeOperacao,
                   String nomeCliente) throws LogException;
}
