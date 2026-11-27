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

public class UISpaceItem {

    public enum SpaceItemType {
        SEPARATOR,
        ADD_SPACE,
        TITLE,
        SPACE
    }

    @NonNull
    private final SpaceItemType mType;

    @Nullable
    private final UISpace mSpace;

    public UISpaceItem(@NonNull final SpaceItemType type, @Nullable final UISpace space) {

        mType = type;
        mSpace = space;
    }

    @NonNull
    public SpaceItemType getType() {

        return mType;
    }

    @Nullable
    public UISpace getSpace() {

        return mSpace;
    }
}
