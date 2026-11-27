/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.contacts;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.utils.AbstractMenuSelectActionView;

public class MenuAddExternalView extends AbstractMenuSelectActionView {
    private static final String LOG_TAG = "MenuAddExternalView";
    private static final boolean DEBUG = false;

    public interface Observer extends AbstractMenuViewObserver {

        void onStartCreateExternalCall();

        void onStartTransferCall();
    }

    @Nullable
    private Observer mObserver;

    public MenuAddExternalView(@NonNull final Context context) {
        super(context);
    }

    public MenuAddExternalView(@NonNull final Context context, @Nullable final AttributeSet attrs) {
        super(context, attrs);
    }

    public void setObserver(@Nullable final Observer observer) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setObserver: " + observer);
        }

        mObserver = observer;
    }

    @Override
    @Nullable
    public AbstractMenuViewObserver getObserver() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getObserver");
        }

        return mObserver;
    }

    @Override
    public void startAction(final int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "startAction: " + position);
        }

        if (mObserver != null) {
            if (position == 0) {
                mObserver.onStartCreateExternalCall();
            } else if (position == 1) {
                mObserver.onStartTransferCall();
            }
        }
    }

    @Override
    protected int getLayoutResourceId() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getLayoutResourceId");
        }

        return R.layout.menu_add_external_view;
    }

    @Override
    protected void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        super.initViews();
        mTitleView.setText(R.string.calls_view_create_call_link_title);
    }
}
