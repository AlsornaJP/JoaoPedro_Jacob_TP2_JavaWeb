package saude;

import saude.model.Consulta;
import saude.model.Paciente;

import java.time.LocalDate;

/**
 * Exercício 9 — HELPER: fábrica de objetos de teste padronizados.
 *
 * Centraliza a criação de Consultas e Pacientes com dados padrão,
 * evitando repetição de código nos testes e facilitando manutenção.
 * Qualquer mudança na assinatura dos construtores exige alteração em um único lugar.
 */
public class ConsultaTestHelper {

    // Paciente padrão reutilizável (Dummy — Exercício 4)
    public static final String PACIENTE_ID_PADRAO = "pac-001";
    public static final String PACIENTE_NOME_PADRAO = "João da Silva";
    public static final String PACIENTE_CPF_PADRAO = "123.456.789-00";

    // Consulta padrão
    public static final double VALOR_CONSULTA_PADRAO = 200.0;
    public static final String ESPECIALIDADE_PADRAO = "Clínica Geral";

    /**
     * Cria um Paciente com dados padrão para uso como Dummy.
     */
    public static Paciente criarPacientePadrao() {
        return new Paciente(PACIENTE_ID_PADRAO, PACIENTE_NOME_PADRAO, PACIENTE_CPF_PADRAO);
    }

    /**
     * Cria uma Consulta com todos os valores padrão.
     * Exercício 9: usado em pelo menos três testes.
     */
    public static Consulta criarConsultaPadrao() {
        return new Consulta(
            "cons-001",
            criarPacientePadrao(),
            VALOR_CONSULTA_PADRAO,
            LocalDate.of(2024, 1, 15),
            ESPECIALIDADE_PADRAO
        );
    }

    /**
     * Cria uma Consulta com valor customizado, mantendo os demais dados padrão.
     */
    public static Consulta criarConsultaComValor(double valor) {
        return new Consulta(
            "cons-custom",
            criarPacientePadrao(),
            valor,
            LocalDate.of(2024, 1, 15),
            ESPECIALIDADE_PADRAO
        );
    }

    /**
     * Cria uma Consulta com ID customizado.
     */
    public static Consulta criarConsultaComId(String id) {
        return new Consulta(
            id,
            criarPacientePadrao(),
            VALOR_CONSULTA_PADRAO,
            LocalDate.now(),
            ESPECIALIDADE_PADRAO
        );
    }
}
