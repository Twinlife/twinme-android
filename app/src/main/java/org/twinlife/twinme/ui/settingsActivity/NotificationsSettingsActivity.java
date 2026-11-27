/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.settingsActivity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.Settings;
import org.twinlife.twinme.utils.AbstractBottomSheetView;
import org.twinlife.twinme.utils.DefaultConfirmView;

public class NotificationsSettingsActivity extends AbstractSettingsActivity {
    private static final String LOG_TAG = "NotificationsSettingsActivity";
    private static final boolean DEBUG = false;
    private static final String CHANNEL_NOTIF = "notification-10-messages";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreate: savedInstanceState=" + savedInstanceState);
        }

        super.onCreate(savedInstanceState);

        initViews();
    }

    @Override
    public void onSettingClick(UISetting<?> setting) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onSettingClick: setting=" + setting);
        }

        final UISetting.TypeSetting typeSetting = setting.getTypeSetting();
        if (typeSetting == UISetting.TypeSetting.SYSTEM) {
            onSystemPreferencesClick();
        } else if (typeSetting == UISetting.TypeSetting.SYSTEM_MESSAGE) {
            onSystemMessagePreferencesClick();
        } else if (typeSetting == UISetting.TypeSetting.RESET) {
            onResetPreferencesClick();
        }
    }

    @Override
    public void onSettingClick(Settings.IntConfig intConfig) {

    }

    @Override
    public void onRingToneClick(@NonNull UISetting<String> setting) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onRingToneClick: setting=" + setting);
        }
    }

    @Override
    public void onSettingChangeValue(Settings.BooleanConfig booleanConfig, boolean value) {

    }

    private void onResetPreferencesClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onResetPreferencesClick");
        }

        ViewGroup viewGroup = findViewById(R.id.notifications_settings_activity_layout);

        DefaultConfirmView defaultConfirmView = new DefaultConfirmView(this, null);
        defaultConfirmView.setTitle(getString(R.string.settings_view_reset_preferences_title));
        defaultConfirmView.setMessage(getString(R.string.settings_view_reset_preferences_message));
        defaultConfirmView.setImage(null);
        defaultConfirmView.setConfirmTitle(getString(org.twinlife.twinme.android.R.string.application_ok));

        AbstractBottomSheetView.Observer observer = new AbstractBottomSheetView.Observer() {
            @Override
            public void onConfirmClick() {
                defaultConfirmView.animationCloseConfirmView();
            }

            @Override
            public void onCancelClick() {
                defaultConfirmView.animationCloseConfirmView();
            }

            @Override
            public void onDismissClick() {
                defaultConfirmView.animationCloseConfirmView();
            }

            @Override
            public void onCloseViewAnimationEnd(boolean fromConfirmAction) {
                viewGroup.removeView(defaultConfirmView);
                setStatusBarColor();

                if (fromConfirmAction) {
                    getTwinmeApplication().resetPreferences();
                    finish();
                }
            }
        };
        defaultConfirmView.setObserver(observer);
        viewGroup.addView(defaultConfirmView);
        defaultConfirmView.show();

        int color = ColorUtils.compositeColors(Design.OVERLAY_VIEW_COLOR, Design.TOOLBAR_COLOR);
        setStatusBarColor(color, Design.BOTTOM_SHEET_BACKGROUND_COLOR);
    }

    private void onSystemPreferencesClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onSystemPreferencesClick");
        }

        try {
            Intent intent = new Intent();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                intent.setAction(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra("android.provider.extra.APP_PACKAGE", getPackageName());
            } else {
                intent.setAction("android.settings.APP_NOTIFICATION_SETTINGS");
                intent.putExtra("app_package", getPackageName());
                intent.putExtra("app_uid", getApplicationInfo().uid);
            }

            // Use the Android startActivity because we want to handle the ActivityNotFoundException.
            startActivity(intent, null);

        } catch (ActivityNotFoundException exception) {
            // We have seen some Android that don't provide the ACTION_APP_NOTIFICATION_SETTINGS.
            Intent intent = new Intent();
            intent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);

            // For this second try, use the Twinme startActivity to handle the error.
            startActivity(intent);
        }
    }

    private void onSystemMessagePreferencesClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onSystemMessagePreferencesClick");
        }

        try {
            Intent intent = new Intent();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                intent.setAction(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS);
                intent.putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, CHANNEL_NOTIF);
                intent.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName());
            }

            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            // We have seen some Android that don't provide the ACTION_APP_NOTIFICATION_SETTINGS.
            Intent intent = new Intent();
            intent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);

            // For this second try, use the Twinme startActivity to handle the error.
            startActivity(intent);
        }
    }

    private void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        setContentView(R.layout.notifications_settings_activity);
        setStatusBarColor();
        setToolBar(R.id.notifications_settings_activity_tool_bar);
        showToolBar(true);
        showBackButton(true);
        setBackgroundColor(Design.LIGHT_GREY_BACKGROUND_COLOR);
        setTitle(getString(R.string.notifications_view_title));
        applyInsets(R.id.notifications_settings_activity_layout, R.id.notifications_settings_activity_tool_bar,  R.id.notifications_settings_activity_list_view, Design.TOOLBAR_COLOR, false);

        final RecyclerView settingsRecyclerView = findViewById(R.id.notifications_settings_activity_list_view);
        settingsRecyclerView.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        settingsRecyclerView.setAdapter(new NotificationsSettingsAdapter(this));
        settingsRecyclerView.setItemAnimator(null);
        settingsRecyclerView.setBackgroundColor(Design.LIGHT_GREY_BACKGROUND_COLOR);
        mProgressBarView = findViewById(R.id.notifications_settings_activity_progress_bar);
    }
}
