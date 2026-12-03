package grafo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Os três algoritmos de busca, implementados à mão.
 * Da biblioteca do Java usamos apenas as estruturas básicas:
 *   ArrayDeque (fila e pilha) e PriorityQueue (heap de mínimo).
 *
 * Uso:  Buscas b = new Buscas(grafo);
 *       ResultadoCaminho r = b.bfs("A", "E");
 */
public class Buscas {
    private final Grafo grafo;

    public Buscas(Grafo grafo) {
        this.grafo = grafo;
    }

    // =====================================================================
    // BFS — Busca em Largura (fila)
    // Explora em "ondas": primeiro tudo a 1 salto, depois a 2 saltos...
    // Por isso o primeiro caminho encontrado tem o MENOR NÚMERO DE SALTOS.
    // Ignora os pesos.
    // =====================================================================
    public ResultadoCaminho bfs(String origem, String destino) {
        validar(origem, destino);

        Deque<String> fila = new ArrayDeque<>();       // fila: entra no fim, sai do começo
        Set<String> visitados = new HashSet<>();        // "pintados": já entraram na fila
        Map<String, String> pai = new HashMap<>();      // pegadas: de onde cheguei em cada vértice

        fila.addLast(origem);
        visitados.add(origem);
        int nosVisitados = 0;
        int maxFila = 1;

        while (!fila.isEmpty()) {
            String atual = fila.removeFirst();          // sai o PRIMEIRO que entrou
            nosVisitados++;

            if (atual.equals(destino)) {
                List<String> caminho = montarCaminho(pai, origem, destino);
                return new ResultadoCaminho("BFS", caminho, caminho.size() - 1, nosVisitados, maxFila);
            }

            for (Aresta a : grafo.getVizinhos(atual)) {
                String vizinho = a.getDestino();
                if (!visitados.contains(vizinho)) {
                    visitados.add(vizinho);             // marca AO ENTRAR na fila (evita duplicatas)
                    pai.put(vizinho, atual);
                    fila.addLast(vizinho);
                }
            }
            maxFila = Math.max(maxFila, fila.size());
        }
        return semCaminho("BFS", nosVisitados, maxFila);
    }

    // =====================================================================
    // DFS — Busca em Profundidade (pilha explícita, versão iterativa)
    // Vai o mais fundo possível por um ramo antes de voltar e tentar outro.
    // Encontra UM caminho, que NÃO é necessariamente o mais curto.
    // =====================================================================
    public ResultadoCaminho dfs(String origem, String destino) {
        validar(origem, destino);

        Deque<String> pilha = new ArrayDeque<>();      // pilha: entra e sai pelo topo
        Set<String> visitados = new HashSet<>();
        Map<String, String> pai = new HashMap<>();

        pilha.push(origem);
        int nosVisitados = 0;
        int maxPilha = 1;

        while (!pilha.isEmpty()) {
            String atual = pilha.pop();                 // sai o ÚLTIMO que entrou
            if (visitados.contains(atual)) {
                continue;                               // cópia antiga, já foi processado
            }
            visitados.add(atual);                       // marca AO SAIR da pilha (ordem de DFS real)
            nosVisitados++;

            if (atual.equals(destino)) {
                List<String> caminho = montarCaminho(pai, origem, destino);
                return new ResultadoCaminho("DFS", caminho, caminho.size() - 1, nosVisitados, maxPilha);
            }

            // Empilha de trás para frente: assim o 1º vizinho da lista fica no topo
            // e é explorado primeiro (mesma ordem da versão recursiva).
            List<Aresta> vizinhos = grafo.getVizinhos(atual);
            for (int i = vizinhos.size() - 1; i >= 0; i--) {
                String vizinho = vizinhos.get(i).getDestino();
                if (!visitados.contains(vizinho)) {
                    pai.put(vizinho, atual);            // o último a empilhar define o pai
                    pilha.push(vizinho);
                }
            }
            maxPilha = Math.max(maxPilha, pilha.size());
        }
        return semCaminho("DFS", nosVisitados, maxPilha);
    }

    // =====================================================================
    // DFS recursivo — mesma ideia, mas a "pilha" é a pilha de chamadas do Java.
    // Em grafos muito profundos (cadeia longa) pode lançar StackOverflowError.
    // Aqui, tamanhoMaxEstrutura = profundidade máxima da recursão.
    // =====================================================================
    public ResultadoCaminho dfsRecursivo(String origem, String destino) {
        validar(origem, destino);
        Set<String> visitados = new HashSet<>();
        Map<String, String> pai = new HashMap<>();
        int[] contadores = new int[2];                  // [0] = nós visitados, [1] = profundidade máxima

        boolean achou = dfsVisitar(origem, destino, 1, visitados, pai, contadores);
        if (!achou) {
            return semCaminho("DFS-Recursivo", contadores[0], contadores[1]);
        }
        List<String> caminho = montarCaminho(pai, origem, destino);
        return new ResultadoCaminho("DFS-Recursivo", caminho, caminho.size() - 1, contadores[0], contadores[1]);
    }

    private boolean dfsVisitar(String atual, String destino, int profundidade,
                               Set<String> visitados, Map<String, String> pai, int[] contadores) {
        visitados.add(atual);
        contadores[0]++;
        contadores[1] = Math.max(contadores[1], profundidade);

        if (atual.equals(destino)) {
            return true;
        }
        for (Aresta a : grafo.getVizinhos(atual)) {
            String vizinho = a.getDestino();
            if (!visitados.contains(vizinho)) {
                pai.put(vizinho, atual);
                if (dfsVisitar(vizinho, destino, profundidade + 1, visitados, pai, contadores)) {
                    return true;
                }
            }
        }
        return false;
    }

    // =====================================================================
    // DIJKSTRA — menor caminho pela SOMA DOS PESOS (heap de mínimo)
    // Sempre expande o vértice com a menor distância conhecida até agora.
    // Só funciona corretamente com pesos >= 0 (o Grafo já exige > 0).
    // =====================================================================
    public ResultadoCaminho dijkstra(String origem, String destino) {
        validar(origem, destino);

        Map<String, Long> distancia = new HashMap<>();  // menor custo conhecido até cada vértice
        Map<String, String> pai = new HashMap<>();
        Set<String> finalizados = new HashSet<>();      // vértices cujo custo já é definitivo
        PriorityQueue<ItemHeap> heap = new PriorityQueue<>(); // heap de MÍNIMO por distância

        distancia.put(origem, 0L);
        heap.add(new ItemHeap(origem, 0L));
        int nosVisitados = 0;
        int maxHeap = 1;

        while (!heap.isEmpty()) {
            ItemHeap item = heap.poll();                // sai o de MENOR distância
            String atual = item.vertice;

            if (finalizados.contains(atual)) {
                continue;                               // entrada velha (já achamos algo melhor antes)
            }
            finalizados.add(atual);
            nosVisitados++;

            if (atual.equals(destino)) {
                List<String> caminho = montarCaminho(pai, origem, destino);
                return new ResultadoCaminho("Dijkstra", caminho, item.distancia, nosVisitados, maxHeap);
            }

            for (Aresta a : grafo.getVizinhos(atual)) {
                String vizinho = a.getDestino();
                if (finalizados.contains(vizinho)) {
                    continue;
                }
                long novaDistancia = item.distancia + a.getPeso();
                Long distanciaAtual = distancia.get(vizinho);   // null = ainda "infinito"
                if (distanciaAtual == null || novaDistancia < distanciaAtual) {
                    distancia.put(vizinho, novaDistancia);      // RELAXAMENTO: achei caminho mais barato
                    pai.put(vizinho, atual);
                    heap.add(new ItemHeap(vizinho, novaDistancia));
                }
            }
            maxHeap = Math.max(maxHeap, heap.size());
        }
        return semCaminho("Dijkstra", nosVisitados, maxHeap);
    }

    /** Par (vértice, distância) guardado no heap. compareTo faz o heap ser de MÍNIMO. */
    private static class ItemHeap implements Comparable<ItemHeap> {
        final String vertice;
        final long distancia;

        ItemHeap(String vertice, long distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }

        @Override
        public int compareTo(ItemHeap outro) {
            return Long.compare(this.distancia, outro.distancia);
        }
    }

    // =====================================================================
    // Auxiliares
    // =====================================================================

    /** Segue as "pegadas" do destino até a origem e inverte a lista. */
    private List<String> montarCaminho(Map<String, String> pai, String origem, String destino) {
        List<String> caminho = new ArrayList<>();
        String atual = destino;
        while (atual != null) {
            caminho.add(atual);
            if (atual.equals(origem)) {
                break;
            }
            atual = pai.get(atual);
        }
        Collections.reverse(caminho);
        return caminho;
    }

    private ResultadoCaminho semCaminho(String algoritmo, int nosVisitados, int maxEstrutura) {
        return new ResultadoCaminho(algoritmo, new ArrayList<>(), -1, nosVisitados, maxEstrutura);
    }

    private void validar(String origem, String destino) {
        if (!grafo.contemVertice(origem)) {
            throw new IllegalArgumentException("Origem não existe no grafo: " + origem);
        }
        if (!grafo.contemVertice(destino)) {
            throw new IllegalArgumentException("Destino não existe no grafo: " + destino);
        }
    }

    /** Soma os pesos de um caminho qualquer (útil para comparar a rota do BFS com a do Dijkstra). */
    public long pesoDoCaminho(List<String> caminho) {
        long total = 0;
        for (int i = 0; i + 1 < caminho.size(); i++) {
            String u = caminho.get(i);
            String v = caminho.get(i + 1);
            long menor = Long.MAX_VALUE;
            for (Aresta a : grafo.getVizinhos(u)) {
                if (a.getDestino().equals(v)) {
                    menor = Math.min(menor, a.getPeso());
                }
            }
            if (menor == Long.MAX_VALUE) {
                throw new IllegalArgumentException("Não existe aresta " + u + " -> " + v);
            }
            total += menor;
        }
        return total;
    }
}
