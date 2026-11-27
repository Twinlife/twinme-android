/*
 *  Copyright (c) 2025-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class UIMenuSelectAction {

    @NonNull
    private final String mTitle;

    @Nullable
    private final String mSubtitle;

    private final int mIcon;

    public UIMenuSelectAction(@NonNull final String title, final int icon) {

        this(title, null, icon);
    }

    public UIMenuSelectAction(@NonNull final String title, @Nullable final String subtitle, final int icon) {

        mTitle = title;
        mSubtitle = subtitle;
        mIcon = icon;
    }

    @NonNull
    public String getTitle() {

        return mTitle;
    }

    @Nullable
    public String getSubtitle() {

        return mSubtitle;
    }

    public int getIcon() {

        return mIcon;
    }
}
