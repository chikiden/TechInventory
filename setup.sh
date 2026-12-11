#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")" && pwd)"
cache="${HOME}/.cache/techinventory-gradle"
mkdir -p "$cache"
if [ ! -x "$cache/gradle-8.7/bin/gradle" ]; then
  curl -fL https://services.gradle.org/distributions/gradle-8.7-bin.zip -o "$cache/gradle.zip"
  unzip -o "$cache/gradle.zip" -d "$cache"
fi
mkdir -p "$cache/wrapper-project"
printf "rootProject.name = 'wrapper-bootstrap'\n" > "$cache/wrapper-project/settings.gradle"
"$cache/gradle-8.7/bin/gradle" -p "$cache/wrapper-project" wrapper --gradle-version 8.7 --distribution-type bin
cp "$cache/wrapper-project/gradlew" "$cache/wrapper-project/gradlew.bat" "$root/"
cp "$cache/wrapper-project/gradle/wrapper/"* "$root/gradle/wrapper/"
chmod +x "$root/gradlew"
