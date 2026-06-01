package ufes.br.log;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


public class CsvLogService implements LogService {

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final String CABECALHO =
            "NOME_USUARIO,Data,Hora,codigo_pedido,Nome de Operacao,Nome_Cliente";

    private final String caminhoArquivo;

    /**
     * @param caminhoArquivo Caminho completo do arquivo .csv a ser gravado
     */
    public CsvLogService(String caminhoArquivo) {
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
        String data = agora.format(FMT_DATA);
        String hora = agora.format(FMT_HORA);

        boolean arquivoExistia = new java.io.File(caminhoArquivo).exists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminhoArquivo, true))) {

            // Grava cabeçalho apenas se o arquivo ainda não existia
            if (!arquivoExistia) {
                writer.write(CABECALHO);
                writer.newLine();
            }

            String linha = montarLinha(nomeUsuario, data, hora, codigoPedido, nomeOperacao, nomeCliente);
            writer.write(linha);
            writer.newLine();

        } catch (IOException e) {
            throw new LogException("Erro ao gravar log CSV no arquivo: " + caminhoArquivo, e);
        }
    }

    private String montarLinha(String usuario, String data, String hora,
                                String codigoPedido, String nomeOperacao, String nomeCliente) {
        return escapar(usuario)      + ","
             + data                  + ","
             + hora                  + ","
             + escapar(codigoPedido) + ","
             + escapar(nomeOperacao) + ","
             + escapar(nomeCliente);
    }


    private String escapar(String valor) {
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }

    private void validarParametros(String nomeUsuario, String codigoPedido,
                                   String nomeOperacao, String nomeCliente) {
        Objects.requireNonNull(nomeUsuario,  "nomeUsuario nao pode ser nulo");
        Objects.requireNonNull(codigoPedido, "codigoPedido nao pode ser nulo");
        Objects.requireNonNull(nomeOperacao, "nomeOperacao nao pode ser nulo");
        Objects.requireNonNull(nomeCliente,  "nomeCliente nao pode ser nulo");
    }
}
