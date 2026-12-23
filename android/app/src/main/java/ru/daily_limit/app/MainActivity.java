package ru.daily_limit.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private static final int FILE_CHOOSER_REQUEST = 1;
    private static final int SAVE_CSV_REQUEST = 2;

    private WebView webView;
    private ValueCallback<Uri[]> fileChooserCallback;
    private String pendingCsv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setAllowFileAccessFromFileURLs(false);
        webView.getSettings().setAllowUniversalAccessFromFileURLs(false);
        webView.addJavascriptInterface(new DownloadBridge(), "AndroidDownload");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    android.webkit.WebResourceRequest request
            ) {
                Uri uri = request.getUrl();
                return !"file".equals(uri.getScheme())
                        || uri.getPath() == null
                        || !uri.getPath().startsWith("/android_asset/www/");
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    WebChromeClient.FileChooserParams params
            ) {
                if (fileChooserCallback != null) {
                    fileChooserCallback.onReceiveValue(null);
                }
                fileChooserCallback = callback;

                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                startActivityForResult(
                        Intent.createChooser(intent, "Выберите фото блюда"),
                        FILE_CHOOSER_REQUEST
                );
                return true;
            }
        });

        setContentView(webView);
        webView.loadUrl("file:///android_asset/www/Index.html");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SAVE_CSV_REQUEST) {
            saveCsvResult(resultCode, data);
            return;
        }
        if (requestCode != FILE_CHOOSER_REQUEST || fileChooserCallback == null) return;

        Uri result = resultCode == RESULT_OK && data != null ? data.getData() : null;
        fileChooserCallback.onReceiveValue(
                result == null ? null : new Uri[] { result }
        );
        fileChooserCallback = null;
    }

    private void saveCsvResult(int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null || data.getData() == null || pendingCsv == null) {
            pendingCsv = null;
            return;
        }

        try (OutputStream output = getContentResolver().openOutputStream(data.getData())) {
            if (output == null) throw new IOException("Unable to open the selected file");
            output.write(pendingCsv.getBytes(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            Toast.makeText(this, "Не удалось сохранить CSV-файл", Toast.LENGTH_LONG).show();
        } finally {
            pendingCsv = null;
        }
    }

    private final class DownloadBridge {
        @JavascriptInterface
        public void saveCsv(String csv, String fileName) {
            runOnUiThread(() -> {
                pendingCsv = csv;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("text/csv");
                intent.putExtra(
                        Intent.EXTRA_TITLE,
                        fileName.replaceAll("[^A-Za-z0-9._-]", "_")
                );
                startActivityForResult(intent, SAVE_CSV_REQUEST);
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
