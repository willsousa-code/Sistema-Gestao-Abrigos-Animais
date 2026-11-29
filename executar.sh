
set -e
cd "$(dirname "$0")"
if [ ! -f dist/LarDePatas.jar ]; then
  ./compilar.sh
fi
java -Dfile.encoding=UTF-8 -jar dist/LarDePatas.jar
