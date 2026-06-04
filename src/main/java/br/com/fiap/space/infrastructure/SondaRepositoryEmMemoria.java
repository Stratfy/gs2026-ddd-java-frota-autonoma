package br.com.fiap.space.infrastructure;

import br.com.fiap.space.domain.model.Sonda;
import br.com.fiap.space.domain.repository.SondaRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementação em memória do {@link SondaRepository}, na camada de
 * INFRAESTRUTURA. Armazena as sondas em um {@link LinkedHashMap} (preserva a
 * ordem de inserção). Adequada para o escopo acadêmico/demonstração — em
 * produção seria substituída por persistência real, sem impacto no domínio.
 */
public class SondaRepositoryEmMemoria implements SondaRepository {

    private final Map<String, Sonda> armazenamento = new LinkedHashMap<>();

    @Override
    public void salvar(Sonda sonda) {
        Objects.requireNonNull(sonda, "Sonda não pode ser nula.");
        armazenamento.put(sonda.getId(), sonda);
    }

    @Override
    public Optional<Sonda> buscarPorId(String id) {
        return Optional.ofNullable(armazenamento.get(id));
    }

    @Override
    public List<Sonda> listarTodas() {
        return new ArrayList<>(armazenamento.values());
    }

    @Override
    public boolean remover(String id) {
        return armazenamento.remove(id) != null;
    }

    @Override
    public boolean existe(String id) {
        return armazenamento.containsKey(id);
    }

    @Override
    public int total() {
        return armazenamento.size();
    }
}
