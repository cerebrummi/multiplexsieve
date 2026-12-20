#!/bin/sh
set -eu
cd "$(dirname "$0")"
src=..
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
dir=$(pwd)
cd "$src"
find src/main/java/multiplex_sieve -name '*.java' -print > "$out/sources"
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out" @"$out/sources" "$dir/Verify.java" "$dir/Boundary.java" "$dir/BandTest.java" "$dir/ZoneTest.java"
cd "$dir"
java -ea -cp "$out" BandTest
java -Xmx1g -cp "$out" Verify
java -Xmx128m -cp "$out" Boundary
java -Xmx128m -cp "$out" ZoneTest
python3 profiles.py
