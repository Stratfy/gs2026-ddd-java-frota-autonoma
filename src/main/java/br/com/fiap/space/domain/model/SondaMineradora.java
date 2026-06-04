package br.com.fiap.space.domain.model;

import br.com.fiap.space.domain.exception.TerrenoInvalidoException;
import br.com.fiap.space.domain.vo.CompartimentoCarga;
import br.com.fiap.space.domain.vo.Coordenada;
import br.com.fiap.space.domain.vo.NivelEnergia;
import br.com.fiap.space.domain.vo.Recurso;
import br.com.fiap.space.domain.vo.Terreno;

import java.util.Objects;

/**
 * ENTIDADE concreta: sonda mineradora (rover de solo). Realiza extração de
 * recursos (ISRU) no local em que se encontra, armazenando-os em seu
 * {@link CompartimentoCarga}.
 *
 * <p>Implementa {@link Recarregavel} por ser uma sonda terrestre que retorna à
 * base para reabastecer energia.</p>
 *
 * <p>Como sonda com rodas, sobrescreve {@link #validarTerreno(Terreno)} para
 * rejeitar terrenos intransitáveis (crateras), lançando
 * {@link TerrenoInvalidoException}.</p>
 */
public class SondaMineradora extends Sonda implements Recarregavel {

    /** Energia consumida por ciclo de extração. */
    private static final double CUSTO_ENERGIA_EXTRACAO = 8.0;

    /** Quantidade de unidades extraídas por ciclo. */
    private static final int UNIDADES_POR_CICLO = 4;

    private CompartimentoCarga compartimento;
    private Recurso recursoAlvo;

    public SondaMineradora(String id, NivelEnergia bateria, Coordenada posicaoInicial,
                           CompartimentoCarga compartimento, Recurso recursoAlvo) {
        super(id, bateria, posicaoInicial);
        this.compartimento = Objects.requireNonNull(compartimento, "Compartimento não pode ser nulo.");
        this.recursoAlvo = Objects.requireNonNull(recursoAlvo, "Recurso-alvo não pode ser nulo.");
    }

    /**
     * HOOK do Template Method: extrai um ciclo do recurso-alvo. Consome energia
     * e adiciona ao compartimento; se o compartimento estiver cheio, a adição
     * lança {@code CargaExcedidaException} (propagada para tratamento amigável).
     */
    @Override
    public String realizarAcaoLocal() {
        consumirEnergia(CUSTO_ENERGIA_EXTRACAO);
        // adicionar() lança CargaExcedidaException se não couber
        this.compartimento = compartimento.adicionar(recursoAlvo, UNIDADES_POR_CICLO);
        return "Extração de " + UNIDADES_POR_CICLO + " un. de " + recursoAlvo.getNome()
                + " concluída. Carga: " + compartimento;
    }

    /**
     * Sonda de solo: rejeita terrenos não transitáveis por rodas (ex.: cratera).
     */
    @Override
    protected void validarTerreno(Terreno terreno) {
        if (!terreno.isTransitavelPorRodas()) {
            throw new TerrenoInvalidoException(
                    "Sonda " + getId() + " (rover de rodas) não pode trafegar em "
                            + terreno.getTipoSolo() + ".");
        }
    }

    /** Implementação de {@link Recarregavel}: recarrega totalmente na base. */
    @Override
    public void conectarBase() {
        definirBateria(getBateria().recarregarTotal());
    }

    public CompartimentoCarga getCompartimento() {
        return compartimento;
    }

    public Recurso getRecursoAlvo() {
        return recursoAlvo;
    }

    @Override
    public String getTipoSonda() {
        return "Mineradora (alvo: " + recursoAlvo.getNome() + ")";
    }

    @Override
    public String descricaoStatus() {
        return super.descricaoStatus() + " | Carga: " + compartimento;
    }
}
