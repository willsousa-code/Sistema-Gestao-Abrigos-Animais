@echo off

cd /d "%~dp0"
chcp 65001 > nul
if exist bin-teste rmdir /s /q bin-teste
mkdir bin-teste
javac -encoding UTF-8 -d bin-teste -sourcepath "src;test" test\br\ufc\crateus\abrigo\teste\TesteRegrasNegocio.java src\br\ufc\crateus\abrigo\Main.java
if errorlevel 1 (
  echo Erro de compilacao.
  pause
  exit /b 1
)
java -Dstdout.encoding=UTF-8 -cp bin-teste br.ufc.crateus.abrigo.teste.TesteRegrasNegocio
pause
