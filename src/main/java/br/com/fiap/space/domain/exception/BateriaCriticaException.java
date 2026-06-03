package br.com.fiap.space.domain.exception;

/**
 * Exceção de domínio lançada quando uma operação exige mais energia do que a
 * disponível na bateria da sonda. Sinaliza condição de "bateria crítica":
 * a sonda não pode completar a ação sem comprometer a sobrevivência da missão.
 *
 * Estende {@link DomainException} (família de exceções de negócio).
 */
public class BateriaCriticaException extends DomainException {

    private static final long serialVersionUID = 1L;

    public BateriaCriticaException(String mensagem) {
        super(mensagem);
    }
}
