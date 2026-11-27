/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.calls;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.twinlife.twinme.ui.externalCallActivity.UICallReceiver;

public class UICallItem {

    public enum CallItemType {
        SEPARATOR,
        ADD_EXTERNAL_CALL,
        SECTION_TRANSFER_CALL,
        TRANSFER_CALL,
        SECTION_EXTERNAL_CALLS,
        EXTERNAL_CALL,
        SECTION_LAST_CALLS,
        CALL
    }

    @NonNull
    private final CallItemType mType;

    @Nullable
    private final UICallReceiver mCallReceiver;

    @Nullable
    private final UICall mCall;

    public UICallItem(@NonNull final CallItemType type, @Nullable final UICallReceiver callReceiver,
                      @Nullable final UICall call) {

        mType = type;
        mCallReceiver = callReceiver;
        mCall = call;
    }

    @NonNull
    public CallItemType getType() {

        return mType;
    }

    @Nullable
    public UICallReceiver getCallReceiver() {

        return mCallReceiver;
    }

    @Nullable
    public UICall getCall() {

        return mCall;
    }
}
