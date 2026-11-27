/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.backupActivity;

import androidx.annotation.Nullable;

public class UIBackupInfoItem {

    @Nullable
    private final UIBackupInfo mBackupInfo;

    public UIBackupInfoItem(@Nullable final UIBackupInfo backupInfo) {

        mBackupInfo = backupInfo;
    }

    @Nullable
    public UIBackupInfo getBackupInfo() {

        return mBackupInfo;
    }
}
