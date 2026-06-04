package br.com.fiap.space.domain.model;

import br.com.fiap.space.domain.vo.Coordenada;
import br.com.fiap.space.domain.vo.NivelEnergia;

/**
 * ENTIDADE concreta: sonda exploradora (drone de reconhecimento). Realiza
 * mapeamento e captura de imagens em torno de sua posição, dentro de um raio
 * definido pelo {@code alcanceSensor}.
 *
 * <p>Por sobrevoar o terreno, NÃO implementa {@link Recarregavel} a partir da
 * base de solo e aceita qualquer terreno (não sobrescreve
 * {@code validarTerreno}), inclusive crateras — demonstrando comportamento
 * polimórfico distinto da sonda mineradora.</p>
 */
public class SondaExploradora extends Sonda {

    /** Energia consumida por varredura de sensor. */
    private static final double CUSTO_ENERGIA_VARREDURA = 5.0;

    private final double alcanceSensor;
    private int fotosCapturadas;

    public SondaExploradora(String id, NivelEnergia bateria, Coordenada posicaoInicial,
                            double alcanceSensor) {
        super(id, bateria, posicaoInicial);
        if (alcanceSensor <= 0) {
            throw new IllegalArgumentException("Alcance do sensor deve ser maior que zero.");
        }
        this.alcanceSensor = alcanceSensor;
        this.fotosCapturadas = 0;
    }

    /**
     * HOOK do Template Method: mapeia a área e captura imagens no raio do sensor.
     * Estima o número de células mapeadas pela área aproximada do círculo de
     * raio {@code alcanceSensor}.
     */
    @Override
    public String realizarAcaoLocal() {
        consumirEnergia(CUSTO_ENERGIA_VARREDURA);
        int celulasMapeadas = (int) Math.round(Math.PI * alcanceSensor * alcanceSensor);
        this.fotosCapturadas += celulasMapeadas;
        return "Mapeamento concluído: " + celulasMapeadas + " células fotografadas no raio "
                + alcanceSensor + " (total acumulado: " + fotosCapturadas + ").";
    }

    public double getAlcanceSensor() {
        return alcanceSensor;
    }

    public int getFotosCapturadas() {
        return fotosCapturadas;
    }

    @Override
    public String getTipoSonda() {
        return "Exploradora (alcance sensor: " + alcanceSensor + ")";
    }

    @Override
    public String descricaoStatus() {
        return super.descricaoStatus() + " | Fotos: " + fotosCapturadas;
    }
}
