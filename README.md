# Central de Comando de Elevador

## 1. Identificação do Projeto

**Instituição:** Instituto Federal da Paraíba (IFPB)  
**Curso:** Sistemas para Internet  
**Disciplina:** Padrões de Projeto de Software  
**Período:** 5º período  
**Professor:** Alex Sandro da Cunha Rêgo

### Integrantes

- Victor Belfort de Aquino Bezerra
- Esdras Romero Fonseca de Lima
- Rogerio de Andrade Monteiro Filho

---

## 2. Sobre o Projeto

O **Central de Comando de Elevador** é um sistema desenvolvido em Java que simula o funcionamento e o gerenciamento de um elevador em um edifício com quantidade configurável de pavimentos.

O sistema permite registrar solicitações de atendimento realizadas tanto pelos passageiros no interior da cabine quanto pelos usuários nos pavimentos. A partir dessas solicitações, o elevador determina sua movimentação e o atendimento dos destinos conforme um algoritmo de escalonamento selecionado.

O projeto contempla diferentes estratégias de atendimento, permitindo comparar seus comportamentos e resultados durante a simulação. Também disponibiliza mecanismos de acompanhamento do estado do elevador, gerenciamento das portas e comunicação entre os painéis de interação.

O desenvolvimento tem como foco a aplicação prática de padrões de projeto, princípios SOLID, encapsulamento, baixo acoplamento e organização do código, buscando construir uma solução modular, reutilizável e de fácil manutenção.

### 2.1 Objetivo

Desenvolver uma aplicação capaz de simular o funcionamento de um elevador e gerenciar suas solicitações de atendimento, aplicando padrões de projeto para organizar as responsabilidades e facilitar a evolução do sistema.

---

## 3. Requisitos do Sistema

### 3.1 Requisitos Funcionais

O sistema deverá:

- Permitir configurar a quantidade de pavimentos do edifício durante a inicialização.
- Inicializar o elevador parado no térreo, com a porta aberta.
- Permitir que passageiros solicitem andares por meio do painel interno da cabine.
- Permitir que usuários realizem chamadas externas por meio dos botões de subir e descer nos pavimentos.
- Permitir abrir e fechar manualmente a porta do elevador quando as condições de operação permitirem.
- Controlar a movimentação do elevador entre os pavimentos, atualizando seu andar progressivamente.
- Fechar automaticamente a porta antes do início de um deslocamento.
- Abrir automaticamente a porta ao chegar a um destino.
- Exibir o estado atual do elevador, indicando se está parado, subindo ou descendo.
- Exibir as solicitações pendentes de atendimento.
- Permitir selecionar entre os algoritmos de escalonamento FCFS, SSTF e SCAN.
- Atender às solicitações conforme o algoritmo de escalonamento selecionado.
- Permanecer parado no último pavimento atendido quando não houver solicitações pendentes.
- Carregar automaticamente um cenário de simulação a partir de um arquivo CSV.

### 3.2 Requisitos Não Funcionais

O sistema deverá:

- Aplicar princípios SOLID durante sua implementação.
- Utilizar pelo menos cinco padrões de projeto.
- Manter baixo acoplamento e alta coesão entre os componentes.
- Utilizar encapsulamento para proteger os dados e controlar o acesso às funcionalidades.
- Implementar tratamento adequado de exceções.
- Favorecer a reutilização e a manutenibilidade do código.
- Apresentar mensagens e informações de execução de maneira organizada.
- Permitir que a aplicação seja executada em outro computador com os pré-requisitos documentados.
- Disponibilizar uma simulação funcional e organizada para demonstração.

### 3.3 Requisito Funcional Adicional — RF15

**RF15 — Monitoramento e Controle Operacional**

O sistema deverá disponibilizar um Painel de Supervisão que permita ao operador acompanhar o estado atual do elevador e registrar solicitações de atendimento.

A comunicação entre o Painel de Supervisão, o Painel da Cabine e os Painéis dos Pavimentos deverá ser centralizada por meio de uma Central de Comunicação.

O Painel de Supervisão deverá permitir:

- Visualizar o andar atual do elevador.
- Acompanhar seu estado operacional.
- Consultar as solicitações pendentes.
- Registrar novas solicitações de atendimento.

A comunicação entre os painéis deverá ser coordenada por uma Central de Comunicação, reduzindo o acoplamento direto entre eles.

---

## 4. Arquitetura e Organização do Sistema

O sistema será organizado em pacotes que separam as responsabilidades de cada parte da aplicação. Essa organização busca facilitar a manutenção, a compreensão do código e a integração entre os componentes.

### 4.1 Estrutura de Pacotes

```text
br.edu.ifpb.elevador
│
├── app
│   └── Inicialização e configuração da aplicação
│
├── model
│   └── Entidades e elementos principais do domínio
│
├── state
│   └── Estados e transições de comportamento do elevador
│
├── strategy
│   └── Algoritmos de escalonamento das solicitações
│
├── factory
│   └── Criação do algoritmo de escalonamento selecionado
│
├── command
│   └── Encapsulamento das ações solicitadas pelos painéis
│
├── observer
│   └── Notificação dos componentes interessados nas mudanças do elevador
│
├── mediator
│   └── Coordenação da comunicação entre os painéis
│
├── service
│   └── Coordenação das operações e regras de aplicação
│
├── io
│   └── Leitura dos dados de entrada, incluindo arquivos CSV
│
└── exception
    └── Exceções específicas da aplicação
```

### 4.2 Responsabilidades dos principais componentes

- **app:** inicialização e configuração da aplicação.
- **model:** representação dos elementos do domínio, como elevador, requisições e porta.
- **state:** gerenciamento dos estados operacionais e das transições do elevador.
- **strategy:** implementação dos diferentes algoritmos de escalonamento.
- **factory:** criação do algoritmo de escalonamento escolhido.
- **command:** representação das ações solicitadas pelos controles do sistema.
- **observer:** acompanhamento e notificação das alterações no estado do elevador.
- **mediator:** coordenação da comunicação entre os diferentes painéis.
- **service:** coordenação das operações da aplicação.
- **io:** leitura e carregamento dos dados de entrada.
- **exception:** tratamento de situações excepcionais específicas do sistema.

---

## 5. Padrões de Projeto Utilizados

O projeto utilizará seis padrões de projeto, cada um responsável por solucionar um problema específico da arquitetura.

### 5.1 Command

**Objetivo:** encapsular solicitações como objetos, separando quem solicita uma ação de quem executa sua lógica.

**Aplicação no projeto:** as ações realizadas pelos controles do elevador serão representadas por objetos de comando.

Exemplos de comandos:

- Solicitar um andar pela cabine.
- Chamar o elevador a partir de um pavimento.
- Abrir a porta.
- Fechar a porta.

**Benefício:** reduz o acoplamento entre os painéis de interação e a lógica responsável pela execução das operações.

### 5.2 State

**Objetivo:** permitir que um objeto altere seu comportamento conforme seu estado interno.

**Aplicação no projeto:** o elevador terá estados que representam suas condições operacionais:

- Parado.
- Subindo.
- Descendo.

Cada estado será responsável pelos comportamentos e pelas transições correspondentes à sua condição.

**Benefício:** evita concentrar todas as regras de movimentação em estruturas condicionais extensas e facilita a manutenção dos comportamentos.

### 5.3 Observer

**Objetivo:** estabelecer uma relação de dependência na qual objetos interessados recebem notificações quando ocorre uma alteração em outro objeto.

**Aplicação no projeto:** os componentes responsáveis por exibir informações acompanharão as alterações do elevador, recebendo notificações sobre mudanças relevantes.

**Benefício:** permite atualizar as informações apresentadas sem acoplar diretamente o elevador a cada componente interessado.

### 5.4 Strategy

**Objetivo:** definir uma família de algoritmos, encapsulando cada um deles e permitindo sua substituição.

**Aplicação no projeto:** o sistema disponibilizará três algoritmos de escalonamento:

- **FCFS (First Come, First Served):** atende às solicitações na ordem de chegada.
- **SSTF (Shortest Seek Time First):** prioriza a solicitação mais próxima da posição atual do elevador.
- **SCAN:** atende às solicitações conforme a direção de deslocamento, alcançando o extremo do percurso antes de inverter a direção.

**Benefício:** permite alterar o algoritmo de atendimento sem modificar a estrutura principal do elevador.

### 5.5 Simple Factory

**Objetivo:** centralizar a criação de objetos, evitando que diferentes partes da aplicação precisem conhecer diretamente os detalhes de instanciação.

**Aplicação no projeto:** uma fábrica será responsável por criar o algoritmo de escalonamento correspondente à opção selecionada pelo usuário.

**Benefício:** concentra a lógica de criação dos algoritmos e facilita a inclusão de novas estratégias.

### 5.6 Mediator

**Objetivo:** centralizar a comunicação entre diferentes objetos, evitando que eles precisem conhecer diretamente uns aos outros.

**Aplicação no projeto:** uma Central de Comunicação coordenará a interação entre o Painel da Cabine, os Painéis dos Pavimentos e o Painel de Supervisão.

**Benefício:** reduz o acoplamento entre os painéis e organiza a comunicação entre os componentes do sistema.

---

## 6. Documentação UML

A documentação UML apresentará a estrutura do sistema e o comportamento dos principais componentes.

Serão elaborados os seguintes diagramas:

### 6.1 Diagrama de Classes

Representará as principais classes, interfaces, atributos, métodos e relacionamentos do sistema, identificando a participação de cada padrão de projeto.

### 6.2 Diagrama de Estados

Representará o ciclo de vida operacional do elevador por meio do padrão State, apresentando:

- Estado inicial.
- Estado Parado.
- Estado Subindo.
- Estado Descendo.
- Eventos e condições que provocam as transições entre estados.

Os diagramas serão atualizados conforme a implementação evoluir, garantindo correspondência entre a documentação e o código desenvolvido.

---

## 7. Tecnologias Utilizadas

- **Java:** linguagem de programação utilizada no desenvolvimento.
- **Maven:** ferramenta de gerenciamento de dependências e construção do projeto.

---

## 8. Como Executar

*Esta seção será completada após a integração e validação da aplicação.*

Serão documentados:

- Pré-requisitos para execução.
- Como obter o código-fonte.
- Como compilar o projeto.
- Como executar a aplicação.
- Como carregar o cenário de demonstração por meio do arquivo CSV.

---

## 9. Cenário de Demonstração

*Esta seção será completada após a implementação dos algoritmos e a validação dos resultados.*

Será apresentado um cenário de referência para demonstrar o funcionamento do elevador e comparar os resultados dos algoritmos FCFS, SSTF e SCAN.

---

## 10. Atendimento aos Requisitos

*Esta seção será completada após a implementação.*

Será apresentada a relação entre os requisitos funcionais e não funcionais e os componentes responsáveis por atendê-los, incluindo a explicação de como cada requisito foi implementado.

---

## 11. Equipe e Responsabilidades

As responsabilidades foram distribuídas entre os integrantes de acordo com os módulos da arquitetura e os padrões de projeto envolvidos.

- **Victor Belfort de Aquino Bezerra:** aplicação, serviços, comandos, leitura de arquivos CSV e integração dos componentes.
- **Esdras Romero Fonseca de Lima:** algoritmos de escalonamento, fábrica de algoritmos, comunicação entre painéis e Mediator.
- **Rogerio de Andrade Monteiro Filho:** entidades do domínio, estados do elevador e mecanismos de notificação Observer.