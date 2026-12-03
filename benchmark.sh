#!/bin/sh
./compilar.sh && java -Xmx2g -cp out benchmark.Benchmark && python3 scripts/graficos.py
