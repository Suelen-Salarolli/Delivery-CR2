package ufes.br.log;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class JsonlLogService implements LogService {
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
 
    private final String caminhoArquivo;
 

    public JsonlLogService(String caminhoArquivo) {
        this.caminhoArquivo = Objects.requireNonNull(caminhoArquivo,
                "Caminho do arquivo de log nao pode ser nulo");
    }
 
    @Override
    public void registrar(String nomeUsuario,
                          String codigoPedido,
                          String nomeOperacao,
                          String nomeCliente) throws LogException {
 
        validarParametros(nomeUsuario, codigoPedido, nomeOperacao, nomeCliente);
 
        LocalDateTime agora = LocalDateTime.now();
        String data  = agora.format(FMT_DATA);
        String hora  = agora.format(FMT_HORA);
 
        String linha = montarLinha(nomeUsuario, data, hora, codigoPedido, nomeOperacao, nomeCliente);
 
        gravar(linha);
    }
 
    private String montarLinha(String usuario, String data, String hora,
                                String codigoPedido, String nomeOperacao, String nomeCliente) {
        return "{"
                + "\"usuario\":\""       + escapar(usuario)       + "\","
                + "\"data\":\""          + data                   + "\","
                + "\"hora\":\""          + hora                   + "\","
                + "\"codigo_pedido\":\"" + escapar(codigoPedido)  + "\","
                + "\"nome_operacao\":\"" + escapar(nomeOperacao)  + "\","
                + "\"nome_cliente\":\""  + escapar(nomeCliente)   + "\""
                + "}";
    }
 
    private void gravar(String linha) throws LogException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminhoArquivo, true))) {
            writer.write(linha);
            writer.newLine();
        } catch (IOException e) {
            throw new LogException("Erro ao gravar log JSONL no arquivo: " + caminhoArquivo, e);
        }
    }
 
 
    private String escapar(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"");
    }
 
    private void validarParametros(String nomeUsuario, String codigoPedido,
                                   String nomeOperacao, String nomeCliente) {
        Objects.requireNonNull(nomeUsuario,   "nomeUsuario nao pode ser nulo");
        Objects.requireNonNull(codigoPedido,  "codigoPedido nao pode ser nulo");
        Objects.requireNonNull(nomeOperacao,  "nomeOperacao nao pode ser nulo");
        Objects.requireNonNull(nomeCliente,   "nomeCliente nao pode ser nulo");
    }
    
}
