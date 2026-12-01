@echo off
REM Opens the app (needs Java 17+). The Windows download on the Releases page needs no Java.
start "" javaw -jar "%~dp0UMS.jar"
