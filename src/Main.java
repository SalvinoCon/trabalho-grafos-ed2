import grafo.Buscas;
import grafo.Grafo;
import grafo.LeitorGrafo;

/** Demonstração: lê um arquivo e roda os três algoritmos. */
public class Main {
    public static void main(String[] args) throws Exception {
        String arquivo = args.length > 0 ? args[0] : "dados/campus.txt";
        String origem  = args.length > 1 ? args[1] : "CampusCentral";
        String destino = args.length > 2 ? args[2] : "HospitalEscola";

        Grafo g = LeitorGrafo.ler(arquivo);
        System.out.println("Arquivo: " + arquivo + " | direcionado=" + g.isDirecionado()
            + " | V=" + g.getNumVertices() + " | E=" + g.getNumArestas());
        System.out.println("Lista de adjacência:");
        System.out.print(g);
        System.out.println();
        System.out.println("Busca de " + origem + " até " + destino + ":");

        Buscas b = new Buscas(g);
        System.out.println(b.bfs(origem, destino));
        System.out.println(b.dfs(origem, destino));
        System.out.println(b.dfsRecursivo(origem, destino));
        System.out.println(b.dijkstra(origem, destino));
    }
}
