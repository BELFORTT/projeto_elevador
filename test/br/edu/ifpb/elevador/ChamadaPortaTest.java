package br.edu.ifpb.elevador;

import br.edu.ifpb.elevador.exception.PavimentoInvalidoException;
import br.edu.ifpb.elevador.model.Chamada;
import br.edu.ifpb.elevador.model.Porta;
import br.edu.ifpb.elevador.model.Sentido;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChamadaPortaTest {

    @Test
    void deveCriarChamadaInternaEExternaValidas() {
        Chamada interna = Chamada.interna(8, 9);
        Chamada externaSobe = Chamada.externa(3, Sentido.SUBINDO, 9);
        Chamada externaDesce = Chamada.externa(7, Sentido.DESCENDO, 9);

        assertEquals("8", interna.formatarCurto());
        assertFalse(interna.ehExterna());
        assertEquals("3^", externaSobe.formatarCurto());
        assertEquals("7v", externaDesce.formatarCurto());
        assertTrue(externaSobe.ehExterna());
    }

    @Test
    void deveRejeitarPavimentoForaDoLimite() {
        assertThrows(PavimentoInvalidoException.class, () -> Chamada.interna(-1, 9));
        assertThrows(PavimentoInvalidoException.class, () -> Chamada.interna(10, 9));
        assertThrows(PavimentoInvalidoException.class, () -> Chamada.externa(10, Sentido.DESCENDO, 9));
    }

    @Test
    void deveRejeitarSentidoInvalidoNosExtremos() {
        assertThrows(PavimentoInvalidoException.class, () -> Chamada.externa(0, Sentido.DESCENDO, 9));
        assertThrows(PavimentoInvalidoException.class, () -> Chamada.externa(9, Sentido.SUBINDO, 9));
        assertThrows(PavimentoInvalidoException.class, () -> Chamada.externa(4, Sentido.PARADO, 9));
        assertThrows(PavimentoInvalidoException.class, () -> Chamada.externa(4, null, 9));
    }

    @Test
    void portaSoDeveRetornarTrueQuandoMudarDeEstado() {
        Porta porta = new Porta(true);

        assertTrue(porta.estaAberta());
        assertFalse(porta.abrir());
        assertTrue(porta.fechar());
        assertFalse(porta.estaAberta());
        assertFalse(porta.fechar());
        assertTrue(porta.abrir());
        assertTrue(porta.estaAberta());
    }
}
