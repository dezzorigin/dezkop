#!/bin/bash
# dezkop! — jalankan aplikasi (compile dulu bila perlu).
# Butuh JDK 17+ (javac + java di PATH).
#
# PENTING (laptop Nabil, niri/Wayland + XWayland): Java butuh flag ini
# supaya jendela Swing ke-paint. Tanpa ini jendela tampil putih kosong
# (terbukti 30 Nov 2026: semua jendela Swing blank, EDT hidup, repaint
# tidak mempan; _JAVA_AWT_WM_NONREPARENTING=1 langsung memperbaiki).
export _JAVA_AWT_WM_NONREPARENTING=1
set -e
cd "$(dirname "$0")"
if ! command -v javac >/dev/null 2>&1; then
  echo "JDK tidak ditemukan. Install JDK 17+ dulu (https://adoptium.net)."
  exit 1
fi
mkdir -p out
javac --release 17 -d out $(find src -name "*.java")
java -cp out dezkop.Main
