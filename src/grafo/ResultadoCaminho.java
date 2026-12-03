package grafo;

import java.util.Collections;
import java.util.List;

/**
 * O que cada busca devolve.
 *
 * - caminho: sequência de vértices da origem até o destino (vazia se não há caminho)
 * - custo: BFS/DFS = número de saltos (arestas); Dijkstra = soma dos pesos
 * - nosVisitados: quantos vértices o algoritmo processou (tirou da estrutura e expandiu)
 * - tamanhoMaxEstrutura: maior tamanho que a fila / pilha / heap chegou a ter
 */
public class ResultadoCaminho {
    private final String algoritmo;
    private final List<String> caminho;
    private final long custo;
    private final int nosVisitados;
    private final int tamanhoMaxEstrutura;

    public ResultadoCaminho(String algoritmo, List<String> caminho, long custo,
                            int nosVisitados, int tamanhoMaxEstrutura) {
        this.algoritmo = algoritmo;
        this.caminho = Collections.unmodifiableList(caminho);
        this.custo = custo;
        this.nosVisitados = nosVisitados;
        this.tamanhoMaxEstrutura = tamanhoMaxEstrutura;
    }

    public String getAlgoritmo() { return algoritmo; }
    public List<String> getCaminho() { return caminho; }
    public long getCusto() { return custo; }
    public int getNosVisitados() { return nosVisitados; }
    public int getTamanhoMaxEstrutura() { return tamanhoMaxEstrutura; }

    /** true se o destino foi alcançado. */
    public boolean encontrouCaminho() { return !caminho.isEmpty(); }

    /** Número de arestas do caminho (vale para qualquer algoritmo). */
    public int getSaltos() { return caminho.isEmpty() ? -1 : caminho.size() - 1; }

    @Override
    public String toString() {
        if (!encontrouCaminho()) {
            return algoritmo + ": sem caminho | visitados=" + nosVisitados
                + " | max estrutura=" + tamanhoMaxEstrutura;
        }
        return algoritmo + ": " + String.join(" -> ", caminho)
            + " | custo=" + custo
            + " | visitados=" + nosVisitados
            + " | max estrutura=" + tamanhoMaxEstrutura;
    }
}
