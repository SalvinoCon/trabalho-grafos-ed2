#!/bin/sh
rm -rf out
javac -encoding UTF-8 -d out -cp "lib/*" src/grafo/*.java src/benchmark/*.java src/Main.java test/grafo/*.java
