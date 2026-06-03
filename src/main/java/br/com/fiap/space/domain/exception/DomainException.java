package br.com.fiap.space.domain.exception;

/**
 * Exceção base (raiz) da família de exceções de domínio do SAFS
 * (Surface Autonomous Fleet System).
 *
 * <p>Centralizar as exceções de negócio em uma raiz comum permite que a camada
 * de aplicação/apresentação capture {@code DomainException} de forma genérica e
 * apresente alertas amigáveis ao Comandante de Missão, sem expor stacktraces.</p>
 *
 * Estende {@link RuntimeException} (unchecked) por se tratar de violação de
 * regra de negócio, mantendo as assinaturas do domínio limpas.
 */
public class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DomainException(String mensagem) {
        super(mensagem);
    }

    public DomainException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
