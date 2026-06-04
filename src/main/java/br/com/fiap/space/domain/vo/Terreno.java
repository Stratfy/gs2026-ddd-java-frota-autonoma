package br.com.fiap.space.domain.vo;

/**
 * VALUE OBJECT (modelado como Enum) que descreve os tipos de terreno da
 * superfície extraterrestre. Cada terreno possui um multiplicador de consumo
 * energético, usado no cálculo do gasto de bateria durante o deslocamento.
 *
 * <p>O atributo {@code transitavelPorRodas} permite que sondas terrestres
 * (com rodas) rejeitem terrenos intransitáveis, lançando
 * {@code TerrenoInvalidoException}.</p>
 *
 * Linguagem ubíqua: PLANICIE é o terreno de referência (multiplicador 1.0);
 * terrenos mais acidentados consomem proporcionalmente mais energia.
 */
public enum Terreno {

    PLANICIE("Planície", 1.0, true),
    SOLO_ROCHOSO("Solo Rochoso", 1.5, true),
    DUNA_REGOLITO("Duna de Regolito", 1.8, true),
    CRATERA("Cratera Profunda", 2.0, false);

    private final String tipoSolo;
    private final double multiplicadorConsumo;
    private final boolean transitavelPorRodas;

    Terreno(String tipoSolo, double multiplicadorConsumo, boolean transitavelPorRodas) {
        if (multiplicadorConsumo <= 0) {
            throw new IllegalArgumentException("Multiplicador de consumo deve ser maior que zero.");
        }
        this.tipoSolo = tipoSolo;
        this.multiplicadorConsumo = multiplicadorConsumo;
        this.transitavelPorRodas = transitavelPorRodas;
    }

    public String getTipoSolo() {
        return tipoSolo;
    }

    public double getMultiplicadorConsumo() {
        return multiplicadorConsumo;
    }

    public boolean isTransitavelPorRodas() {
        return transitavelPorRodas;
    }

    @Override
    public String toString() {
        return tipoSolo + " (x" + multiplicadorConsumo + " consumo)";
    }
}
