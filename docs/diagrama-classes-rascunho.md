# Rascunho do Diagrama de Classes

Versao parcial referente a primeira metade do desenvolvimento. Na entrega final vamos incluir `EstadoEmergencia`, `BotoeiraPavimento`, o observador de metricas e as associacoes completas do `LeitorCenarioCsv`.

```mermaid
classDiagram
    class CentralElevador {
        <<Singleton>>
        -static CentralElevador instancia
        -int totalPavimentos
        -int pavimentoAtual
        -Porta porta
        -EstadoElevador estado
        -EstrategiaEscalonamento estrategia
        +inicializar(totalPavimentos, estrategia) CentralElevador
        +obterInstancia() CentralElevador
        +definirEstrategia(novaEstrategia)
        +registrarChamadaInterna(pavimento) boolean
        +registrarChamadaExterna(pavimento, sentido) boolean
        +processarProximoPasso() boolean
        +executarTodasChamadas() int
        +criarRegistroEstado(motivo) RegistroEstado
        +restaurar(registro)
    }

    class EstadoElevador {
        <<interface - State>>
        +getSentido() Sentido
        +abrirPorta(acoes)
        +fecharPorta(acoes)
        +executarPasso(acoes, alvo)
    }

    class EstadoParado
    class EstadoSubindo
    class EstadoDescendo
    class EstadoEmergencia {
        <<pendente>>
    }

    class EstrategiaEscalonamento {
        <<interface - Strategy>>
        +getNome() String
        +escolherProximo(contexto) Optional~AlvoDeslocamento~
    }

    class EscalonamentoFcfs
    class EscalonamentoSstf
    class EscalonamentoScan {
        <<pendente>>
    }

    class ObservadorElevador {
        <<interface - Observer>>
        +atualizar(evento)
    }

    class PainelCabina

    class ComandoElevador {
        <<interface - Command>>
        +executar()
        +descrever() String
    }

    class ComandoSolicitarAndar
    class ComandoChamarPavimento
    class ComandoAbrirPorta
    class ComandoFecharPorta
    class BotoeiraCabina

    class RegistroEstado {
        <<Memento>>
        -int pavimento
        -Sentido ultimoSentido
        -List~Chamada~ chamadasPendentes
        -EstrategiaEscalonamento estrategia
        -String motivo
    }

    class CofreOperacao {
        <<Caretaker>>
        +guardar(registro)
        +retirarUltimo() RegistroEstado
    }

    class Chamada
    class Porta

    CentralElevador --> Porta
    CentralElevador --> "*" Chamada
    CentralElevador --> EstadoElevador
    CentralElevador --> EstrategiaEscalonamento
    CentralElevador --> "*" ObservadorElevador
    CentralElevador ..> RegistroEstado

    EstadoElevador <|.. EstadoParado
    EstadoElevador <|.. EstadoSubindo
    EstadoElevador <|.. EstadoDescendo
    EstadoElevador <|.. EstadoEmergencia

    EstrategiaEscalonamento <|.. EscalonamentoFcfs
    EstrategiaEscalonamento <|.. EscalonamentoSstf
    EstrategiaEscalonamento <|.. EscalonamentoScan

    ObservadorElevador <|.. PainelCabina

    ComandoElevador <|.. ComandoSolicitarAndar
    ComandoElevador <|.. ComandoChamarPavimento
    ComandoElevador <|.. ComandoAbrirPorta
    ComandoElevador <|.. ComandoFecharPorta
    BotoeiraCabina ..> ComandoElevador
    ComandoSolicitarAndar --> CentralElevador
    ComandoChamarPavimento --> CentralElevador
    ComandoAbrirPorta --> CentralElevador
    ComandoFecharPorta --> CentralElevador

    CofreOperacao --> "*" RegistroEstado
```
