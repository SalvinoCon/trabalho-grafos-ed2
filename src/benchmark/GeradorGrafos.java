package benchmark;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Gera arquivos de grafo no formato do professor ("V E TIPO" + "u v peso").
 *
 * - uniforme: grafo aleatório conexo, ~3 arestas por vértice, todos os pesos = 1
 * - variado : MESMA estrutura do uniforme (mesma semente), pesos aleatórios de 1 a 100
 * - cadeia  : v0 - v1 - v2 - ... - v(V-1)  (grafo esparso em cadeia longa), peso 1
 */
public class GeradorGrafos {
    public static final int ARESTAS_POR_VERTICE = 3;

    public static void gerarAleatorio(String arquivo, int v, boolean pesosVariados, long semente)
            throws IOException {
        Random estrutura = new Random(semente);          // decide QUEM liga com quem
        Random pesos = new Random(semente + 1);          // decide os pesos (separado = mesma estrutura)
        int e = ARESTAS_POR_VERTICE * v;
        Set<Long> usadas = new HashSet<>();

        try (BufferedWriter w = new BufferedWriter(new FileWriter(arquivo))) {
            w.write("# Gerado automaticamente: " + (pesosVariados ? "pesos 1..100" : "pesos uniformes = 1") + "\n");
            w.write(v + " " + e + " ND\n");
            int escritas = 0;
            // 1) Árvore aleatória: garante que o grafo é conexo (existe caminho entre todos)
            for (int i = 1; i < v; i++) {
                int j = estrutura.nextInt(i);
                usadas.add(chave(i, j, v));
                w.write("v" + i + " v" + j + " " + peso(pesos, pesosVariados) + "\n");
                escritas++;
            }
            // 2) Arestas extras aleatórias até completar E (sem laço e sem repetir par)
            while (escritas < e) {
                int a = estrutura.nextInt(v);
                int b = estrutura.nextInt(v);
                if (a == b || !usadas.add(chave(a, b, v))) continue;
                w.write("v" + a + " v" + b + " " + peso(pesos, pesosVariados) + "\n");
                escritas++;
            }
        }
    }

    public static void gerarCadeia(String arquivo, int v) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(arquivo))) {
            w.write("# Gerado automaticamente: cadeia longa v0 - v1 - ... - v" + (v - 1) + "\n");
            w.write(v + " " + (v - 1) + " ND\n");
            for (int i = 0; i < v - 1; i++) {
                w.write("v" + i + " v" + (i + 1) + " 1\n");
            }
        }
    }

    private static int peso(Random r, boolean variado) {
        return variado ? 1 + r.nextInt(100) : 1;
    }

    private static long chave(int a, int b, int v) {
        int menor = Math.min(a, b), maior = Math.max(a, b);
        return (long) menor * v + maior;
    }
}
