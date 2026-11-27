/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.cleanupActivity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.twinlife.twinme.ui.exportActivity.UIExport;

public class UICleanUpItem {

    public enum CleanUpItemType {
        STORAGE_TITLE,
        STORAGE_CHART,
        STORAGE,
        CONTENT_TITLE,
        CONTENT_INFORMATION,
        CONTENT,
        CONTENT_FILE_INFORMATION,
        CONTENT_MESSAGES_INFORMATION,
        EXPIRATION_TITLE,
        EXPIRATION_ALL,
        EXPIRATION_CUSTOM,
        CLEAN_ACTION
    }

    @NonNull
    private final CleanUpItemType mType;
    @Nullable
    private final String mText;
    @Nullable
    private final UIStorage mStorage;
    @Nullable
    private final UIExport mExport;

    public UICleanUpItem(@NonNull final CleanUpItemType type, @Nullable final String text) {

        mType = type;
        mText = text;
        mStorage = null;
        mExport = null;
    }

    public UICleanUpItem(@NonNull final UIStorage storage) {

        mType = CleanUpItemType.STORAGE;
        mText = null;
        mStorage = storage;
        mExport = null;
    }

    public UICleanUpItem(@NonNull final UIExport export) {

        mType = CleanUpItemType.CONTENT;
        mText = null;
        mStorage = null;
        mExport = export;
    }

    @NonNull
    public CleanUpItemType getType() {

        return mType;
    }

    @Nullable
    public String getText() {

        return mText;
    }

    @Nullable
    public UIStorage getStorage() {

        return mStorage;
    }

    @Nullable
    public UIExport getExport() {

        return mExport;
    }
}
