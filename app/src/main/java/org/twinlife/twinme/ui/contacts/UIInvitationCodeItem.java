/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.contacts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class UIInvitationCodeItem {

    public enum InvitationCodeItemType {
        SEPARATOR,
        ADD_INVITATION_CODE,
        SECTION_INVITATION_CODE,
        INVITATION_CODE
    }

    @NonNull
    private final InvitationCodeItemType mType;

    @Nullable
    private final UIInvitationCode mInvitationCode;

    public UIInvitationCodeItem(@NonNull final InvitationCodeItemType type, @Nullable final UIInvitationCode invitationCode) {

        mType = type;
        mInvitationCode = invitationCode;
    }

    @NonNull
    public InvitationCodeItemType getType() {

        return mType;
    }

    @Nullable
    public UIInvitationCode getInvitationCode() {

        return mInvitationCode;
    }
}
