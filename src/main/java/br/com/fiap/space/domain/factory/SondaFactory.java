package br.com.fiap.space.domain.factory;

import br.com.fiap.space.domain.model.Sonda;
import br.com.fiap.space.domain.model.SondaExploradora;
import br.com.fiap.space.domain.model.SondaMineradora;
import br.com.fiap.space.domain.vo.CompartimentoCarga;
import br.com.fiap.space.domain.vo.Coordenada;
import br.com.fiap.space.domain.vo.NivelEnergia;
import br.com.fiap.space.domain.vo.Recurso;

/**
 * PADRÃO DE PROJETO: FACTORY METHOD.
 *
 * <p>Centraliza a lógica de criação das sondas, decidindo a subclasse concreta
 * a instanciar com base no {@link TipoSonda} informado, sem que o cliente
 * (camada de apresentação) precise conhecer as classes concretas
 * {@link SondaMineradora} / {@link SondaExploradora}.</p>
 *
 * <p>Isso desacopla a apresentação do detalhe de construção e concentra a
 * montagem dos Value Objects (bateria, compartimento, etc.) em um único ponto.</p>
 */
public final class SondaFactory {

    /** Capacidade-padrão de bateria das sondas recém-lançadas. */
    private static final double CAPACIDADE_BATERIA_PADRAO = 100.0;
    /** Volume-padrão do compartimento de carga de sondas mineradoras. */
    private static final double VOLUME_COMPARTIMENTO_PADRAO = 50.0;
    /** Alcance-padrão do sensor de sondas exploradoras. */
    private static final double ALCANCE_SENSOR_PADRAO = 3.0;

    private SondaFactory() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * FACTORY METHOD principal — cria uma sonda do tipo informado com
     * parâmetros-padrão, posicionada na origem da malha.
     */
    public static Sonda criarSonda(TipoSonda tipo, String id) {
        return criarSonda(tipo, id, new Coordenada(0, 0));
    }

    /**
     * FACTORY METHOD — cria uma sonda do tipo informado em uma posição inicial.
     */
    public static Sonda criarSonda(TipoSonda tipo, String id, Coordenada posicaoInicial) {
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de sonda não pode ser nulo.");
        }
        NivelEnergia bateriaCheia = new NivelEnergia(CAPACIDADE_BATERIA_PADRAO, CAPACIDADE_BATERIA_PADRAO);

        switch (tipo) {
            case MINERACAO:
                return new SondaMineradora(
                        id,
                        bateriaCheia,
                        posicaoInicial,
                        CompartimentoCarga.vazio(VOLUME_COMPARTIMENTO_PADRAO),
                        Recurso.GELO_AGUA);
            case EXPLORACAO:
                return new SondaExploradora(
                        id,
                        bateriaCheia,
                        posicaoInicial,
                        ALCANCE_SENSOR_PADRAO);
            default:
                throw new IllegalArgumentException("Tipo de sonda não suportado: " + tipo);
        }
    }

    /**
     * FACTORY METHOD avançado para mineradora com recurso-alvo e capacidade de
     * carga customizados (usado em cenários de demonstração).
     */
    public static SondaMineradora criarMineradora(String id, Coordenada posicaoInicial,
                                                  Recurso recursoAlvo, double volumeMaximo,
                                                  double capacidadeBateria) {
        return new SondaMineradora(
                id,
                new NivelEnergia(capacidadeBateria, capacidadeBateria),
                posicaoInicial,
                CompartimentoCarga.vazio(volumeMaximo),
                recursoAlvo);
    }

    /**
     * FACTORY METHOD avançado para exploradora com bateria customizada (usado em
     * cenários de demonstração, como provocar bateria crítica).
     */
    public static SondaExploradora criarExploradora(String id, Coordenada posicaoInicial,
                                                    double alcanceSensor, double capacidadeBateria) {
        return new SondaExploradora(
                id,
                new NivelEnergia(capacidadeBateria, Math.max(capacidadeBateria, CAPACIDADE_BATERIA_PADRAO)),
                posicaoInicial,
                alcanceSensor);
    }
}
