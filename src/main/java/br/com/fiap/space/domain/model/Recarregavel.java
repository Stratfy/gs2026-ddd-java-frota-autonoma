package br.com.fiap.space.domain.model;

/**
 * Interface de capacidade implementada pelas sondas de solo (terrestres), que
 * podem retornar à base e reconectar ao carregador para reabastecer energia.
 *
 * <p>Nem toda sonda é recarregável na base da mesma forma (ex.: drones podem
 * ter outra estratégia), por isso a capacidade é modelada como interface
 * segregada, e não embutida na classe abstrata {@link Sonda}.</p>
 */
public interface Recarregavel {

    /**
     * Conecta a sonda à base de recarga, restaurando o nível de energia.
     */
    void conectarBase();
}
