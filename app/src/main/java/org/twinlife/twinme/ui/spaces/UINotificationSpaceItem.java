/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.spaces;

import androidx.annotation.NonNull;

public class UINotificationSpaceItem {

    public enum Type {
        INFO,
        NOTIFICATION_TITLE,
        ALLOW_NOTIFICATIONS,
        ALLOW_NOTIFICATIONS_INFO
    }

    @NonNull
    private final Type mType;

    @NonNull
    private final String mTitle;

    public UINotificationSpaceItem(@NonNull final Type type, @NonNull final String title) {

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
