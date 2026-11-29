#!/usr/bin/env bash
# Compila o código e executa os testes automáticos das regras de negócio
set -e
cd "$(dirname "$0")"
rm -rf bin-teste
mkdir -p bin-teste
javac -encoding UTF-8 -d bin-teste $(find src test -name "*.java")
java -Dstdout.encoding=UTF-8 -cp bin-teste br.ufc.crateus.abrigo.teste.TesteRegrasNegocio
