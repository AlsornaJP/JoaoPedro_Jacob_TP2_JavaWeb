package saude.service;

/**
 * Interface que representa um plano de saúde.
 * Exercício 6: usada para criar Stubs com diferentes percentuais de cobertura nos testes.
 */
public interface PlanoSaude {

    /**
     * Retorna o percentual de cobertura do plano (0 a 100).
     * Exemplo: 70.0 significa 70% de cobertura.
     */
    double getPercentualCobertura();

    /**
     * Retorna o nome do plano para identificação.
     */
    String getNome();
}
