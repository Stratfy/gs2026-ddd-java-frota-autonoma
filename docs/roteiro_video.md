# Roteiro do Vídeo (Pitch + Demo) — SAFS

**Disciplina:** Domain-Driven Design (Java) — "Indústria Espacial & Sistemas Autônomos"
**Projeto:** SAFS — Surface Autonomous Fleet System
**Grupo:** Stratfy — FIAP Global Solution 2026
**Duração-alvo:** 4 a 6 minutos

---

## Distribuição sugerida de falas (integrantes)

| Bloco | Responsável sugerido | Tempo |
|-------|----------------------|-------|
| 1. Abertura e contexto | Anthony Sforzin (RM562096) | 0:00–0:45 |
| 2. Domínio e linguagem ubíqua | Luigi Mendes Cabrini (RM563552) | 0:45–1:45 |
| 3. Arquitetura e padrões | Rogério Cruz Arroyo (RM563517) | 1:45–3:00 |
| 4. Demonstração ao vivo | Bruno Koeke (RM561309) | 3:00–5:15 |
| 5. Fechamento | Todos | 5:15–5:45 |

---

## 1. Abertura e contexto (Economia Espacial)

> "Olá, somos o grupo Stratfy. Na Global Solution 2026, cujo tema macro é
> **Economia Espacial**, escolhemos um problema central da nova corrida espacial:
> a operação de **frotas autônomas de sondas** em bases lunares e marcianas."

Pontos a citar:
- **ISRU** (In-Situ Resource Utilization): extrair recursos no próprio local
  (gelo de água, regolito, metais) em vez de transportar tudo da Terra.
- **Delay de comunicação interplanetário** (minutos a dezenas de minutos):
  impossível pilotar em tempo real → as sondas precisam de **autonomia**.
- Por isso modelamos o **SAFS**, um sistema de domínio rico que coordena rovers
  mineradores e drones exploradores.

## 2. Domínio e linguagem ubíqua

> "No coração do DDD está a **linguagem ubíqua**. Veja nossos termos:"

- **Sonda** (entidade, identidade `SND-001`), **Comandante de Missão** (usuário),
  **Centro de Comando** (coordenação única).
- **Value Objects imutáveis**: `Coordenada`, `NivelEnergia`, `CompartimentoCarga`.
- **Recurso** e **Terreno** como enums ricos (terreno tem multiplicador de consumo).
- Mostrar o glossário do README rapidamente.

## 3. Arquitetura e padrões

> "Organizamos em **camadas**: apresentação, aplicação, domínio e infraestrutura,
> com o domínio no centro e sem dependência das bordas."

Abrir o diagrama (`docs/diagrama_classes.puml`) e apontar os 3 padrões:
1. **Factory Method** — `SondaFactory.criarSonda(tipo)` decide a subclasse.
2. **Singleton** — `CentroDeComando.getInstancia()` recebe os relatórios.
3. **Template Method** — `Sonda.executarRotinaAutonoma()` define o esqueleto
   (validar → mover → ação local (hook) → relatório), com `realizarAcaoLocal()`
   polimórfico nas subclasses.

## 4. Demonstração ao vivo

Terminal — compilar e rodar a DEMO automática:

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -Dfile.encoding=UTF-8 -cp out br.com.fiap.space.presentation.Main demo
```

Narrar cada cenário da saída:
- **[1] Fluxo normal:** mineradora extrai gelo de água; drone sobrevoa a cratera
  (polimorfismo de terreno). Relatórios chegam ao Centro de Comando (Singleton).
- **[2] CargaExcedidaException:** compartimento pequeno estoura → alerta tratado.
- **[3] BateriaCriticaException:** bateria a 3% para um trajeto longo → alerta.
- **[4] TerrenoInvalidoException:** rover de rodas tenta entrar em cratera → alerta.
- **[5] Recarregavel:** mineradora reconecta à base e recarrega 100%.

Destacar: **nenhuma stacktrace** — as exceções de domínio são tratadas de forma
amigável ("⚠ Alerta: ..."), provando o encapsulamento das regras de negócio.

Depois, mostrar o **menu interativo** (sem argumento `demo`): lançar uma sonda,
listar a frota, executar uma rotina.

## 5. Fechamento

> "O SAFS mostra como o DDD organiza um domínio complexo da economia espacial em
> um modelo rico, testável e extensível. Obrigado!"

Lembrar de citar os RMs na tela final.
