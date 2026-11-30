@echo off
REM dezkop! — jalankan aplikasi (compile dulu bila perlu).
REM Butuh JDK 17+ (javac + java di PATH).
cd /d %~dp0
where javac >nul 2>&1 || (echo JDK tidak ditemukan. Install JDK 17+ dulu. & exit /b 1)
if not exist out mkdir out
javac --release 17 -d out src\dezkop\*.java src\dezkop\ui\*.java || exit /b 1
java -cp out dezkop.Main
