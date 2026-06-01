
package ufes.br.log;

/**
 * Exceção verificada lançada quando ocorre falha ao gravar o log.
 */
public class LogException extends Exception {

    public LogException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public LogException(String mensagem) {
        super(mensagem);
    }
}
