/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.conversationActivity;

import android.util.Log;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.InfoItemActivity;

public class InfoMediaActivity extends InfoItemActivity {
    private static final String LOG_TAG = "InfoMediaActivity";
    private static final boolean DEBUG = false;

    @Override
    protected int getInfoListId() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getInfoListId");
        }

        return R.id.info_media_activity_item_info_list_view;
    }

    @Override
    protected boolean showItemPreview() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showItemPreview");
        }

        return false;
    }

    protected void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        setActivityTheme(getTwinmeApplication());
        setContentView(R.layout.info_media_activity);

        setStatusBarColor();
        setToolBar(R.id.info_media_activity_tool_bar);
        showToolBar(true);
        showBackButton(true);
        setTitle(getString(org.twinlife.twinme.android.R.string.application_info));
        applyInsets(R.id.info_media_activity_layout, R.id.info_media_activity_tool_bar, getInfoListId(), Design.TOOLBAR_COLOR, false);
    }
}
