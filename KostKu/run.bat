@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
echo Mengompilasi source code KostKu...
javac -encoding UTF-8 -cp "lib/*" -sourcepath src -d bin src\id\ac\telkom\kostku\App.java
if errorlevel 1 (
    echo Kompilasi gagal!
    pause
    exit /b 1
)
echo Menjalankan KostKu CLI...
java -cp "bin;lib/*" id.ac.telkom.kostku.App
