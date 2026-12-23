const { app, BrowserWindow, protocol } = require('electron');
const fs = require('node:fs/promises');
const path = require('node:path');

protocol.registerSchemesAsPrivileged([
  { scheme: 'daily-limit', privileges: { standard: true, secure: true } }
]);

async function createWindow() {
  const window = new BrowserWindow({
    width: 1100,
    height: 900,
    minWidth: 360,
    minHeight: 600,
    autoHideMenuBar: true,
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true
    }
  });

  await window.loadURL('daily-limit://app/');
}

app.whenReady().then(async () => {
  protocol.handle('daily-limit', async (request) => {
    const url = new URL(request.url);
    if (url.hostname !== 'app' || url.pathname !== '/') {
      return new Response('Not found', { status: 404 });
    }

    const html = await fs.readFile(path.join(__dirname, 'Index.html'));
    return new Response(html, {
      headers: { 'Content-Type': 'text/html; charset=utf-8' }
    });
  });

  await createWindow();

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});
