package br.com.fiap.space.domain.vo;

/**
 * VALUE OBJECT (modelado como Enum) que representa os recursos extraíveis na
 * base extraterrestre, no contexto de ISRU (In-Situ Resource Utilization).
 * Cada recurso possui um peso por unidade, usado para calcular a ocupação do
 * compartimento de carga das sondas mineradoras.
 *
 * <p>Invariante: o peso por unidade deve ser estritamente positivo.</p>
 *
 * Linguagem ubíqua: estes são os insumos da economia espacial que justificam
 * a operação autônoma (gelo de água para combustível, regolito para impressão
 * 3D de estruturas, metais para manufatura local).
 */
public enum Recurso {

    GELO_AGUA("Gelo de Água", 0.9),
    REGOLITO("Regolito", 1.5),
    MINERIO_FERRO("Minério de Ferro", 5.2),
    HELIO_3("Hélio-3", 0.2);

    private final String nome;
    private final double pesoPorUnidade;

    Recurso(String nome, double pesoPorUnidade) {
        if (pesoPorUnidade <= 0) {
            throw new IllegalArgumentException("Peso por unidade deve ser maior que zero.");
        }
        this.nome = nome;
        this.pesoPorUnidade = pesoPorUnidade;
    }

    public String getNome() {
        return nome;
    }

    public double getPesoPorUnidade() {
        return pesoPorUnidade;
    }

    @Override
    public String toString() {
        return nome + " (" + pesoPorUnidade + " un. vol./unidade)";
    }
}
