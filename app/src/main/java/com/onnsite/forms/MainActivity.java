package com.onnsite.forms;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ClipData;
import android.net.Uri;
import android.print.PrintManager;
import android.print.PrintAttributes;
import android.webkit.*;
import android.util.Base64;
import android.widget.Toast;
import android.database.Cursor;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
  private static final String LOCAL_HOST = "appassets.androidplatform.net";
  private WebView web;
  private ValueCallback<Uri[]> fileCallback;
  private static final int PICK_FILE = 501;

  @Override public void onCreate(Bundle savedState) {
    super.onCreate(savedState);
    web = new WebView(this);
    WebSettings settings = web.getSettings();
    settings.setJavaScriptEnabled(true);
    settings.setDomStorageEnabled(true);
    settings.setAllowFileAccess(false);
    settings.setAllowContentAccess(false);
    settings.setJavaScriptCanOpenWindowsAutomatically(false);
    settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    settings.setBuiltInZoomControls(false);
    web.addJavascriptInterface(new AndroidBridge(), "AndroidForms");
    web.setWebViewClient(new WebViewClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        Uri uri = request.getUrl();
        if (!LOCAL_HOST.equals(uri.getHost())) return super.shouldInterceptRequest(view, request);
        String path = uri.getPath() == null ? "/" : uri.getPath();
        if (path.equals("/")) path = "/index.html";
        if (path.contains("..")) return new WebResourceResponse("text/plain", "UTF-8", null);
        try {
          InputStream stream = getAssets().open(path.substring(1));
          String mime = path.endsWith(".html") ? "text/html" : path.endsWith(".css") ? "text/css" : path.endsWith(".js") ? "application/javascript" : path.endsWith(".png") ? "image/png" : path.endsWith(".jpg") ? "image/jpeg" : "application/octet-stream";
          return new WebResourceResponse(mime, "UTF-8", stream);
        } catch (Exception e) {
          return new WebResourceResponse("text/plain", "UTF-8", null);
        }
      }
      @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        Uri uri = request.getUrl();
        if (LOCAL_HOST.equals(uri.getHost())) return false;
        if ("https".equals(uri.getScheme()) && ("accounts.google.com".equals(uri.getHost()) || "www.google.com".equals(uri.getHost()))) return false;
        try {
          Intent intent = new Intent(Intent.ACTION_VIEW, uri);
          startActivity(intent);
        } catch (Exception ignored) {}
        return true;
      }
    });
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
        if (fileCallback != null) fileCallback.onReceiveValue(null);
        fileCallback = callback;
        try {
          startActivityForResult(params.createIntent(), PICK_FILE);
          return true;
        } catch (Exception e) {
          fileCallback = null;
          return false;
        }
      }
    });
    setContentView(web);
    web.loadUrl("https://" + LOCAL_HOST + "/index.html");
  }

  private void toast(String value) {
    runOnUiThread(() -> Toast.makeText(this, value, Toast.LENGTH_LONG).show());
  }

  private String safeFileName(String value) {
    String n = value == null ? "OnnSite_Form.pdf" : value.replaceAll("[^A-Za-z0-9._-]", "_");
    if (!n.toLowerCase().endsWith(".pdf")) n += ".pdf";
    if (n.length() > 90) n = n.substring(0, 86) + ".pdf";
    return n;
  }

  public class AndroidBridge {
    @JavascriptInterface public void savePdf(String b64, String requestedName) {
      try {
        String name = safeFileName(requestedName);
        byte[] data = Base64.decode(b64, Base64.DEFAULT);
        if (Build.VERSION.SDK_INT >= 29) {
          ContentValues values = new ContentValues();
          values.put(MediaStore.Downloads.DISPLAY_NAME, name);
          values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
          values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Onn Site Forms");
          Uri dest = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
          if (dest == null) throw new Exception("Cannot create Downloads entry");
          try (OutputStream stream = getContentResolver().openOutputStream(dest)) {
            if (stream == null) throw new Exception("Cannot open Downloads entry");
            stream.write(data);
          }
          toast("PDF saved to Downloads / Onn Site Forms");
        } else {
          File dir = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Onn Site Forms");
          if (!dir.exists() && !dir.mkdirs()) throw new Exception("Cannot create documents folder");
          try (FileOutputStream out = new FileOutputStream(new File(dir, name))) { out.write(data); }
          toast("PDF saved in app Documents / Onn Site Forms");
        }
      } catch (Exception e) { toast("PDF save failed: " + e.getMessage()); }
    }

    @JavascriptInterface public void sharePdf(String b64, String requestedName, String recipient, String subject, String body) {
      try {
        String name = safeFileName(requestedName);
        File dir = new File(getCacheDir(), "shared");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("Cannot prepare attachment");
        File file = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(file)) {
          out.write(Base64.decode(b64, Base64.DEFAULT));
        }
        Uri content = Uri.parse("content://" + getPackageName() + ".share/" + Uri.encode(name));
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_STREAM, content);
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipient});
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);
        intent.setClipData(ClipData.newUri(getContentResolver(), name, content));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        runOnUiThread(() -> {
          try { startActivity(Intent.createChooser(intent, "Send repair form with PDF")); }
          catch (Exception e) { toast("No email app available: " + e.getMessage()); }
        });
      } catch (Exception e) { toast("Sharing failed: " + e.getMessage()); }
    }

    @JavascriptInterface public void printPage() {
      runOnUiThread(() -> {
        try {
          PrintManager manager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
          manager.print("Onn Site Repair Form", web.createPrintDocumentAdapter("Onn Site Repair Form"),
              new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.NA_LETTER).build());
        } catch (Exception e) { toast("Printing unavailable: " + e.getMessage()); }
      });
    }
  }

  @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode == PICK_FILE && fileCallback != null) {
      fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data));
      fileCallback = null;
    }
  }
  @Override public void onBackPressed() {
    if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
  }
}
