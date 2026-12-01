@echo off
REM Build: compile, run the tests, make UMS.jar (needs a JDK 17+)
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java test\*.java > out\sources.txt
javac --release 17 -encoding UTF-8 -d out @out\sources.txt || exit /b 1
java -cp out ums.UmsTests || exit /b 1
echo Main-Class: ums.Main> out\manifest.txt
jar cfm UMS.jar out\manifest.txt -C out ums
echo Built UMS.jar
