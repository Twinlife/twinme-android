/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.authenticator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.twinlife.twinme.models.Authenticator;

public class UIAuthenticatorItem {

    public enum AuthenticatorItemType {
        SECTION,
        AUTHENTICATOR
    }

    @NonNull
    private final AuthenticatorItemType mType;
    @Nullable
    private final Authenticator mAuthenticator;

    public UIAuthenticatorItem(@NonNull final AuthenticatorItemType type, @Nullable final Authenticator authenticator) {

        mType = type;
        mAuthenticator = authenticator;
    }

    @NonNull
    public AuthenticatorItemType getType() {

        return mType;
    }

    @Nullable
    public Authenticator getAuthenticator() {

        return mAuthenticator;
    }
}
