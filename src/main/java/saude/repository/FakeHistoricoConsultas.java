package saude.repository;

import saude.model.Consulta;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Exercício 5 — FAKE: implementação em memória de HistoricoConsultas.
 *
 * Um Fake é uma implementação simplificada que funciona de verdade,
 * mas usa estruturas em memória em vez de banco de dados real.
 * Isso permite testar sem infraestrutura externa.
 */
public class FakeHistoricoConsultas implements HistoricoConsultas {

    // Armazenamento em memória — sem banco de dados
    private final List<Consulta> consultas = new ArrayList<>();

    @Override
    public void salvar(Consulta consulta) {
        consultas.add(consulta);
    }

    @Override
    public List<Consulta> listarTodas() {
        return new ArrayList<>(consultas);
    }

    @Override
    public List<Consulta> buscarPorPaciente(String pacienteId) {
        return consultas.stream()
                .filter(c -> c.getPaciente().getId().equals(pacienteId))
                .collect(Collectors.toList());
    }

    /**
     * Utilidade para testes: retorna a quantidade de consultas salvas.
     */
    public int quantidadeConsultas() {
        return consultas.size();
    }
}
