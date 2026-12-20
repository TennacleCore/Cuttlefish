#!/bin/sh
# Usage: recorder/record.sh <MCP-919 checkout>. Needs a JDK 21 or newer on the path, or in JAVA_HOME.
set -e
cd "$(dirname "$0")/.."
mcp=$1
java=${JAVA_HOME:+$JAVA_HOME/bin/}
case $(uname) in MINGW* | MSYS*) sep=';' ;; *) sep=: ;; esac
libraries=$(find "$mcp/jars/libraries" -name '*.jar' | tr '\n' "$sep")
out=recorder/build
if [ ! -d "$out/client" ]; then
    mkdir -p "$out/patched"
    find "$mcp/src/minecraft" -name '*.java' ! -name Cartesian.java > "$out/sources"
    # a cast newer compilers refuse
    sed 's/(Iterator<T\[\]>)(this/(Iterator<T[]>)(Iterator)(this/' "$mcp/src/minecraft/net/minecraft/util/Cartesian.java" > "$out/patched/Cartesian.java"
    echo "$out/patched/Cartesian.java" >> "$out/sources"
    "${java}javac" -nowarn --release 8 -encoding UTF-8 -proc:none -cp "$libraries" -d "$out/client.part" "@$out/sources"
    mv "$out/client.part" "$out/client"
fi
# in a file: Git Bash rewrites paths in an argument this long
echo "-cp \"$out/recorder$sep$out/client$sep$libraries$mcp/jars/versions/1.8.9/1.8.9.jar\"" > "$out/classpath"
"${java}javac" -nowarn -XDignore.symbol.file -d "$out/recorder" "@$out/classpath" recorder/src/*.java
"${java}java" "@$out/classpath" Recorder . shapes &
shapes=$!
"${java}java" "@$out/classpath" Recorder . mining
"${java}java" "@$out/classpath" Recorder . courses
wait $shapes
