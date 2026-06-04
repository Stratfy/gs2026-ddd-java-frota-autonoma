package br.com.fiap.space.application;

import br.com.fiap.space.domain.factory.SondaFactory;
import br.com.fiap.space.domain.factory.TipoSonda;
import br.com.fiap.space.domain.model.CentroDeComando;
import br.com.fiap.space.domain.model.RelatorioMissao;
import br.com.fiap.space.domain.model.Sonda;
import br.com.fiap.space.domain.repository.SondaRepository;
import br.com.fiap.space.domain.vo.Coordenada;
import br.com.fiap.space.domain.vo.Terreno;

import java.util.List;
import java.util.Optional;

/**
 * SERVIÇO DE APLICAÇÃO (Application Service) que orquestra os casos de uso do
 * SAFS. Fica entre a camada de apresentação e o domínio: traduz comandos do
 * Comandante de Missão em operações sobre o domínio (Factory, repositório,
 * Template Method das sondas, Singleton do centro de comando).
 *
 * <p>Não contém regra de negócio do domínio — apenas coordena. As regras vivem
 * nas entidades e value objects.</p>
 */
public class MissaoService {

    private final SondaRepository repositorio;
    private final CentroDeComando centroDeComando;

    public MissaoService(SondaRepository repositorio) {
        this.repositorio = repositorio;
        this.centroDeComando = CentroDeComando.getInstancia();
    }

    /**
     * CASO DE USO: lançar (cadastrar) uma nova sonda via Factory Method e
     * registrá-la no centro de comando e no repositório.
     */
    public Sonda lancarSonda(TipoSonda tipo, String id, Coordenada posicaoInicial) {
        if (repositorio.existe(id)) {
            throw new IllegalArgumentException("Já existe uma sonda com o id '" + id + "'.");
        }
        Sonda sonda = SondaFactory.criarSonda(tipo, id, posicaoInicial);
        repositorio.salvar(sonda);
        centroDeComando.registrarSonda(sonda.getId(), sonda);
        return sonda;
    }

    /** CASO DE USO: listar todas as sondas cadastradas. */
    public List<Sonda> listarSondas() {
        return repositorio.listarTodas();
    }

    /** Busca uma sonda específica. */
    public Optional<Sonda> buscarSonda(String id) {
        return repositorio.buscarPorId(id);
    }

    /**
     * CASO DE USO: atribuir coordenada/terreno a uma sonda e executar sua rotina
     * autônoma (Template Method). Retorna o relatório de missão gerado.
     */
    public RelatorioMissao executarRotina(String idSonda, Coordenada destino, Terreno terreno) {
        Sonda sonda = repositorio.buscarPorId(idSonda)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sonda '" + idSonda + "' não encontrada na frota."));
        RelatorioMissao relatorio = sonda.executarRotinaAutonoma(destino, terreno);
        repositorio.salvar(sonda); // persiste o novo estado
        return relatorio;
    }

    /** Quantidade de sondas ativas na frota. */
    public int totalSondas() {
        return repositorio.total();
    }

    /** Acesso ao centro de comando (Singleton) para consultas de telemetria. */
    public CentroDeComando getCentroDeComando() {
        return centroDeComando;
    }
}
