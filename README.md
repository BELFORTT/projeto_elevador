# Central de Comando de Elevador

**Instituicao:** IFPB - Campus Joao Pessoa  
**Curso:** Sistemas para Internet (5o periodo)  
**Disciplina:** Padroes de Projeto de Software  
**Professor:** Alex Sandro da Cunha Rego  
**Equipe 6:** Victor, Rogerio e Esdras  
**Status:** Em desenvolvimento (parte 1 concluida)

## Sobre o projeto

Simulacao de controle de um unico elevador em Java puro (sem Maven/Gradle obrigatorio, usando apenas JDK 17+ para facilitar a execucao em qualquer maquina). O foco atual cobre o nucleo da central, os modelos de dominio, os 6 padroes de projeto previstos e os testes iniciais com JUnit 5.

Para atender ao requisito de nao colocar `System.out.println()` dentro dos metodos, as classes de dominio nao fazem escrita no console. A central publica objetos `EventoElevador` para observadores registrados, e o `PainelCabina` devolve a string do quadro ASCII por callback (`Consumer<String>`), escrita apenas no `App` via `PrintWriter`.

## Requisito extra (item p)

**Retomada apos parada de emergencia ou queda de energia:** antes de interromper o elevador em caso de falha eletrica ou manutencao, a central pode tirar um retrato (`RegistroEstado`) contendo andar atual, ultimo sentido, fila de chamadas pendentes e politica de escalonamento ativa. Ao normalizar a operacao, o operador restaura o ultimo registro salvo sem perder as chamadas que aguardavam.

A estrutura do `Memento` ja esta pronta e testada; na segunda etapa vamos ligar esse mecanismo ao `EstadoEmergencia`.

## Padroes utilizados

| Padrao | Onde esta no codigo | Papel no problema |
| --- | --- | --- |
| Singleton | `core.CentralElevador` | Garante uma unica central/elevador com numero de pavimentos fixo apos inicializacao (req. a). |
| State | `state.EstadoElevador`, `EstadoParado`, `EstadoSubindo`, `EstadoDescendo` | Controla transicoes de movimento e trava a abertura da porta enquanto a cabina se desloca (reqs. d, e, f, g, h, o). Usa `AcoesInternasElevador` (implementada como classe interna privada na central) para evitar setters publicos. |
| Strategy | `strategy.EstrategiaEscalonamento`, `EscalonamentoFcfs`, `EscalonamentoSstf`, `EscalonamentoScan` | Permite trocar o algoritmo de priorizacao em tempo de execucao sem alterar `CentralElevador` (reqs. l, m, n). |
| Observer | `observer.ObservadorElevador`, `EventoElevador`, `PainelCabina` | Desacopla a exibicao do painel ASCII das regras de negocio e elimina `System.out.println` dos metodos (reqs. i, j). |
| Command | `command.ComandoElevador`, `ComandoSolicitarAndar`, `ComandoChamarPavimento`, `ComandoAbrirPorta`, `ComandoFecharPorta`, `BotoeiraCabina` | Representa cada acionamento de botao como um objeto e permite manter historico do que foi apertado (reqs. b, c, k). |
| Memento | `memento.RegistroEstado`, `CofreOperacao` | Salva e restaura o estado operacional da central para o requisito extra (req. p). |

## Estrutura das pastas

- `src/br/edu/ifpb/elevador/` - codigo-fonte separado por responsabilidade (`model`, `exception`, `core`, `state`, `strategy`, `observer`, `command`, `memento`, `io`).
- `test/br/edu/ifpb/elevador/` - testes unitarios com JUnit 5.
- `dados/cenario_base.csv` - rascunho do cenario base do enunciado.
- `docs/diagrama-classes-rascunho.md` - esboco inicial do diagrama de classes em Mermaid.
- `lib/` - `junit-platform-console-standalone-1.11.4.jar` para rodar testes localmente.
- `scripts/` - scripts `.cmd` simples para compilar, rodar e testar no Windows (sem depender de politica de execucao do PowerShell).

## O que ja foi feito e o que falta

**Concluido nesta etapa:**
- Instanciacao unica parametrizavel (`totalPavimentos` imutavel), iniciando no terreo, parado e com porta aberta.
- Validacao de chamadas internas e externas (inclui bloqueio de descida no terreo e subida no topo) e excecoes proprias.
- Regras automaticas e manuais de porta, com bloqueio de abertura em movimento.
- Algoritmos `FCFS` (16 pavimentos no cenario base) e `SSTF` (10 pavimentos no cenario base), trocaveis em execucao.
- `PainelCabina` gerando o quadro ASCII nos moldes do enunciado.
- `BotoeiraCabina` com comandos e historico de acionamentos.
- Base do `Memento` (`RegistroEstado` e `CofreOperacao`) integrada via `criarRegistroEstado` e `restaurar`.
- Testes unitarios para todo o nucleo pronto.

**Pendente para a segunda etapa:**
- [ ] Implementar `EscalonamentoScan` (existe um teste desabilitado em `EscalonamentoTest` aguardando os 12 pavimentos do PDF).
- [ ] Concluir `LeitorCenarioCsv` e criar mais arquivos CSV de cenario (ex.: starvation no SSTF, horarios de pico).
- [ ] Criar `EstadoEmergencia` e os metodos `acionarEmergencia()` / `encerrarEmergencia()` usando `CofreOperacao`.
- [ ] Criar `BotoeiraPavimento` para encapsular os botoes externos de cada andar.
- [ ] Adicionar mais observadores (ex.: painel externo de andar e resumo de metricas do trajeto).
- [ ] Montar a simulacao completa comparando FCFS, SSTF e SCAN a partir dos CSVs.
- [ ] Finalizar o diagrama de classes e preencher o mapeamento detalhado de cada requisito neste README.

## Como compilar, executar e testar

Requisitos: JDK 17 ou superior instalado no `PATH`.

### Windows (PowerShell ou CMD)

```bat
:: rodar a simulacao parcial
.\scripts\executar.cmd

:: rodar os testes JUnit 5
.\scripts\testar.cmd
```

### Direto pelo terminal (Windows / Linux / macOS)

Compilar e rodar a aplicacao:

```bash
mkdir -p bin
javac --release 17 -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin br.edu.ifpb.elevador.App
```

No VS Code, a pasta `.vscode/settings.json` ja aponta `src`, `test` e `lib/**/*.jar`, entao basta abrir a pasta com as extensoes Java instaladas e rodar pelo painel de Testes.
