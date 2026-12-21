#!/bin/sh
set -eu
GRADLE_VERSION=8.14.3
BASE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
DIST_DIR="${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper/dists/gragevisuals-gradle-${GRADLE_VERSION}"
GRADLE="$DIST_DIR/gradle-${GRADLE_VERSION}/bin/gradle"
if [ ! -x "$GRADLE" ]; then
    mkdir -p "$DIST_DIR"
    ARCHIVE="$DIST_DIR/gradle-${GRADLE_VERSION}-bin.zip"
    if command -v curl >/dev/null 2>&1; then
        curl -fL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "$ARCHIVE"
    else
        wget -O "$ARCHIVE" "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
    fi
    unzip -q -o "$ARCHIVE" -d "$DIST_DIR"
    rm -f "$ARCHIVE"
fi
exec "$GRADLE" -p "$BASE_DIR" "$@"
