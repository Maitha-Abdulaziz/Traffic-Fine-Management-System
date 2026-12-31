#!/bin/sh
set -eu
cd "$(dirname "$0")"
if [ "$1" = build ]; then
  mkdir -p out
  java -m jdk.compiler/com.sun.tools.javac.Main -d out src/*.java
else
  java -cp "out:h2.jar" "$1"
fi
