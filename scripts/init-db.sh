#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if command -v mvn >/dev/null 2>&1; then MVN=mvn; else MVN=./mvnw; fi
"$MVN" -q -DskipTests compile dependency:build-classpath -Dmdep.outputFile=target/runtime-classpath.txt -Dmdep.includeScope=runtime
mkdir -p data
SEP=':'
case "$(uname -s 2>/dev/null || echo unknown)" in MINGW*|MSYS*|CYGWIN*) SEP=';' ;; esac
CP="target/classes${SEP}$(cat target/runtime-classpath.txt)"
java -cp "$CP" org.h2.tools.RunScript -url 'jdbc:h2:file:./data/accessdb' -user sa -script scripts/init.sql
java -cp "$CP" org.h2.tools.RunScript -url 'jdbc:h2:file:./data/accessdb' -user sa -script scripts/fill.sql
echo "База данных инициализирована: data/accessdb"
