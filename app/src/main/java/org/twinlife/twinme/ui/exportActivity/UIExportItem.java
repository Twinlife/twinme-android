/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.exportActivity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class UIExportItem {

    public enum ExportItemType {
        CONTENT_TITLE,
        CONTENT_INFORMATION,
        CONTENT,
        CONTENT_INFORMATION_FOOTER,
        EXPORT_PROGRESS,
        EXPORT_ACTION
    }

    @NonNull
    private final ExportItemType mType;
    @Nullable
    private final String mText;
    @Nullable
    private final UIExport mExport;

    public UIExportItem(@NonNull final ExportItemType type, @Nullable final String text) {

        mType = type;
        mText = text;
        mExport = null;
    }

    public UIExportItem(@NonNull final UIExport export) {

        mType = ExportItemType.CONTENT;
        mText = null;
        mExport = export;
    }

    @NonNull
    public ExportItemType getType() {

        return mType;
    }

    @Nullable
    public String getText() {

        return mText;
    }

    @Nullable
    public UIExport getExport() {

        return mExport;
    }
}
