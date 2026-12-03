# Trabalho Final — Estrutura de Dados 2 (ESW416)

Grafos ponderados com **lista de adjacência** e os algoritmos **BFS**, **DFS** e **Dijkstra**
implementados à mão em Java. Da biblioteca padrão usamos apenas estruturas básicas:
`ArrayDeque` (fila e pilha) e `PriorityQueue` (heap de mínimo).

Aluno: Fabricio Salvino Martins — UniRV — Prof. Me. Sandro Silva Moreira

## Estrutura

```
src/grafo/
  Aresta.java            destino + peso de uma ligação
  Grafo.java             lista de adjacência; direcionado ou não; exige peso > 0
  LeitorGrafo.java       lê arquivos "V E TIPO" + "origem destino peso" (linhas com # são comentários)
  ResultadoCaminho.java  caminho, custo, nós visitados, tamanho máximo da estrutura
  Buscas.java            bfs(), dfs() (iterativo), dfsRecursivo(), dijkstra()
src/benchmark/
  GeradorGrafos.java     gera os grafos de teste (uniforme, variado, cadeia)
  Benchmark.java         roda os 3 cenários x 3 tamanhos e salva CSV
src/Main.java            demonstração com o grafo do campus
test/grafo/              testes automatizados (JUnit 4)
scripts/graficos.py      gera os gráficos a partir do CSV
dados/campus.txt         exemplo do enunciado
dados/testes/            grafos pequenos usados nos testes
resultados/              CSVs e gráficos gerados pelo benchmark
lib/                     junit-4.13.2.jar e hamcrest-core-1.3.jar
```

## Formato do arquivo de entrada

```
# Metadados: V E TIPO      (TIPO = ND não direcionado, D direcionado)
8 11 ND
# Arestas: u v peso
CampusCentral BlocoEngenharia 3
...
```

> O enunciado só mostra `ND`; a sigla `D` para direcionado foi adotada neste trabalho.

## Como rodar

Requisitos: Java 11+ (testado no Java 21). Para os gráficos: Python 3 + `matplotlib`.

| Ação | Windows | Linux/macOS |
|---|---|---|
| Compilar | `compilar.bat` | `./compilar.sh` |
| Testes | `testar.bat` | `./testar.sh` |
| Demonstração | `java -cp out Main` | `java -cp out Main` |
| Benchmark + gráficos | `benchmark.bat` | `./benchmark.sh` |

A demonstração aceita argumentos: `java -cp out Main arquivo.txt Origem Destino`.

## Saída da demonstração (grafo do campus)

```
BFS:      CampusCentral -> BlocoSaude -> HospitalEscola                  | custo=2  (saltos)
DFS:      CampusCentral -> BlocoEngenharia -> LabIA -> DataCenter -> ServidorBorda -> HospitalEscola | custo=5
Dijkstra: CampusCentral -> DataCenter -> ServidorBorda -> HospitalEscola | custo=14 (soma dos pesos)
```

O BFS acha o caminho com **menos saltos** (2 saltos, mas peso 12+7 = 19).
O Dijkstra acha o caminho **mais barato** (3 saltos, peso 5+4+5 = 14).

## Métricas e decisões

- **Nós visitados**: vértices retirados da estrutura e expandidos (cópias repetidas descartadas não contam).
- **Tamanho máximo da estrutura**: maior tamanho da fila (BFS), pilha (DFS), heap (Dijkstra)
  ou profundidade da recursão (DFS recursivo).
- O DFS iterativo empilha o vértice mesmo que ele já esteja na pilha (marca como visitado ao *desempilhar*);
  por isso a pilha pode passar de V. O Dijkstra usa "remoção preguiçosa": entradas velhas do heap são ignoradas.
- O benchmark faz aquecimento (5 execuções) e usa a **mediana de 15 execuções** por par origem/destino,
  com 5 pares aleatórios por grafo (sementes fixas → reproduzível).
- Memória da busca = bytes alocados pela thread durante a chamada (`getThreadAllocatedBytes`).
