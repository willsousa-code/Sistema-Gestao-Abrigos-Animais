
set -e
cd "$(dirname "$0")"
rm -rf bin
mkdir -p bin dist
javac -encoding UTF-8 -d bin $(find src -name "*.java")
jar --create --file dist/LarDePatas.jar --main-class br.ufc.crateus.abrigo.Main -C bin .
echo "Compilação concluída: bin/ e dist/LarDePatas.jar"
