package br.edu.ifpb.elevador;

import br.edu.ifpb.elevador.core.CentralElevador;
import br.edu.ifpb.elevador.exception.CentralException;
import br.edu.ifpb.elevador.exception.OperacaoPortaException;
import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.strategy.EscalonamentoFcfs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CentralElevadorTest {

    @BeforeEach
    void limparSingleton() {
        CentralElevador.reiniciar();
    }

    @Test
    void deveRespeitarCicloDeVidaDoSingleton() {
        assertFalse(CentralElevador.estaInicializada());
        assertThrows(CentralException.class, CentralElevador::obterInstancia);

        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        assertSame(central, CentralElevador.obterInstancia());
        assertEquals(10, central.getTotalPavimentos());
        assertEquals(9, central.getUltimoPavimento());

        assertThrows(CentralException.class, () -> CentralElevador.inicializar(5, new EscalonamentoFcfs()));
    }

    @Test
    void deveValidarParametrosDeInicializacao() {
        assertThrows(CentralException.class, () -> CentralElevador.inicializar(1, new EscalonamentoFcfs()));
        assertThrows(CentralException.class, () -> CentralElevador.inicializar(0, new EscalonamentoFcfs()));
        assertThrows(CentralException.class, () -> CentralElevador.inicializar(6, null));
    }

    @Test
    void deveIniciarParadoNoTerreoComPortaAberta() {
        CentralElevador central = CentralElevador.inicializar(8, new EscalonamentoFcfs());

        assertEquals(0, central.getPavimentoAtual());
        assertEquals(Sentido.PARADO, central.getSentidoAtual());
        assertTrue(central.isPortaAberta());
        assertFalse(central.processarProximoPasso());
    }

    @Test
    void deveFecharPortaAoMoverBloquearAberturaEAbrirNaChegada() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        central.registrarChamadaInterna(3);

        // passo 1: 0 -> 1 (em subida)
        assertTrue(central.processarProximoPasso());
        assertEquals(1, central.getPavimentoAtual());
        assertEquals(Sentido.SUBINDO, central.getSentidoAtual());
        assertFalse(central.isPortaAberta());
        assertThrows(OperacaoPortaException.class, central::abrirPorta);

        // passo 2: 1 -> 2
        assertTrue(central.processarProximoPasso());
        assertEquals(2, central.getPavimentoAtual());
        assertFalse(central.isPortaAberta());

        // passo 3: 2 -> 3 (chegou)
        assertTrue(central.processarProximoPasso());
        assertEquals(3, central.getPavimentoAtual());
        assertEquals(Sentido.PARADO, central.getSentidoAtual());
        assertTrue(central.isPortaAberta());
        assertFalse(central.temChamadasPendentes());
    }

    @Test
    void deveBloquearAberturaDePortaDuranteDescida() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        central.registrarChamadaInterna(4);
        central.executarTodasChamadas();

        central.registrarChamadaInterna(1);
        central.processarProximoPasso(); // 4 -> 3

        assertEquals(Sentido.DESCENDO, central.getSentidoAtual());
        assertFalse(central.isPortaAberta());
        assertThrows(OperacaoPortaException.class, central::abrirPorta);
    }

    @Test
    void deveIgnorarChamadaDuplicadaEAbrirPortaSeJaEstiverNoAndar() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        central.fecharPorta();
        assertFalse(central.isPortaAberta());

        // ja esta parado no terreo
        assertFalse(central.registrarChamadaInterna(0));
        assertTrue(central.isPortaAberta());

        assertTrue(central.registrarChamadaInterna(5));
        assertFalse(central.registrarChamadaInterna(5));
        assertEquals(1, central.getChamadasPendentes().size());
    }
}
