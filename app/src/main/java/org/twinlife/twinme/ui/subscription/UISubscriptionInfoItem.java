/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.subscription;

import android.content.Context;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.twinlife.twinlife.AccountService;
import org.twinlife.twinme.skin.Design;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UISubscriptionInfoItem {

    public enum SubscriptionInfoItemType {
        HEADER,
        SEPARATOR,
        SUBSCRIPTION_DATE,
        EXPIRATION_DATE,
        AUTOMATIC_RENEWAL,
        ORIGIN,
        STORE_WARNING,
        EXTERN,
        MANAGE,
        CANCEL
    }

    @NonNull
    private final SubscriptionInfoItemType mType;
    private final int mTitleResource;
    private final int mIconResource;
    private final int mIconColor;
    private final int mValueResource;
    @Nullable
    private final String mValue;

    public UISubscriptionInfoItem(@NonNull final SubscriptionInfoItemType type, final long value) {

        mType = type;
        mValueResource = 0;
        switch (type) {
            case SUBSCRIPTION_DATE:
                mTitleResource = org.twinlife.twinme.android.R.string.subscription_view_date_subscription;
                mIconResource = org.twinlife.twinme.android.R.drawable.schedule_icon;
                mIconColor = Design.BLACK_COLOR;
                mValue = formatDate(value);
                break;

            case EXPIRATION_DATE:
                mTitleResource = org.twinlife.twinme.android.R.string.subscription_view_date_expiration;
                mIconResource = org.twinlife.twinme.android.R.drawable.schedule_icon;
                mIconColor = Design.DELETE_COLOR_RED;
                mValue = formatDate(value);
                break;

            case MANAGE:
                mTitleResource = org.twinlife.twinme.android.R.string.in_app_subscription_view_manage_subscription;
                mIconResource = org.twinlife.twinme.android.R.drawable.premium_services_icon;
                mIconColor = Design.BLACK_COLOR;
                mValue = null;
                break;

            case CANCEL:
                mTitleResource = org.twinlife.device.android.twinme.R.string.in_app_subscription_view_cancel_subscription;
                mIconResource = org.twinlife.twinme.android.R.drawable.premium_services_icon;
                mIconColor = Design.BLACK_COLOR;
                mValue = null;
                break;

            case ORIGIN:
                mTitleResource = org.twinlife.twinme.android.R.string.subscription_view_origin;
                mIconResource = org.twinlife.device.android.twinme.R.drawable.blog_icon;
                mIconColor = Design.BLACK_COLOR;
                mValue = null;
                break;

            case STORE_WARNING:
                mTitleResource = org.twinlife.twinme.android.R.string.subscription_view_origin_warning_part_1;
                mIconResource = 0;
                mIconColor = Design.BLACK_COLOR;
                mValue = null;
                break;

            case AUTOMATIC_RENEWAL:
            default:
                mTitleResource = org.twinlife.twinme.android.R.string.subscription_view_renewal;
                mIconResource = org.twinlife.twinme.android.R.drawable.call_resume_icon;
                mIconColor = Design.BLACK_COLOR;
                mValue = null;
                break;
        }
    }

    public UISubscriptionInfoItem(@NonNull final AccountService.MerchantIdentification merchant) {

        mType = SubscriptionInfoItemType.ORIGIN;
        mTitleResource = org.twinlife.twinme.android.R.string.subscription_view_origin;
        mIconResource = org.twinlife.device.android.twinme.R.drawable.blog_icon;
        mIconColor = Design.BLACK_COLOR;
        mValue = null;

        switch (merchant) {
            case MERCHANT_GOOGLE:
                mValueResource = org.twinlife.twinme.android.R.string.subscription_view_origin_google;
                break;

            case MERCHANT_APPLE:
                mValueResource = org.twinlife.twinme.android.R.string.subscription_view_origin_apple;
                break;

            case MERCHANT_HUAWEI:
                mValueResource = org.twinlife.twinme.android.R.string.subscription_view_origin_huawei;
                break;

            case MERCHANT_EXTERNAL:
                mValueResource = org.twinlife.twinme.android.R.string.subscription_view_origin_extern;
                break;

            default:
                mValueResource = 0;
                break;
        }
    }

    @NonNull
    private static String formatDate(final long timestamp) {

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
        return simpleDateFormat.format(new Date(timestamp));
    }

    @NonNull
    public SubscriptionInfoItemType getType() {

        return mType;
    }

    @NonNull
    public String getTitle(@NonNull final Context context) {

        return context.getString(mTitleResource);
    }

    @Nullable
    public String getValue() {

        return mValue;
    }

    @Nullable
    public String getValue(@NonNull final Context context) {

        return mValueResource == 0 ? mValue : context.getString(mValueResource);
    }

    @DrawableRes
    public int getIconResource() {

        return mIconResource;
    }

    public int getIconColor() {

        return mIconColor;
    }
}
