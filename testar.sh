#!/bin/sh
./compilar.sh && java -cp "out:lib/*" org.junit.runner.JUnitCore grafo.GrafoTest grafo.BuscasTest
