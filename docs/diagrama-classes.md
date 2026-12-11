# Diagrama de Classes

Versões disponíveis neste diretório:

- **Vetorial (recomendada para leitura e zoom):** [diagrama-classes.svg](diagrama-classes.svg)
- **Imagem (para slides, documentos ou envio em portal):** [diagrama-classes.png](diagrama-classes.png)
- **Fonte editável PlantUML:** [diagrama-classes.puml](diagrama-classes.puml)

![Diagrama de Classes da Central de Comando de Elevador](diagrama-classes.svg)

## Legenda dos pacotes com padrões de projeto

- `mediator` (azul): padrão **Mediator** — centraliza o diálogo entre `PainelCabine`, `PainelPavimento` e `PainelSupervisao` (RF15).
- `observer` (verde): padrão **Observer** — difunde snapshots imutáveis (`EventoElevador`) para `PainelMonitoramento` e `PainelSupervisao`.
- `command` (âmbar): padrão **Command** — encapsula chamadas de andar e ações de porta sobre o contrato `ComandoElevador`.
- `state` (roxo): padrão **State** — governa regras operacionais e transições entre `EstadoParado`, `EstadoSubindo` e `EstadoDescendo`.
- `strategy` (verde-água): padrão **Strategy** — encapsula `FCFSEscalonador`, `SSTFEscalonador`, `SCANEscalonador` e `HibridoEscalonador`.
- `factory` (vermelho/rosa): padrão **Simple Factory** — instancia o escalonador a partir do identificador textual da configuração.

## Versão em Mermaid

```mermaid
classDiagram
    direction LR

    namespace app {
        class Main {
            +main(args: String[]) void
        }
    }

    namespace io {
        class ConfiguracaoCenario {
            -int quantidadePavimentos
            -int andarInicial
            -String algoritmo
            +getQuantidadePavimentos() int
            +getAndarInicial() int
            +getAlgoritmo() String
        }
        class LeitorCSV {
            +lerConfiguracao() ConfiguracaoCenario
            +lerConfiguracao(caminhoRecurso: String) ConfiguracaoCenario
            +lerRequisicoes() List~Requisicao~
            +lerRequisicoes(caminhoRecurso: String) List~Requisicao~
        }
    }

    namespace mediator {
        class ComandoElevador {
            <<interface>>
            +registrarDestinoInterno(int) void
            +registrarChamadaExterna(int, Direcao) void
            +abrirPorta() void
            +fecharPorta() void
            +consultarAndarAtual() int
            +consultarEstado() String
            +isPortaAberta() boolean
            +consultarRequisicoesPendentes() List~Requisicao~
            +adicionarObservador(ObservadorElevador) void
            +removerObservador(ObservadorElevador) void
        }
        class MediadorPaineis {
            <<interface>>
            +registrarSupervisao(PainelSupervisao) void
            +enviarDestinoInterno(String, int) void
            +enviarChamadaExterna(String, int, Direcao) void
            +solicitarAberturaPorta(String) void
            +solicitarFechamentoPorta(String) void
            +consultarAndarAtual() int
            +consultarEstado() String
            +isPortaAberta() boolean
            +consultarRequisicoesPendentes() List~Requisicao~
            +consultarHistoricoComandos() List~String~
            +adicionarObservador(ObservadorElevador) void
            +removerObservador(ObservadorElevador) void
        }
        class CentralDeComunicacao {
            -ComandoElevador comandoElevador
            -List~PainelSupervisao~ supervisores
            -List~String~ historicoComandos
            -despachar(String, Comando) void
        }
        class PainelCabine {
            -MediadorPaineis mediador
            +selecionarAndar(int) void
            +pressionarAbrirPorta() void
            +pressionarFecharPorta() void
        }
        class PainelPavimento {
            -MediadorPaineis mediador
            +pressionarSubir(int) void
            +pressionarDescer(int) void
        }
        class PainelSupervisao {
            -MediadorPaineis mediador
            -List~String~ avisos
            -int andarAtual
            -String estadoAtual
            -boolean portaAberta
            +registrarDestinoInterno(int) void
            +registrarChamadaExterna(int, Direcao) void
            +abrirPorta() void
            +fecharPorta() void
            +consultarAvisos() List~String~
            +atualizar(EventoElevador) void
        }
    }

    namespace observer {
        class EventoElevador {
            <<record>>
            +int andar
            +String estado
            +boolean portaAberta
            +List~Requisicao~ fila
            +String detalhe
        }
        class ObservadorElevador {
            <<interface>>
            +atualizar(EventoElevador) void
        }
        class PainelMonitoramento {
            -List~EventoElevador~ eventos
            +atualizar(EventoElevador) void
            +getEventos() List~EventoElevador~
            +limpar() void
        }
    }

    namespace command {
        class Comando {
            <<interface>>
            +executar() void
            +descrever() String
        }
        class SolicitarAndarCommand {
            -ComandoElevador central
            -int andar
        }
        class ChamarElevadorCommand {
            -ComandoElevador central
            -int andar
            -Direcao direcao
        }
        class AbrirPortaCommand {
            -ComandoElevador central
        }
        class FecharPortaCommand {
            -ComandoElevador central
        }
    }

    namespace service {
        class CentralDeComando {
            -Elevador elevador
        }
        class MotorDeMovimentacao {
            -Elevador elevador
            -Escalonador escalonador
            -List~Integer~ percurso
            -List~Integer~ paradas
            -Direcao direcaoAtual
            +setEscalonador(Escalonador) void
            +executarSimulacao() List~Integer~
            +getPercurso() List~Integer~
            +getParadas() List~Integer~
            +getDistanciaPercorrida() int
        }
    }

    namespace model {
        class Direcao {
            <<enumeration>>
            SUBINDO
            DESCENDO
            NENHUMA
        }
        class Porta {
            -boolean aberta
            +isAberta() boolean
            +isFechada() boolean
            +abrir() void
            +fechar() void
        }
        class Requisicao {
            -int andar
            -Direcao direcaoDesejada
            -boolean origemInterna
            -long ordemChegada
            -int ciclosEspera
            +incrementarEspera() void
            +mesmaSolicitacao(Requisicao) boolean
            +etiqueta() String
        }
        class Elevador {
            -int andarMinimo
            -int andarMaximo
            -int andarAtual
            -long proximaOrdemChegada
            +Elevador(int)
            +Elevador(int, int)
            +solicitarAndar(int) void
            +chamarElevador(int, Direcao) void
            +abrirPorta() void
            +fecharPorta() void
            +iniciarSubida() void
            +iniciarDescida() void
            +mover() void
            +parar(boolean) void
            +avancarUmAndar() void
            +recuarUmAndar() void
            +alterarEstado(EstadoElevador, String) void
            +atenderRequisicoes(Requisicao, Direcao, boolean) List~Requisicao~
            +envelhecerRequisicoes() void
            +adicionarObservador(ObservadorElevador) void
            +removerObservador(ObservadorElevador) void
            +notificar(String) void
        }
    }

    namespace state {
        class EstadoElevador {
            <<interface>>
            +solicitarAndar(int) void
            +chamarElevador(int, Direcao) void
            +abrirPorta() void
            +fecharPorta() void
            +iniciarSubida() void
            +iniciarDescida() void
            +mover() void
            +parar(boolean) void
            +getDescricao() String
        }
        class EstadoBase {
            <<abstract>>
            #Elevador elevador
            #Porta porta
            #finalizarMovimento(boolean) void
        }
        class EstadoParado
        class EstadoSubindo
        class EstadoDescendo
    }

    namespace strategy {
        class Escalonador {
            <<interface>>
            +selecionarProximaRequisicao(int, Direcao, int, int, List~Requisicao~) Requisicao
            +percorreAteExtremo() boolean
            +consideraDirecaoNaParada() boolean
        }
        class ValidacaoEscalonador {
            +validar(int, int, int, List~Requisicao~) void
        }
        class FCFSEscalonador
        class SSTFEscalonador
        class SCANEscalonador
        class HibridoEscalonador {
            -int limiteEsperaStarvation
            -Escalonador escalonadorBase
            -Escalonador escalonadorProximidade
        }
    }

    namespace factory {
        class EscalonadorFactory {
            +criarEscalonador(String) Escalonador
        }
    }

    namespace exception {
        class EscalonadorException
    }

    Main ..> LeitorCSV
    Main ..> EscalonadorFactory
    Main ..> PainelCabine
    Main ..> PainelPavimento
    Main ..> PainelSupervisao
    Main ..> MotorDeMovimentacao
    LeitorCSV ..> ConfiguracaoCenario
    LeitorCSV ..> Requisicao

    CentralDeComunicacao ..|> MediadorPaineis
    CentralDeComunicacao --> ComandoElevador : 1
    CentralDeComunicacao o-- PainelSupervisao : 0..*
    CentralDeComunicacao ..> Comando
    PainelCabine --> MediadorPaineis : 1
    PainelPavimento --> MediadorPaineis : 1
    PainelSupervisao --> MediadorPaineis : 1
    PainelSupervisao ..|> ObservadorElevador
    PainelMonitoramento ..|> ObservadorElevador
    PainelMonitoramento o-- EventoElevador : 0..*
    ObservadorElevador ..> EventoElevador

    SolicitarAndarCommand ..|> Comando
    ChamarElevadorCommand ..|> Comando
    AbrirPortaCommand ..|> Comando
    FecharPortaCommand ..|> Comando
    SolicitarAndarCommand --> ComandoElevador : 1
    ChamarElevadorCommand --> ComandoElevador : 1
    AbrirPortaCommand --> ComandoElevador : 1
    FecharPortaCommand --> ComandoElevador : 1

    CentralDeComando ..|> ComandoElevador
    CentralDeComando --> Elevador : 1
    MotorDeMovimentacao --> Elevador : 1
    MotorDeMovimentacao --> Escalonador : 1

    Elevador *-- Porta : 1
    Elevador o-- Requisicao : 0..*
    Elevador --> EstadoElevador : 1
    Elevador o-- ObservadorElevador : 0..*
    Elevador ..> EventoElevador
    Requisicao --> Direcao : 1

    EstadoBase ..|> EstadoElevador
    EstadoBase --> Elevador : 1
    EstadoBase --> Porta : 1
    EstadoParado --|> EstadoBase
    EstadoSubindo --|> EstadoBase
    EstadoDescendo --|> EstadoBase

    FCFSEscalonador ..|> Escalonador
    SSTFEscalonador ..|> Escalonador
    SCANEscalonador ..|> Escalonador
    HibridoEscalonador ..|> Escalonador
    HibridoEscalonador --> Escalonador : 2
    FCFSEscalonador ..> ValidacaoEscalonador
    SSTFEscalonador ..> ValidacaoEscalonador
    SCANEscalonador ..> ValidacaoEscalonador
    HibridoEscalonador ..> ValidacaoEscalonador
    ValidacaoEscalonador ..> EscalonadorException

    EscalonadorFactory ..> Escalonador
    EscalonadorFactory ..> EscalonadorException
```
