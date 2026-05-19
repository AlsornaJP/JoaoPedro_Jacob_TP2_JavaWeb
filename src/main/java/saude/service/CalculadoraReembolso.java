package saude.service;

import saude.audit.Auditoria;
import saude.authorization.AutorizadorReembolso;
import saude.model.Consulta;
import saude.model.Paciente;
import saude.repository.HistoricoConsultas;

/**
 * Classe central do sistema: calcula o valor de reembolso de uma consulta médica.
 *
 * Exercício 3: classe dedicada para isolar a lógica de cálculo.
 * Exercício 11: aplica o teto máximo de reembolso de R$ 150,00.
 */
public class CalculadoraReembolso {

    /**
     * Teto máximo de reembolso por consulta (Exercício 11).
     */
    public static final double TETO_REEMBOLSO = 150.0;

    private final HistoricoConsultas historico;
    private final Auditoria auditoria;
    private final AutorizadorReembolso autorizador;

    /**
     * Construtor completo com todos os colaboradores injetados.
     * Facilita a substituição por dublês de teste (Fake, Spy, Mock).
     */
    public CalculadoraReembolso(HistoricoConsultas historico,
                                 Auditoria auditoria,
                                 AutorizadorReembolso autorizador) {
        this.historico = historico;
        this.auditoria = auditoria;
        this.autorizador = autorizador;
    }

    /**
     * Construtor simplificado para os testes básicos (Exercícios 1–3).
     */
    public CalculadoraReembolso() {
        this(null, null, null);
    }

    // -------------------------------------------------------------------------
    // Exercício 1 e 2: cálculo básico por valor e percentual
    // -------------------------------------------------------------------------

    /**
     * Calcula o reembolso dado o valor da consulta e o percentual de cobertura.
     * Aplica o teto máximo de R$ 150 (Exercício 11).
     *
     * @param valorConsulta     valor total da consulta em reais
     * @param percentualCobertura percentual coberto pelo plano (0 a 100)
     * @return valor a ser reembolsado
     */
    public double calcular(double valorConsulta, double percentualCobertura) {
        double reembolso = valorConsulta * (percentualCobertura / 100.0);
        return Math.min(reembolso, TETO_REEMBOLSO);
    }

    // -------------------------------------------------------------------------
    // Exercício 4: recebe Paciente como parâmetro (Dummy)
    // -------------------------------------------------------------------------

    /**
     * Versão do cálculo que recebe um Paciente.
     * O objeto Paciente ainda não é usado na lógica — age como Dummy.
     *
     * @param valorConsulta       valor da consulta
     * @param percentualCobertura percentual de cobertura
     * @param paciente            paciente (dummy, não usado)
     * @return valor a ser reembolsado
     */
    public double calcular(double valorConsulta, double percentualCobertura, Paciente paciente) {
        // Paciente recebido mas não utilizado — Dummy pattern (Exercício 4)
        return calcular(valorConsulta, percentualCobertura);
    }

    // -------------------------------------------------------------------------
    // Exercício 6 + 7 + 8 + 12: cálculo completo com plano, histórico, auditoria e autorização
    // -------------------------------------------------------------------------

    /**
     * Processa o reembolso de uma consulta de forma completa:
     * 1. Verifica autorização (Mock — Exercício 8)
     * 2. Calcula o valor com base no plano (Stub — Exercício 6)
     * 3. Salva no histórico (Fake — Exercício 5)
     * 4. Registra na auditoria (Spy — Exercício 7)
     *
     * @param consulta  consulta a ser reembolsada
     * @param plano     plano de saúde com o percentual de cobertura
     * @return valor calculado de reembolso
     * @throws ReembolsoNaoAutorizadoException se a consulta não estiver autorizada
     */
    public double processarReembolso(Consulta consulta, PlanoSaude plano) {
        // Exercício 8: verificação de autorização via Mock
        if (autorizador != null && !autorizador.autorizar(consulta)) {
            throw new ReembolsoNaoAutorizadoException(
                "Reembolso não autorizado para a consulta: " + consulta.getId()
            );
        }

        double valorReembolso = calcular(consulta.getValorConsulta(), plano.getPercentualCobertura());

        // Exercício 5: persistência via Fake
        if (historico != null) {
            historico.salvar(consulta);
        }

        // Exercício 7: auditoria via Spy
        if (auditoria != null) {
            auditoria.registrarConsulta(consulta);
        }

        return valorReembolso;
    }
}
