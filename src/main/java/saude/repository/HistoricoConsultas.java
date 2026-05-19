package saude.repository;

import saude.model.Consulta;
import java.util.List;

/**
 * Interface para persistência do histórico de consultas.
 * Exercício 5: permite criar um Fake em memória para os testes,
 * sem depender de banco de dados real.
 */
public interface HistoricoConsultas {

    /**
     * Salva uma consulta no histórico.
     */
    void salvar(Consulta consulta);

    /**
     * Retorna todas as consultas registradas.
     */
    List<Consulta> listarTodas();

    /**
     * Busca consultas de um paciente específico pelo ID.
     */
    List<Consulta> buscarPorPaciente(String pacienteId);
}
