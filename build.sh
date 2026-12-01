#!/usr/bin/env bash
# Build: compile, run the 25 logic tests, make UMS.jar
set -e
cd "$(dirname "$0")"
if [ -x /opt/homebrew/opt/openjdk/bin/javac ]; then export PATH="/opt/homebrew/opt/openjdk/bin:$PATH"; fi
rm -rf out && mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src test -name "*.java")
java -cp out ums.UmsTests
printf "Main-Class: ums.Main\n" > out/manifest.txt
jar cfm UMS.jar out/manifest.txt -C out ums
echo "Built UMS.jar  ->  java -jar UMS.jar   (--demo for the guided demo, --console for the text menu)"
