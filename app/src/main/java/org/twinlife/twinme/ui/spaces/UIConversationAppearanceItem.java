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

public class UIConversationAppearanceItem {

    public enum ConversationAppearanceItemType {
        INFORMATION,
        GENERAL_TITLE,
        SPACE_COLOR,
        PREVIEW_TITLE,
        PREVIEW,
        BACKGROUND_TITLE,
        BACKGROUND_INFORMATION,
        BACKGROUND_COLOR,
        BACKGROUND_TEXT,
        ITEM_TITLE,
        ITEM_BACKGROUND_COLOR,
        PEER_ITEM_BACKGROUND_COLOR,
        ITEM_BORDER_COLOR,
        PEER_ITEM_BORDER_COLOR,
        ITEM_TEXT_COLOR,
        PEER_ITEM_TEXT_COLOR,
        RESET
    }

    @NonNull
    private final ConversationAppearanceItemType mType;
    @Nullable
    private final String mText;

    public UIConversationAppearanceItem(@NonNull final ConversationAppearanceItemType type, @Nullable final String text) {

        mType = type;
        mText = text;
    }

    @NonNull
    public ConversationAppearanceItemType getType() {

        return mType;
    }

    @Nullable
    public String getText() {

        return mText;
    }
}
