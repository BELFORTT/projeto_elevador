# Central de Comando de Elevador

Projeto desenvolvido para a disciplina de **Padrões de Projeto de Software** (5º período de Sistemas para Internet — IFPB, Campus João Pessoa), simulando o controle operacional de um único elevador com múltiplos padrões de projeto, leitura automática de cenários em CSV e seleção configurável de algoritmos de escalonamento.

## Identificação

- **Instituição:** Instituto Federal da Paraíba (IFPB) — Campus João Pessoa
- **Curso:** Tecnologia em Sistemas para Internet
- **Disciplina:** Padrões de Projeto de Software
- **Período:** 5º período
- **Professor:** Alex Sandro da Cunha Rêgo
- **Equipe 3:**
  - Victor Belfort de Aquino Bezerra
  - Esdras Romero Fonseca de Lima
  - Rogerio de Andrade Monteiro Filho

---

## Descrição da solução

O sistema modela a central de comando de um elevador que atende pavimentos numerados de `0` (térreo) até `n - 1`, quantidade fixada na instanciação e imutável após a criação. Por padrão (`new Elevador(quantidadePavimentos)`), o elevador inicia parado no térreo com a porta aberta; existe também uma sobrecarga `new Elevador(quantidadePavimentos, andarInicial)` para reproduzir cenários específicos de teste, como o cenário comparativo do enunciado (início no pavimento `5`).

### Fluxo operacional

1. `LeitorCSV` carrega a configuração (`configuracao.csv`) e as chamadas iniciais (`requisicoes.csv`), tratando linhas vazias e eventual BOM UTF-8.
2. Os acionamentos partem dos painéis (`PainelCabine`, `PainelPavimento` e `PainelSupervisao`), que conhecem apenas a interface `MediadorPaineis`.
3. `CentralDeComunicacao` recebe cada ação, cria o objeto `Comando` correspondente (`SolicitarAndarCommand`, `ChamarElevadorCommand`, `AbrirPortaCommand` ou `FecharPortaCommand`) e o executa contra o contrato `ComandoElevador`, implementado por `CentralDeComando`. Quando o comando produz efeito real na fila ou na porta, o registro é guardado no histórico e encaminhado ao `PainelSupervisao`.
4. `Elevador` valida faixa de pavimentos, sentido de chamadas externas (impedindo descer no térreo ou subir no topo), deduplicação de pendências e sincronização da `ordemChegada`. O comportamento e as transições ficam delegados ao `EstadoElevador` atual (`EstadoParado`, `EstadoSubindo` ou `EstadoDescendo`), garantindo que a porta feche antes de iniciar o movimento e impedindo abertura ou inversão direta em deslocamento.
5. `MotorDeMovimentacao` conduz a simulação **um andar por vez**, consultando o `Escalonador` criado pela `EscalonadorFactory` (substituível em execução via `setEscalonador`). Ao chegar a um destino, as requisições compatíveis são removidas da fila, as demais têm seu contador de espera incrementado e só então o elevador para e abre a porta — garantindo que o painel já receba a fila atualizada.
6. Cada mudança relevante emite um `EventoElevador` imutável para os `ObservadorElevador` registrados (`PainelMonitoramento` e `PainelSupervisao`). Nenhuma classe fora de `Main` escreve em `System.out` ou `System.err`.

### Requisito adicional — RF15 (Monitoramento e Controle Operacional)

Para atender ao requisito **p** do enunciado, foi incorporado um **Painel de Supervisão** (`PainelSupervisao`) pensado para um operador predial, coordenado junto aos painéis da cabine e dos pavimentos pelo padrão **Mediator** (`CentralDeComunicacao`):

- Acompanha em tempo real o andar atual, o estado operacional e a situação da porta (também atuando como `ObservadorElevador`).
- Consulta a lista de requisições pendentes diretamente pelo mediador.
- Recebe avisos centralizados dos comandos efetivos disparados pela cabine, pelos pavimentos e pela própria supervisão.
- Permite registrar destinos internos, chamadas externas e comandos manuais de abrir/fechar porta sem acoplamento direto com `Elevador`.

---

## Algoritmos de escalonamento

A estratégia ativa pode ser definida em `configuracao.csv` ou alterada em tempo de execução por `MotorDeMovimentacao.setEscalonador(Escalonador)`:

| Identificador | Classe | Comportamento |
|---|---|---|
| `FCFS` | `FCFSEscalonador` | Atende na ordem exata de chegada (`ordemChegada`). Simples e justo, mas sujeito a deslocamentos em zigue-zague. |
| `SSTF` | `SSTFEscalonador` | Seleciona a requisição mais próxima do andar atual, desempatando pelo sentido preferencial e depois pela ordem de chegada. |
| `SCAN` | `SCANEscalonador` | Protocolo principal no CSV. Mantém o sentido atual atendendo chamadas no caminho até alcançar o extremo do prédio (`0` ou `n - 1`), onde inverte **sem abrir a porta** caso não haja chamada lá. |
| `HIBRIDO` (`LOOK`, `SCAN_LOOK`) | `HibridoEscalonador` | Estratégia extra. Segue chamadas compatíveis com o sentido atual no estilo LOOK (sem ir ao extremo sem demanda), promove requisições que atingirem 4 ciclos de espera (`ciclosEspera >= 4`) para evitar starvation e recorre ao `SSTF` na troca de direção. |

### Resultado no cenário-base do enunciado

Cenário configurado nos arquivos CSV: **10 pavimentos (`0` a `9`)**, partida no **andar `5`** e fila `[8, 3^, 1, 7v]` (onde `^` indica chamada externa para subir e `v` para descer, adotados para evitar falha de codificação em terminais Windows).

| Algoritmo | Ordem de paradas | Trajeto resumido | Distância percorrida |
|---|---|---|---|
| **FCFS** | `[8, 3, 1, 7]` | `5 -> 8 -> 3 -> 1 -> 7` | **16 andares** |
| **SSTF** | `[7, 8, 3, 1]` | `5 -> 7 -> 8 -> 3 -> 1` | **10 andares** |
| **SCAN** | `[7, 8, 3, 1]` | `5 -> 7 -> 8 -> 9 (extremo) -> 3 -> 1` | **12 andares** |
| **HIBRIDO** | `[8, 7, 1, 3]` | `5 -> 8 -> 7 -> 1 -> 3` | **12 andares** |

---

## Padrões de projeto utilizados

O projeto aplica **6 padrões de projeto** (5 padrões GoF e `Simple Factory`), cada um isolado em seu próprio pacote dentro de `br.edu.ifpb.elevador`:

| Padrão | Pacote | Participantes no projeto | Onde e por que foi usado |
|---|---|---|---|
| **Command** | `command` | Interface `Comando`; comandos concretos `SolicitarAndarCommand`, `ChamarElevadorCommand`, `AbrirPortaCommand`, `FecharPortaCommand`; receptor `ComandoElevador` (`CentralDeComando`). | Desacopla quem solicita a operação de quem a executa, encapsula cada ação de painel como objeto com `executar()` e `descrever()` e facilita o registro de histórico no mediador. |
| **State** | `state` | Interface `EstadoElevador`; base abstrata `EstadoBase`; estados concretos `EstadoParado`, `EstadoSubindo`, `EstadoDescendo`; contexto `Elevador`. | Substitui condicionais espalhadas pelas regras de cada estado operacional e concentra as transições (fechar porta antes de partir, bloquear abertura em movimento e impedir inversão sem parada). |
| **Observer** | `observer` | Interface `ObservadorElevador`; evento imutável `EventoElevador`; observadores `PainelMonitoramento` e `PainelSupervisao`; sujeito `Elevador`. | Propaga mudanças de andar, estado, porta e fila sem acoplar o domínio à exibição no console. |
| **Strategy** | `strategy` | Interface `Escalonador`; implementações `FCFSEscalonador`, `SSTFEscalonador`, `SCANEscalonador` e `HibridoEscalonador`; contexto `MotorDeMovimentacao`. | Permite alternar a política de priorização por configuração ou em tempo de execução sem alterar o código do motor. O método default `percorreAteExtremo()` evita `instanceof`. |
| **Simple Factory** | `factory` | `EscalonadorFactory`. | Centraliza o mapeamento entre a string vinda do CSV (ou da aplicação) e a instância do escalonador, lançando `EscalonadorException` para entradas inválidas. |
| **Mediator** | `mediator` | Interface `MediadorPaineis`; mediador concreto `CentralDeComunicacao`; colegas `PainelCabine`, `PainelPavimento` e `PainelSupervisao`; contrato de saída `ComandoElevador`. | Evita comunicação direta entre os painéis (RF15), concentra o despacho dos objetos `Command` e sincroniza/notifica o painel de supervisão sobre ações relevantes. |

---

## Estrutura do projeto e catálogo de classes

Ao todo, a aplicação possui **36 tipos Java** distribuídos em **11 pacotes**, sem dependências externas:

```text
projeto_elevador
├── pom.xml
├── README.md
├── docs
│   ├── diagrama-classes.svg
│   ├── diagrama-classes.png
│   ├── diagrama-classes.puml
│   ├── diagrama-classes.md
│   └── diagrama-estados.md
└── src/main
    ├── java/br/edu/ifpb/elevador
    │   ├── app/
    │   ├── command/
    │   ├── exception/
    │   ├── factory/
    │   ├── io/
    │   ├── mediator/
    │   ├── model/
    │   ├── observer/
    │   ├── service/
    │   ├── state/
    │   └── strategy/
    └── resources/cenarios
        ├── configuracao.csv
        └── requisicoes.csv
```

| Pacote | Tipos | Responsabilidade |
|---|---|---|
| `app` | `Main` | Ponto de entrada; lê os CSVs, monta os componentes, executa os blocos de demonstração, trata exceções e imprime os quadros no console. |
| `command` | `Comando`, `SolicitarAndarCommand`, `ChamarElevadorCommand`, `AbrirPortaCommand`, `FecharPortaCommand` | Contrato e implementações das ações acionáveis sobre `ComandoElevador`. |
| `exception` | `EscalonadorException` | Exceção de domínio (`RuntimeException`) para algoritmos desconhecidos ou parâmetros/listas inválidas no escalonamento. |
| `factory` | `EscalonadorFactory` | Instancia o `Escalonador` correspondente ao nome configurado (`LIMITE_PADRAO_STARVATION = 4`). |
| `io` | `ConfiguracaoCenario`, `LeitorCSV` | Imutável com os parâmetros do cenário e leitor dos arquivos CSV em UTF-8 (com suporte a caminho customizado e remoção de BOM). |
| `mediator` | `MediadorPaineis`, `CentralDeComunicacao`, `ComandoElevador`, `PainelCabine`, `PainelPavimento`, `PainelSupervisao` | Interfaces de mediação/saída, central de despacho de comandos e os três painéis de interação do sistema. |
| `model` | `Direcao`, `Porta`, `Requisicao`, `Elevador` | Entidades principais do domínio: direções (`SUBINDO`, `DESCENDO`, `NENHUMA`), controle interno de porta, representação/envelhecimento de chamadas e núcleo do elevador. |
| `observer` | `EventoElevador`, `ObservadorElevador`, `PainelMonitoramento` | Snapshot imutável de estado (`record`), contrato de assinatura e coletor em memória dos eventos emitidos durante a viagem. |
| `service` | `CentralDeComando`, `MotorDeMovimentacao` | Adaptador/receptor que expõe `Elevador` via `ComandoElevador` e loop de movimentação passo a passo orientado pelo escalonador. |
| `state` | `EstadoElevador`, `EstadoBase`, `EstadoParado`, `EstadoSubindo`, `EstadoDescendo` | Máquina de estados do elevador com código comum reaproveitado em `EstadoBase`. |
| `strategy` | `Escalonador`, `ValidacaoEscalonador`, `FCFSEscalonador`, `SSTFEscalonador`, `SCANEscalonador`, `HibridoEscalonador` | Contrato de escalonamento, validação compartilhada (package-private) e as quatro políticas implementadas. |

---

## Diagramas UML

### Diagrama de Classes

![Diagrama de Classes da Central de Comando de Elevador](docs/diagrama-classes.svg)

- Arquivos complementares: [docs/diagrama-classes.md](docs/diagrama-classes.md) (inclui versão Mermaid), [docs/diagrama-classes.png](docs/diagrama-classes.png) (imagem pronta para documentos/slides) e [docs/diagrama-classes.puml](docs/diagrama-classes.puml) (fonte PlantUML).

### Diagrama de Estados

- Disponível em [docs/diagrama-estados.md](docs/diagrama-estados.md), detalhando as transições e restrições entre `Parado`, `Subindo` e `Descendo`.

---

## Como colocar em funcionamento

### Pré-requisitos

- **JDK 17** ou superior (`java` e `javac` disponíveis no `PATH`).
- **Maven 3.8+** (opcional — o projeto não utiliza bibliotecas externas).

### Executando com Maven

A partir da pasta `projeto_elevador`:

```bash
mvn clean package
java -jar target/central-elevador-1.0-SNAPSHOT.jar
```

### Executando apenas com o JDK (sem Maven)

**Windows (PowerShell):**

```powershell
New-Item -ItemType Directory -Force target\classes | Out-Null
$fontes = Get-ChildItem -Path src\main\java -Recurse -Filter *.java | ForEach-Object FullName
javac --release 17 -encoding UTF-8 -d target\classes $fontes
Copy-Item -Path src\main\resources\* -Destination target\classes -Recurse -Force
java -cp target\classes br.edu.ifpb.elevador.app.Main
```

**Linux / macOS:**

```bash
mkdir -p target/classes
javac --release 17 -encoding UTF-8 -d target/classes $(find src/main/java -name "*.java")
cp -r src/main/resources/* target/classes/
java -cp target/classes br.edu.ifpb.elevador.app.Main
```

### Personalizando os arquivos CSV

Os arquivos ficam em `src/main/resources/cenarios/` (delimitador `;`, codificação UTF-8). Após editar algum CSV, recompile/copie os recursos antes de rodar novamente.

`configuracao.csv`:

```csv
propriedade;valor
quantidade_pavimentos;10
andar_inicial;5
algoritmo;SCAN
```

`requisicoes.csv`:

```csv
tipo;andar;direcao
INTERNA;8;NENHUMA
EXTERNA;3;SUBINDO
INTERNA;1;NENHUMA
EXTERNA;7;DESCENDO
```

---

## Cenário de simulação e exemplo de saída

Ao executar `Main`, a simulação roda três blocos em sequência:

1. **Simulação passo a passo do CSV (`SCAN`):** registra as chamadas via `PainelCabine` e `PainelPavimento`, imprime cada mudança de estado/andar em quadros com fila pendente e porta, e ao final lista o resumo e os avisos entregues ao `PainelSupervisao`.
2. **Comparativo entre algoritmos:** executa `FCFS`, `SSTF`, `SCAN` e `HIBRIDO` sobre cópias independentes das requisições do CSV.
3. **Partida padrão no térreo (`0`), troca em execução e validações:** instancia `new Elevador(10)`, testa `pressionarFecharPorta()` e `pressionarAbrirPorta()` na cabine, registra chamadas pelo `PainelSupervisao`, alterna de `FCFS` para `SSTF` em tempo de execução e valida o bloqueio com exceções (descer no térreo, andar inexistente, algoritmo desconhecido e abrir porta subindo).

Trecho resumido da saída:

```text
Simulação CSV | Pavimentos: 0 a 9 | Início: 5 | Algoritmo: SCAN
+---------------------------------+
| Fila: 8 3^ 1 7v                 |
+---------------------------------+
| Parado   [ 5 ] | Porta: aberta  | Estado inicial
+---------------------------------+
...
+---------------------------------+
| Fila: 8 3^ 1                    |
+---------------------------------+
| Atual    [ 7 ] | Porta: aberta  | Chegada ao destino
+---------------------------------+
...
+---------------------------------+
| Fila: 3^ 1                      |
+---------------------------------+
| Atual    [ 9 ] | Porta: fechada | Inversão no extremo
+---------------------------------+
...
Paradas: [7, 8, 3, 1] | Percurso: [5, 6, 7, 8, 9, 8, 7, 6, 5, 4, 3, 2, 1] | Distância: 12 andares
Supervisão -> andar 1 | Parado | porta aberta | pendentes: 0
Comandos registrados na supervisão:
  - Cabine -> andar 8
  - Pavimento 3 -> chamada andar 3 (SUBINDO)
  - Cabine -> andar 1
  - Pavimento 7 -> chamada andar 7 (DESCENDO)

Comparativo (mesmo CSV):
  FCFS    -> paradas: [8, 3, 1, 7]   | distância: 16
  SSTF    -> paradas: [7, 8, 3, 1]   | distância: 10
  SCAN    -> paradas: [7, 8, 3, 1]   | distância: 12
  HIBRIDO -> paradas: [8, 7, 1, 3]   | distância: 12
```

---

## Atendimento aos requisitos

### Requisitos funcionais

| Req. | Como foi resolvido |
|---|---|
| **a)** | `Elevador` controla uma única cabina com `andarMinimo = 0` e `andarMaximo = quantidadePavimentos - 1` declarados `final`. `new Elevador(quantidadePavimentos)` inicia parado no térreo com a porta aberta; a sobrecarga com `andarInicial` atende à reprodução dos exemplos do enunciado. |
| **b)** | `PainelCabine.selecionarAndar(int)` permite enfileirar múltiplos destinos internos por meio do mediador e de `SolicitarAndarCommand`. |
| **c)** | Os andares vão de `0` a `n - 1`, e `PainelCabine` também expõe `pressionarAbrirPorta()` e `pressionarFecharPorta()`, disparando `AbrirPortaCommand` e `FecharPortaCommand`. |
| **d)** | `EstadoParado` representa o elevador em espera em qualquer pavimento. |
| **e)** | `Porta` nasce aberta e o motor garante porta aberta após cada parada atendida (inclusive quando a chamada é no próprio andar atual com a porta fechada manualmente). |
| **f)** | `MotorDeMovimentacao` decide subida ou descida comparando `andarAtual` com o destino escolhido pelo `Escalonador`. |
| **g)** | `EstadoParado.iniciarSubida()` e `iniciarDescida()` fecham a porta antes de transicionar o estado. `Elevador.alterarEstado`, `avancarUmAndar` e `recuarUmAndar` também validam a porta fechada. |
| **h)** | O fechamento ocorre automaticamente na partida e a abertura ocorre automaticamente na chegada ao destino (`parar(true)`). Na inversão no extremo do `SCAN` sem chamada naquele andar, é chamado `parar(false)` para manter a porta fechada. |
| **i)** | A cada passo e transição, `Elevador.notificar(String)` publica `EventoElevador` com status, andar parcial, porta e fila pendente, exibidos em `Main`. |
| **j)** | `MotorDeMovimentacao.concluirAtendimento` remove o destino da fila antes de chamar `elevador.parar(true)`, de modo que a atualização já mostra o andar atual com porta aberta e sem a requisição atendida. |
| **k)** | `PainelPavimento.pressionarSubir(int)` e `pressionarDescer(int)` registram chamadas externas via `ChamarElevadorCommand`, rejeitando descida no térreo e subida no último pavimento. |
| **l)** | `SCANEscalonador` prioriza os pavimentos no sentido atual até o extremo antes de inverter e é a estratégia padrão configurada em `configuracao.csv`. |
| **m)** | Foram implementados `FCFSEscalonador`, `SSTFEscalonador` e `SCANEscalonador` (além do `HibridoEscalonador`), reproduzindo os deslocamentos esperados para o cenário-base do enunciado. |
| **n)** | A escolha do algoritmo é feita por `EscalonadorFactory` a partir do CSV ou trocada em tempo de execução por `MotorDeMovimentacao.setEscalonador(Escalonador)`, sem modificar `CentralDeComando` nem o motor. |
| **o)** | Quando `requisicoesPendentes` esvazia, o motor redefine `direcaoAtual` para `Direcao.NENHUMA` e mantém o elevador parado no último pavimento atendido. |
| **p)** | Atendido pelo **RF15** (`PainelSupervisao` + `MediadorPaineis` / `CentralDeComunicacao`). |

### Requisitos não funcionais e de execução

| Item | Como foi resolvido |
|---|---|
| **SOLID** | Separação por pacotes e responsabilidades; contratos via interfaces (`Escalonador`, `EstadoElevador`, `Comando`, `ComandoElevador`, `MediadorPaineis`, `ObservadorElevador`); remoção de `instanceof` no motor com `Escalonador.percorreAteExtremo()`; injeção de estratégias auxiliares no construtor sobrecarregado de `HibridoEscalonador`. |
| **Encapsulamento** | `Porta` não é exposta por getter público; listas retornadas são cópias imutáveis (`List.copyOf`); `avancarUmAndar` e `recuarUmAndar` exigem estado compatível (`EstadoSubindo`/`EstadoDescendo`) e porta fechada. |
| **Tratamento de exceções** | Regras inválidas lançam `IllegalArgumentException`, `IllegalStateException` e `EscalonadorException`, todas capturadas e exibidas de forma legível em `Main`. |
| **Reuso e baixo acoplamento** | `EstadoBase` centraliza comportamentos comuns aos estados; `ValidacaoEscalonador` unifica as checagens das quatro estratégias; comandos dependem da interface `ComandoElevador` em vez de `CentralDeComando`. |
| **Mínimo de 5 padrões** | 6 padrões implementados e efetivamente exercitados na simulação (`Command`, `State`, `Observer`, `Strategy`, `Simple Factory` e `Mediator`). |
| **Sem `System.out.println()` em métodos** | Toda impressão em console está concentrada em `Main`. |
| **E1, E2 e E3** | Dados carregados automaticamente via CSV (`E1`), projeto Java 17 sem dependências externas com instruções via Maven e JDK puro (`E2`) e simulação em três blocos cobrindo os fluxos e exceções (`E3`). |
| **Entrega (a, b, c)** | Diagramas UML em `docs/`, `README.md` completo com mapeamento de requisitos e código-fonte organizado em estrutura Maven. |

---

## Responsabilidades da equipe

- **Victor Belfort de Aquino Bezerra:** ponto de entrada (`Main`), serviços (`CentralDeComando`, `MotorDeMovimentacao`), comandos (`command`), painel de supervisão, leitura de CSV e integração geral.
- **Esdras Romero Fonseca de Lima:** algoritmos de escalonamento (`strategy`), fábrica (`EscalonadorFactory`), contratos e mediação entre painéis (`mediator`).
- **Rogerio de Andrade Monteiro Filho:** entidades de domínio (`model`), máquina de estados (`state`) e mecanismo de notificação (`observer`).
