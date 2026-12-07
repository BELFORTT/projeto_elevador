package br.edu.ifpb.elevador.observer;

import br.edu.ifpb.elevador.model.Chamada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class PainelCabina implements ObservadorElevador {

    private static final int LARGURA_MINIMA = 19;

    private final List<String> quadros = new ArrayList<>();
    private final Consumer<String> destinoSaida;

    public PainelCabina() {
        this(null);
    }

    public PainelCabina(Consumer<String> destinoSaida) {
        this.destinoSaida = destinoSaida;
    }

    @Override
    public void atualizar(EventoElevador evento) {
        if (evento.getTipo() != TipoEvento.EM_DESLOCAMENTO
                && evento.getTipo() != TipoEvento.CHEGADA_DESTINO
                && evento.getTipo() != TipoEvento.INVERSAO_EXTREMO
                && evento.getTipo() != TipoEvento.INICIALIZADO) {
            return;
        }

        String quadro = montarQuadro(evento);
        quadros.add(quadro);

        if (destinoSaida != null) {
            destinoSaida.accept(quadro);
        }
    }

    public String montarQuadro(EventoElevador evento) {
        String filaTexto = evento.getFilaPendente().isEmpty()
                ? "(sem chamadas)"
                : evento.getFilaPendente().stream()
                        .map(Chamada::formatarCurto)
                        .collect(Collectors.joining("  "));

        String statusTexto = definirRotuloStatus(evento);
        String linhaStatus = String.format("%-9s [ %d ]", statusTexto, evento.getPavimentoAtual());

        int larguraInterna = Math.max(LARGURA_MINIMA, Math.max(filaTexto.length(), linhaStatus.length()));
        String borda = "+" + "-".repeat(larguraInterna + 2) + "+";

        StringBuilder sb = new StringBuilder();
        sb.append(borda).append('\n');
        sb.append("| ").append(completarDireita(filaTexto, larguraInterna)).append(" |\n");
        sb.append(borda).append('\n');
        sb.append("| ").append(completarDireita(linhaStatus, larguraInterna)).append(" |\n");
        sb.append(borda);
        return sb.toString();
    }

    private String definirRotuloStatus(EventoElevador evento) {
        if (evento.getTipo() == TipoEvento.CHEGADA_DESTINO) {
            return "Atual";
        }
        if (evento.getTipo() == TipoEvento.INVERSAO_EXTREMO) {
            return "extremo";
        }
        return evento.getSentido().getRotulo();
    }

    private String completarDireita(String texto, int largura) {
        if (texto.length() >= largura) {
            return texto;
        }
        return texto + " ".repeat(largura - texto.length());
    }

    public List<String> getQuadros() {
        return Collections.unmodifiableList(quadros);
    }

    public Optional<String> getUltimoQuadro() {
        if (quadros.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(quadros.get(quadros.size() - 1));
    }

    public void limparHistorico() {
        quadros.clear();
    }
}
