/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.spaces;

import androidx.annotation.NonNull;

public class UISettingSpaceItem {

    public enum Type {
        INFO,
        SECTION,
        APPEARANCE_DEFAULT,
        APPEARANCE_SETTINGS,
        MESSAGE_DEFAULT,
        MESSAGE_SETTINGS,
        NOTIFICATION_DEFAULT,
        NOTIFICATION_SETTINGS,
        PERMISSION_SHARE_SPACE_CARD,
        PERMISSION_CREATE_CONTACT,
        PERMISSION_MOVE_CONTACT,
        PERMISSION_CREATE_GROUP,
        PERMISSION_MOVE_GROUP,
        PERMISSION_UPDATE_IDENTITY
    }

    @NonNull
    private final Type mType;

    @NonNull
    private final String mTitle;

    public UISettingSpaceItem(@NonNull final Type type, @NonNull final String title) {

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
