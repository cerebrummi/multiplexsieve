#!/bin/sh
set -eu
cd "$(dirname "$0")"
src=..
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
dir=$(pwd)
cd "$src"
find src/main/java/multiplex_sieve -name '*.java' -print > "$out/sources"
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out" @"$out/sources" "$dir/Verify.java" "$dir/Boundary.java"
cd "$dir"
java -Xmx256m -cp "$out" Verify
java -Xmx1200m -cp "$out" Boundary
python3 profiles.py
