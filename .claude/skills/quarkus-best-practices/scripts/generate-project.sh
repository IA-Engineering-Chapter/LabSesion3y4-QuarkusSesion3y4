#!/usr/bin/env bash
# Genera un proyecto Quarkus desde code.quarkus.io en el directorio actual (workspace).
# Uso: bash generate-project.sh [stream]   (por defecto io.quarkus.platform:3.40)
set -euo pipefail

STREAM="${1:-io.quarkus.platform:3.40}"
GROUP_ID="com.andres.course.claude.quarkus"
# code.quarkus.io exige ^[a-z][a-z0-9-._]*$ : nombre del workspace en minúsculas, sin caracteres inválidos
ARTIFACT_ID="$(basename "$PWD" | tr '[:upper:]' '[:lower:]' | tr -c 'a-z0-9._\n-' '-')"
JAVA_VERSION="25"
EXTENSIONS=(rest-jackson hibernate-validator smallrye-openapi hibernate-orm-panache jdbc-postgresql)

if [[ -f pom.xml ]]; then
  echo "Ya existe pom.xml en $PWD; no se genera un proyecto nuevo." >&2
  exit 1
fi

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

URL="https://code.quarkus.io/api/download?g=${GROUP_ID}&a=${ARTIFACT_ID}&b=MAVEN&j=${JAVA_VERSION}&S=${STREAM}&nc=true"
for e in "${EXTENSIONS[@]}"; do URL+="&e=${e}"; done

echo "Descargando: $URL"
HTTP_CODE="$(curl -sS -L -o "$TMP/project.zip" -w '%{http_code}' "$URL")"
if [[ "$HTTP_CODE" != "200" ]]; then
  echo "code.quarkus.io respondió HTTP $HTTP_CODE:" >&2
  head -c 500 "$TMP/project.zip" >&2; echo >&2
  exit 1
fi

unzip -q "$TMP/project.zip" -d "$TMP/out"
# Copia sin sobrescribir archivos existentes del workspace (CLAUDE.md, .claude/, etc.)
cp -rn "$TMP/out/${ARTIFACT_ID}/." "$PWD/"
chmod +x "$PWD/mvnw"

echo "Proyecto ${GROUP_ID}:${ARTIFACT_ID} generado (stream ${STREAM}, Java ${JAVA_VERSION})."
grep -E '<quarkus.platform.version>|<packaging>' pom.xml || true
