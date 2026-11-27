/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.settingsActivity;

import androidx.annotation.NonNull;

public class UIConversationSettingItem {

    public enum ConversationSettingItemType {
        SEPARATOR,
        COLORS_BACKGROUND,
        EMOJI_TITLE,
        EMOJI_SMALL,
        EMOJI_STANDARD,
        EMOJI_LARGE
    }

    @NonNull
    private final ConversationSettingItemType mType;
    @NonNull
    private final String mText;

    public UIConversationSettingItem(@NonNull final ConversationSettingItemType type, @NonNull final String text) {

        mType = type;
        mText = text;
    }

    @NonNull
    public ConversationSettingItemType getType() {

        return mType;
    }

    @NonNull
    public String getText() {

        return mText;
    }
}
