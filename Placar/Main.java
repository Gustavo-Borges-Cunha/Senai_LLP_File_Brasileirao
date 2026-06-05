package Placar;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.*;

public class Main {

    static class Time {

        private String nome;
        private int pontos;
        private int golsFeitos;
        private int golsSofridos;

        public Time(String nome) {
            this.nome = nome;
        }

        public String getNome() {
            return nome;
        }

        public int getPontos() {
            return pontos;
        }

        public int getSaldo() {
            return golsFeitos - golsSofridos;
        }

        public int getGolsFeitos() {
            return golsFeitos;
        }

        public void adicionarPontos(int pontos) {
            this.pontos += pontos;
        }

        public void adicionarGolsFeitos(int gols) {
            this.golsFeitos += gols;
        }

        public void adicionarGolsSofridos(int gols) {
            this.golsSofridos += gols;
        }
    }

    private static File localizarArquivo() {

        String[] locais = {
                "jogos.txt",
                "./jogos.txt",
                "../jogos.txt",
                "src/jogos.txt",
                System.getProperty("user.home") + "\\Downloads\\jogos.txt"
        };

        for (String local : locais) {
            File arquivo = new File(local);

            if (arquivo.exists() && arquivo.isFile()) {
                return arquivo;
            }
        }

        throw new RuntimeException("Arquivo jogos.txt não encontrado.");
    }

    public static void main(String[] args) {

        Map<String, Time> tabela = new HashMap<>();

        try {

            File arquivo = localizarArquivo();

            System.out.println("Arquivo encontrado em:");
            System.out.println(arquivo.getAbsolutePath());

            try (BufferedReader ler = new BufferedReader(new FileReader(arquivo))) {

                String linha;

                while ((linha = ler.readLine()) != null) {

                    String[] dados = linha.split("\\s*,\\s*");

                    if (dados.length < 4) {
                        continue;
                    }

                    String timeA = dados[1].trim();
                    String timeB = dados[2].trim();
                    String resultado = dados[3].trim();

                    // Ignora partidas adiadas ou inválidas
                    if (!resultado.matches("\\d+x\\d+")) {
                        continue;
                    }

                    tabela.putIfAbsent(timeA, new Time(timeA));
                    tabela.putIfAbsent(timeB, new Time(timeB));

                    Time tA = tabela.get(timeA);
                    Time tB = tabela.get(timeB);

                    String[] gols = resultado.split("x");

                    int golsA = Integer.parseInt(gols[0].trim());
                    int golsB = Integer.parseInt(gols[1].trim());

                    tA.adicionarGolsFeitos(golsA);
                    tA.adicionarGolsSofridos(golsB);

                    tB.adicionarGolsFeitos(golsB);
                    tB.adicionarGolsSofridos(golsA);

                    if (golsA > golsB) {
                        tA.adicionarPontos(3);
                    } else if (golsB > golsA) {
                        tB.adicionarPontos(3);
                    } else {
                        tA.adicionarPontos(1);
                        tB.adicionarPontos(1);
                    }
                }
            }

            List<Time> classificacao = new ArrayList<>(tabela.values());

            classificacao.sort(
                    Comparator.comparingInt(Time::getPontos)
                            .reversed()
                            .thenComparing(
                                    Comparator.comparingInt(Time::getSaldo)
                                            .reversed()));

            System.out.println("+----+----------------------+--------+-------+");
            System.out.println("| #  | Time                 | Pontos | Saldo |");
            System.out.println("+----+----------------------+--------+-------+");

            int posicao = 1;

            for (Time t : classificacao) {
                System.out.printf("| %-2d | %-20s | %-6d | %-5d |\n",posicao++,t.getNome(),t.getPontos(),t.getSaldo());
            }

            System.out.println("+----+----------------------+--------+-------+");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}