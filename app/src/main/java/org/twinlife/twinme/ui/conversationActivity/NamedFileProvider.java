/*
 *  Copyright (c) 2018-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Yannis Le Gal (Yannis.LeGal@twin.life)
 *   Christian Jacquemot (Christian.Jacquemot@twinlife-systems.com)
 *   Romain Kolb (romain.kolb@skyrock.com)
 *   Stephane Carrez (Stephane.Carrez@twin.life)
 */

package org.twinlife.twinme.ui.conversationActivity;

import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.util.Log;
import android.webkit.MimeTypeMap;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Content provider used to export a file to another application with a specific name.
 * <p>
 * Each exported file is identified by a random token and its URI has the form
 * <code>content://&lt;authority&gt;/&lt;token&gt;/&lt;name&gt;</code>.  The token cannot be guessed: only
 * the applications that received the URI from the user can designate the file.  The list of exported
 * files is kept in memory, hence a URI is no longer valid after the application is restarted.
 */
public class NamedFileProvider extends ContentProvider {
    private static final String LOG_TAG = "NamedFileProvider";
    private static final boolean DEBUG = false;

    private static final String[] COLUMNS = {
            OpenableColumns.DISPLAY_NAME,
            OpenableColumns.SIZE
    };

    private static final class ExportedFile {
        @NonNull
        private final String mName;
        @NonNull
        private final File mFile;

        ExportedFile(@NonNull String name, @NonNull File file) {

            mName = name;
            mFile = file;
        }
    }

    private static NamedFileProvider mInstance;

    private String mAuthority;
    // Exported files indexed by their random token, protected by synchronized (mFiles).
    private final Map<String, ExportedFile> mFiles = new HashMap<>();

    public static NamedFileProvider getInstance() {

        return mInstance;
    }

    /**
     * Check whether the URI designates a file that was exported by the user with the NamedFileProvider.
     * The URI can be provided by another application: it is accepted only when its authority, its
     * random token and its name match a file that we have exported.
     *
     * @param uri the URI to check.
     * @return true if the URI designates one of our exported files.
     */
    public static boolean isExportedUri(@Nullable Uri uri) {
        if (DEBUG) {
            Log.d(LOG_TAG, "isExportedUri uri=" + uri);
        }

        final NamedFileProvider instance = mInstance;

        return instance != null && instance.getExportedFile(uri) != null;
    }

    private static int modeToMode(String mode) {

        int modeBits;
        switch (mode) {
            case "r":
                modeBits = ParcelFileDescriptor.MODE_READ_ONLY;
                break;

            case "w":
            case "wt":
                modeBits = ParcelFileDescriptor.MODE_WRITE_ONLY | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE;
                break;

            case "wa":
                modeBits = ParcelFileDescriptor.MODE_WRITE_ONLY | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_APPEND;
                break;

            case "rw":
                modeBits = ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE;
                break;

            case "rwt":
                modeBits = ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE;
                break;

            default:
                throw new IllegalArgumentException("Invalid mode: " + mode);
        }

        return modeBits;
    }

    public Uri getUriForFile(@SuppressWarnings("unused") @NonNull Context context, @NonNull File file, @NonNull String name) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getUriForFile file=" + file + " name=" + name);
        }

        // Use the same token when the file is exported again with the same name.
        String token = null;
        synchronized (mFiles) {
            for (Map.Entry<String, ExportedFile> entry : mFiles.entrySet()) {
                final ExportedFile exportedFile = entry.getValue();
                if (exportedFile.mName.equals(name) && exportedFile.mFile.equals(file)) {
                    token = entry.getKey();
                    break;
                }
            }
            if (token == null) {
                token = UUID.randomUUID().toString();
                mFiles.put(token, new ExportedFile(name, file));
            }
        }

        Uri.Builder uriBuilder = new Uri.Builder();
        uriBuilder.scheme(ContentResolver.SCHEME_CONTENT);
        uriBuilder.authority(mAuthority);
        uriBuilder.appendPath(token);
        uriBuilder.appendPath(name);

        return uriBuilder.build();
    }

    @Override
    public void attachInfo(@NonNull Context context, @NonNull ProviderInfo info) {
        super.attachInfo(context, info);

        // Sanity check our security
        if (info.exported) {
            throw new SecurityException("Provider must not be exported");
        }
        if (!info.grantUriPermissions) {
            throw new SecurityException("Provider must grant uri permissions");
        }

        mAuthority = info.authority;
    }

    @Override
    public boolean onCreate() {
        mInstance = this;
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "query uri=" + uri + " selection=" + selection);
        }

        final ExportedFile exportedFile = getExportedFile(uri);
        if (exportedFile == null) {

            return null;
        }

        if (projection == null) {
            projection = COLUMNS;
        }

        String[] columns = new String[projection.length];
        Object[] values = new Object[projection.length];
        int i = 0;
        for (String column : projection) {
            if (OpenableColumns.DISPLAY_NAME.equals(column)) {
                columns[i] = OpenableColumns.DISPLAY_NAME;
                values[i++] = exportedFile.mName;
            } else if (OpenableColumns.SIZE.equals(column)) {
                columns[i] = OpenableColumns.SIZE;
                values[i++] = exportedFile.mFile.length();
            }
        }

        columns = copyOf(columns, i);
        values = copyOf(values, i);
        final MatrixCursor cursor = new MatrixCursor(columns, 1);
        cursor.addRow(values);

        return cursor;
    }

    @Override
    @Nullable
    public String getType(@NonNull Uri uri) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getType uri=" + uri);
        }

        final ExportedFile exportedFile = getExportedFile(uri);
        if (exportedFile == null) {

            return null;
        }

        final String fileName = exportedFile.mFile.getName();
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot >= 0) {
            String extension = fileName.substring(lastDot + 1);
            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
            if (mime != null) {

                return mime;
            }
        }

        return "application/octet-stream";
    }

    @Override
    public ParcelFileDescriptor openFile(@NonNull Uri uri, @NonNull String mode) throws FileNotFoundException {
        if (DEBUG) {
            Log.d(LOG_TAG, "openFile uri=" + uri + " mode=" + mode);
        }

        final ExportedFile exportedFile = getExportedFile(uri);
        if (exportedFile == null) {
            throw new FileNotFoundException("Unknown uri: " + uri);
        }

        return ParcelFileDescriptor.open(exportedFile.mFile, modeToMode(mode));
    }

    @Override
    @Nullable
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {

        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {

        throw new UnsupportedOperationException();
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) {

        throw new UnsupportedOperationException();
    }

    //
    // Private methods
    //

    /**
     * Get the exported file designated by the URI.  The URI can be forged by another application:
     * the authority, the random token and the name must match.
     *
     * @param uri the URI to look for.
     * @return the exported file or null if the URI does not designate an exported file.
     */
    @Nullable
    private ExportedFile getExportedFile(@Nullable Uri uri) {

        if (uri == null || !ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            return null;
        }

        final String authority = uri.getAuthority();
        if (authority == null || !authority.equals(mAuthority)) {
            return null;
        }

        final List<String> segments = uri.getPathSegments();
        if (segments.size() != 2) {
            return null;
        }

        final ExportedFile exportedFile;
        synchronized (mFiles) {
            exportedFile = mFiles.get(segments.get(0));
        }
        if (exportedFile == null || !exportedFile.mName.equals(segments.get(1))) {
            return null;
        }

        return exportedFile;
    }

    private String[] copyOf(String[] source, int length) {

        final String[] result = new String[length];
        System.arraycopy(source, 0, result, 0, length);

        return result;
    }

    private Object[] copyOf(Object[] source, int length) {

        final Object[] result = new Object[length];
        System.arraycopy(source, 0, result, 0, length);

        return result;
    }
}
