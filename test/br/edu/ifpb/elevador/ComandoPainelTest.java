package br.edu.ifpb.elevador;

import br.edu.ifpb.elevador.command.BotoeiraCabina;
import br.edu.ifpb.elevador.command.ComandoChamarPavimento;
import br.edu.ifpb.elevador.core.CentralElevador;
import br.edu.ifpb.elevador.io.LeitorCenarioCsv;
import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.observer.PainelCabina;
import br.edu.ifpb.elevador.strategy.EscalonamentoFcfs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComandoPainelTest {

    @BeforeEach
    void limparSingleton() {
        CentralElevador.reiniciar();
    }

    @Test
    void botoeiraDeveExecutarComandosERegistrarHistorico() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        BotoeiraCabina cabina = new BotoeiraCabina(central);

        cabina.apertarFecharPorta();
        assertFalse(central.isPortaAberta());

        cabina.apertarAbrirPorta();
        assertTrue(central.isPortaAberta());

        cabina.apertarAndar(5);
        cabina.disparar(new ComandoChamarPavimento(central, 2, Sentido.SUBINDO));

        assertEquals(2, central.getChamadasPendentes().size());
        assertEquals(
                List.of(
                        "Cabina -> fechar porta",
                        "Cabina -> abrir porta",
                        "Cabina -> andar 5",
                        "Externo -> andar 2^"),
                cabina.getHistoricoAcionamentos());
    }

    @Test
    void painelDeveGerarQuadrosDeDeslocamentoEChegada() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        PainelCabina painel = new PainelCabina();
        central.adicionarObservador(painel);

        central.registrarChamadaInterna(3);
        central.registrarChamadaInterna(6);

        // 0 -> 1, 1 -> 2, 2 -> 3 (chega no 3)
        central.processarProximoPasso();
        central.processarProximoPasso();
        central.processarProximoPasso();

        List<String> quadros = painel.getQuadros();
        assertEquals(3, quadros.size());
        assertTrue(quadros.get(0).contains("3  6"));
        assertTrue(quadros.get(0).contains("subindo"));
        assertTrue(quadros.get(0).contains("[ 1 ]"));

        String quadroChegada = quadros.get(2);
        assertTrue(quadroChegada.contains("Atual"));
        assertTrue(quadroChegada.contains("[ 3 ]"));
        assertFalse(quadroChegada.contains("3  6"));
        assertTrue(quadroChegada.contains("| 6 "));
    }

    @Test
    void leitorCsvDeveValidarExistenciaEIndicarPendencia() {
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        LeitorCenarioCsv leitor = new LeitorCenarioCsv();

        assertThrows(IOException.class, () -> leitor.carregarComandos(Path.of("dados/nao_existe.csv"), central));
        assertThrows(
                UnsupportedOperationException.class,
                () -> leitor.carregarComandos(Path.of("dados/cenario_base.csv"), central));
    }
}
