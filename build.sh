#!/bin/bash
mkdir -p out
find src -name "*.java" | xargs javac --release 21 -d out -sourcepath src
java -cp out university.Main
