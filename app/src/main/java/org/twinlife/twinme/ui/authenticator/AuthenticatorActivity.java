/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.authenticator;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinlife.ErrorCode;
import org.twinlife.twinme.models.Authenticator;
import org.twinlife.twinme.services.AuthenticateService;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.AbstractTwinmeActivity;

import java.util.ArrayList;
import java.util.List;

public class AuthenticatorActivity extends AbstractTwinmeActivity implements AuthenticateService.Observer {
    private static final String LOG_TAG = "AuthenticatorActivity";
    private static final boolean DEBUG = false;

    private AuthenticatorAdapter mAuthenticatorAdapter;

    @NonNull
    private final List<Authenticator> mAuthenticators = new ArrayList<>();

    private AuthenticateService mAuthenticateService;

    //
    // Override TwinmeActivityImpl methods
    //

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreate: savedInstanceState=" + savedInstanceState);
        }

        super.onCreate(savedInstanceState);

        initViews();

        mAuthenticateService = new AuthenticateService(this, getTwinmeContext(), this, null);
    }

    //
    // Override Activity methods
    //

    @Override
    public void onDestroy() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onDestroy");
        }

        super.onDestroy();

        if (mAuthenticateService != null) {
            mAuthenticateService.dispose();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onSaveInstanceState: outState=" + outState);
        }

        super.onSaveInstanceState(outState);
    }

    @Override
    public void onResume() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onResume");
        }

        super.onResume();
        mAuthenticateService.listAuthenticators(this::onListAuthenticators);
    }

    @Override
    public void onApplyInsetsFinish() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onApplyInsetsFinish");
        }

        super.onApplyInsetsFinish();
    }


    //
    // AuthenticateService.Observer methods
    //

    @Override
    public void onCreateAuthenticator(@NonNull Authenticator authenticator) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateAuthenticator: authenticator=" + authenticator);
        }

    }


    @Override
    public void onCreateAuthenticatorError(@NonNull ErrorCode errorCode) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateAuthenticatorError: errorCode=" + errorCode);
        }

    }

    private void onListAuthenticators(@NonNull ErrorCode errorCode, @Nullable List<Authenticator> list) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onListAuthenticators: errorCode=" + errorCode);
        }

        if (list != null) {
            mAuthenticators.clear();
            mAuthenticators.addAll(list);
            mAuthenticatorAdapter.updateAuthenticators(mAuthenticators);
        }
    }

    //
    // Private methods
    //

    private void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        setContentView(R.layout.authenticator_activity);

        setStatusBarColor();
        setTitle(getString(org.twinlife.twinme.android.R.string.authenticator_view_authentication));
        setToolBar(R.id.authenticator_activity_tool_bar);
        showToolBar(true);
        showBackButton(true);
        setBackgroundColor(Design.LIGHT_GREY_BACKGROUND_COLOR);

        applyInsets(R.id.authenticator_activity__layout, R.id.authenticator_activity_tool_bar, R.id.authenticator_activity__layout, Design.TOOLBAR_COLOR, false);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, RecyclerView.VERTICAL, false);

        mAuthenticatorAdapter = new AuthenticatorAdapter(this);

        RecyclerView recyclerView = findViewById(R.id.authenticator_activity_list_view);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setItemViewCacheSize(Design.ITEM_LIST_CACHE_SIZE);
        recyclerView.setItemAnimator(null);
        recyclerView.setBackgroundColor(Design.GREY_BACKGROUND_COLOR);
        recyclerView.setAdapter(mAuthenticatorAdapter);
    }
}
