package saude.audit;

import saude.model.Consulta;

import java.util.ArrayList;
import java.util.List;

/**
 * Exercício 7 — SPY: implementação de Auditoria que registra as chamadas recebidas.
 *
 * Um Spy é um dublê que funciona como implementação real (registra chamadas)
 * e também "espiona" o que foi chamado — permitindo verificar nos testes
 * se os métodos foram invocados, quantas vezes, e com quais argumentos.
 */
public class SpyAuditoria implements Auditoria {

    // Registra cada consulta auditada
    private final List<Consulta> consultasRegistradas = new ArrayList<>();

    // Contador de chamadas ao método registrarConsulta
    private int totalChamadas = 0;

    @Override
    public void registrarConsulta(Consulta consulta) {
        consultasRegistradas.add(consulta);
        totalChamadas++;
    }

    // ---- Métodos de inspeção usados nos testes ----

    /**
     * Retorna true se registrarConsulta() foi chamado ao menos uma vez.
     */
    public boolean foiChamado() {
        return totalChamadas > 0;
    }

    /**
     * Retorna o número total de chamadas a registrarConsulta().
     */
    public int numeroDeChamadas() {
        return totalChamadas;
    }

    /**
     * Retorna a lista de consultas que passaram pela auditoria.
     */
    public List<Consulta> getConsultasRegistradas() {
        return new ArrayList<>(consultasRegistradas);
    }

    /**
     * Retorna a última consulta registrada.
     */
    public Consulta ultimaConsultaRegistrada() {
        if (consultasRegistradas.isEmpty()) {
            return null;
        }
        return consultasRegistradas.get(consultasRegistradas.size() - 1);
    }
}
