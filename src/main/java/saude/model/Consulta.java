package saude.model;

import java.time.LocalDate;

/**
 * Representa uma consulta médica no sistema.
 * Exercício 9: objeto central criado via helper nos testes.
 */
public class Consulta {

    private String id;
    private Paciente paciente;
    private double valorConsulta;
    private LocalDate data;
    private String especialidade;

    public Consulta(String id, Paciente paciente, double valorConsulta, LocalDate data, String especialidade) {
        this.id = id;
        this.paciente = paciente;
        this.valorConsulta = valorConsulta;
        this.data = data;
        this.especialidade = especialidade;
    }

    public String getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public double getValorConsulta() { return valorConsulta; }
    public LocalDate getData() { return data; }
    public String getEspecialidade() { return especialidade; }

    @Override
    public String toString() {
        return "Consulta{id='" + id + "', valor=" + valorConsulta + ", data=" + data + "}";
    }
}
