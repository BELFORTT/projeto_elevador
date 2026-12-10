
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

public class LeitorCSV {

    public ConfiguracaoCenario lerConfiguracao() {

        InputStream arquivo = getClass().getClassLoader()
                .getResourceAsStream("cenarios/configuracao.csv");

        if (arquivo == null) {
            throw new IllegalStateException(
                    "Arquivo configuracao.csv não encontrado.");
        }

        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(arquivo, StandardCharsets.UTF_8))) {

            String cabecalho = leitor.readLine();

            if (cabecalho == null
                    || !cabecalho.trim().equals("propriedade;valor")) {
                throw new IllegalArgumentException(
                        "Cabeçalho inválido no arquivo de configuração.");
            }

            int quantidadePavimentos = 0;
            int andarInicial = 0;
            String algoritmo = null;

            boolean encontrouQuantidade = false;
            boolean encontrouAndar = false;
            boolean encontrouAlgoritmo = false;

            String linha;

            while ((linha = leitor.readLine()) != null) {

                if (linha.isBlank()) {
                    continue;
                }

                String[] dados = linha.split(";", -1);

                if (dados.length != 2) {
                    throw new IllegalArgumentException(
                            "Linha inválida no arquivo de configuração: " + linha);
                }

                String propriedade = dados[0].trim();
                String valor = dados[1].trim();

                if (valor.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Valor vazio para a propriedade: " + propriedade);
                }

                switch (propriedade) {

                    case "quantidade_pavimentos":
                        if (encontrouQuantidade) {
                            throw new IllegalArgumentException(
                                    "Propriedade duplicada: " + propriedade);
                        }

                        quantidadePavimentos = Integer.parseInt(valor);
                        encontrouQuantidade = true;
                        break;

                    case "andar_inicial":
                        if (encontrouAndar) {
                            throw new IllegalArgumentException(
                                    "Propriedade duplicada: " + propriedade);
                        }

                        andarInicial = Integer.parseInt(valor);
                        encontrouAndar = true;
                        break;

                    case "algoritmo":
                        if (encontrouAlgoritmo) {
                            throw new IllegalArgumentException(
                                    "Propriedade duplicada: " + propriedade);
                        }

                        algoritmo = valor;
                        encontrouAlgoritmo = true;
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Propriedade desconhecida: " + propriedade);
                }
            }

            if (!encontrouQuantidade || !encontrouAndar || !encontrouAlgoritmo) {
                throw new IllegalArgumentException(
                        "O arquivo de configuração possui propriedades obrigatórias ausentes.");
            }

            return new ConfiguracaoCenario(
                    quantidadePavimentos,
                    andarInicial,
                    algoritmo);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Erro ao ler o arquivo de configuração.", e);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Valor numérico inválido no arquivo de configuração.", e);
        }
    }

    public List<Requisicao> lerRequisicoes() {

        InputStream arquivo = getClass().getClassLoader()
                .getResourceAsStream("cenarios/requisicoes.csv");

        if (arquivo == null) {
            throw new IllegalStateException(
                    "Arquivo requisicoes.csv não encontrado.");
        }

        List<Requisicao> requisicoes = new ArrayList<>();

        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(arquivo, StandardCharsets.UTF_8))) {

            String cabecalho = leitor.readLine();

            if (cabecalho == null
                    || !cabecalho.trim().equals("tipo;andar;direcao")) {
                throw new IllegalArgumentException(
                        "Cabeçalho inválido no arquivo de requisições.");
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
                    throw new IllegalArgumentException(
                            "Linha " + numeroLinha + " inválida: " + linha);
                }

                String tipo = dados[0].trim().toUpperCase();
                int andar;
                Direcao direcao;

                try {
                    andar = Integer.parseInt(dados[1].trim());
                    direcao = Direcao.valueOf(
                            dados[2].trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Dados inválidos na linha " + numeroLinha + ": " + linha,
                            e);
                }

                switch (tipo) {

                    case "INTERNA":
                        if (direcao != Direcao.NENHUMA) {
                            throw new IllegalArgumentException(
                                    "Requisição interna deve possuir direção NENHUMA. Linha: "
                                            + numeroLinha);
                        }

                        requisicoes.add(new Requisicao(
                                andar,
                                Direcao.NENHUMA,
                                true,
                                ordemChegada));
                        break;

                    case "EXTERNA":
                        if (direcao != Direcao.SUBINDO
                                && direcao != Direcao.DESCENDO) {
                            throw new IllegalArgumentException(
                                    "Requisição externa deve possuir direção SUBINDO ou DESCENDO. Linha: "
                                            + numeroLinha);
                        }

                        requisicoes.add(new Requisicao(
                                andar,
                                direcao,
                                false,
                                ordemChegada));
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Tipo de requisição desconhecido na linha "
                                        + numeroLinha + ": " + tipo);
                }

                ordemChegada++;
            }

            if (requisicoes.isEmpty()) {
                throw new IllegalArgumentException(
                        "O arquivo de requisições não possui solicitações.");
            }

            return requisicoes;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Erro ao ler o arquivo de requisições.", e);
        }
    }
}
