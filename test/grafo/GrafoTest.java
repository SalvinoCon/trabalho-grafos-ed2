package grafo;

import static org.junit.Assert.*;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Test;

public class GrafoTest {

    @Test
    public void naoDirecionadoCriaArestaNosDoisSentidos() {
        Grafo g = new Grafo(false);
        g.adicionarAresta("A", "B", 3);
        assertEquals(1, g.getVizinhos("A").size());
        assertEquals(1, g.getVizinhos("B").size());
        assertEquals("A", g.getVizinhos("B").get(0).getDestino());
        assertEquals(1, g.getNumArestas());
    }

    @Test
    public void direcionadoCriaArestaSoNumSentido() {
        Grafo g = new Grafo(true);
        g.adicionarAresta("A", "B", 3);
        assertEquals(1, g.getVizinhos("A").size());
        assertEquals(0, g.getVizinhos("B").size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void pesoZeroEhRecusado() {
        new Grafo(false).adicionarAresta("A", "B", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void pesoNegativoEhRecusado() {
        new Grafo(true).adicionarAresta("A", "B", -5);
    }

    @Test
    public void adicionarVerticeDuasVezesNaoApagaVizinhos() {
        Grafo g = new Grafo(false);
        g.adicionarAresta("A", "B", 1);
        g.adicionarVertice("A");
        assertEquals(1, g.getVizinhos("A").size());
    }

    @Test
    public void leitorLeArquivoDoProfessor() throws IOException {
        Grafo g = LeitorGrafo.ler("dados/campus.txt");
        assertFalse(g.isDirecionado());
        assertEquals(8, g.getNumVertices());
        assertEquals(11, g.getNumArestas());
        assertEquals(3, g.getVizinhos("LabIA").size());
    }

    @Test
    public void leitorLeArquivoDirecionado() throws IOException {
        Grafo g = LeitorGrafo.ler("dados/testes/direcionado.txt");
        assertTrue(g.isDirecionado());
        assertEquals(0, g.getVizinhos("D").size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void leitorRecusaQuantidadeErradaDeArestas() throws IOException {
        Path tmp = Files.createTempFile("grafo", ".txt");
        try (FileWriter w = new FileWriter(tmp.toFile())) {
            w.write("3 5 ND\nA B 1\nB C 2\n");   // diz 5 arestas, mas só tem 2
        }
        LeitorGrafo.ler(tmp.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void leitorRecusaTipoDesconhecido() throws IOException {
        Path tmp = Files.createTempFile("grafo", ".txt");
        try (FileWriter w = new FileWriter(tmp.toFile())) {
            w.write("2 1 XYZ\nA B 1\n");
        }
        LeitorGrafo.ler(tmp.toString());
    }
}
