#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
base=app/src/main/java/com/esoislamerpothe/app
compiler=(javac --release 17)
if ! command -v javac >/dev/null; then compiler=(java --module jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17); fi
"${compiler[@]}" -encoding UTF-8 -d "$out" "$base/core/backup/BackupCodec.java" "$base/core/calendar/MonthGrid.java" "$base/core/quran/QuranSearch.java" "$base/core/zakat/ZakatEstimate.java" scripts/CoreSmoke.java scripts/Release3Smoke.java
java -cp "$out" CoreSmoke

java -cp "$out" Release3Smoke
