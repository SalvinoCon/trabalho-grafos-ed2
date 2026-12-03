package grafo;

import static org.junit.Assert.*;

import java.io.IOException;
import java.util.Arrays;
import org.junit.Before;
import org.junit.Test;

public class BuscasTest {
    private Buscas campus;

    @Before
    public void carregarCampus() throws IOException {
        campus = new Buscas(LeitorGrafo.ler("dados/campus.txt"));
    }

    // ---------- grafo do professor (não direcionado, vários caminhos) ----------

    @Test
    public void bfsAchaCaminhoComMenosSaltos() {
        ResultadoCaminho r = campus.bfs("CampusCentral", "HospitalEscola");
        assertEquals(Arrays.asList("CampusCentral", "BlocoSaude", "HospitalEscola"), r.getCaminho());
        assertEquals(2, r.getCusto());
    }

    @Test
    public void dijkstraAchaCaminhoMaisBarato() {
        ResultadoCaminho r = campus.dijkstra("CampusCentral", "HospitalEscola");
        assertEquals(Arrays.asList("CampusCentral", "DataCenter", "ServidorBorda", "HospitalEscola"),
                     r.getCaminho());
        assertEquals(14, r.getCusto());   // 5 + 4 + 5
    }

    @Test
    public void caminhoDoBfsCustaMaisQueODijkstraNessePar() {
        ResultadoCaminho bfs = campus.bfs("CampusCentral", "HospitalEscola");
        ResultadoCaminho dij = campus.dijkstra("CampusCentral", "HospitalEscola");
        assertEquals(19, campus.pesoDoCaminho(bfs.getCaminho()));   // 12 + 7
        assertTrue(campus.pesoDoCaminho(bfs.getCaminho()) > dij.getCusto());
        assertTrue(bfs.getSaltos() < dij.getSaltos());
    }

    @Test
    public void dfsAchaUmCaminhoValido() {
        ResultadoCaminho r = campus.dfs("CampusCentral", "HospitalEscola");
        assertTrue(r.encontrouCaminho());
        assertEquals("CampusCentral", r.getCaminho().get(0));
        assertEquals("HospitalEscola", r.getCaminho().get(r.getCaminho().size() - 1));
        assertEquals(r.getCaminho().size() - 1, r.getCusto());
        campus.pesoDoCaminho(r.getCaminho());   // lança erro se alguma aresta não existir
    }

    @Test
    public void dfsIterativoERecursivoSeguemAMesmaOrdem() {
        assertEquals(campus.dfs("CampusCentral", "HospitalEscola").getCaminho(),
                     campus.dfsRecursivo("CampusCentral", "HospitalEscola").getCaminho());
    }

    @Test
    public void origemIgualAoDestino() {
        for (ResultadoCaminho r : new ResultadoCaminho[] {
                campus.bfs("LabIA", "LabIA"), campus.dfs("LabIA", "LabIA"),
                campus.dijkstra("LabIA", "LabIA") }) {
            assertEquals(Arrays.asList("LabIA"), r.getCaminho());
            assertEquals(0, r.getCusto());
            assertEquals(1, r.getNosVisitados());
        }
    }

    @Test
    public void metricasSaoPreenchidas() {
        ResultadoCaminho r = campus.bfs("CampusCentral", "HospitalEscola");
        assertTrue(r.getNosVisitados() > 0);
        assertTrue(r.getTamanhoMaxEstrutura() > 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void verticeInexistenteDaErro() {
        campus.bfs("CampusCentral", "Marte");
    }

    // ---------- grafo direcionado ----------

    @Test
    public void direcionadoRespeitaOSentido() throws IOException {
        Buscas b = new Buscas(LeitorGrafo.ler("dados/testes/direcionado.txt"));
        // Ida existe
        assertEquals(Arrays.asList("A", "C", "D"), b.bfs("A", "D").getCaminho());
        assertEquals(Arrays.asList("A", "B", "C", "D"), b.dijkstra("A", "D").getCaminho());
        assertEquals(6, b.dijkstra("A", "D").getCusto());   // 2 + 1 + 3 (mais barato que 7 + 3)
        // Volta NÃO existe
        assertFalse(b.bfs("D", "A").encontrouCaminho());
        assertFalse(b.dfs("D", "A").encontrouCaminho());
        assertFalse(b.dijkstra("D", "A").encontrouCaminho());
    }

    // ---------- sem caminho ----------

    @Test
    public void grafoDesconexoNaoTemCaminho() throws IOException {
        Buscas b = new Buscas(LeitorGrafo.ler("dados/testes/desconexo.txt"));
        ResultadoCaminho[] rs = { b.bfs("A", "D"), b.dfs("A", "D"),
                                  b.dfsRecursivo("A", "D"), b.dijkstra("A", "D") };
        for (ResultadoCaminho r : rs) {
            assertFalse(r.encontrouCaminho());
            assertEquals(-1, r.getCusto());
            assertEquals(2, r.getNosVisitados());   // só a "ilha" {A, B}
        }
    }

    // ---------- pesos uniformes: BFS e Dijkstra empatam no custo ----------

    @Test
    public void pesosUniformesBfsEDijkstraTemMesmoCusto() {
        Grafo g = new Grafo(false);
        String[][] arestas = { {"A","B"}, {"A","C"}, {"B","D"}, {"C","D"}, {"D","E"}, {"C","F"}, {"F","E"} };
        for (String[] a : arestas) g.adicionarAresta(a[0], a[1], 1);
        Buscas b = new Buscas(g);
        assertEquals(b.bfs("A", "E").getCusto(), b.dijkstra("A", "E").getCusto());
    }

    // ---------- Dijkstra prefere vários saltos baratos a um salto caro ----------

    @Test
    public void dijkstraTrocaSaltoCaroPorVariosBaratos() {
        Grafo g = new Grafo(true);
        g.adicionarAresta("S", "T", 100);
        g.adicionarAresta("S", "X", 1);
        g.adicionarAresta("X", "Y", 1);
        g.adicionarAresta("Y", "T", 1);
        Buscas b = new Buscas(g);
        assertEquals(Arrays.asList("S", "T"), b.bfs("S", "T").getCaminho());
        assertEquals(Arrays.asList("S", "X", "Y", "T"), b.dijkstra("S", "T").getCaminho());
        assertEquals(3, b.dijkstra("S", "T").getCusto());
    }

    // ---------- Dijkstra atualiza distância quando acha caminho melhor ----------

    @Test
    public void dijkstraRelaxaDistancia() {
        Grafo g = new Grafo(true);
        g.adicionarAresta("A", "B", 10);
        g.adicionarAresta("A", "C", 1);
        g.adicionarAresta("C", "B", 2);
        g.adicionarAresta("B", "D", 1);
        ResultadoCaminho r = new Buscas(g).dijkstra("A", "D");
        assertEquals(Arrays.asList("A", "C", "B", "D"), r.getCaminho());
        assertEquals(4, r.getCusto());
    }

    // ---------- cadeia longa: DFS iterativo aguenta, pilha fica pequena ----------

    @Test
    public void cadeiaLongaDfsIterativoNaoEstoura() {
        Grafo g = new Grafo(false);
        int n = 100_000;
        for (int i = 0; i < n - 1; i++) g.adicionarAresta("v" + i, "v" + (i + 1), 1);
        ResultadoCaminho r = new Buscas(g).dfs("v0", "v" + (n - 1));
        assertEquals(n - 1, r.getCusto());
        assertEquals(n, r.getNosVisitados());
    }
}
