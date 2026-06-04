package br.com.fiap.space.domain.repository;

import br.com.fiap.space.domain.model.Sonda;

import java.util.List;
import java.util.Optional;

/**
 * Interface de REPOSITÓRIO (padrão Repository do DDD) para o agregado
 * {@link Sonda}. Define o contrato de persistência sem acoplar o domínio a
 * detalhes de infraestrutura (memória, banco de dados, etc.).
 *
 * <p>A implementação concreta vive na camada de infraestrutura
 * ({@code SondaRepositoryEmMemoria}), respeitando a inversão de dependência.</p>
 */
public interface SondaRepository {

    /** Persiste (ou atualiza) uma sonda. */
    void salvar(Sonda sonda);

    /** Busca uma sonda por seu identificador. */
    Optional<Sonda> buscarPorId(String id);

    /** Retorna todas as sondas cadastradas. */
    List<Sonda> listarTodas();

    /** Remove uma sonda pelo id; retorna true se removeu. */
    boolean remover(String id);

    /** Indica se já existe sonda com o id informado. */
    boolean existe(String id);

    /** Quantidade de sondas cadastradas. */
    int total();
}
