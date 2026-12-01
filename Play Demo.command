#!/bin/zsh
# Double-click to open the University Management System.
cd "$(dirname "$0")"
if [ -x /opt/homebrew/opt/openjdk/bin/java ]; then JAVA=/opt/homebrew/opt/openjdk/bin/java; else JAVA=java; fi
"$JAVA" -jar UMS.jar --demo &
disown
