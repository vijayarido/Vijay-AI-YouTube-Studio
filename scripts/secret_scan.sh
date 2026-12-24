#!/usr/bin/env bash
# Fails if a likely secret is found in tracked files.
set -u
cd "$(dirname "$0")/.."

PATTERN='(AIza[0-9A-Za-z_-]{35}|sk-[0-9A-Za-z]{20,}|gsk_[0-9A-Za-z]{20,}|ya29\.[0-9A-Za-z_-]{20,}|-----BEGIN (RSA |EC )?PRIVATE KEY-----)'

hits=$(grep -rEnI --exclude-dir=.git --exclude-dir=build --exclude-dir=.gradle --exclude='*.md' "$PATTERN" . || true)
if [ -n "$hits" ]; then
  echo "Potential secret found:"
  echo "$hits"
  exit 1
fi

for f in $(git ls-files 2>/dev/null | grep -E '\.(jks|keystore|apk|aab)$|(^|/)\.env$|local\.properties$'); do
  echo "Forbidden tracked file: $f"
  exit 1
done

echo "Secret scan clean."
