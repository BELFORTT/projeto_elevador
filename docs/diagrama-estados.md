# Diagrama de Estados do Elevador

Ciclo de vida controlado pelo pacote `br.edu.ifpb.elevador.state` (`EstadoParado`, `EstadoSubindo` e `EstadoDescendo`).

```mermaid
stateDiagram-v2
    [*] --> Parado : inicialização (térreo, porta aberta)

    Parado --> Parado : abrirPorta() / fecharPorta()
    Parado --> Subindo : iniciarSubida() [fecha porta antes]
    Parado --> Descendo : iniciarDescida() [fecha porta antes]

    Subindo --> Subindo : mover() [andarAtual + 1]
    Subindo --> Parado : parar(true) [chegada, abre porta]
    Subindo --> Parado : parar(false) [inversão no extremo, porta fechada]

    Descendo --> Descendo : mover() [andarAtual - 1]
    Descendo --> Parado : parar(true) [chegada, abre porta]
    Descendo --> Parado : parar(false) [inversão no extremo, porta fechada]
```

Tentativas de chamar `abrirPorta()` em `Subindo` ou `Descendo`, ou inverter direção sem passar por `Parado`, lançam `IllegalStateException`.
