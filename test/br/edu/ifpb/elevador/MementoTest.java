package br.edu.ifpb.elevador;

import br.edu.ifpb.elevador.core.CentralElevador;
import br.edu.ifpb.elevador.exception.CentralException;
import br.edu.ifpb.elevador.memento.CofreOperacao;
import br.edu.ifpb.elevador.memento.RegistroEstado;
import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.strategy.EscalonamentoFcfs;
import br.edu.ifpb.elevador.strategy.EscalonamentoSstf;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MementoTest {

    @BeforeEach
    void limparSingleton() {
        CentralElevador.reiniciar();
    }

    @Test
    void deveSalvarERestaurarEstadoOperacional() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        CofreOperacao cofre = new CofreOperacao();

        central.registrarChamadaInterna(5);
        central.registrarChamadaExterna(8, Sentido.DESCENDO);
        central.processarProximoPasso(); // 0 -> 1, subindo, porta fechada

        cofre.guardar(central.criarRegistroEstado("Queda de energia"));
        assertEquals(1, cofre.quantidade());

        // altera o estado depois do snapshot
        central.definirEstrategia(new EscalonamentoSstf());
        central.registrarChamadaInterna(9);
        central.processarProximoPasso(); // 1 -> 2

        RegistroEstado salvo = cofre.retirarUltimo();
        assertTrue(cofre.estaVazio());
        assertEquals(2, salvo.getChamadasPendentes().size());

        central.restaurar(salvo);

        assertEquals(1, central.getPavimentoAtual());
        assertEquals(Sentido.SUBINDO, central.getUltimoSentido());
        assertEquals(Sentido.PARADO, central.getSentidoAtual());
        assertTrue(central.isPortaAberta());
        assertEquals("FCFS", central.getEstrategia().getNome());
        assertEquals(2, central.getChamadasPendentes().size());
        assertEquals("5", central.getChamadasPendentes().get(0).formatarCurto());
        assertEquals("8v", central.getChamadasPendentes().get(1).formatarCurto());
    }

    @Test
    void deveLancarExcecaoQuandoCofreEstiverVazio() {
        CofreOperacao cofre = new CofreOperacao();

        assertTrue(cofre.estaVazio());
        assertThrows(CentralException.class, cofre::retirarUltimo);
        assertThrows(CentralException.class, () -> cofre.guardar(null));
    }
}
