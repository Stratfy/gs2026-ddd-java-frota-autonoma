package br.com.fiap.space.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PADRÃO DE PROJETO: SINGLETON.
 *
 * <p>O {@code CentroDeComando} é o ponto central (e único) de coordenação da
 * frota autônoma. Conceitualmente, há somente UM centro de comando por missão:
 * ele mantém o registro de todas as sondas ativas e recebe os relatórios de
 * telemetria enviados ao final de cada rotina autônoma.</p>
 *
 * <p>Implementação thread-safe via <em>initialization-on-demand holder idiom</em>
 * (classe estática interna), que garante instância única e carregamento
 * preguiçoso sem necessidade de blocos sincronizados.</p>
 *
 * <p>Conexão com a Economia Espacial: por causa do delay de comunicação
 * interplanetário, o centro de comando opera de forma assíncrona — ele consolida
 * os relatórios que as sondas autônomas produzem localmente, sem controle em
 * tempo real.</p>
 */
public final class CentroDeComando {

    /** Holder responsável pela inicialização preguiçosa e thread-safe. */
    private static final class Holder {
        private static final CentroDeComando INSTANCIA = new CentroDeComando();
    }

    private final Map<String, Sonda> sondasAtivas = new LinkedHashMap<>();
    private final List<RelatorioMissao> relatoriosRecebidos = new ArrayList<>();

    /** Construtor privado: ninguém fora desta classe pode instanciar. */
    private CentroDeComando() {
    }

    /** Ponto de acesso global à instância única. */
    public static CentroDeComando getInstancia() {
        return Holder.INSTANCIA;
    }

    /**
     * Registra uma sonda como ativa na missão. {@code Sonda} e {@code CentroDeComando}
     * vivem no mesmo pacote ({@code domain.model}), então a tipagem forte é segura e
     * preserva o encapsulamento do domínio.
     */
    public void registrarSonda(String id, Sonda sonda) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id da sonda inválido para registro.");
        }
        sondasAtivas.put(id, sonda);
    }

    /** Recebe e armazena um relatório de missão (telemetria) de uma sonda. */
    public void receberRelatorio(RelatorioMissao relatorio) {
        if (relatorio == null) {
            throw new IllegalArgumentException("Relatório não pode ser nulo.");
        }
        relatoriosRecebidos.add(relatorio);
    }

    public int totalSondasAtivas() {
        return sondasAtivas.size();
    }

    public List<RelatorioMissao> getRelatoriosRecebidos() {
        return Collections.unmodifiableList(relatoriosRecebidos);
    }

    /** Retorna o último relatório recebido, ou {@code null} se não houver. */
    public RelatorioMissao ultimoRelatorio() {
        if (relatoriosRecebidos.isEmpty()) {
            return null;
        }
        return relatoriosRecebidos.get(relatoriosRecebidos.size() - 1);
    }

    /** Limpa o estado (útil para reinício de missão / testes). */
    public void reiniciar() {
        sondasAtivas.clear();
        relatoriosRecebidos.clear();
    }
}
