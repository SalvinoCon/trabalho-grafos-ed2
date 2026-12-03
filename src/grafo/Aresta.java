package grafo;

/**
 * Representa UMA ligação saindo de um vértice: "para onde vai" e "quanto custa".
 * A origem não fica guardada aqui, porque a aresta já está dentro da lista da origem.
 */
public class Aresta {
    private final String destino;
    private final int peso;

    public Aresta(String destino, int peso) {
        this.destino = destino;
        this.peso = peso;
    }

    public String getDestino() { return destino; }
    public int getPeso() { return peso; }

    @Override
    public String toString() {
        return destino + "(" + peso + ")";
    }
}
