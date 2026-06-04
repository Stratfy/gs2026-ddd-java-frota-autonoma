package br.com.fiap.space.domain.model;

import br.com.fiap.space.domain.exception.BateriaCriticaException;
import br.com.fiap.space.domain.exception.TerrenoInvalidoException;
import br.com.fiap.space.domain.vo.Coordenada;
import br.com.fiap.space.domain.vo.NivelEnergia;
import br.com.fiap.space.domain.vo.Terreno;

import java.util.Objects;

/**
 * ENTIDADE raiz do domínio (AGGREGATE ROOT) e classe ABSTRATA da hierarquia de
 * sondas autônomas do SAFS (Surface Autonomous Fleet System).
 *
 * <p>Possui identidade própria ({@code id}, ex. "SND-001"): duas sondas com o
 * mesmo id são a mesma sonda, independentemente de seu estado.</p>
 *
 * <p>PADRÃO DE PROJETO: TEMPLATE METHOD — o método
 * {@link #executarRotinaAutonoma(Coordenada, Terreno)} define o esqueleto
 * invariável da operação autônoma; o passo variável
 * {@link #realizarAcaoLocal()} é um <em>hook</em> abstrato implementado pelas
 * subclasses (polimorfismo).</p>
 */
public abstract class Sonda {

    /** Consumo base de energia por unidade de distância (antes do terreno). */
    protected static final double CONSUMO_BASE_POR_PASSO = 1.5;

    private final String id;
    private NivelEnergia bateria;
    private Coordenada posicaoAtual;

    protected Sonda(String id, NivelEnergia bateria, Coordenada posicaoInicial) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id da sonda não pode ser nulo ou vazio.");
        }
        this.id = id;
        this.bateria = Objects.requireNonNull(bateria, "Bateria não pode ser nula.");
        this.posicaoAtual = Objects.requireNonNull(posicaoInicial, "Posição inicial não pode ser nula.");
    }

    // ---------------------------------------------------------------------
    // TEMPLATE METHOD (final: subclasses não alteram o esqueleto da rotina)
    // ---------------------------------------------------------------------

    /**
     * TEMPLATE METHOD — esqueleto invariável da rotina autônoma:
     * <ol>
     *   <li>validar status (bateria/diagnóstico);</li>
     *   <li>deslocar-se até a coordenada de destino;</li>
     *   <li>realizar a ação local específica (hook polimórfico);</li>
     *   <li>enviar relatório ao {@link CentroDeComando}.</li>
     * </ol>
     *
     * @return o relatório de missão gerado e enviado ao centro de comando.
     */
    public final RelatorioMissao executarRotinaAutonoma(Coordenada destino, Terreno terreno) {
        // Passo 1: diagnóstico inicial
        validarStatus();

        // Passo 2: deslocamento até o destino
        mover(destino, terreno);

        // Passo 3: ação local (HOOK polimórfico implementado pela subclasse)
        String resumoAcao = realizarAcaoLocal();

        // Passo 4: envio de relatório ao centro de comando (Singleton)
        RelatorioMissao relatorio = new RelatorioMissao(id, posicaoAtual, bateria, resumoAcao);
        CentroDeComando.getInstancia().receberRelatorio(relatorio);
        return relatorio;
    }

    /**
     * Passo de diagnóstico do Template Method. Subclasses podem refinar via
     * {@link #diagnosticoAdicional()}, mas não alteram a verificação básica.
     */
    protected void validarStatus() {
        if (bateria.getCapacidadeAtual() <= 0) {
            throw new BateriaCriticaException(
                    "Sonda " + id + " não pode iniciar rotina: bateria esgotada.");
        }
        diagnosticoAdicional();
    }

    /** Hook opcional para diagnósticos específicos de cada subclasse. */
    protected void diagnosticoAdicional() {
        // Padrão: nenhum diagnóstico adicional. Subclasses podem sobrescrever.
    }

    // ---------------------------------------------------------------------
    // Comportamento de movimento (consome energia conforme o terreno)
    // ---------------------------------------------------------------------

    /**
     * Move a sonda até o destino, consumindo energia proporcional à distância e
     * ao multiplicador do terreno. Gera uma NOVA {@link Coordenada} (VO imutável).
     *
     * @throws TerrenoInvalidoException se o terreno for incompatível com a sonda.
     * @throws BateriaCriticaException  se não houver energia suficiente.
     */
    public void mover(Coordenada destino, Terreno terreno) {
        Objects.requireNonNull(destino, "Destino não pode ser nulo.");
        Objects.requireNonNull(terreno, "Terreno não pode ser nulo.");

        // Regra de terreno é responsabilidade da subclasse (sondas com rodas
        // não entram em crateras). Hook polimórfico:
        validarTerreno(terreno);

        int distancia = posicaoAtual.distanciaManhattan(destino);
        double consumo = distancia * CONSUMO_BASE_POR_PASSO * terreno.getMultiplicadorConsumo();

        // consumir() lança BateriaCriticaException se exceder a carga disponível
        this.bateria = bateria.consumir(consumo);
        this.posicaoAtual = destino; // novo VO a cada movimento
    }

    /**
     * Hook de validação de terreno. Por padrão, todo terreno é aceito; sondas de
     * solo (com rodas) sobrescrevem para rejeitar terrenos intransitáveis.
     */
    protected void validarTerreno(Terreno terreno) {
        // Padrão: aceita qualquer terreno (ex.: drones sobrevoam crateras).
    }

    // ---------------------------------------------------------------------
    // HOOK ABSTRATO (polimórfico) do Template Method
    // ---------------------------------------------------------------------

    /**
     * Ação local específica de cada tipo de sonda (minerar, explorar, ...).
     * Implementado pelas subclasses (polimorfismo).
     *
     * @return resumo textual da ação, para compor o relatório de missão.
     */
    public abstract String realizarAcaoLocal();

    // ---------------------------------------------------------------------
    // Operações de bateria utilitárias para subclasses
    // ---------------------------------------------------------------------

    /** Consome energia da bateria (usado por ações locais). */
    protected void consumirEnergia(double quantidade) {
        this.bateria = bateria.consumir(quantidade);
    }

    /** Substitui o nível de energia (ex.: após recarga na base). */
    protected void definirBateria(NivelEnergia novaBateria) {
        this.bateria = Objects.requireNonNull(novaBateria, "Bateria não pode ser nula.");
    }

    // ---------------------------------------------------------------------
    // Acessores
    // ---------------------------------------------------------------------

    public String getId() {
        return id;
    }

    public NivelEnergia getBateria() {
        return bateria;
    }

    public Coordenada getPosicaoAtual() {
        return posicaoAtual;
    }

    /** Rótulo legível do tipo de sonda, para listagens. */
    public abstract String getTipoSonda();

    /** Descrição de status detalhada para a apresentação. */
    public String descricaoStatus() {
        return String.format("%s [%s] | Tipo: %s | Posição: %s | Bateria: %s",
                id, getClass().getSimpleName(), getTipoSonda(), posicaoAtual, bateria);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Sonda)) {
            return false;
        }
        Sonda sonda = (Sonda) o;
        return id.equals(sonda.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return descricaoStatus();
    }
}
