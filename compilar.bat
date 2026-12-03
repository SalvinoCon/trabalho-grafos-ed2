@echo off
if exist out rmdir /s /q out
javac -encoding UTF-8 -d out -cp "lib/*" src\grafo\*.java src\benchmark\*.java src\Main.java test\grafo\*.java
