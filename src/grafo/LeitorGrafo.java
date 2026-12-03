package grafo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Lê um arquivo no formato:
 *   # comentário (ignorado)
 *   V E TIPO          (TIPO = D para direcionado, ND para não direcionado)
 *   origem destino peso
 *   ...
 */
public class LeitorGrafo {

    public static Grafo ler(String caminhoArquivo) throws IOException {
        Grafo grafo = null;
        int verticesEsperados = 0;
        int arestasEsperadas = 0;
        int numeroLinha = 0;

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }
                String[] partes = linha.split("\\s+");
                if (partes.length != 3) {
                    throw new IllegalArgumentException(
                        "Linha " + numeroLinha + " deveria ter 3 itens, mas tem " + partes.length + ": " + linha);
                }

                if (grafo == null) {
                    verticesEsperados = Integer.parseInt(partes[0]);
                    arestasEsperadas = Integer.parseInt(partes[1]);
                    String tipo = partes[2].toUpperCase();
                    if (tipo.equals("D")) {
                        grafo = new Grafo(true);
                    } else if (tipo.equals("ND")) {
                        grafo = new Grafo(false);
                    } else {
                        throw new IllegalArgumentException("Tipo desconhecido na linha " + numeroLinha + ": " + tipo);
                    }
                } else {
                    String origem = partes[0];
                    String destino = partes[1];
                    int peso = Integer.parseInt(partes[2]);
                    grafo.adicionarAresta(origem, destino, peso);
                }
            }
        }

        if (grafo == null) {
            throw new IllegalArgumentException("Arquivo sem a linha de metadados (V E TIPO).");
        }
        if (grafo.getNumArestas() != arestasEsperadas) {
            throw new IllegalArgumentException("Esperava " + arestasEsperadas
                + " arestas, mas o arquivo tem " + grafo.getNumArestas());
        }
        if (grafo.getNumVertices() > verticesEsperados) {
            throw new IllegalArgumentException("Esperava no máximo " + verticesEsperados
                + " vértices, mas apareceram " + grafo.getNumVertices());
        }
        return grafo;
    }
}
