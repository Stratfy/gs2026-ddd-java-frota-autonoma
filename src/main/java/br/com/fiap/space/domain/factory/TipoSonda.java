package br.com.fiap.space.domain.factory;

/**
 * Enum que classifica os tipos de sonda suportados pela {@link SondaFactory}.
 * Usado como entrada do Factory Method para decidir qual subclasse instanciar.
 */
public enum TipoSonda {
    /** Sonda mineradora (extração de recursos / ISRU). */
    MINERACAO,
    /** Sonda exploradora (mapeamento e fotografia). */
    EXPLORACAO
}
