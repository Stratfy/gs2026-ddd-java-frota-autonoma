# SAFS — Surface Autonomous Fleet System

**Disciplina:** Domain-Driven Design (Java) — "Indústria Espacial & Sistemas Autônomos"
**Evento:** FIAP Global Solution 2026 — Tema macro: **Economia Espacial**
**Grupo:** Stratfy — Turma 2ESPH (Engenharia de Software)

Sistema de domínio rico, em Java, que coordena uma **frota autônoma de sondas**
(rovers mineradores e drones exploradores) operando em uma **base lunar/marciana**.
O projeto aplica Domain-Driven Design (camadas + linguagem ubíqua + value objects)
e três padrões de projeto clássicos: **Factory Method**, **Singleton** e
**Template Method**.

> Observação: este entregável **não** utiliza o dataset de incêndios florestais do
> grupo. Ele atende ao recorte da disciplina de DDD ("Indústria Espacial &
> Sistemas Autônomos"), conectando-se ao tema macro de Economia Espacial.

---

## Integrantes do grupo

| Nome | RM |
|------|----|
| Anthony Sforzin | RM562096 |
| Luigi Mendes Cabrini | RM563552 |
| Rogério Cruz Arroyo | RM563517 |
| Bruno Koeke | RM561309 |

---

## Visão — Economia Espacial

A nova economia espacial depende de operar **longe da Terra com pouca intervenção
humana em tempo real**. Três conceitos fundamentam este projeto:

- **ISRU (In-Situ Resource Utilization):** extrair e processar recursos no próprio
  local (gelo de água para combustível e suporte de vida, regolito para impressão
  3D de estruturas, minério de ferro para manufatura). É o que torna bases
  lunares/marcianas economicamente viáveis.
- **Mineração espacial:** a frota de sondas mineradoras representa o braço
  produtivo dessa economia, transformando recursos brutos em valor.
- **Delay de comunicação interplanetário:** o atraso de sinal (minutos a dezenas
  de minutos) inviabiliza o controle remoto em tempo real. As sondas precisam de
  **autonomia**: por isso o coração do modelo é uma **rotina autônoma**
  (Template Method) que cada sonda executa localmente, reportando depois ao
  **Centro de Comando** (Singleton) — exatamente como telemetria assíncrona
  atravessaria o link de comunicação.

O SAFS modela esse mundo como um **domínio rico**: as regras de negócio (consumo
de energia por terreno, limites de carga, terrenos intransitáveis) vivem dentro
das entidades e value objects, não espalhadas em código de aplicação.

---

## Arquitetura em camadas

O projeto segue uma arquitetura em camadas com o **domínio no centro** e
dependências apontando para dentro (a infraestrutura e a apresentação dependem do
domínio; o domínio não depende de ninguém).

```
br.com.fiap.space
├── presentation     → Main (menu interativo via Scanner — Comandante de Missão)
├── application       → MissaoService (orquestra os casos de uso)
├── domain            → NÚCLEO do negócio
│   ├── model         → Sonda (abstrata), SondaMineradora, SondaExploradora,
│   │                   CentroDeComando (Singleton), RelatorioMissao, Recarregavel
│   ├── vo            → Coordenada, NivelEnergia, CompartimentoCarga (imutáveis),
│   │                   Recurso, Terreno (enums-VO)
│   ├── factory       → SondaFactory (Factory Method), TipoSonda
│   ├── repository    → SondaRepository (interface/porta)
│   └── exception     → DomainException + BateriaCritica/CargaExcedida/TerrenoInvalido
└── infrastructure    → SondaRepositoryEmMemoria (implementação do repositório)
```

| Camada | Responsabilidade | Depende de |
|--------|------------------|------------|
| `presentation` | Interação com o Comandante (menu Scanner, DEMO) | application, domain |
| `application` | Orquestrar casos de uso (`MissaoService`) | domain |
| `domain` | Regras de negócio (entidades, VOs, padrões, exceções, portas) | — |
| `infrastructure` | Detalhes técnicos (repositório em memória) | domain |

---

## Padrões de projeto aplicados

| Padrão | Onde | Por quê |
|--------|------|---------|
| **Factory Method** | `domain.factory.SondaFactory.criarSonda(tipo, ...)` | Centraliza a criação e decide a subclasse concreta (`MINERACAO → SondaMineradora`, `EXPLORACAO → SondaExploradora`), desacoplando a apresentação das classes concretas. |
| **Singleton** | `domain.model.CentroDeComando.getInstancia()` | Há **um** centro de comando por missão. Mantém o registro de sondas ativas e recebe todos os relatórios. Implementado com *initialization-on-demand holder* (thread-safe e lazy). |
| **Template Method** | `domain.model.Sonda.executarRotinaAutonoma()` (`final`) | Define o esqueleto invariável da rotina autônoma; o passo variável `realizarAcaoLocal()` é um *hook* abstrato polimórfico. |

### O esqueleto do Template Method

```
executarRotinaAutonoma(destino, terreno):
  1) validarStatus()                 // diagnóstico (bateria / hook adicional)
  2) mover(destino, terreno)         // desloca, consumindo energia por terreno
  3) realizarAcaoLocal()             // HOOK polimórfico (minerar / explorar)
  4) CentroDeComando.receberRelatorio(...)   // envia telemetria ao Singleton
```

`SondaMineradora.realizarAcaoLocal()` extrai um recurso (e pode lançar
`CargaExcedidaException`); `SondaExploradora.realizarAcaoLocal()` mapeia/fotografa
o raio do sensor.

---

## Diagrama de classes (domínio)

Versão PlantUML completa em [`docs/diagrama_classes.puml`](docs/diagrama_classes.puml).
Equivalente em Mermaid abaixo:

```mermaid
classDiagram
    class Sonda {
        <<abstract / Entity>>
        -String id
        -NivelEnergia bateria
        -Coordenada posicaoAtual
        +executarRotinaAutonoma(destino, terreno) RelatorioMissao
        #validarStatus() void
        +mover(destino, terreno) void
        #validarTerreno(terreno) void
        +realizarAcaoLocal()* String
        +getTipoSonda()* String
    }
    class SondaMineradora {
        -CompartimentoCarga compartimento
        -Recurso recursoAlvo
        +realizarAcaoLocal() String
        +conectarBase() void
    }
    class SondaExploradora {
        -double alcanceSensor
        -int fotosCapturadas
        +realizarAcaoLocal() String
    }
    class Recarregavel {
        <<interface>>
        +conectarBase() void
    }
    class CentroDeComando {
        <<Singleton>>
        +getInstancia() CentroDeComando
        +registrarSonda(id, sonda) void
        +receberRelatorio(relatorio) void
    }
    class RelatorioMissao {
        <<Value Object>>
        -String idSonda
        -Coordenada posicaoFinal
        -NivelEnergia energiaRestante
    }
    class Coordenada {
        <<Value Object (imutável)>>
        -int eixoX
        -int eixoY
    }
    class NivelEnergia {
        <<Value Object (imutável)>>
        -double capacidadeAtual
        -double capacidadeMaxima
        +consumir(qtd) NivelEnergia
    }
    class CompartimentoCarga {
        <<Value Object (imutável)>>
        -double volumeOcupado
        -double volumeMaximo
        +adicionar(recurso, unidades) CompartimentoCarga
    }
    class Recurso {
        <<enum / VO>>
        GELO_AGUA
        REGOLITO
        MINERIO_FERRO
        HELIO_3
    }
    class Terreno {
        <<enum / VO>>
        PLANICIE
        SOLO_ROCHOSO
        DUNA_REGOLITO
        CRATERA
    }
    class SondaFactory {
        <<Factory Method>>
        +criarSonda(tipo, id) Sonda$
    }
    class TipoSonda {
        <<enum>>
        MINERACAO
        EXPLORACAO
    }
    class SondaRepository {
        <<interface>>
        +salvar(sonda) void
        +buscarPorId(id) Optional~Sonda~
        +listarTodas() List~Sonda~
    }
    class DomainException {
        <<RuntimeException>>
    }
    class BateriaCriticaException
    class CargaExcedidaException
    class TerrenoInvalidoException

    Sonda <|-- SondaMineradora
    Sonda <|-- SondaExploradora
    Recarregavel <|.. SondaMineradora
    Sonda *-- NivelEnergia
    Sonda *-- Coordenada
    SondaMineradora *-- CompartimentoCarga
    SondaMineradora --> Recurso
    CentroDeComando o-- RelatorioMissao
    Sonda ..> CentroDeComando : envia relatório
    SondaFactory ..> TipoSonda
    SondaFactory ..> SondaMineradora : cria
    SondaFactory ..> SondaExploradora : cria
    SondaRepository ..> Sonda
    DomainException <|-- BateriaCriticaException
    DomainException <|-- CargaExcedidaException
    DomainException <|-- TerrenoInvalidoException
    NivelEnergia ..> BateriaCriticaException : lança
    CompartimentoCarga ..> CargaExcedidaException : lança
    SondaMineradora ..> TerrenoInvalidoException : lança
```

---

## Como compilar e rodar

Requisitos: **JDK 17+** (testado com `javac 21`). Pacote raiz: `br.com.fiap.space`.

### Opção A — `javac` (sem Maven)

Linux / macOS / Git Bash:

```bash
# 1) compilar todas as classes para out/
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")

# 2a) rodar o menu interativo (Comandante de Missão)
java -Dfile.encoding=UTF-8 -cp out br.com.fiap.space.presentation.Main

# 2b) rodar apenas a DEMO automática (não-interativa, prova as exceções)
java -Dfile.encoding=UTF-8 -cp out br.com.fiap.space.presentation.Main demo
```

Windows (PowerShell):

```powershell
# 1) compilar
$arquivos = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object FullName
javac -encoding UTF-8 -d out $arquivos

# 2) rodar a DEMO (use UTF-8 no console para os acentos)
chcp 65001
java -Dfile.encoding=UTF-8 -cp out br.com.fiap.space.presentation.Main demo
```

### Opção B — Maven (`pom.xml` incluso)

```bash
mvn -q compile                 # compila
mvn -q exec:java               # roda o menu interativo
mvn -q exec:java -Dexec.args=demo   # roda a DEMO automática
mvn -q package                 # gera target/safs.jar executável
java -jar target/safs.jar demo
```

### Menu interativo (Comandante de Missão)

```
 1) Lançar/cadastrar nova Sonda (Factory)
 2) Listar sondas e status (bateria, posição, carga)
 3) Atribuir coordenada e executar rotina autônoma
 4) DEMO automática (provoca exceções de domínio)
 5) Consultar telemetria do Centro de Comando
 0) Sair
```

A opção **4** (ou o argumento `demo`) executa um roteiro que **provoca
intencionalmente** as três exceções de domínio (carga cheia, sem bateria, cratera)
e mostra o tratamento amigável (`⚠ Alerta: ...`) **sem stacktrace**, provando o
encapsulamento das regras de negócio.

---

## Regras de domínio (resumo)

- **`Sonda`** (abstrata, entidade): `id` único e não-vazio; `mover()` consome
  energia proporcional à distância (Manhattan) × multiplicador do terreno;
  `realizarAcaoLocal()` abstrato (polimórfico); `executarRotinaAutonoma()` é o
  Template Method.
- **`SondaMineradora`**: tem `CompartimentoCarga`; extrai recurso e lança
  `CargaExcedidaException` quando o compartimento estoura; implementa
  `Recarregavel`; como rover de rodas, rejeita `CRATERA`
  (`TerrenoInvalidoException`).
- **`SondaExploradora`**: tem `alcanceSensor > 0`; mapeia/fotografa o raio;
  sobrevoa qualquer terreno.
- **Value Objects imutáveis**: `Coordenada` (rejeita negativos/fora da malha;
  novo objeto a cada movimento), `NivelEnergia` (0 ≤ atual ≤ máx;
  `BateriaCriticaException` em consumo além do disponível), `CompartimentoCarga`
  (0 ≤ ocupado ≤ máx; adições geram nova instância).
- **`Recurso`** (nome + pesoPorUnidade > 0) e **`Terreno`** (tipoSolo +
  multiplicadorConsumo > 0: `PLANICIE` 1.0, `SOLO_ROCHOSO` 1.5,
  `DUNA_REGOLITO` 1.8, `CRATERA` 2.0).

---

## Linguagem ubíqua (glossário)

| Termo | Significado no domínio |
|-------|------------------------|
| **Sonda** | Veículo autônomo (entidade com identidade `SND-xxx`) que se desloca e age na superfície. |
| **Sonda Mineradora** | Rover de solo que extrai recursos (ISRU) e os armazena no compartimento de carga. |
| **Sonda Exploradora** | Drone que mapeia e fotografa a superfície no raio do seu sensor. |
| **Comandante de Missão** | Usuário/operador que comanda a frota pelo console (camada de apresentação). |
| **Centro de Comando** | Entidade única (Singleton) que registra as sondas ativas e recebe os relatórios. |
| **Rotina Autônoma** | Sequência padrão que a sonda executa sozinha (Template Method): validar → mover → agir → reportar. |
| **Relatório de Missão** | Pacote de telemetria (VO) enviado ao Centro de Comando ao fim da rotina. |
| **Coordenada** | Posição `(x, y)` na malha (grid) topográfica da base. VO imutável. |
| **Nível de Energia** | Estado da bateria da sonda (atual/máxima). VO imutável. |
| **Compartimento de Carga** | Espaço de armazenamento de recursos da mineradora. VO imutável. |
| **Recurso** | Insumo extraível (gelo de água, regolito, minério, hélio-3) — base da economia ISRU. |
| **Terreno** | Tipo de solo com multiplicador de consumo energético; pode ser intransitável por rodas. |
| **Bateria Crítica** | Condição em que a energia disponível não cobre a operação solicitada. |
| **Carga Excedida** | Condição em que o compartimento não comporta mais recurso. |
| **Terreno Inválido** | Terreno incompatível com a locomoção da sonda (ex.: rover em cratera). |
| **ISRU** | In-Situ Resource Utilization: usar recursos do próprio local em vez de trazê-los da Terra. |

---

## Estrutura de arquivos

```
ddd-java/
├── pom.xml
├── README.md
├── docs/
│   ├── diagrama_classes.puml
│   └── roteiro_video.md
└── src/main/java/br/com/fiap/space/
    ├── presentation/Main.java
    ├── application/MissaoService.java
    ├── domain/
    │   ├── model/   (Sonda, SondaMineradora, SondaExploradora, CentroDeComando,
    │   │             RelatorioMissao, Recarregavel)
    │   ├── vo/      (Coordenada, NivelEnergia, CompartimentoCarga, Recurso, Terreno)
    │   ├── factory/ (SondaFactory, TipoSonda)
    │   ├── repository/ (SondaRepository)
    │   └── exception/  (DomainException, BateriaCriticaException,
    │                    CargaExcedidaException, TerrenoInvalidoException)
    └── infrastructure/SondaRepositoryEmMemoria.java
```
