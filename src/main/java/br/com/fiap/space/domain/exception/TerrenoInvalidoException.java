package br.com.fiap.space.domain.exception;

/**
 * Exceção de domínio lançada quando uma sonda tenta trafegar por um terreno
 * incompatível com sua locomoção (ex.: uma sonda com rodas tentando descer
 * uma cratera profunda / solo intransitável).
 */
public class TerrenoInvalidoException extends DomainException {

    private static final long serialVersionUID = 1L;

    public TerrenoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
