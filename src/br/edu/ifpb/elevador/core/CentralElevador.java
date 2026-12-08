package br.edu.ifpb.elevador.core;

import br.edu.ifpb.elevador.exception.CentralException;
import br.edu.ifpb.elevador.exception.PavimentoInvalidoException;
import br.edu.ifpb.elevador.memento.RegistroEstado;
import br.edu.ifpb.elevador.model.Chamada;
import br.edu.ifpb.elevador.model.Porta;
import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.observer.EventoElevador;
import br.edu.ifpb.elevador.observer.ObservadorElevador;
import br.edu.ifpb.elevador.observer.TipoEvento;
import br.edu.ifpb.elevador.state.AcoesInternasElevador;
import br.edu.ifpb.elevador.state.EstadoElevador;
import br.edu.ifpb.elevador.state.EstadoParado;
import br.edu.ifpb.elevador.strategy.AlvoDeslocamento;
import br.edu.ifpb.elevador.strategy.ContextoRota;
import br.edu.ifpb.elevador.strategy.EstrategiaEscalonamento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class CentralElevador {

    private static CentralElevador instancia;

    private final int totalPavimentos;
    private final Porta porta;
    private final List<Chamada> chamadasPendentes = new ArrayList<>();
    private final List<ObservadorElevador> observadores = new ArrayList<>();
    private final List<Integer> paradasRealizadas = new ArrayList<>();
    private final AcoesInternasElevador acoesInternas = new ControleInterno();

    private int pavimentoAtual;
    private EstadoElevador estado;
    private Sentido ultimoSentido;
    private EstrategiaEscalonamento estrategia;
    private int pavimentosPercorridos;

    private CentralElevador(int totalPavimentos, EstrategiaEscalonamento estrategiaInicial) {
        this.totalPavimentos = totalPavimentos;
        this.pavimentoAtual = 0;
        this.porta = new Porta(true);
        this.estado = new EstadoParado();
        this.ultimoSentido = Sentido.PARADO;
        this.estrategia = estrategiaInicial;
        this.pavimentosPercorridos = 0;
    }

    public static synchronized CentralElevador inicializar(
            int totalPavimentos,
            EstrategiaEscalonamento estrategiaInicial) {
        if (instancia != null) {
            throw new CentralException("A central ja foi inicializada e a quantidade de pavimentos nao pode mudar.");
        }
        if (totalPavimentos < 2) {
            throw new CentralException("O elevador precisa atender ao menos 2 pavimentos (terreo e 1o andar).");
        }
        if (estrategiaInicial == null) {
            throw new CentralException("Informe uma estrategia de escalonamento inicial.");
        }
        instancia = new CentralElevador(totalPavimentos, estrategiaInicial);
        return instancia;
    }

    public static synchronized CentralElevador obterInstancia() {
        if (instancia == null) {
            throw new CentralException("A central ainda nao foi inicializada.");
        }
        return instancia;
    }

    public static synchronized boolean estaInicializada() {
        return instancia != null;
    }

    // usado para isolar cenarios de simulacao e testes unitarios
    public static synchronized void reiniciar() {
        instancia = null;
    }

    public void adicionarObservador(ObservadorElevador observador) {
        if (observador == null) {
            throw new CentralException("Observador nao pode ser nulo.");
        }
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void removerObservador(ObservadorElevador observador) {
        observadores.remove(observador);
    }

    public void notificarEstadoAtual() {
        notificar(TipoEvento.INICIALIZADO, "Central pronta no pavimento " + pavimentoAtual);
    }

    public void definirEstrategia(EstrategiaEscalonamento novaEstrategia) {
        if (novaEstrategia == null) {
            throw new CentralException("A estrategia de escalonamento nao pode ser nula.");
        }
        this.estrategia = novaEstrategia;
        notificar(TipoEvento.ESTRATEGIA_ALTERADA, "Estrategia ativa: " + novaEstrategia.getNome());
    }

    public boolean registrarChamadaInterna(int pavimento) {
        Chamada chamada = Chamada.interna(pavimento, getUltimoPavimento());
        return enfileirarChamada(chamada);
    }

    public boolean registrarChamadaExterna(int pavimento, Sentido sentido) {
        Chamada chamada = Chamada.externa(pavimento, sentido, getUltimoPavimento());
        return enfileirarChamada(chamada);
    }

    private boolean enfileirarChamada(Chamada chamada) {
        if (estado.getSentido() == Sentido.PARADO && chamada.getPavimento() == pavimentoAtual) {
            abrirPorta();
            return false;
        }
        if (chamadasPendentes.contains(chamada)) {
            return false;
        }
        chamadasPendentes.add(chamada);
        notificar(TipoEvento.CHAMADA_REGISTRADA, "Nova chamada: " + chamada.formatarCurto());
        return true;
    }

    public void abrirPorta() {
        estado.abrirPorta(acoesInternas);
    }

    public void fecharPorta() {
        estado.fecharPorta(acoesInternas);
    }

    public boolean processarProximoPasso() {
        if (chamadasPendentes.isEmpty()) {
            ultimoSentido = Sentido.PARADO;
            return false;
        }

        ContextoRota contexto = new ContextoRota(
                pavimentoAtual,
                getUltimoPavimento(),
                ultimoSentido,
                chamadasPendentes);

        Optional<AlvoDeslocamento> proximo = estrategia.escolherProximo(contexto);
        if (proximo.isEmpty()) {
            ultimoSentido = Sentido.PARADO;
            return false;
        }

        estado.executarPasso(acoesInternas, proximo.get());
        return true;
    }

    public int executarTodasChamadas() {
        int passos = 0;
        int limite = Math.max(100, chamadasPendentes.size() * totalPavimentos * 4);

        while (!chamadasPendentes.isEmpty()) {
            if (!processarProximoPasso()) {
                break;
            }
            passos++;
            if (passos > limite) {
                throw new CentralException("Limite de passos excedido ao processar chamadas.");
            }
        }
        return passos;
    }

    public RegistroEstado criarRegistroEstado(String motivo) {
        return new RegistroEstado(
                pavimentoAtual,
                ultimoSentido,
                chamadasPendentes,
                estrategia,
                motivo);
    }

    public void restaurar(RegistroEstado registro) {
        if (registro == null) {
            throw new CentralException("Registro de estado nao pode ser nulo.");
        }
        if (registro.getPavimento() < 0 || registro.getPavimento() > getUltimoPavimento()) {
            throw new PavimentoInvalidoException(
                    "Registro contem pavimento incompativel com este elevador: " + registro.getPavimento());
        }

        this.pavimentoAtual = registro.getPavimento();
        this.ultimoSentido = registro.getUltimoSentido();
        this.estrategia = registro.getEstrategia();
        this.chamadasPendentes.clear();
        this.chamadasPendentes.addAll(registro.getChamadasPendentes());
        this.estado = new EstadoParado();
        this.porta.abrir();

        notificar(TipoEvento.SNAPSHOT_RESTAURADO, "Estado restaurado: " + registro.getMotivo());
    }

    public void zerarMetricasDeTrajeto() {
        this.pavimentosPercorridos = 0;
        this.paradasRealizadas.clear();
    }

    public int getTotalPavimentos() {
        return totalPavimentos;
    }

    public int getUltimoPavimento() {
        return totalPavimentos - 1;
    }

    public int getPavimentoAtual() {
        return pavimentoAtual;
    }

    public boolean isPortaAberta() {
        return porta.estaAberta();
    }

    public Sentido getSentidoAtual() {
        return estado.getSentido();
    }

    public Sentido getUltimoSentido() {
        return ultimoSentido;
    }

    public String getNomeEstado() {
        return estado.getNome();
    }

    public EstrategiaEscalonamento getEstrategia() {
        return estrategia;
    }

    public List<Chamada> getChamadasPendentes() {
        return List.copyOf(chamadasPendentes);
    }

    public boolean temChamadasPendentes() {
        return !chamadasPendentes.isEmpty();
    }

    public int getPavimentosPercorridos() {
        return pavimentosPercorridos;
    }

    public List<Integer> getParadasRealizadas() {
        return Collections.unmodifiableList(paradasRealizadas);
    }

    private void notificar(TipoEvento tipo, String detalhe) {
        EventoElevador evento = new EventoElevador(
                tipo,
                pavimentoAtual,
                estado.getSentido(),
                porta.estaAberta(),
                chamadasPendentes,
                detalhe);
        for (ObservadorElevador obs : List.copyOf(observadores)) {
            obs.atualizar(evento);
        }
    }

    // TODO (parte 2): adicionar acionarEmergencia() e encerrarEmergencia() usando EstadoEmergencia + CofreOperacao

    private final class ControleInterno implements AcoesInternasElevador {

        @Override
        public int getPavimentoAtual() {
            return pavimentoAtual;
        }

        @Override
        public void alterarEstado(EstadoElevador novoEstado) {
            estado = novoEstado;
        }

        @Override
        public void registrarUltimoSentido(Sentido sentido) {
            ultimoSentido = sentido;
        }

        @Override
        public void abrirPortaSeFechada() {
            if (porta.abrir()) {
                notificar(TipoEvento.PORTA_ABERTA, "Porta aberta no pavimento " + pavimentoAtual);
            }
        }

        @Override
        public void fecharPortaSeAberta() {
            if (porta.fechar()) {
                notificar(TipoEvento.PORTA_FECHADA, "Porta fechada no pavimento " + pavimentoAtual);
            }
        }

        @Override
        public void deslocar(int delta) {
            int destino = pavimentoAtual + delta;
            if (destino < 0 || destino > getUltimoPavimento()) {
                throw new PavimentoInvalidoException("Tentativa de deslocamento fora dos limites: " + destino);
            }
            pavimentoAtual = destino;
            pavimentosPercorridos += Math.abs(delta);
        }

        @Override
        public void concluirAtendimentoNoPavimentoAtual() {
            chamadasPendentes.removeIf(c -> c.getPavimento() == pavimentoAtual);
            paradasRealizadas.add(pavimentoAtual);
            if (chamadasPendentes.isEmpty()) {
                ultimoSentido = Sentido.PARADO;
            }
            notificar(TipoEvento.CHEGADA_DESTINO, "Atendido pavimento " + pavimentoAtual);
        }

        @Override
        public void registrarInversaoEmExtremo(Sentido proximoSentido) {
            ultimoSentido = proximoSentido;
            notificar(TipoEvento.INVERSAO_EXTREMO, "Inversao no extremo " + pavimentoAtual);
        }

        @Override
        public void publicar(TipoEvento tipo, String detalhe) {
            notificar(tipo, detalhe);
        }
    }
}
