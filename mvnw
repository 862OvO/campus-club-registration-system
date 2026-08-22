#!/bin/sh
set -eu

MVNW_VERSION="3.9.9"
MVNW_BASE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
MVNW_ROOT="$MVNW_BASE_DIR/.mvn/wrapper"
MVNW_HOME="$MVNW_ROOT/apache-maven-$MVNW_VERSION"
MVNW_ARCHIVE="$MVNW_ROOT/apache-maven-$MVNW_VERSION-bin.tar.gz"
MVNW_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MVNW_VERSION/apache-maven-$MVNW_VERSION-bin.tar.gz"

if [ ! -x "$MVNW_HOME/bin/mvn" ]; then
  echo "Downloading Apache Maven $MVNW_VERSION..."
  mkdir -p "$MVNW_ROOT"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$MVNW_URL" -o "$MVNW_ARCHIVE"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$MVNW_URL" -O "$MVNW_ARCHIVE"
  else
    echo "curl or wget is required to download Maven." >&2
    exit 1
  fi
  tar -xzf "$MVNW_ARCHIVE" -C "$MVNW_ROOT"
fi

exec "$MVNW_HOME/bin/mvn" "$@"
