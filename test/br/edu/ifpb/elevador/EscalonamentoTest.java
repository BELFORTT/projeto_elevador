package br.edu.ifpb.elevador;

import br.edu.ifpb.elevador.core.CentralElevador;
import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.strategy.EscalonamentoFcfs;
import br.edu.ifpb.elevador.strategy.EscalonamentoScan;
import br.edu.ifpb.elevador.strategy.EscalonamentoSstf;
import br.edu.ifpb.elevador.strategy.EstrategiaEscalonamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EscalonamentoTest {

    @BeforeEach
    void limparSingleton() {
        CentralElevador.reiniciar();
    }

    private CentralElevador prepararCenarioBaseNoAndar5(EstrategiaEscalonamento estrategia) {
        CentralElevador central = CentralElevador.inicializar(10, estrategia);
        central.registrarChamadaInterna(5);
        central.executarTodasChamadas();
        central.zerarMetricasDeTrajeto();

        central.registrarChamadaInterna(8);
        central.registrarChamadaExterna(3, Sentido.SUBINDO);
        central.registrarChamadaInterna(1);
        central.registrarChamadaExterna(7, Sentido.DESCENDO);
        return central;
    }

    @Test
    void fcfsDevePercorrer16PavimentosNoCenarioBase() {
        CentralElevador central = prepararCenarioBaseNoAndar5(new EscalonamentoFcfs());

        central.executarTodasChamadas();

        assertEquals(List.of(8, 3, 1, 7), central.getParadasRealizadas());
        assertEquals(16, central.getPavimentosPercorridos());
        assertEquals(7, central.getPavimentoAtual());
        assertTrue(central.isPortaAberta());
    }

    @Test
    void sstfDevePercorrer10PavimentosNoCenarioBase() {
        CentralElevador central = prepararCenarioBaseNoAndar5(new EscalonamentoSstf());

        central.executarTodasChamadas();

        assertEquals(List.of(7, 8, 3, 1), central.getParadasRealizadas());
        assertEquals(10, central.getPavimentosPercorridos());
        assertEquals(1, central.getPavimentoAtual());
        assertTrue(central.isPortaAberta());
    }

    @Test
    void devePermitirTrocarEstrategiaEmTempoDeExecucao() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        central.registrarChamadaInterna(5);
        central.executarTodasChamadas();
        central.zerarMetricasDeTrajeto();

        central.registrarChamadaInterna(9);
        central.registrarChamadaInterna(6);

        // com FCFS iria direto ao 9; trocando para SSTF antes de andar, atende o 6 primeiro
        central.definirEstrategia(new EscalonamentoSstf());
        central.executarTodasChamadas();

        assertEquals("SSTF", central.getEstrategia().getNome());
        assertEquals(List.of(6, 9), central.getParadasRealizadas());
        assertEquals(4, central.getPavimentosPercorridos());
    }

    @Test
    void sstfDeveDesempatarSeguindoDescidaQuandoJaEstavaDescendo() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoSstf());
        central.registrarChamadaInterna(8);
        central.executarTodasChamadas();
        central.zerarMetricasDeTrajeto();

        // desce de 8 -> 6 mantendo [1] na fila para preservar ultimoSentido = DESCENDO
        central.registrarChamadaInterna(6);
        central.registrarChamadaInterna(1);
        central.processarProximoPasso(); // 8 -> 7
        central.processarProximoPasso(); // 7 -> 6

        // 8 entra antes de 4 na fila, ambos a distancia 2 do andar 6
        central.registrarChamadaInterna(8);
        central.registrarChamadaInterna(4);
        central.executarTodasChamadas();

        assertEquals(List.of(6, 4, 1, 8), central.getParadasRealizadas());
        assertEquals(14, central.getPavimentosPercorridos());
    }

    @Test
    void scanAindaDeveIndicarQueEstaPendente() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoScan());
        central.registrarChamadaInterna(4);

        assertThrows(UnsupportedOperationException.class, central::processarProximoPasso);
    }

    @Test
    @Disabled("Implementar EscalonamentoScan na segunda etapa do projeto")
    void scanDevePercorrer12PavimentosNoCenarioBase() {
        CentralElevador central = prepararCenarioBaseNoAndar5(new EscalonamentoScan());

        central.executarTodasChamadas();

        assertEquals(List.of(7, 8, 3, 1), central.getParadasRealizadas());
        assertEquals(12, central.getPavimentosPercorridos());
        assertEquals(1, central.getPavimentoAtual());
    }
}
