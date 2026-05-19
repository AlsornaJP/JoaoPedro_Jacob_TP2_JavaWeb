package saude.service;

/**
 * Exceção lançada quando uma consulta não está autorizada para reembolso.
 * Exercício 8: lançada quando o AutorizadorReembolso retorna false.
 */
public class ReembolsoNaoAutorizadoException extends RuntimeException {

    public ReembolsoNaoAutorizadoException(String mensagem) {
        super(mensagem);
    }
}
