package saude;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import saude.audit.SpyAuditoria;
import saude.authorization.AutorizadorReembolso;
import saude.model.Consulta;
import saude.model.Paciente;
import saude.repository.FakeHistoricoConsultas;
import saude.service.CalculadoraReembolso;
import saude.service.PlanoSaude;
import saude.service.ReembolsoNaoAutorizadoException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Suíte de testes completa para a CalculadoraReembolso.
 * Cobre os Exercícios 1 a 12.
 */
@ExtendWith(MockitoExtension.class)
class CalculadoraReembolsoTest {

    // =========================================================================
    // Exercício 10 — HELPER DE COMPARAÇÃO COM MARGEM DE ERRO
    // =========================================================================

    /**
     * Compara dois valores double com margem de tolerância de 0.01.
     * Evita falsos negativos causados por imprecisão de ponto flutuante.
     *
     * @param esperado   valor esperado
     * @param obtido     valor obtido no teste
     */
    private void assertValorAproximado(double esperado, double obtido) {
        assertEquals(esperado, obtido, 0.01,
            String.format("Esperado ~%.2f mas obtido %.2f (margem: 0.01)", esperado, obtido));
    }

    // =========================================================================
    // EXERCÍCIO 1 — Reembolso Básico
    // =========================================================================

    @Nested
    @DisplayName("Exercício 1: Cálculo básico de reembolso")
    class Ex01ReembolsoBasico {

        private CalculadoraReembolso calculadora;

        @BeforeEach
        void setUp() {
            // Calculadora sem colaboradores para teste simples
            calculadora = new CalculadoraReembolso();
        }

        @Test
        @DisplayName("Consulta de R$200 com 70% de cobertura deve retornar R$140")
        void deveCalcularReembolsoBasico() {
            double resultado = calculadora.calcular(200.0, 70.0);
            assertValorAproximado(140.0, resultado);
        }

        @Test
        @DisplayName("Consulta de R$300 com 50% de cobertura deve retornar R$150")
        void deveCalcularReembolso50Porcento() {
            double resultado = calculadora.calcular(300.0, 50.0);
            // R$150 é exatamente o teto — ainda válido
            assertValorAproximado(150.0, resultado);
        }
    }

    // =========================================================================
    // EXERCÍCIO 2 — Casos de Borda
    // =========================================================================

    @Nested
    @DisplayName("Exercício 2: Casos de borda")
    class Ex02CasosDeBorda {

        private CalculadoraReembolso calculadora;

        @BeforeEach
        void setUp() {
            calculadora = new CalculadoraReembolso();
        }

        @Test
        @DisplayName("Valor da consulta igual a 0 deve resultar em reembolso 0")
        void consultaComValorZeroDeveRetornarZero() {
            double resultado = calculadora.calcular(0.0, 70.0);
            assertValorAproximado(0.0, resultado);
        }

        @Test
        @DisplayName("Percentual de cobertura 0% deve resultar em reembolso 0")
        void coberturaNulaDeveRetornarZero() {
            double resultado = calculadora.calcular(200.0, 0.0);
            assertValorAproximado(0.0, resultado);
        }

        @Test
        @DisplayName("Cobertura de 100% deve reembolsar até o teto de R$150")
        void cobertura100PorcentoDeveAplicarTeto() {
            // Consulta de R$200 com 100% seria R$200, mas o teto é R$150
            double resultado = calculadora.calcular(200.0, 100.0);
            assertValorAproximado(150.0, resultado);
        }

        @Test
        @DisplayName("Cobertura 100% com consulta de R$100 deve reembolsar R$100")
        void cobertura100PorcentoAbaixoDoTetoDeveRetornarTotal() {
            double resultado = calculadora.calcular(100.0, 100.0);
            assertValorAproximado(100.0, resultado);
        }
    }

    // =========================================================================
    // EXERCÍCIO 3 — Teste Isolado em Classe Dedicada
    // =========================================================================

    @Nested
    @DisplayName("Exercício 3: Teste isolado — apenas CalculadoraReembolso")
    class Ex03TesteIsolado {

        /**
         * Testes que verificam APENAS a CalculadoraReembolso,
         * sem nenhuma dependência externa (sem BD, sem rede, sem framework).
         */
        private CalculadoraReembolso calculadora;

        @BeforeEach
        void setUp() {
            calculadora = new CalculadoraReembolso();
        }

        @Test
        @DisplayName("Deve calcular corretamente com cobertura de 80%")
        void deveCalcularCom80Porcento() {
            assertValorAproximado(120.0, calculadora.calcular(150.0, 80.0));
        }

        @Test
        @DisplayName("Deve calcular corretamente com cobertura de 30%")
        void deveCalcularCom30Porcento() {
            assertValorAproximado(60.0, calculadora.calcular(200.0, 30.0));
        }
    }

    // =========================================================================
    // EXERCÍCIO 4 — Dummy para Paciente
    // =========================================================================

    @Nested
    @DisplayName("Exercício 4: Dummy — objeto Paciente não usado na lógica")
    class Ex04DummyPaciente {

        private CalculadoraReembolso calculadora;

        @BeforeEach
        void setUp() {
            calculadora = new CalculadoraReembolso();
        }

        @Test
        @DisplayName("Paciente dummy não interfere no cálculo de reembolso")
        void pacienteDummyNaoDeveInterfirirNoCalculo() {
            // DUMMY: Paciente criado apenas para satisfazer a assinatura do método.
            // Não é usado internamente, mas é necessário como parâmetro.
            Paciente pacienteDummy = new Paciente("x", "Dummy", "000.000.000-00");

            double resultado = calculadora.calcular(200.0, 70.0, pacienteDummy);

            assertValorAproximado(140.0, resultado);
        }

        @Test
        @DisplayName("Helper cria paciente dummy padronizado")
        void helperCriaPacienteParaUsoComoDummy() {
            Paciente dummy = ConsultaTestHelper.criarPacientePadrao();
            double resultado = calculadora.calcular(300.0, 50.0, dummy);
            // R$150 = teto
            assertValorAproximado(150.0, resultado);
        }
    }

    // =========================================================================
    // EXERCÍCIO 5 — Fake para Histórico de Consultas
    // =========================================================================

    @Nested
    @DisplayName("Exercício 5: Fake — histórico em memória")
    class Ex05FakeHistorico {

        private FakeHistoricoConsultas fakeHistorico;
        private CalculadoraReembolso calculadora;
        private PlanoSaude planoStub;

        @BeforeEach
        void setUp() {
            fakeHistorico = new FakeHistoricoConsultas();
            // Stub inline do PlanoSaude (Exercício 6)
            planoStub = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 70.0; }
                @Override public String getNome() { return "Plano Teste"; }
            };
            calculadora = new CalculadoraReembolso(fakeHistorico, null, null);
        }

        @Test
        @DisplayName("Consulta processada deve ser salva no histórico fake")
        void consultaDeveSalvarNoHistorico() {
            // Exercício 9: helper para criar consulta
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();
            calculadora.processarReembolso(consulta, planoStub);

            assertEquals(1, fakeHistorico.quantidadeConsultas());
        }

        @Test
        @DisplayName("Múltiplas consultas devem ser salvas no histórico fake")
        void multiplosRegistrosNoHistorico() {
            calculadora.processarReembolso(ConsultaTestHelper.criarConsultaComId("c1"), planoStub);
            calculadora.processarReembolso(ConsultaTestHelper.criarConsultaComId("c2"), planoStub);
            calculadora.processarReembolso(ConsultaTestHelper.criarConsultaComId("c3"), planoStub);

            assertEquals(3, fakeHistorico.quantidadeConsultas());
        }

        @Test
        @DisplayName("Fake deve permitir busca por paciente")
        void fakePorPacienteDeveRetornarConsultasCorretas() {
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();
            fakeHistorico.salvar(consulta);

            var resultado = fakeHistorico.buscarPorPaciente(ConsultaTestHelper.PACIENTE_ID_PADRAO);
            assertEquals(1, resultado.size());
        }
    }

    // =========================================================================
    // EXERCÍCIO 6 — Stub de Plano de Saúde
    // =========================================================================

    @Nested
    @DisplayName("Exercício 6: Stub — PlanoSaude com percentual fixo")
    class Ex06StubPlanoSaude {

        private CalculadoraReembolso calculadora;
        private FakeHistoricoConsultas fakeHistorico;

        @BeforeEach
        void setUp() {
            fakeHistorico = new FakeHistoricoConsultas();
            calculadora = new CalculadoraReembolso(fakeHistorico, null, null);
        }

        @Test
        @DisplayName("Stub com 50% de cobertura deve calcular corretamente")
        void stubCom50PorcentoDeCobertura() {
            // STUB: retorna sempre 50%, sem lógica real
            PlanoSaude planoBasico = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 50.0; }
                @Override public String getNome() { return "Plano Básico"; }
            };

            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao(); // R$200
            double resultado = calculadora.processarReembolso(consulta, planoBasico);

            assertValorAproximado(100.0, resultado); // 50% de R$200
        }

        @Test
        @DisplayName("Stub com 80% de cobertura deve calcular corretamente")
        void stubCom80PorcentoDeCobertura() {
            PlanoSaude planoSuperior = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 80.0; }
                @Override public String getNome() { return "Plano Superior"; }
            };

            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao(); // R$200
            double resultado = calculadora.processarReembolso(consulta, planoSuperior);

            // 80% de R$200 = R$160, mas teto é R$150
            assertValorAproximado(150.0, resultado);
        }

        @Test
        @DisplayName("Stub com 60% de cobertura para consulta de R$100")
        void stubCom60PorcentoConsultaMenor() {
            PlanoSaude planoMedio = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 60.0; }
                @Override public String getNome() { return "Plano Médio"; }
            };

            Consulta consulta = ConsultaTestHelper.criarConsultaComValor(100.0);
            double resultado = calculadora.processarReembolso(consulta, planoMedio);

            assertValorAproximado(60.0, resultado); // 60% de R$100
        }
    }

    // =========================================================================
    // EXERCÍCIO 7 — Spy para Auditoria
    // =========================================================================

    @Nested
    @DisplayName("Exercício 7: Spy — verifica chamada ao serviço de auditoria")
    class Ex07SpyAuditoria {

        private SpyAuditoria spyAuditoria;
        private CalculadoraReembolso calculadora;
        private PlanoSaude planoStub;

        @BeforeEach
        void setUp() {
            // SPY: registra e verifica chamadas ao método registrarConsulta()
            spyAuditoria = new SpyAuditoria();
            calculadora = new CalculadoraReembolso(new FakeHistoricoConsultas(), spyAuditoria, null);

            planoStub = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 70.0; }
                @Override public String getNome() { return "Plano Spy Test"; }
            };
        }

        @Test
        @DisplayName("Spy deve registrar que registrarConsulta() foi chamado")
        void spyDeveDetectarChamadaDeRegistroDeConsulta() {
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();
            calculadora.processarReembolso(consulta, planoStub);

            // Verificação via Spy: o método foi chamado?
            assertTrue(spyAuditoria.foiChamado(),
                "O serviço de auditoria deve ser chamado ao processar uma consulta");
        }

        @Test
        @DisplayName("Spy deve registrar exatamente uma chamada por consulta")
        void spyDeveRegistrarUmaChamadaPorConsulta() {
            calculadora.processarReembolso(ConsultaTestHelper.criarConsultaComId("c1"), planoStub);
            calculadora.processarReembolso(ConsultaTestHelper.criarConsultaComId("c2"), planoStub);

            assertEquals(2, spyAuditoria.numeroDeChamadas());
        }

        @Test
        @DisplayName("Spy deve guardar referência à consulta auditada")
        void spyDeveGuardarReferenciaDaConsultaAuditada() {
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();
            calculadora.processarReembolso(consulta, planoStub);

            Consulta registrada = spyAuditoria.ultimaConsultaRegistrada();
            assertNotNull(registrada);
            assertEquals("cons-001", registrada.getId());
        }
    }

    // =========================================================================
    // EXERCÍCIO 8 — Mock para Autorização (Mockito)
    // =========================================================================

    @Nested
    @DisplayName("Exercício 8: Mock — AutorizadorReembolso com Mockito")
    class Ex08MockAutorizador {

        @Mock
        private AutorizadorReembolso mockAutorizador;

        private CalculadoraReembolso calculadora;
        private PlanoSaude planoStub;

        @BeforeEach
        void setUp() {
            calculadora = new CalculadoraReembolso(
                new FakeHistoricoConsultas(),
                new SpyAuditoria(),
                mockAutorizador
            );
            planoStub = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 70.0; }
                @Override public String getNome() { return "Plano Mock Test"; }
            };
        }

        @Test
        @DisplayName("Mock retornando true deve permitir o reembolso")
        void mockAutorizadoDevePermitirReembolso() {
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();

            // MOCK: simula autorização concedida
            when(mockAutorizador.autorizar(consulta)).thenReturn(true);

            double resultado = calculadora.processarReembolso(consulta, planoStub);

            assertValorAproximado(140.0, resultado);
            verify(mockAutorizador).autorizar(consulta);
        }

        @Test
        @DisplayName("Mock retornando false deve lançar ReembolsoNaoAutorizadoException")
        void mockNaoAutorizadoDeveLancarExcecao() {
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();

            // MOCK: simula recusa da autorização
            when(mockAutorizador.autorizar(consulta)).thenReturn(false);

            assertThrows(ReembolsoNaoAutorizadoException.class,
                () -> calculadora.processarReembolso(consulta, planoStub),
                "Reembolso não autorizado deve lançar exceção");

            verify(mockAutorizador).autorizar(consulta);
        }

        @Test
        @DisplayName("Mock deve ser consultado exatamente uma vez por processamento")
        void mockDeveSerConsultadoUmaVez() {
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();
            when(mockAutorizador.autorizar(consulta)).thenReturn(true);

            calculadora.processarReembolso(consulta, planoStub);

            // Verifica que o autorizador foi chamado exatamente 1 vez
            verify(mockAutorizador, times(1)).autorizar(consulta);
        }
    }

    // =========================================================================
    // EXERCÍCIO 9 — Helper para Criação de Consultas
    // (integrado nos testes acima; aqui testes específicos do helper)
    // =========================================================================

    @Nested
    @DisplayName("Exercício 9: Helper — criação padronizada de objetos de teste")
    class Ex09Helper {

        private CalculadoraReembolso calculadora;

        @BeforeEach
        void setUp() {
            calculadora = new CalculadoraReembolso();
        }

        @Test
        @DisplayName("Helper deve criar consulta com valor padrão de R$200")
        void helperDeveCriarConsultaComValorPadrao() {
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();
            assertEquals(200.0, consulta.getValorConsulta(), 0.01);
        }

        @Test
        @DisplayName("Helper com valor custom deve criar consulta com esse valor")
        void helperComValorCustomDeveUsarEsseValor() {
            Consulta consulta = ConsultaTestHelper.criarConsultaComValor(350.0);
            assertEquals(350.0, consulta.getValorConsulta(), 0.01);
        }

        @Test
        @DisplayName("Helper deve criar consulta com paciente padrão associado")
        void helperDeveCriarConsultaComPacientePadrao() {
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();
            assertNotNull(consulta.getPaciente());
            assertEquals(ConsultaTestHelper.PACIENTE_ID_PADRAO, consulta.getPaciente().getId());
        }

        @Test
        @DisplayName("Helper com ID custom permite distinguir consultas nos testes")
        void helperComIdCustomDeveAtribuirId() {
            Consulta consulta = ConsultaTestHelper.criarConsultaComId("test-123");
            assertEquals("test-123", consulta.getId());
        }
    }

    // =========================================================================
    // EXERCÍCIO 10 — Comparação com Margem de Erro
    // (assertValorAproximado() definido no topo; testes específicos abaixo)
    // =========================================================================

    @Nested
    @DisplayName("Exercício 10: Margem de erro na comparação de decimais")
    class Ex10MargemDeErro {

        private CalculadoraReembolso calculadora;

        @BeforeEach
        void setUp() {
            calculadora = new CalculadoraReembolso();
        }

        @Test
        @DisplayName("Reembolso com percentual não redondo não deve falhar por precisão")
        void reembolsoComPercentualNaoRedondoDeveSerComparadoComMargem() {
            // 200 * 33.33% = 66.66 — resultado com decimais
            double resultado = calculadora.calcular(200.0, 33.33);
            assertValorAproximado(66.66, resultado);
        }

        @Test
        @DisplayName("Reembolso com valor de consulta com centavos")
        void reembolsoComValorDeCentavosDeveUsarMargem() {
            // 123.45 * 70% = 86.415
            double resultado = calculadora.calcular(123.45, 70.0);
            assertValorAproximado(86.42, resultado);
        }
    }

    // =========================================================================
    // EXERCÍCIO 11 — Regras de Teto
    // =========================================================================

    @Nested
    @DisplayName("Exercício 11: Teto de reembolso de R$150")
    class Ex11RegrasDeTeio {

        private CalculadoraReembolso calculadora;

        @BeforeEach
        void setUp() {
            calculadora = new CalculadoraReembolso();
        }

        @Test
        @DisplayName("Reembolso acima de R$150 deve ser limitado ao teto")
        void reembolsoAcimaDoTetoDeveSerlimitado() {
            // 500 * 70% = 350 → deve ser limitado a 150
            double resultado = calculadora.calcular(500.0, 70.0);
            assertValorAproximado(150.0, resultado);
        }

        @Test
        @DisplayName("Reembolso exatamente em R$150 deve ser aceito")
        void reembolsoIgualAoTetoDeveSerAceito() {
            double resultado = calculadora.calcular(300.0, 50.0);
            assertValorAproximado(150.0, resultado);
        }

        @Test
        @DisplayName("Reembolso abaixo de R$150 não deve ser alterado")
        void reembolsoAbaixoDoTetoNaoDeveSerAlterado() {
            // 100 * 70% = 70 → abaixo do teto, deve permanecer 70
            double resultado = calculadora.calcular(100.0, 70.0);
            assertValorAproximado(70.0, resultado);
        }

        @Test
        @DisplayName("Teto deve ser respeitado independentemente do plano")
        void tetoDeveSerRespeitadoComQualquerPercentual() {
            double com90 = calculadora.calcular(1000.0, 90.0);
            double com100 = calculadora.calcular(1000.0, 100.0);

            assertValorAproximado(150.0, com90);
            assertValorAproximado(150.0, com100);
        }
    }

    // =========================================================================
    // EXERCÍCIO 12 — Integração com Vários Dublês
    // =========================================================================

    @Nested
    @DisplayName("Exercício 12: Integração — Stub + Mock + Spy + Helper")
    class Ex12IntegracaoComDubles {

        @Mock
        private AutorizadorReembolso mockAutorizador;

        private SpyAuditoria spyAuditoria;
        private FakeHistoricoConsultas fakeHistorico;
        private CalculadoraReembolso calculadora;

        @BeforeEach
        void setUp() {
            spyAuditoria = new SpyAuditoria();
            fakeHistorico = new FakeHistoricoConsultas();
            calculadora = new CalculadoraReembolso(fakeHistorico, spyAuditoria, mockAutorizador);
        }

        @Test
        @DisplayName("Cenário completo: consulta autorizada com stub 70% deve retornar R$140 e auditar")
        void cenarioCompletoConsultaAutorizada() {
            // STUB: plano com 70% de cobertura (Exercício 6)
            PlanoSaude planoStub = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 70.0; }
                @Override public String getNome() { return "Plano Integração"; }
            };

            // HELPER: consulta padrão de R$200 (Exercício 9)
            Consulta consulta = ConsultaTestHelper.criarConsultaPadrao();

            // MOCK: autorização concedida (Exercício 8)
            when(mockAutorizador.autorizar(consulta)).thenReturn(true);

            // Execução
            double resultado = calculadora.processarReembolso(consulta, planoStub);

            // Exercício 10: comparação com margem
            assertValorAproximado(140.0, resultado);

            // Exercício 7: SPY confirma que auditoria foi chamada
            assertTrue(spyAuditoria.foiChamado());
            assertEquals("cons-001", spyAuditoria.ultimaConsultaRegistrada().getId());

            // Exercício 5: FAKE confirma que histórico foi salvo
            assertEquals(1, fakeHistorico.quantidadeConsultas());

            // Exercício 8: MOCK confirma que autorizador foi consultado
            verify(mockAutorizador).autorizar(consulta);
        }

        @Test
        @DisplayName("Cenário completo: consulta não autorizada não deve auditar nem salvar")
        void cenarioCompletoConsultaNaoAutorizada() {
            PlanoSaude planoStub = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 80.0; }
                @Override public String getNome() { return "Plano Negado"; }
            };

            Consulta consulta = ConsultaTestHelper.criarConsultaComId("negada-001");

            // MOCK: autorização negada
            when(mockAutorizador.autorizar(consulta)).thenReturn(false);

            // Deve lançar exceção
            assertThrows(ReembolsoNaoAutorizadoException.class,
                () -> calculadora.processarReembolso(consulta, planoStub));

            // Auditoria NÃO deve ter sido chamada
            assertFalse(spyAuditoria.foiChamado());

            // Histórico NÃO deve ter registro
            assertEquals(0, fakeHistorico.quantidadeConsultas());
        }

        @Test
        @DisplayName("Cenário completo: teto aplicado com stub 80% em consulta de R$250")
        void cenarioCompletoComAplicacaoDeTeto() {
            // STUB com 80%
            PlanoSaude planoStub = new PlanoSaude() {
                @Override public double getPercentualCobertura() { return 80.0; }
                @Override public String getNome() { return "Plano Premium"; }
            };

            // HELPER: consulta de R$250
            Consulta consulta = ConsultaTestHelper.criarConsultaComValor(250.0);
            when(mockAutorizador.autorizar(consulta)).thenReturn(true);

            double resultado = calculadora.processarReembolso(consulta, planoStub);

            // 250 * 80% = 200 → teto: R$150
            assertValorAproximado(150.0, resultado);
            assertTrue(spyAuditoria.foiChamado());
        }
    }
}
