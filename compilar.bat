@echo off
REM Script de compilación para Windows

echo Compilando Sistema de Vuelos SATENA...

REM Compilar todo con los jars en lib (SQLite, SLF4J, etc.)
javac -cp "lib/*" -d bin src/*.java src/com/satena/model/*.java src/com/satena/database/*.java src/com/satena/dao/*.java src/com/satena/gui/*.java src/com/satena/util/*.java src/com/satena/service/*.java

echo.
echo Compilación completada
echo.
pause
