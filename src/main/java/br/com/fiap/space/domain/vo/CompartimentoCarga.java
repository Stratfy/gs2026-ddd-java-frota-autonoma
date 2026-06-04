package br.com.fiap.space.domain.vo;

import br.com.fiap.space.domain.exception.CargaExcedidaException;

/**
 * VALUE OBJECT imutável que representa o compartimento de carga de uma sonda
 * mineradora. Cada adição de recurso retorna uma NOVA instância
 * (imutabilidade).
 *
 * <p>Invariantes:</p>
 * <ul>
 *   <li>{@code volumeMaximo} maior que zero;</li>
 *   <li>{@code 0 <= volumeOcupado <= volumeMaximo}.</li>
 * </ul>
 *
 * Adicionar recurso além do volume máximo lança
 * {@link CargaExcedidaException}.
 */
public final class CompartimentoCarga {

    private final double volumeOcupado;
    private final double volumeMaximo;

    public CompartimentoCarga(double volumeOcupado, double volumeMaximo) {
        if (volumeMaximo <= 0) {
            throw new IllegalArgumentException("Volume máximo deve ser maior que zero.");
        }
        if (volumeOcupado < 0) {
            throw new IllegalArgumentException("Volume ocupado não pode ser negativo.");
        }
        if (volumeOcupado > volumeMaximo) {
            throw new IllegalArgumentException(
                    "Volume ocupado (" + volumeOcupado + ") não pode exceder o máximo ("
                            + volumeMaximo + ").");
        }
        this.volumeOcupado = volumeOcupado;
        this.volumeMaximo = volumeMaximo;
    }

    /** Cria um compartimento vazio com o volume máximo informado. */
    public static CompartimentoCarga vazio(double volumeMaximo) {
        return new CompartimentoCarga(0.0, volumeMaximo);
    }

    /**
     * Adiciona a quantidade de unidades do recurso, calculando o volume pelo
     * peso por unidade. Retorna nova instância ou lança
     * {@link CargaExcedidaException} se não couber.
     */
    public CompartimentoCarga adicionar(Recurso recurso, int unidades) {
        if (recurso == null) {
            throw new IllegalArgumentException("Recurso não pode ser nulo.");
        }
        if (unidades <= 0) {
            throw new IllegalArgumentException("Quantidade de unidades deve ser maior que zero.");
        }
        double volumeExtra = recurso.getPesoPorUnidade() * unidades;
        if (volumeOcupado + volumeExtra > volumeMaximo) {
            throw new CargaExcedidaException(
                    "Carga excedida: compartimento com " + arredonda(volumeOcupado) + "/"
                            + arredonda(volumeMaximo) + " não comporta +" + arredonda(volumeExtra)
                            + " de " + recurso.getNome() + ".");
        }
        return new CompartimentoCarga(volumeOcupado + volumeExtra, volumeMaximo);
    }

    /** Esvazia o compartimento (descarga na base), retornando nova instância. */
    public CompartimentoCarga descarregar() {
        return new CompartimentoCarga(0.0, volumeMaximo);
    }

    public double getVolumeOcupado() {
        return volumeOcupado;
    }

    public double getVolumeMaximo() {
        return volumeMaximo;
    }

    public double getVolumeDisponivel() {
        return volumeMaximo - volumeOcupado;
    }

    public boolean estaCheio() {
        return volumeOcupado >= volumeMaximo;
    }

    public double percentualOcupacao() {
        return (volumeOcupado / volumeMaximo) * 100.0;
    }

    private static double arredonda(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return arredonda(volumeOcupado) + "/" + arredonda(volumeMaximo)
                + " (" + arredonda(percentualOcupacao()) + "% ocupado)";
    }
}
