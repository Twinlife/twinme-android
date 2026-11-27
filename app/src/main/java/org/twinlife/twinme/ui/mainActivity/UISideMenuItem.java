/*
 *  Copyright (c) 2020-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.mainActivity;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import org.twinlife.device.android.twinme.R;

public class UISideMenuItem {

    public enum MenuItemAction {

        SECTION,
        ADD_CONTACT,
        HELP,
        ABOUT_TWINME,
        ACCOUNT,
        DIAGNOSTICS,
        PERSONALIZATION,
        SOUND_SETTINGS,
        NOTIFICATIONS_SETTINGS,
        PRIVACY,
        SETTINGS_ADVANCED,
        MESSAGE_SETTINGS,
        PROFILE,
        UPGRADE,
        SUBSCRIBE
    }

    @NonNull
    private final String mTitle;
    @NonNull
    private final MenuItemAction mAction;
    @DrawableRes
    private final int mIcon;

    UISideMenuItem(@NonNull final String title, @NonNull final MenuItemAction action) {

        mTitle = title;
        mAction = action;

        switch (action) {
            case ADD_CONTACT:
            case PROFILE:
                mIcon = R.drawable.action_bar_add_contact;
                break;

            case PERSONALIZATION:
                mIcon = R.drawable.premium_space_icon_2;
                break;

            case MESSAGE_SETTINGS:
                mIcon = R.drawable.call_chat_icon;
                break;

            case SOUND_SETTINGS:
                mIcon = R.drawable.call_streaming_audio_icon;
                break;

            case NOTIFICATIONS_SETTINGS:
                mIcon = R.drawable.notifications_icon;
                break;

            case PRIVACY:
                mIcon = R.drawable.premium_privacy_icon_1;
                break;

            case SETTINGS_ADVANCED:
                mIcon = R.drawable.settings_icon;
                break;

            case HELP:
                mIcon = R.drawable.faq_icon;
                break;

            case ACCOUNT:
                mIcon = R.drawable.profile_icon;
                break;

            case DIAGNOSTICS:
                mIcon = R.drawable.blog_icon;
                break;

            case ABOUT_TWINME:
                mIcon = R.drawable.info_item;
                break;

            case UPGRADE:
                mIcon = R.drawable.placeholder_logo;
                break;

            case SECTION:
            default:
                mIcon = 0;
                break;
        }
    }

    @NonNull
    public String getTitle() {

        return mTitle;
    }

    @NonNull
    public MenuItemAction getAction() {

        return mAction;
    }

    @DrawableRes
    public int getIcon() {

        return mIcon;
    }
}
