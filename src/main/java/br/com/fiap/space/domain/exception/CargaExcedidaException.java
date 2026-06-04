package br.com.fiap.space.domain.exception;

/**
 * Exceção de domínio lançada quando uma sonda mineradora tenta adicionar
 * recurso a um compartimento de carga que já atingiu (ou ultrapassaria) o
 * volume máximo. Protege a invariante do {@code CompartimentoCarga}.
 */
public class CargaExcedidaException extends DomainException {

    private static final long serialVersionUID = 1L;

    public CargaExcedidaException(String mensagem) {
        super(mensagem);
    }
}
