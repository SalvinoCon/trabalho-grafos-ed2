package benchmark;

import grafo.Buscas;
import grafo.Grafo;
import grafo.LeitorGrafo;
import grafo.ResultadoCaminho;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.BiFunction;

/**
 * Bateria de benchmarks: 3 cenários x 3 tamanhos x 4 algoritmos.
 *
 * Como medimos (para cada algoritmo e cada par origem/destino):
 *  - AQUECIMENTO: roda algumas vezes antes sem medir (o Java compila o código "quente" em tempo
 *    de execução - JIT -, então as primeiras execuções são mais lentas e enganariam o resultado).
 *  - Depois roda REPETICOES vezes e guarda a MEDIANA (valor do meio, menos sensível a picos).
 *  - tempo_ms  : tempo de relógio (System.nanoTime)
 *  - cpu_ms    : tempo de CPU da thread (ThreadMXBean)
 *  - memoria_kb: bytes ALOCADOS pela busca (filas, mapas, listas...) — getThreadAllocatedBytes
 *  - visitados / max_estrutura / saltos / custo: vêm do ResultadoCaminho
 *
 * Saída: resultados/benchmark.csv e resultados/memoria_grafos.csv
 */
public class Benchmark {
    static final int[] TAMANHOS = {1_000, 10_000, 50_000};
    static final int AQUECIMENTO = 5;
    static final int REPETICOES = 15;
    static final int PARES_POR_GRAFO = 5;
    static final long SEMENTE = 2026;

    static final com.sun.management.ThreadMXBean MX =
        (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);   // ponto decimal no CSV
        new File("dados/benchmark").mkdirs();
        new File("resultados").mkdirs();

        try (PrintWriter csv = new PrintWriter(new FileWriter("resultados/benchmark.csv"));
             PrintWriter mem = new PrintWriter(new FileWriter("resultados/memoria_grafos.csv"))) {
            csv.println("cenario,V,E,algoritmo,origem,destino,tempo_ms,cpu_ms,memoria_kb,"
                      + "visitados,max_estrutura,saltos,custo,peso_caminho,status");
            mem.println("cenario,V,E,memoria_grafo_mb,tempo_leitura_ms");

            for (String cenario : new String[] {"uniforme", "variado", "cadeia"}) {
                for (int v : TAMANHOS) {
                    String arquivo = "dados/benchmark/" + cenario + "_" + v + ".txt";
                    if (cenario.equals("cadeia")) GeradorGrafos.gerarCadeia(arquivo, v);
                    else GeradorGrafos.gerarAleatorio(arquivo, v, cenario.equals("variado"), SEMENTE + v);

                    // Memória do grafo: diferença de heap usado antes/depois de carregar
                    long antes = heapUsado();
                    long t0 = System.nanoTime();
                    Grafo g = LeitorGrafo.ler(arquivo);
                    double leituraMs = (System.nanoTime() - t0) / 1e6;
                    double grafoMb = (heapUsado() - antes) / (1024.0 * 1024.0);
                    mem.printf("%s,%d,%d,%.2f,%.1f%n", cenario, v, g.getNumArestas(), grafoMb, leituraMs);

                    System.out.printf("%n=== Cenário %s | V=%d | E=%d | grafo ~%.1f MB ===%n",
                                      cenario, v, g.getNumArestas(), grafoMb);
                    rodarCenario(csv, cenario, g, v);
                    csv.flush();
                }
            }
        }
        medirLimiteRecursao();
        System.out.println("\nResultados salvos em resultados/benchmark.csv, resultados/memoria_grafos.csv"
                         + " e resultados/limite_recursao.csv");
    }

    static void rodarCenario(PrintWriter csv, String cenario, Grafo g, int v) {
        Buscas b = new Buscas(g);
        List<String[]> pares = new ArrayList<>();
        if (cenario.equals("cadeia")) {
            pares.add(new String[] {"v0", "v" + (v - 1)});     // pior caso: ponta a ponta
        } else {
            Random r = new Random(SEMENTE * 31 + v);
            for (int i = 0; i < PARES_POR_GRAFO; i++) {
                pares.add(new String[] {"v" + r.nextInt(v), "v" + r.nextInt(v)});
            }
        }

        for (String[] par : pares) {
            String o = par[0], d = par[1];
            ResultadoCaminho rb = medir(csv, cenario, g, "BFS", o, d, b::bfs, b);
            ResultadoCaminho rf = medir(csv, cenario, g, "DFS", o, d, b::dfs, b);
            medir(csv, cenario, g, "DFS-Recursivo", o, d, b::dfsRecursivo, b);
            ResultadoCaminho rd = medir(csv, cenario, g, "Dijkstra", o, d, b::dijkstra, b);

            if (rb != null && rd != null) {
                long pesoBfs = b.pesoDoCaminho(rb.getCaminho());
                System.out.printf("  %s->%s | BFS: %d saltos, peso %d | DFS: %d saltos | "
                                + "Dijkstra: %d saltos, peso %d | mesmo custo BFS x Dijkstra? %s%n",
                    o, d, rb.getSaltos(), pesoBfs, rf.getSaltos(), rd.getSaltos(), rd.getCusto(),
                    cenario.equals("uniforme") ? (rb.getCusto() == rd.getCusto() ? "SIM" : "NAO")
                                               : (pesoBfs == rd.getCusto() ? "SIM" : "NAO (BFS mais caro)"));
            }
        }
    }

    /** Mede um algoritmo; devolve o resultado, ou null se estourou a pilha. */
    static ResultadoCaminho medir(PrintWriter csv, String cenario, Grafo g, String nome,
                                  String o, String d, BiFunction<String, String, ResultadoCaminho> alg,
                                  Buscas b) {
        double[] tempos = new double[REPETICOES];
        double[] cpus = new double[REPETICOES];
        double[] mems = new double[REPETICOES];
        ResultadoCaminho res = null;
        @SuppressWarnings("deprecation")   // getId() funciona do Java 8 ao 21+
        long tid = Thread.currentThread().getId();
        try {
            for (int i = 0; i < AQUECIMENTO; i++) alg.apply(o, d);
            for (int i = 0; i < REPETICOES; i++) {
                long a0 = MX.getThreadAllocatedBytes(tid);
                long c0 = MX.getCurrentThreadCpuTime();
                long t0 = System.nanoTime();
                res = alg.apply(o, d);
                long t1 = System.nanoTime();
                long c1 = MX.getCurrentThreadCpuTime();
                long a1 = MX.getThreadAllocatedBytes(tid);
                tempos[i] = (t1 - t0) / 1e6;
                cpus[i] = (c1 - c0) / 1e6;
                mems[i] = (a1 - a0) / 1024.0;
            }
        } catch (StackOverflowError e) {
            csv.printf("%s,%d,%d,%s,%s,%s,,,,,,,,,ESTOURO_PILHA%n",
                       cenario, g.getNumVertices(), g.getNumArestas(), nome, o, d);
            System.out.printf("  %-13s %s->%s : StackOverflowError (estouro da pilha de recursão)%n", nome, o, d);
            return null;
        }
        double t = mediana(tempos), c = mediana(cpus), m = mediana(mems);
        long peso = res.encontrouCaminho() ? b.pesoDoCaminho(res.getCaminho()) : -1;
        csv.printf("%s,%d,%d,%s,%s,%s,%.4f,%.4f,%.1f,%d,%d,%d,%d,%d,OK%n",
                   cenario, g.getNumVertices(), g.getNumArestas(), nome, o, d, t, c, m,
                   res.getNosVisitados(), res.getTamanhoMaxEstrutura(), res.getSaltos(), res.getCusto(), peso);
        System.out.printf("  %-13s %s->%s : %8.3f ms | %9.1f KB | visitados=%6d | max estrutura=%6d%n",
                          nome, o, d, t, m, res.getNosVisitados(), res.getTamanhoMaxEstrutura());
        return res;
    }

    /**
     * Procura (por busca binária) o maior tamanho de cadeia que o DFS recursivo aguenta
     * com a pilha padrão da JVM. O resultado depende da máquina e da opção -Xss.
     */
    static void medirLimiteRecursao() throws IOException {
        int ok = 1_000, falha = 50_000;
        while (falha - ok > 100) {
            int meio = (ok + falha) / 2;
            Grafo g = new Grafo(false);
            for (int i = 0; i < meio - 1; i++) g.adicionarAresta("v" + i, "v" + (i + 1), 1);
            try {
                new Buscas(g).dfsRecursivo("v0", "v" + (meio - 1));
                ok = meio;
            } catch (StackOverflowError e) {
                falha = meio;
            }
        }
        System.out.printf("%nLimite do DFS recursivo nesta JVM: aguenta cadeia de ~%d vértices, estoura com ~%d%n",
                          ok, falha);
        try (PrintWriter w = new PrintWriter(new FileWriter("resultados/limite_recursao.csv"))) {
            w.println("maior_cadeia_ok,menor_cadeia_estouro");
            w.println(ok + "," + falha);
        }
    }

    static double mediana(double[] x) {
        double[] c = x.clone();
        Arrays.sort(c);
        return c[c.length / 2];
    }

    static long heapUsado() {
        for (int i = 0; i < 3; i++) {
            System.gc();
            try { Thread.sleep(50); } catch (InterruptedException ignored) { }
        }
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }
}
