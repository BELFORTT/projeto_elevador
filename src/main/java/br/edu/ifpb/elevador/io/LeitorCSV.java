package br.edu.ifpb.elevador.io;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LeitorCSV {
    private static final String CONFIG_PADRAO = "cenarios/configuracao.csv";
    private static final String REQUISICOES_PADRAO = "cenarios/requisicoes.csv";

    public ConfiguracaoCenario lerConfiguracao() {
        return lerConfiguracao(CONFIG_PADRAO);
    }

    public ConfiguracaoCenario lerConfiguracao(String caminhoRecurso) {
        InputStream arquivo = abrirRecurso(caminhoRecurso);

        try (BufferedReader leitor = new BufferedReader(new InputStreamReader(arquivo, StandardCharsets.UTF_8))) {
            String cabecalho = leitor.readLine();
            if (cabecalho == null || !removerBom(cabecalho).trim().equals("propriedade;valor")) {
                throw new IllegalArgumentException("Cabeçalho inválido no arquivo de configuração.");
            }

            int quantidadePavimentos = 0;
            int andarInicial = 0;
            String algoritmo = null;
            boolean temQuantidade = false;
            boolean temAndar = false;
            boolean temAlgoritmo = false;

            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] dados = linha.split(";", -1);
                if (dados.length != 2) {
                    throw new IllegalArgumentException("Linha inválida na configuração: " + linha);
                }

                String propriedade = dados[0].trim();
                String valor = dados[1].trim();
                if (valor.isEmpty()) {
                    throw new IllegalArgumentException("Valor vazio para a propriedade: " + propriedade);
                }

                switch (propriedade) {
                    case "quantidade_pavimentos" -> {
                        verificarDuplicidade(temQuantidade, propriedade);
                        quantidadePavimentos = Integer.parseInt(valor);
                        temQuantidade = true;
                    }
                    case "andar_inicial" -> {
                        verificarDuplicidade(temAndar, propriedade);
                        andarInicial = Integer.parseInt(valor);
                        temAndar = true;
                    }
                    case "algoritmo" -> {
                        verificarDuplicidade(temAlgoritmo, propriedade);
                        algoritmo = valor;
                        temAlgoritmo = true;
                    }
                    default -> throw new IllegalArgumentException("Propriedade desconhecida: " + propriedade);
                }
            }

            if (!temQuantidade || !temAndar || !temAlgoritmo) {
                throw new IllegalArgumentException("Propriedades obrigatórias ausentes na configuração.");
            }

            return new ConfiguracaoCenario(quantidadePavimentos, andarInicial, algoritmo);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler o arquivo de configuração.", e);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numérico inválido no arquivo de configuração.", e);
        }
    }

    public List<Requisicao> lerRequisicoes() {
        return lerRequisicoes(REQUISICOES_PADRAO);
    }

    public List<Requisicao> lerRequisicoes(String caminhoRecurso) {
        InputStream arquivo = abrirRecurso(caminhoRecurso);
        List<Requisicao> requisicoes = new ArrayList<>();

        try (BufferedReader leitor = new BufferedReader(new InputStreamReader(arquivo, StandardCharsets.UTF_8))) {
            String cabecalho = leitor.readLine();
            if (cabecalho == null || !removerBom(cabecalho).trim().equals("tipo;andar;direcao")) {
                throw new IllegalArgumentException("Cabeçalho inválido no arquivo de requisições.");
            }

            String linha;
            long ordemChegada = 1;
            int numeroLinha = 1;

            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (linha.isBlank()) {
                    continue;
                }
                String[] dados = linha.split(";", -1);
                if (dados.length != 3) {
                    throw new IllegalArgumentException("Linha " + numeroLinha + " inválida: " + linha);
                }

                String tipo = dados[0].trim().toUpperCase(Locale.ROOT);
                int andar;
                Direcao direcao;

                try {
                    andar = Integer.parseInt(dados[1].trim());
                    direcao = Direcao.valueOf(dados[2].trim().toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Dados inválidos na linha " + numeroLinha + ": " + linha, e);
                }

                switch (tipo) {
                    case "INTERNA" -> {
                        if (direcao != Direcao.NENHUMA) {
                            throw new IllegalArgumentException(
                                    "Requisição interna deve usar direção NENHUMA (linha " + numeroLinha + ").");
                        }
                        requisicoes.add(new Requisicao(andar, Direcao.NENHUMA, true, ordemChegada++));
                    }
                    case "EXTERNA" -> {
                        if (direcao != Direcao.SUBINDO && direcao != Direcao.DESCENDO) {
                            throw new IllegalArgumentException(
                                    "Requisição externa deve usar SUBINDO ou DESCENDO (linha " + numeroLinha + ").");
                        }
                        requisicoes.add(new Requisicao(andar, direcao, false, ordemChegada++));
                    }
                    default -> throw new IllegalArgumentException(
                            "Tipo desconhecido na linha " + numeroLinha + ": " + tipo);
                }
            }

            if (requisicoes.isEmpty()) {
                throw new IllegalArgumentException("O arquivo de requisições está vazio.");
            }

            return requisicoes;
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler o arquivo de requisições.", e);
        }
    }

    private InputStream abrirRecurso(String caminhoRecurso) {
        if (caminhoRecurso == null || caminhoRecurso.isBlank()) {
            throw new IllegalArgumentException("O caminho do arquivo é obrigatório.");
        }
        InputStream arquivo = getClass().getClassLoader().getResourceAsStream(caminhoRecurso);
        if (arquivo == null) {
            throw new IllegalStateException("Arquivo não encontrado: " + caminhoRecurso);
        }
        return arquivo;
    }

    private void verificarDuplicidade(boolean jaExiste, String propriedade) {
        if (jaExiste) {
            throw new IllegalArgumentException("Propriedade duplicada: " + propriedade);
        }
    }

    private String removerBom(String linha) {
        return linha.startsWith("\uFEFF") ? linha.substring(1) : linha;
    }
}
