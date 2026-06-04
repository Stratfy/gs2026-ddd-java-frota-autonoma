package br.com.fiap.space.domain.vo;

import java.util.Objects;

/**
 * VALUE OBJECT imutável que representa uma posição na malha (grid) da base
 * extraterrestre. Por ser um Value Object, não possui identidade própria: dois
 * objetos com os mesmos eixos são considerados iguais.
 *
 * <p>Invariantes:</p>
 * <ul>
 *   <li>Os eixos não podem ser negativos.</li>
 *   <li>Os eixos não podem ultrapassar o limite da malha (LIMITE_MALHA).</li>
 *   <li>Cada movimento gera uma NOVA instância (imutabilidade).</li>
 * </ul>
 *
 * Linguagem ubíqua: a malha modela o mapa topográfico da base lunar/marciana
 * sobre o qual as sondas se deslocam.
 */
public final class Coordenada {

    /** Tamanho máximo da malha de operação (0..LIMITE_MALHA em cada eixo). */
    public static final int LIMITE_MALHA = 1_000;

    private final int eixoX;
    private final int eixoY;

    public Coordenada(int eixoX, int eixoY) {
        if (eixoX < 0 || eixoY < 0) {
            throw new IllegalArgumentException(
                    "Coordenada inválida: eixos não podem ser negativos (x=" + eixoX + ", y=" + eixoY + ").");
        }
        if (eixoX > LIMITE_MALHA || eixoY > LIMITE_MALHA) {
            throw new IllegalArgumentException(
                    "Coordenada fora da malha: máximo permitido é " + LIMITE_MALHA
                            + " (x=" + eixoX + ", y=" + eixoY + ").");
        }
        this.eixoX = eixoX;
        this.eixoY = eixoY;
    }

    public int getEixoX() {
        return eixoX;
    }

    public int getEixoY() {
        return eixoY;
    }

    /**
     * Calcula a distância de Manhattan até outra coordenada. Útil para estimar o
     * consumo de energia do deslocamento (modelo de grid).
     */
    public int distanciaManhattan(Coordenada destino) {
        Objects.requireNonNull(destino, "Coordenada de destino não pode ser nula.");
        return Math.abs(this.eixoX - destino.eixoX) + Math.abs(this.eixoY - destino.eixoY);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Coordenada)) {
            return false;
        }
        Coordenada that = (Coordenada) o;
        return eixoX == that.eixoX && eixoY == that.eixoY;
    }

    @Override
    public int hashCode() {
        return Objects.hash(eixoX, eixoY);
    }

    @Override
    public String toString() {
        return "(" + eixoX + ", " + eixoY + ")";
    }
}
