package grafo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Grafo ponderado representado por LISTA DE ADJACÊNCIA.
 * Cada vértice (String) aponta para a lista de arestas que saem dele.
 */
public class Grafo {
    private final Map<String, List<Aresta>> adjacencia;
    private final boolean direcionado;
    private int numArestas;

    public Grafo(boolean direcionado) {
        this.adjacencia = new LinkedHashMap<>();
        this.direcionado = direcionado;
        this.numArestas = 0;
    }

    /** Adiciona um vértice sem vizinhos. Se ele já existe, não faz nada. */
    public void adicionarVertice(String v) {
        adjacencia.putIfAbsent(v, new ArrayList<>());
    }

    /** Adiciona a aresta origem -> destino. Se o grafo não é direcionado, adiciona também destino -> origem. */
    public void adicionarAresta(String origem, String destino, int peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException(
                "Peso inválido (" + peso + ") na aresta " + origem + " -> " + destino + ": o peso deve ser > 0");
        }
        adicionarVertice(origem);
        adicionarVertice(destino);

        adjacencia.get(origem).add(new Aresta(destino, peso));
        if (!direcionado) {
            adjacencia.get(destino).add(new Aresta(origem, peso));
        }
        numArestas++;
    }

    /** Devolve os vizinhos de v. Lança erro se v não existe. */
    public List<Aresta> getVizinhos(String v) {
        List<Aresta> vizinhos = adjacencia.get(v);
        if (vizinhos == null) {
            throw new IllegalArgumentException("Vértice não existe: " + v);
        }
        return Collections.unmodifiableList(vizinhos);
    }

    public boolean contemVertice(String v) { return adjacencia.containsKey(v); }
    public Set<String> getVertices() { return Collections.unmodifiableSet(adjacencia.keySet()); }
    public int getNumVertices() { return adjacencia.size(); }
    public int getNumArestas() { return numArestas; }
    public boolean isDirecionado() { return direcionado; }

    /** Mostra a lista de adjacência, uma linha por vértice. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<Aresta>> e : adjacencia.entrySet()) {
            sb.append(e.getKey()).append(" -> ").append(e.getValue()).append("\n");
        }
        return sb.toString();
    }
}
