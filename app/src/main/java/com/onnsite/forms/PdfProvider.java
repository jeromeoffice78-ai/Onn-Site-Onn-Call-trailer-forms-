package com.onnsite.forms;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

public class PdfProvider extends ContentProvider {
  @Override public boolean onCreate() { return true; }
  private File resolve(Uri uri) throws FileNotFoundException {
    String basename = uri.getLastPathSegment();
    if (basename == null || basename.contains("/") || basename.contains("\\") || basename.contains("..")) throw new FileNotFoundException();
    File f = new File(new File(getContext().getCacheDir(), "shared"), basename);
    if (!f.isFile()) throw new FileNotFoundException();
    return f;
  }
  @Override public String getType(Uri uri) { return "application/pdf"; }
  @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
    return ParcelFileDescriptor.open(resolve(uri), ParcelFileDescriptor.MODE_READ_ONLY);
  }
  @Override public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
    String[] cols = projection == null ? new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE} : projection;
    MatrixCursor cursor = new MatrixCursor(cols);
    try {
      File f = resolve(uri);
      Object[] row = new Object[cols.length];
      for (int i=0; i<cols.length; i++) {
        if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) row[i] = f.getName();
        else if (OpenableColumns.SIZE.equals(cols[i])) row[i] = f.length();
      }
      cursor.addRow(row);
    } catch (Exception ignored) {}
    return cursor;
  }
  @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
  @Override public int delete(Uri uri, String selection, String[] selectionArgs) { throw new UnsupportedOperationException(); }
  @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { throw new UnsupportedOperationException(); }
}
