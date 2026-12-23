#!/bin/sh
set -eu

if [ "$#" -lt 1 ] || [ "$#" -gt 2 ]; then
  printf 'Usage: %s /path/to/DailyLimit.AppImage [icon.png]\n' "$0" >&2
  exit 2
fi

appimage=$(realpath "$1")
script_dir=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
icon_source=${2:-"$script_dir/icon.png"}
if [ ! -f "$icon_source" ] && [ -f "$script_dir/../assets/icon.png" ]; then
  icon_source="$script_dir/../assets/icon.png"
fi

if [ ! -f "$appimage" ]; then
  printf 'AppImage not found: %s\n' "$appimage" >&2
  exit 1
fi
if [ ! -f "$icon_source" ]; then
  printf 'Icon not found: %s\n' "$icon_source" >&2
  exit 1
fi

install_dir="$HOME/.local/opt/daily-limit"
icon_dir="$HOME/.local/share/icons/hicolor/512x512/apps"
applications_dir="$HOME/.local/share/applications"

mkdir -p "$install_dir" "$icon_dir" "$applications_dir"
install -m 755 "$appimage" "$install_dir/DailyLimit.AppImage"
install -m 644 "$icon_source" "$icon_dir/daily-limit.png"

appimage_exec=$(printf '%s' "$install_dir/DailyLimit.AppImage" | sed 's/\\/\\\\/g; s/"/\\"/g')
desktop_file="$applications_dir/daily-limit.desktop"
cat > "$desktop_file" <<EOF
[Desktop Entry]
Type=Application
Name=Дневник питания
Comment=Локальный дневник питания
Exec="$appimage_exec" %U
Icon=daily-limit
Terminal=false
Categories=Utility;
EOF
chmod +x "$desktop_file"

desktop_dir=$(xdg-user-dir DESKTOP 2>/dev/null || printf '%s\n' "$HOME/Desktop")
if [ -d "$desktop_dir" ]; then
  install -m 755 "$desktop_file" "$desktop_dir/Дневник питания.desktop"
fi

printf 'Установлено. Ярлык добавлен в меню приложений'
if [ -d "$desktop_dir" ]; then
  printf ' и на рабочий стол'
fi
printf '.\n'
