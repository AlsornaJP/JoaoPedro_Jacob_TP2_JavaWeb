package saude.audit;

import saude.model.Consulta;

/**
 * Interface de auditoria do sistema.
 * Exercício 7: usada para criar um Spy que verifica se registrarConsulta() foi chamado.
 */
public interface Auditoria {

    /**
     * Registra uma consulta no log de auditoria.
     * Este método deve ser chamado sempre que uma consulta for processada.
     *
     * @param consulta a consulta a ser auditada
     */
    void registrarConsulta(Consulta consulta);
}
