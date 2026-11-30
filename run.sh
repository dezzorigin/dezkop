#!/bin/bash
# dezkop! — jalankan aplikasi (compile dulu bila perlu).
# Butuh JDK 17+ (javac + java di PATH).
set -e
cd "$(dirname "$0")"
if ! command -v javac >/dev/null 2>&1; then
  echo "JDK tidak ditemukan. Install JDK 17+ dulu (https://adoptium.net)."
  exit 1
fi
mkdir -p out
javac --release 17 -d out $(find src -name "*.java")
java -cp out dezkop.Main
