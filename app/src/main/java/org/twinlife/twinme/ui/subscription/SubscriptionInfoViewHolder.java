/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.subscription;

import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;

public class SubscriptionInfoViewHolder extends RecyclerView.ViewHolder {

    private static final String LOG_TAG = "SubscriptionInfoViewHolder";
    private static final boolean DEBUG = false;

    private static final float DESIGN_ITEM_HEIGHT = 120;
    private static final float DESIGN_ICON_SIZE = 42;
    private static final float DESIGN_ICON_MARGIN = 34;
    private static final float DESIGN_TITLE_MARGIN = 20;
    private static final float DESIGN_VALUE_MARGIN = 20;

    @NonNull
    private final ImageView mIconView;
    @NonNull
    private final TextView mTitleView;
    @NonNull
    private final TextView mValueView;
    @NonNull
    private final View mSeparatorView;

    public SubscriptionInfoViewHolder(@NonNull final View view) {
        super(view);
        if (DEBUG) {
            Log.d(LOG_TAG, "SubscriptionInfoViewHolder");
        }

        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = (int) (DESIGN_ITEM_HEIGHT * Design.HEIGHT_RATIO);
        view.setLayoutParams(layoutParams);

        final View container = view.findViewById(R.id.subscription_info_item_container);

        final GradientDrawable backgroundDrawable = new GradientDrawable();
        backgroundDrawable.setColor(Design.WHITE_COLOR);
        container.setBackground(backgroundDrawable);

        mIconView = view.findViewById(org.twinlife.device.android.twinme.R.id.subscription_info_item_icon_view);

        layoutParams = mIconView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_ICON_SIZE * Design.HEIGHT_RATIO);
        layoutParams.height = (int) (DESIGN_ICON_SIZE * Design.HEIGHT_RATIO);
        mIconView.setLayoutParams(layoutParams);

        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) mIconView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_ICON_MARGIN * Design.WIDTH_RATIO);
        mIconView.setLayoutParams(marginLayoutParams);

        mTitleView =  view.findViewById(org.twinlife.device.android.twinme.R.id.subscription_info_item_title_view);
        Design.updateTextFont(mTitleView, Design.FONT_REGULAR32);
        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mTitleView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_TITLE_MARGIN * Design.WIDTH_RATIO);
        mTitleView.setLayoutParams(marginLayoutParams);

        mValueView = view.findViewById(org.twinlife.device.android.twinme.R.id.subscription_info_item_value_view);
        Design.updateTextFont(mValueView, Design.FONT_REGULAR32);
        mValueView.setTextColor(Design.FONT_COLOR_DEFAULT);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mValueView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_VALUE_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.rightMargin = marginLayoutParams.leftMargin;
        mValueView.setLayoutParams(marginLayoutParams);

        mSeparatorView = view.findViewById(org.twinlife.device.android.twinme.R.id.subscription_info_item_separator_view);
        mSeparatorView.setBackgroundColor(Design.SEPARATOR_COLOR);
    }

    public void onBind(@NonNull final UISubscriptionInfoItem item, final boolean hideSeparator) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBind: type=" + item.getType() + " hideSeparator=" + hideSeparator);
        }

        mTitleView.setText(item.getTitle(itemView.getContext()));
        final String value = item.getValue(itemView.getContext());
        if (value != null) {
            mValueView.setText(value);
            mValueView.setVisibility(View.VISIBLE);
        } else {
            mValueView.setText(null);
            mValueView.setVisibility(View.GONE);
        }

        mIconView.setImageResource(item.getIconResource());
        mIconView.setColorFilter(item.getIconColor());
        mSeparatorView.setVisibility(hideSeparator ? View.GONE : View.VISIBLE);
    }
}
