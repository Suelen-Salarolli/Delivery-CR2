package ufes.br.log;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


public class XmlLogService implements LogService {

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String caminhoArquivo;

    /**
     * @param caminhoArquivo Caminho completo do arquivo .xml a ser gravado
     */
    public XmlLogService(String caminhoArquivo) {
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

        String bloco = montarBloco(nomeUsuario, data, hora, codigoPedido, nomeOperacao, nomeCliente);

        gravar(bloco);
    }

    private String montarBloco(String usuario, String data, String hora,
                                String codigoPedido, String nomeOperacao, String nomeCliente) {
        return "<registro>"                                                    + "\n"
             + "  <usuario>"       + escapar(usuario)       + "</usuario>"    + "\n"
             + "  <data>"          + data                   + "</data>"       + "\n"
             + "  <hora>"          + hora                   + "</hora>"       + "\n"
             + "  <codigo_pedido>" + escapar(codigoPedido)  + "</codigo_pedido>" + "\n"
             + "  <nome_operacao>" + escapar(nomeOperacao)  + "</nome_operacao>" + "\n"
             + "  <nome_cliente>"  + escapar(nomeCliente)   + "</nome_cliente>"  + "\n"
             + "</registro>";
    }

    private void gravar(String bloco) throws LogException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminhoArquivo, true))) {
            writer.write(bloco);
            writer.newLine();
        } catch (IOException e) {
            throw new LogException("Erro ao gravar log XML no arquivo: " + caminhoArquivo, e);
        }
    }

    /**
     * Escapa caracteres reservados do XML para evitar XML inválido nos valores.
     */
    private String escapar(String valor) {
        return valor
                .replace("&",  "&amp;")
                .replace("<",  "&lt;")
                .replace(">",  "&gt;")
                .replace("\"", "&quot;")
                .replace("'",  "&apos;");
    }

    private void validarParametros(String nomeUsuario, String codigoPedido,
                                   String nomeOperacao, String nomeCliente) {
        Objects.requireNonNull(nomeUsuario,  "nomeUsuario nao pode ser nulo");
        Objects.requireNonNull(codigoPedido, "codigoPedido nao pode ser nulo");
        Objects.requireNonNull(nomeOperacao, "nomeOperacao nao pode ser nulo");
        Objects.requireNonNull(nomeCliente,  "nomeCliente nao pode ser nulo");
    }
}
