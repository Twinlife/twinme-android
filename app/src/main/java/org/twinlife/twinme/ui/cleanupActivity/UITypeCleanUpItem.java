/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.cleanupActivity;

import androidx.annotation.NonNull;

public class UITypeCleanUpItem {

    public enum TypeCleanupItemType {
        SEPARATOR,
        LOCAL_CLEANUP,
        LOCAL_CLEANUP_INFORMATION,
        BOTH_CLEANUP,
        BOTH_CLEANUP_INFORMATION,
        RESET_CONVERSATION,
        RESET_CONVERSATION_INFORMATION
    }

    @NonNull
    private final TypeCleanupItemType mType;
    @NonNull
    private final String mText;

    public UITypeCleanUpItem(@NonNull final TypeCleanupItemType type, @NonNull final String text) {
        mType = type;
        mText = text;
    }

    @NonNull
    public TypeCleanupItemType getType() {

        return mType;
    }

    @NonNull
    public String getText() {

        return mText;
    }
}
