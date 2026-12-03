@echo off
call compilar.bat
java -Xmx2g -cp out benchmark.Benchmark
python scripts\graficos.py
