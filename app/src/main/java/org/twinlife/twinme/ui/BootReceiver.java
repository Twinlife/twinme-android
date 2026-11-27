/*
 *  Copyright (c) 2013-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Christian Jacquemot (Christian.Jacquemot@twinlife-systems.com)
 *   Stephane Carrez (Stephane.Carrez@twin.life)
 */

package org.twinlife.twinme.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;

import org.twinlife.twinlife.AndroidTwinlifeImpl;
import org.twinlife.twinlife.util.Logger;
import org.twinlife.twinme.services.PeerService;

public class BootReceiver extends BroadcastReceiver {
    private static final String LOG_TAG = "BootReceiver";

    @Override
    public void onReceive(@NonNull Context context, @NonNull Intent intent) {
        if (Logger.ERROR) {
            Logger.error(LOG_TAG, "onReceive " + intent.getAction() + " boot completed twinlife status=" + AndroidTwinlifeImpl.isStarted());
        }

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            PeerService.startService(context, -1, System.currentTimeMillis());
        }
    }
}
