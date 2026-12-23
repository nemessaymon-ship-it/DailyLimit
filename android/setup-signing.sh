#!/usr/bin/env bash
set -euo pipefail

repo="nemessaymon-ship-it/DailyLimit"
alias_name="daily-limit"
script_dir="$(cd -- "$(dirname -- "$0")" && pwd)"
keystore="$script_dir/daily-limit-upload.jks"

for command in gh keytool base64; do
  if ! command -v "$command" >/dev/null 2>&1; then
    printf 'Required command not found: %s\n' "$command" >&2
    exit 1
  fi
done

gh auth status >/dev/null

umask 077
if [ ! -e "$keystore" ]; then
  keytool -genkeypair -v \
    -keystore "$keystore" \
    -alias "$alias_name" \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=DailyLimit"
else
  printf 'Using the existing signing key: %s\n' "$keystore"
fi
chmod 600 "$keystore"

read -r -s -p "Keystore password: " store_password
printf '\n'
read -r -s -p "Key password: " key_password
printf '\n'
if [ -z "$store_password" ] || [ -z "$key_password" ]; then
  printf 'Passwords cannot be empty.\n' >&2
  exit 1
fi

base64 < "$keystore" | tr -d '\n' |
  gh secret set ANDROID_KEYSTORE_BASE64 --repo "$repo"
printf '%s' "$store_password" |
  gh secret set ANDROID_KEYSTORE_PASSWORD --repo "$repo"
printf '%s' "$alias_name" |
  gh secret set ANDROID_KEY_ALIAS --repo "$repo"
printf '%s' "$key_password" |
  gh secret set ANDROID_KEY_PASSWORD --repo "$repo"

printf 'Android signing secrets configured for %s.\n' "$repo"
printf 'Keep this key and a backup safe: %s\n' "$keystore"
