/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.premiumServicesActivity;

import android.content.Context;
import android.graphics.Color;

import androidx.annotation.NonNull;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;

public class UIBottomSheetActionItem {

    public enum Type {
        STORE,
        PREMIUM
    }

    private static final int DESIGN_PREMIUM_COLOR = Color.rgb(0, 56, 207);

    @NonNull
    private final Type mType;
    private final int mTitleId;
    private final int mIconId;
    private final int mIconColor;
    private final int mBackgroundColor;
    private final int mFontColor;

    public UIBottomSheetActionItem(@NonNull final Type type) {

        mType = type;

        switch (type) {
            case STORE:
                mTitleId = R.string.migration_twinme_plus_view_premium_title;
                mIconId = R.drawable.twinme_plus_logo;
                mIconColor = Color.WHITE;
                mBackgroundColor = DESIGN_PREMIUM_COLOR;
                mFontColor = Color.WHITE;;
                break;
                
            case PREMIUM:
            default:
                mTitleId = R.string.help_view_additional_features;
                mIconId = org.twinlife.twinme.android.R.drawable.premium_services_icon;
                mIconColor = Design.BLACK_COLOR;
                mBackgroundColor = Design.REPLY_BACKGROUND_COLOR;
                mFontColor = Design.FONT_COLOR_DEFAULT;
                break;
        }
    }

    @NonNull
    public Type getType() {

        return mType;
    }

    public int getTitleId() {

        return mTitleId;
    }

    public String getTitle(Context context) {

        return context.getString(mTitleId);
    }

    public int getIconId() {

        return mIconId;
    }

    public int getIconColor() {

        return mIconColor;
    }

    public int getBackgroundColor() {

        return mBackgroundColor;
    }

    public int getFontColor() {

        return mFontColor;
    }
}
