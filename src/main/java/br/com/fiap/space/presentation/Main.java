package br.com.fiap.space.presentation;

import br.com.fiap.space.application.MissaoService;
import br.com.fiap.space.domain.exception.DomainException;
import br.com.fiap.space.domain.factory.TipoSonda;
import br.com.fiap.space.domain.model.RelatorioMissao;
import br.com.fiap.space.domain.model.Sonda;
import br.com.fiap.space.domain.model.SondaMineradora;
import br.com.fiap.space.domain.vo.CompartimentoCarga;
import br.com.fiap.space.domain.vo.Coordenada;
import br.com.fiap.space.domain.vo.Recurso;
import br.com.fiap.space.domain.vo.Terreno;
import br.com.fiap.space.infrastructure.SondaRepositoryEmMemoria;

import java.util.List;
import java.util.Scanner;

/**
 * Camada de APRESENTAÇÃO — console interativo do "Comandante de Missão".
 *
 * <p>Oferece um menu via {@link Scanner} para lançar sondas (Factory), listar
 * status, atribuir coordenadas e executar a rotina autônoma (Template Method),
 * além de uma DEMO automática que provoca intencionalmente as exceções de
 * domínio, provando o encapsulamento das regras de negócio.</p>
 *
 * <p>Execução não-interativa: passando o argumento {@code demo} (ou
 * {@code --demo}), o programa roda apenas a demonstração e encerra — útil para
 * testes automatizados/capturas de evidência.</p>
 */
public class Main {

    private final MissaoService servico;
    private final Scanner scanner;

    public Main() {
        this.servico = new MissaoService(new SondaRepositoryEmMemoria());
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        Main app = new Main();
        if (args.length > 0 && (args[0].equalsIgnoreCase("demo")
                || args[0].equalsIgnoreCase("--demo"))) {
            app.executarDemoAutomatica();
            return;
        }
        app.executarMenu();
    }

    // =====================================================================
    // MENU INTERATIVO
    // =====================================================================

    private void executarMenu() {
        imprimirCabecalho();
        boolean executando = true;
        while (executando) {
            imprimirMenu();
            String opcao = lerLinha();
            switch (opcao) {
                case "1":
                    lancarSonda();
                    break;
                case "2":
                    listarSondas();
                    break;
                case "3":
                    executarRotina();
                    break;
                case "4":
                    executarDemoAutomatica();
                    break;
                case "5":
                    consultarTelemetria();
                    break;
                case "0":
                    executando = false;
                    System.out.println("\nEncerrando o Centro de Comando. Boa missão, Comandante!");
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private void imprimirCabecalho() {
        System.out.println("==============================================================");
        System.out.println("   SAFS - SURFACE AUTONOMOUS FLEET SYSTEM");
        System.out.println("   Centro de Comando de Frota Autônoma (Base Lunar/Marciana)");
        System.out.println("   FIAP Global Solution 2026 - Grupo Stratfy");
        System.out.println("==============================================================");
    }

    private void imprimirMenu() {
        System.out.println("\n----------------------- MENU -----------------------");
        System.out.println(" 1) Lançar/cadastrar nova Sonda (Factory)");
        System.out.println(" 2) Listar sondas e status (bateria, posição, carga)");
        System.out.println(" 3) Atribuir coordenada e executar rotina autônoma");
        System.out.println(" 4) DEMO automática (provoca exceções de domínio)");
        System.out.println(" 5) Consultar telemetria do Centro de Comando");
        System.out.println(" 0) Sair");
        System.out.print("Escolha uma opção: ");
    }

    private void lancarSonda() {
        System.out.println("\n>> LANÇAR NOVA SONDA");
        System.out.println("Tipo: [1] Mineração  [2] Exploração");
        System.out.print("Tipo: ");
        String t = lerLinha();
        TipoSonda tipo = "2".equals(t) ? TipoSonda.EXPLORACAO : TipoSonda.MINERACAO;

        System.out.print("Id da sonda (ex.: SND-001): ");
        String id = lerLinha();

        System.out.print("Posição inicial X: ");
        int x = lerInteiro(0);
        System.out.print("Posição inicial Y: ");
        int y = lerInteiro(0);

        try {
            Sonda sonda = servico.lancarSonda(tipo, id, new Coordenada(x, y));
            System.out.println("Sonda lançada com sucesso: " + sonda.descricaoStatus());
        } catch (DomainException e) {
            System.out.println("⚠ Alerta de Domínio: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Entrada inválida: " + e.getMessage());
        }
    }

    private void listarSondas() {
        System.out.println("\n>> FROTA ATUAL (" + servico.totalSondas() + " sonda(s))");
        List<Sonda> sondas = servico.listarSondas();
        if (sondas.isEmpty()) {
            System.out.println("Nenhuma sonda cadastrada ainda.");
            return;
        }
        int i = 1;
        for (Sonda s : sondas) {
            System.out.println(" " + (i++) + ". " + s.descricaoStatus());
        }
    }

    private void executarRotina() {
        System.out.println("\n>> EXECUTAR ROTINA AUTÔNOMA");
        System.out.print("Id da sonda: ");
        String id = lerLinha();
        System.out.print("Destino X: ");
        int x = lerInteiro(0);
        System.out.print("Destino Y: ");
        int y = lerInteiro(0);

        System.out.println("Terreno: [1] Planície  [2] Solo Rochoso  [3] Duna  [4] Cratera");
        System.out.print("Terreno: ");
        Terreno terreno = mapearTerreno(lerLinha());

        try {
            RelatorioMissao relatorio = servico.executarRotina(id, new Coordenada(x, y), terreno);
            System.out.println("Rotina concluída. Relatório enviado ao Centro de Comando:");
            System.out.println("  " + relatorio);
        } catch (DomainException e) {
            // Tratamento amigável das exceções de domínio (sem stacktrace)
            System.out.println("⚠ Alerta: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Entrada inválida: " + e.getMessage());
        }
    }

    private void consultarTelemetria() {
        System.out.println("\n>> TELEMETRIA DO CENTRO DE COMANDO (Singleton)");
        var relatorios = servico.getCentroDeComando().getRelatoriosRecebidos();
        System.out.println("Sondas ativas registradas: "
                + servico.getCentroDeComando().totalSondasAtivas());
        System.out.println("Relatórios recebidos: " + relatorios.size());
        for (RelatorioMissao r : relatorios) {
            System.out.println("  " + r);
        }
    }

    // =====================================================================
    // DEMO AUTOMÁTICA — prova o encapsulamento das exceções de domínio
    // =====================================================================

    /**
     * Executa um roteiro automático que dispara, de forma controlada, as três
     * exceções de domínio, demonstrando que as regras de negócio estão
     * encapsuladas e que a apresentação as trata de forma amigável.
     */
    public void executarDemoAutomatica() {
        System.out.println("\n###############################################################");
        System.out.println("#  DEMO AUTOMÁTICA - SAFS  (provando o encapsulamento)        #");
        System.out.println("###############################################################");

        // Reinicia o Singleton para um estado limpo de demonstração
        servico.getCentroDeComando().reiniciar();

        demoFluxoNormal();
        demoCargaExcedida();
        demoBateriaCritica();
        demoTerrenoInvalido();
        demoRecarregavel();

        System.out.println("\n--- Resumo da telemetria após a DEMO ---");
        System.out.println("Relatórios recebidos pelo Centro de Comando: "
                + servico.getCentroDeComando().getRelatoriosRecebidos().size());
        System.out.println("DEMO concluída. Todas as exceções de domínio foram tratadas sem stacktrace.");
    }

    /** Cenário 1: fluxo feliz — mineração e exploração bem-sucedidas. */
    private void demoFluxoNormal() {
        System.out.println("\n[1] FLUXO NORMAL (Factory + Template Method + Singleton)");
        try {
            Sonda mineradora = servico.lancarSonda(TipoSonda.MINERACAO, "SND-001", new Coordenada(0, 0));
            Sonda exploradora = servico.lancarSonda(TipoSonda.EXPLORACAO, "SND-002", new Coordenada(0, 0));
            System.out.println("  Lançadas via Factory: " + mineradora.getId()
                    + " (" + mineradora.getTipoSonda() + ") e "
                    + exploradora.getId() + " (" + exploradora.getTipoSonda() + ")");

            RelatorioMissao r1 = servico.executarRotina("SND-001", new Coordenada(3, 2), Terreno.PLANICIE);
            System.out.println("  OK  " + r1);
            RelatorioMissao r2 = servico.executarRotina("SND-002", new Coordenada(5, 5), Terreno.CRATERA);
            System.out.println("  OK  " + r2 + "  (drone sobrevoa a cratera)");
        } catch (DomainException e) {
            System.out.println("  ⚠ Alerta inesperado: " + e.getMessage());
        }
    }

    /** Cenário 2: provoca CargaExcedidaException (compartimento cheio). */
    private void demoCargaExcedida() {
        System.out.println("\n[2] PROVOCANDO CargaExcedidaException (compartimento pequeno)");
        // Mineradora com compartimento minúsculo, atingido em poucos ciclos
        SondaMineradora minerInha = br.com.fiap.space.domain.factory.SondaFactory.criarMineradora(
                "SND-DEMO-CARGA", new Coordenada(1, 1), Recurso.MINERIO_FERRO, 6.0, 100.0);
        servico.getCentroDeComando().registrarSonda(minerInha.getId(), minerInha);
        try {
            // Cada ciclo extrai 4 un. de minério (peso 5.2 -> 20.8 de volume) em 6.0 max
            System.out.println("  Compartimento: " + minerInha.getCompartimento());
            minerInha.realizarAcaoLocal(); // deve estourar a carga
            System.out.println("  (não deveria chegar aqui)");
        } catch (DomainException e) {
            System.out.println("  ⚠ Alerta capturado: " + e.getMessage());
        }
    }

    /** Cenário 3: provoca BateriaCriticaException (movimento sem energia). */
    private void demoBateriaCritica() {
        System.out.println("\n[3] PROVOCANDO BateriaCriticaException (sem energia para o trajeto)");
        // Exploradora com bateria quase zerada tentando atravessar a malha
        var exploradoraFraca = br.com.fiap.space.domain.factory.SondaFactory.criarExploradora(
                "SND-DEMO-BAT", new Coordenada(0, 0), 4.0, 3.0);
        servico.getCentroDeComando().registrarSonda(exploradoraFraca.getId(), exploradoraFraca);
        try {
            System.out.println("  Bateria atual: " + exploradoraFraca.getBateria());
            // Trajeto longo: consumo muito acima dos 3.0 disponíveis
            exploradoraFraca.executarRotinaAutonoma(new Coordenada(50, 50), Terreno.PLANICIE);
            System.out.println("  (não deveria chegar aqui)");
        } catch (DomainException e) {
            System.out.println("  ⚠ Alerta capturado: " + e.getMessage());
        }
    }

    /** Cenário 4: provoca TerrenoInvalidoException (rover entrando em cratera). */
    private void demoTerrenoInvalido() {
        System.out.println("\n[4] PROVOCANDO TerrenoInvalidoException (rover de rodas em cratera)");
        try {
            // SND-001 é mineradora (rover de rodas) -> cratera é intransitável
            servico.executarRotina("SND-001", new Coordenada(7, 7), Terreno.CRATERA);
            System.out.println("  (não deveria chegar aqui)");
        } catch (DomainException e) {
            System.out.println("  ⚠ Alerta capturado: " + e.getMessage());
        }
    }

    /** Cenário 5: interface Recarregavel — recupera a sonda mineradora. */
    private void demoRecarregavel() {
        System.out.println("\n[5] INTERFACE Recarregavel (mineradora reconecta à base)");
        servico.buscarSonda("SND-001").ifPresent(s -> {
            if (s instanceof SondaMineradora m) {
                System.out.println("  Antes da recarga: " + m.getBateria());
                m.conectarBase();
                System.out.println("  Após conectarBase(): " + m.getBateria());
            }
        });
    }

    // =====================================================================
    // Utilitários de leitura
    // =====================================================================

    private String lerLinha() {
        if (scanner.hasNextLine()) {
            return scanner.nextLine().trim();
        }
        return "";
    }

    private int lerInteiro(int padrao) {
        String linha = lerLinha();
        if (linha.isEmpty()) {
            return padrao;
        }
        try {
            return Integer.parseInt(linha);
        } catch (NumberFormatException e) {
            System.out.println("  (valor inválido, usando " + padrao + ")");
            return padrao;
        }
    }

    private Terreno mapearTerreno(String opcao) {
        switch (opcao) {
            case "2":
                return Terreno.SOLO_ROCHOSO;
            case "3":
                return Terreno.DUNA_REGOLITO;
            case "4":
                return Terreno.CRATERA;
            case "1":
            default:
                return Terreno.PLANICIE;
        }
    }
}
