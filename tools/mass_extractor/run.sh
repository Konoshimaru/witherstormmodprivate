#!/bin/sh
# Records the cubes of an original (1.20.1) body model class that could not be decompiled.
# Usage: ./run.sh <classes dir> <fully.qualified.Class> <scale param> <out file>
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
mkdir -p "$HERE/build"
javac -d "$HERE/build" $(find "$HERE/stubs" -name '*.java') "$HERE/Extract.java"
java -cp "$HERE/build:$1" Extract "$2" "$3" "$4"
