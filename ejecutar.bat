@echo off
REM Script de ejecución para Windows

echo Ejecutando Sistema de Vuelos SATENA...
java -cp bin;lib/sqlite-jdbc-3.44.0.0.jar;lib/slf4j-api-2.0.9.jar;lib/slf4j-simple-2.0.9.jar Main
pause
