"""
Gera os gráficos comparativos a partir de resultados/benchmark.csv (dados REAIS do Benchmark.java).
Uso:  python scripts/graficos.py
Precisa de: matplotlib  (pip install matplotlib)
"""
import csv
from collections import defaultdict
from statistics import mean
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

CORES = {"BFS": "#257de0", "DFS": "#f47230", "DFS-Recursivo": "#00b894", "Dijkstra": "#f2a600"}
MARCAS = {"BFS": "o", "DFS": "s", "DFS-Recursivo": "^", "Dijkstra": "D"}
ALGS = ["BFS", "DFS", "DFS-Recursivo", "Dijkstra"]
CENARIOS = [("uniforme", "Cenário 1 — pesos = 1"),
            ("variado", "Cenário 2 — pesos 1..100"),
            ("cadeia", "Cenário 3 — cadeia longa")]
TEXTO, TEXTO2, GRADE = "#1f1f1f", "#6b6b6b", "#e6e6e6"

plt.rcParams.update({
    "font.size": 9, "axes.edgecolor": GRADE, "axes.labelcolor": TEXTO2,
    "xtick.color": TEXTO2, "ytick.color": TEXTO2, "axes.titlesize": 10,
    "axes.titlecolor": TEXTO, "axes.spines.top": False, "axes.spines.right": False,
})

linhas = list(csv.DictReader(open("resultados/benchmark.csv", encoding="utf-8")))
# agrupa: (cenario, V, algoritmo) -> lista de linhas
grupos = defaultdict(list)
for l in linhas:
    grupos[(l["cenario"], int(l["V"]), l["algoritmo"])].append(l)
TAMANHOS = sorted({int(l["V"]) for l in linhas})


def serie(cenario, alg, campo):
    """Média entre os pares origem/destino. Só plota o ponto se nenhum par estourou a pilha."""
    xs, ys, estouros = [], [], []
    for v in TAMANHOS:
        g = grupos[(cenario, v, alg)]
        if not g:
            continue
        if any(l["status"] != "OK" for l in g):
            estouros.append(v)
            continue
        xs.append(v)
        ys.append(mean(float(l[campo]) for l in g))
    return xs, ys, estouros


def painel_por_cenario(campo, titulo_y, arquivo, titulo):
    fig, eixos = plt.subplots(1, 3, figsize=(10, 3.4), sharey=True)
    for ax, (cen, nome) in zip(eixos, CENARIOS):
        for alg in ALGS:
            xs, ys, est = serie(cen, alg, campo)
            if xs:
                ax.plot(xs, ys, color=CORES[alg], marker=MARCAS[alg], markersize=6,
                        linewidth=2, label=alg)
            for v in est:
                ax.plot([v], [0.97], transform=ax.get_xaxis_transform(), marker="x",
                        color=CORES["DFS-Recursivo"], markersize=8, mew=2, linestyle="none")
        ax.set_xscale("log"); ax.set_yscale("log")
        ax.set_xticks(TAMANHOS); ax.set_xticklabels([f"{v:,}".replace(",", ".") for v in TAMANHOS])
        ax.minorticks_off()
        ax.set_title(nome, loc="left")
        ax.set_xlabel("vértices (V)")
        ax.grid(True, color=GRADE, linewidth=0.8)
        if cen == "cadeia" and campo == "max_estrutura":
            ax.text(0.5, 0.12, "BFS, DFS e Dijkstra = 1\n(linhas sobrepostas)", transform=ax.transAxes,
                    ha="center", fontsize=8, color=TEXTO2)
    eixos[0].set_ylabel(titulo_y)
    alcas, rotulos = eixos[0].get_legend_handles_labels()
    alcas.append(plt.Line2D([], [], color=CORES["DFS-Recursivo"], marker="x", mew=2, linestyle="none"))
    rotulos.append("DFS-Recursivo estourou a pilha")
    fig.legend(alcas, rotulos, loc="upper center", ncol=5, frameon=False, bbox_to_anchor=(0.5, 1.0))
    fig.suptitle(titulo, x=0.01, ha="left", y=1.08, fontsize=11, color=TEXTO)
    fig.tight_layout()
    fig.savefig(arquivo, dpi=200, bbox_inches="tight")
    plt.close(fig)
    print("gerado:", arquivo)


painel_por_cenario("tempo_ms", "tempo (ms, escala log)", "resultados/grafico_tempo.png",
                   "Tempo de execução × número de vértices (média de 5 pares; mediana de 15 execuções)")
painel_por_cenario("memoria_kb", "memória alocada pela busca (KB, log)", "resultados/grafico_memoria.png",
                   "Memória alocada pela busca × número de vértices")
painel_por_cenario("max_estrutura", "tamanho máx. da estrutura (log)", "resultados/grafico_estrutura.png",
                   "Tamanho máximo da fila / pilha / heap × número de vértices")

# ---- Cenário 2: rota do BFS x rota do Dijkstra ----
fig, (a1, a2) = plt.subplots(1, 2, figsize=(9, 3.2))
largura = 0.36
pos = range(len(TAMANHOS))
rotulos_v = [f"{v:,}".replace(",", ".") for v in TAMANHOS]
for ax, campo, titulo in [(a1, "saltos", "Número de saltos do caminho"),
                          (a2, "peso_caminho", "Soma dos pesos do caminho")]:
    for k, alg in enumerate(["BFS", "Dijkstra"]):
        vals = [mean(float(l[campo]) for l in grupos[("variado", v, alg)]) for v in TAMANHOS]
        xs = [p + (k - 0.5) * (largura + 0.02) for p in pos]
        barras = ax.bar(xs, vals, width=largura, color=CORES[alg], label=alg, edgecolor="white", linewidth=1)
        for x, y in zip(xs, vals):
            ax.text(x, y, f"{y:.0f}", ha="center", va="bottom", fontsize=8, color=TEXTO)
    ax.set_xticks(list(pos)); ax.set_xticklabels(rotulos_v)
    ax.set_xlabel("vértices (V)"); ax.set_title(titulo, loc="left")
    ax.grid(True, axis="y", color=GRADE, linewidth=0.8); ax.set_axisbelow(True)
a1.legend(frameon=False)
fig.suptitle("Cenário 2 (pesos 1..100): BFS minimiza saltos, Dijkstra minimiza custo (média de 5 pares)",
             x=0.01, ha="left", fontsize=11, color=TEXTO)
fig.tight_layout()
fig.savefig("resultados/grafico_cenario2_rotas.png", dpi=200, bbox_inches="tight")
plt.close(fig)
print("gerado: resultados/grafico_cenario2_rotas.png")

# ---- Memória do grafo (lista de adjacência) ----
mem = list(csv.DictReader(open("resultados/memoria_grafos.csv", encoding="utf-8")))
fig, ax = plt.subplots(figsize=(5, 3.2))
for cen, nome, cor in [("uniforme", "aleatório (E = 3V)", "#257de0"), ("cadeia", "cadeia (E = V−1)", "#f47230")]:
    pts = [(int(m["V"]), float(m["memoria_grafo_mb"])) for m in mem if m["cenario"] == cen]
    ax.plot([p[0] for p in pts], [p[1] for p in pts], marker="o", color=cor, linewidth=2, label=nome)
    ax.annotate(f"{pts[-1][1]:.1f} MB", pts[-1], xytext=(4, 0), textcoords="offset points",
                va="center", fontsize=8, color=TEXTO)
ax.set_xlabel("vértices (V)"); ax.set_ylabel("memória do grafo (MB)")
ax.set_title("Memória da lista de adjacência cresce ~ linear (V + E)", loc="left")
ax.grid(True, color=GRADE, linewidth=0.8); ax.legend(frameon=False)
fig.tight_layout()
fig.savefig("resultados/grafico_memoria_grafo.png", dpi=200, bbox_inches="tight")
plt.close(fig)
print("gerado: resultados/grafico_memoria_grafo.png")
