/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.spaces;

import androidx.annotation.NonNull;

public class UIMessageSettingsSpaceItem {

    public enum Type {
        INFO,
        COPY_TITLE,
        COPY_INFORMATION,
        ALLOW_COPY_TEXT,
        ALLOW_COPY_FILE,
        EPHEMERAL_TITLE,
        EPHEMERAL_INFORMATION,
        ALLOW_EPHEMERAL,
        TIMEOUT_EPHEMERAL
    }

    @NonNull
    private final Type mType;

    @NonNull
    private final String mTitle;

    public UIMessageSettingsSpaceItem(@NonNull final Type type, @NonNull final String title) {

        mType = type;
        mTitle = title;
    }

    @NonNull
    public Type getType() {

        return mType;
    }

    @NonNull
    public String getTitle() {

        return mTitle;
    }
}
