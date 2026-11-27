/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.mainActivity;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.content.res.Resources;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;

public class SubscribeViewHolder extends AbstractViewHolder {
    private static final String LOG_TAG = "SubscribeViewHolder";
    private static final boolean DEBUG = false;

    private static final float DESIGN_HEIGHT = 120;
    private static final float DESIGN_TITLE_MARGIN = 32;
    private static final float DESIGN_STATUS_MARGIN = 32;
    private static final float DESIGN_STATUS_PADDING = 12;
    private static final float DESIGN_STATUS_HEIGHT = 50;
    private static final float DESIGN_ACCESSORY_WIDTH = 16;
    private static final float DESIGN_ACCESSORY_HEIGHT = 26;
    private static final float DESIGN_ACCESSORY_MARGIN = 32;

    private static final int DESIGN_SUBSCRIBE_BACKGROUND_COLOR = Color.rgb(186, 241, 215);
    private static final int DESIGN_SUBSCRIBE_COLOR = Color.rgb(10, 169, 141);

    @NonNull
    private final TextView mTitleView;
    @NonNull
    private final TextView mStatusView;

    public SubscribeViewHolder(@NonNull final View view) {
        super(view, R.id.subscribe_item_container_view, R.id.subscribe_item_separator_view);

        setContainerBackgroundColor(Design.WHITE_COLOR);

        final ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = (int) (DESIGN_HEIGHT * Design.HEIGHT_RATIO);
        view.setLayoutParams(layoutParams);

        mTitleView = view.findViewById(R.id.subscribe_item_title_view);
        Design.updateTextFont(mTitleView, Design.FONT_REGULAR34);
        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);

        final ViewGroup.MarginLayoutParams titleMargins = (ViewGroup.MarginLayoutParams) mTitleView.getLayoutParams();
        titleMargins.leftMargin = (int) (DESIGN_TITLE_MARGIN * Design.WIDTH_RATIO);
        titleMargins.rightMargin = (int) (DESIGN_TITLE_MARGIN * Design.WIDTH_RATIO);
        mTitleView.setLayoutParams(titleMargins);

        mStatusView = view.findViewById(R.id.subscribe_item_status_view);
        Design.updateTextFont(mStatusView, Design.FONT_MEDIUM32);
        mStatusView.setTextColor(DESIGN_SUBSCRIBE_COLOR);
        mStatusView.setText(R.string.navigation_view_subscribe_enable);

        final int padding = (int) (DESIGN_STATUS_PADDING * Design.WIDTH_RATIO);
        mStatusView.setPadding(padding, 0, padding, 0);

        final ViewGroup.MarginLayoutParams statusParams = (ViewGroup.MarginLayoutParams) mStatusView.getLayoutParams();
        statusParams.height = (int) (DESIGN_STATUS_HEIGHT * Design.HEIGHT_RATIO);
        statusParams.rightMargin = (int) (DESIGN_STATUS_MARGIN * Design.WIDTH_RATIO);
        mStatusView.setLayoutParams(statusParams);

        final GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setColor(DESIGN_SUBSCRIBE_BACKGROUND_COLOR);
        statusBackground.setCornerRadius(Design.CONTAINER_RADIUS * Resources.getSystem().getDisplayMetrics().density);
        mStatusView.setBackground(statusBackground);

        final View accessoryView = view.findViewById(R.id.subscribe_item_accessory_view);
        final ViewGroup.MarginLayoutParams accessoryParams = (ViewGroup.MarginLayoutParams) accessoryView.getLayoutParams();
        accessoryParams.width = (int) (DESIGN_ACCESSORY_WIDTH * Design.WIDTH_RATIO);
        accessoryParams.height = (int) (DESIGN_ACCESSORY_HEIGHT * Design.HEIGHT_RATIO);
        accessoryParams.rightMargin = (int) (DESIGN_ACCESSORY_MARGIN * Design.WIDTH_RATIO);
        accessoryView.setLayoutParams(accessoryParams);
    }

    public void onBind(@NonNull final UISideMenuItem item, final boolean subscribed, @NonNull final SideMenuAdapter.OnMenuClickListener onMenuClickListener) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBind: subscribed=" + subscribed);
        }

        mTitleView.setText(subscribed ? R.string.in_app_subscription_view_title : R.string.navigation_view_subscribe);
        mStatusView.setVisibility(subscribed ? View.VISIBLE : View.GONE);
        itemView.setOnClickListener(view -> onMenuClickListener.onMenuClick(item));

        updateColor();
    }

    private void updateColor() {

        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);
    }
}
