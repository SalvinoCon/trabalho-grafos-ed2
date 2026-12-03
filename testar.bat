@echo off
call compilar.bat
java -cp "out;lib/*" org.junit.runner.JUnitCore grafo.GrafoTest grafo.BuscasTest
