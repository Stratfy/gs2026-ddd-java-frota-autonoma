package br.com.fiap.space.domain.model;

import br.com.fiap.space.domain.vo.Coordenada;
import br.com.fiap.space.domain.vo.NivelEnergia;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * VALUE OBJECT imutável que encapsula o relatório enviado por uma sonda ao
 * {@code CentroDeComando} ao final de cada rotina autônoma. Representa o pacote
 * de telemetria/observação que, no mundo real, atravessaria o link de
 * comunicação interplanetário (sujeito a delay).
 */
public final class RelatorioMissao {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final String idSonda;
    private final Coordenada posicaoFinal;
    private final NivelEnergia energiaRestante;
    private final String resumoAcao;
    private final LocalDateTime instante;

    public RelatorioMissao(String idSonda, Coordenada posicaoFinal, NivelEnergia energiaRestante,
                           String resumoAcao) {
        this.idSonda = Objects.requireNonNull(idSonda, "idSonda não pode ser nulo.");
        this.posicaoFinal = Objects.requireNonNull(posicaoFinal, "posicaoFinal não pode ser nula.");
        this.energiaRestante = Objects.requireNonNull(energiaRestante, "energiaRestante não pode ser nula.");
        this.resumoAcao = Objects.requireNonNull(resumoAcao, "resumoAcao não pode ser nulo.");
        this.instante = LocalDateTime.now();
    }

    public String getIdSonda() {
        return idSonda;
    }

    public Coordenada getPosicaoFinal() {
        return posicaoFinal;
    }

    public NivelEnergia getEnergiaRestante() {
        return energiaRestante;
    }

    public String getResumoAcao() {
        return resumoAcao;
    }

    public LocalDateTime getInstante() {
        return instante;
    }

    @Override
    public String toString() {
        return "[" + instante.format(FORMATO) + "] Sonda " + idSonda
                + " | Pos: " + posicaoFinal
                + " | Energia: " + energiaRestante
                + " | " + resumoAcao;
    }
}
