#!/usr/bin/env sh
set -eu

cd "$(dirname "$0")/.."
exec mvn -B -ntp compile exec:java \
    -Dexec.mainClass=com.example.psp.Main \
    -Dexec.args="src/test/resources/com/example/psp/prueba-1-tamano.txt"
