/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.spaces;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class UISpaceApperanceItem {

    public enum Type {
        INFO,
        MODE_TITLE,
        DISPLAY_MODE,
        APPEARANCE_TITLE,
        MAIN_COLOR,
        CONVERSATION_APPEARANCE
    }

    @NonNull
    private final Type mType;

    @Nullable
    private final String mTitle;

    public UISpaceApperanceItem(@NonNull final Type type, @Nullable final String title) {

        mType = type;
        mTitle = title;
    }

    @NonNull
    public Type getType() {

        return mType;
    }

    @Nullable
    public String getTitle() {

        return mTitle;
    }
}
