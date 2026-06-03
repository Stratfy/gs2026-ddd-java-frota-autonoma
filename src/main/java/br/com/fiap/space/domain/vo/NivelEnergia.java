package br.com.fiap.space.domain.vo;

import br.com.fiap.space.domain.exception.BateriaCriticaException;

/**
 * VALUE OBJECT imutável que representa o nível de energia (bateria) de uma
 * sonda. Toda operação que altera a carga retorna uma NOVA instância,
 * preservando a imutabilidade.
 *
 * <p>Invariantes:</p>
 * <ul>
 *   <li>{@code capacidadeMaxima} maior que zero;</li>
 *   <li>{@code 0 <= capacidadeAtual <= capacidadeMaxima}.</li>
 * </ul>
 *
 * Consumir mais energia do que a disponível lança
 * {@link BateriaCriticaException}, protegendo a frota de ficar inoperante longe
 * da base (cenário agravado pelo delay de comunicação interplanetário).
 */
public final class NivelEnergia {

    private final double capacidadeAtual;
    private final double capacidadeMaxima;

    public NivelEnergia(double capacidadeAtual, double capacidadeMaxima) {
        if (capacidadeMaxima <= 0) {
            throw new IllegalArgumentException("Capacidade máxima deve ser maior que zero.");
        }
        if (capacidadeAtual < 0) {
            throw new IllegalArgumentException("Capacidade atual não pode ser negativa.");
        }
        if (capacidadeAtual > capacidadeMaxima) {
            throw new IllegalArgumentException(
                    "Capacidade atual (" + capacidadeAtual + ") não pode exceder a máxima ("
                            + capacidadeMaxima + ").");
        }
        this.capacidadeAtual = capacidadeAtual;
        this.capacidadeMaxima = capacidadeMaxima;
    }

    /**
     * Consome a quantidade informada de energia, retornando um novo
     * {@code NivelEnergia}. Lança {@link BateriaCriticaException} se a demanda
     * exceder a carga disponível.
     */
    public NivelEnergia consumir(double quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade de consumo não pode ser negativa.");
        }
        if (quantidade > capacidadeAtual) {
            throw new BateriaCriticaException(
                    "Bateria crítica: consumo solicitado (" + arredonda(quantidade)
                            + ") excede a carga disponível (" + arredonda(capacidadeAtual) + ").");
        }
        return new NivelEnergia(capacidadeAtual - quantidade, capacidadeMaxima);
    }

    /**
     * Recarrega a bateria (até o limite máximo), retornando nova instância.
     */
    public NivelEnergia recarregar(double quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade de recarga não pode ser negativa.");
        }
        double nova = Math.min(capacidadeMaxima, capacidadeAtual + quantidade);
        return new NivelEnergia(nova, capacidadeMaxima);
    }

    /** Recarrega a bateria por completo. */
    public NivelEnergia recarregarTotal() {
        return new NivelEnergia(capacidadeMaxima, capacidadeMaxima);
    }

    public double getCapacidadeAtual() {
        return capacidadeAtual;
    }

    public double getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    /** Percentual de carga (0..100). */
    public double percentual() {
        return (capacidadeAtual / capacidadeMaxima) * 100.0;
    }

    /** Indica se a sonda tem energia suficiente para a demanda informada. */
    public boolean suporta(double demanda) {
        return demanda <= capacidadeAtual;
    }

    private static double arredonda(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return arredonda(capacidadeAtual) + "/" + arredonda(capacidadeMaxima)
                + " (" + arredonda(percentual()) + "%)";
    }
}
