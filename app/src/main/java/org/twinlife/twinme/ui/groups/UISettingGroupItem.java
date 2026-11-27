/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.groups;

import androidx.annotation.NonNull;

public class UISettingGroupItem {

    public enum Type {
        ALLOW_INVITATION,
        ALLOW_MESSAGE,
        INVITE_MEMBER_AS_CONTACT,
        HEADER,
        SEPARATOR,
        INFO
    }

    @NonNull
    private final Type mType;
    @NonNull
    private final String mText;

    public UISettingGroupItem(@NonNull final Type type, @NonNull final String text) {

        mType = type;
        mText = text;
    }

    @NonNull
    public Type getType() {

        return mType;
    }

    @NonNull
    public String getText() {

        return mText;
    }
}
