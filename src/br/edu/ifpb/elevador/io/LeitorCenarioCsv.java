package br.edu.ifpb.elevador.io;

import br.edu.ifpb.elevador.command.ComandoElevador;
import br.edu.ifpb.elevador.core.CentralElevador;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class LeitorCenarioCsv {

    public List<ComandoElevador> carregarComandos(Path arquivo, CentralElevador central) throws IOException {
        if (arquivo == null || !Files.exists(arquivo)) {
            throw new IOException("Arquivo CSV nao encontrado: " + arquivo);
        }

        // TODO (parte 2): ler linhas ignorando cabecalho e linhas em branco,
        // converter INTERNA -> ComandoSolicitarAndar e EXTERNA -> ComandoChamarPavimento
        // e validar colunas malformadas antes de devolver a lista.
        throw new UnsupportedOperationException("Leitura automatica de CSV ainda nao foi concluida.");
    }
}
