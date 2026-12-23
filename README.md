# DailyLimit

## Linux AppImage

The app can be run as a standalone Linux window and keeps its entries and
settings locally on the computer. To build it locally, install Node.js 22 or
newer and run:

```sh
npm ci
npm run dist
```

The AppImage is created in `dist/`. To add it to the applications menu and,
when available, the desktop, run the installer locally:

```sh
sh scripts/install-appimage.sh ./dist/DailyLimit-1.0.0-x86_64.AppImage
```

The installer copies the AppImage to `~/.local/opt/daily-limit` and creates a
desktop launcher. You can also download the `DailyLimit-AppImage` artifact from
the **Build Linux AppImage** workflow in GitHub Actions; start that workflow
manually or push a `v*` tag. The artifact includes the AppImage, icon, and
installer script. From the downloaded artifact directory, run:

```sh
sh install-appimage.sh ./DailyLimit-1.0.0-x86_64.AppImage
```

If the desktop environment blocks newly copied launchers, choose **Allow
Launching** from the launcher's context menu.
