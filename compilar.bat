@echo off

cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
if not exist dist mkdir dist

javac -encoding UTF-8 -d bin -sourcepath src src\br\ufc\crateus\abrigo\Main.java
if errorlevel 1 (
  echo Erro de compilacao.
  pause
  exit /b 1
)
jar --create --file dist\LarDePatas.jar --main-class br.ufc.crateus.abrigo.Main -C bin .
echo Compilacao concluida: bin\ e dist\LarDePatas.jar
