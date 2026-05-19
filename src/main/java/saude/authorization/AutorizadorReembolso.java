package saude.authorization;

import saude.model.Consulta;

/**
 * Interface de autorização de reembolsos.
 * Exercício 8: usada com Mock do Mockito para simular autorização/rejeição de consultas.
 */
public interface AutorizadorReembolso {

    /**
     * Verifica se a consulta está autorizada para reembolso.
     *
     * @param consulta a consulta a ser verificada
     * @return true se autorizada, false caso contrário
     */
    boolean autorizar(Consulta consulta);
}
