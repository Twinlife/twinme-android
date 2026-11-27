/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.subscription;

import android.content.res.Resources;
import android.graphics.drawable.GradientDrawable;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;

public class SubscriptionHeaderViewHolder extends AbstractViewHolder {

    private static final String LOG_TAG = "SubscriptionHeaderViewHolder";
    private static final boolean DEBUG = false;

    private static final float DESIGN_ITEM_HEIGHT = 190;
    private static final float DESIGN_ICON_CONTAINER_SIZE = 122;
    private static final float DESIGN_ICON_SIZE = 54;
    private static final float DESIGN_INNER_MARGIN = 20;
    private static final float DESIGN_TITLE_HORIZONTAL_MARGIN = 32;

    private static final float DESIGN_INFO_SIZE = 80;
    private static final float DESIGN_INFO_ICON_SIZE = 40;
    private static final float DESIGN_INFO_MARGIN = 16;

    @NonNull
    private final TextView mTitleView;

    public SubscriptionHeaderViewHolder(@NonNull final View view,
                                        @NonNull final View.OnClickListener infoClickListener) {
        super(view, R.id.subscription_header_item_container);
        if (DEBUG) {
            Log.d(LOG_TAG, "SubscriptionHeaderViewHolder");
        }

        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = (int) (DESIGN_ITEM_HEIGHT * Design.HEIGHT_RATIO);
        view.setLayoutParams(layoutParams);

        final View logoContainer = view.findViewById(R.id.subscription_header_item_logo_container);
        layoutParams = logoContainer.getLayoutParams();
        layoutParams.width = (int) (DESIGN_ICON_CONTAINER_SIZE * Design.WIDTH_RATIO);
        layoutParams.height = (int) (DESIGN_ICON_CONTAINER_SIZE * Design.HEIGHT_RATIO);
        logoContainer.setLayoutParams(layoutParams);

        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) logoContainer.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_INNER_MARGIN * Design.WIDTH_RATIO);
        logoContainer.setLayoutParams(marginLayoutParams);

        final GradientDrawable logoBackgroundDrawable = new GradientDrawable();
        logoBackgroundDrawable.setColor(Design.BOTTOM_SHEET_BACKGROUND_COLOR);
        logoBackgroundDrawable.setCornerRadius(Design.CONTAINER_RADIUS * Resources.getSystem().getDisplayMetrics().density);
        logoContainer.setBackground(logoBackgroundDrawable);

        mTitleView = view.findViewById(R.id.subscription_header_item_title_view);
        Design.updateTextFont(mTitleView, Design.FONT_MEDIUM34);
        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mTitleView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_INNER_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.rightMargin = (int) (DESIGN_TITLE_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        mTitleView.setLayoutParams(marginLayoutParams);

        final View infoView = view.findViewById(R.id.subscription_header_item_info_view);
        layoutParams = infoView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_INFO_SIZE * Design.WIDTH_RATIO);
        layoutParams.height = (int) (DESIGN_INFO_SIZE * Design.HEIGHT_RATIO);
        infoView.setLayoutParams(layoutParams);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) infoView.getLayoutParams();
        marginLayoutParams.rightMargin = (int) (DESIGN_INFO_MARGIN * Design.WIDTH_RATIO);
        infoView.setLayoutParams(marginLayoutParams);
        infoView.setOnClickListener(infoClickListener);

        final ImageView infoIconView = view.findViewById(R.id.subscription_header_item_info_icon_view);
        layoutParams = infoIconView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_INFO_ICON_SIZE * Design.WIDTH_RATIO);
        layoutParams.height = (int) (DESIGN_INFO_ICON_SIZE * Design.HEIGHT_RATIO);
        infoIconView.setLayoutParams(layoutParams);
        infoIconView.setColorFilter(Design.BLACK_COLOR);
    }

    public void onBind(@NonNull final String title, @NonNull final String subTitle) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBind: title=" + title + " subTitle=" + subTitle);
        }

        final SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(title);

        if (!subTitle.isEmpty()) {
            spannableStringBuilder.append("\n");

            int startDate = spannableStringBuilder.length();
            spannableStringBuilder.append(subTitle);
            spannableStringBuilder.setSpan(new ForegroundColorSpan(Design.FONT_COLOR_GREY), startDate, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        mTitleView.setText(spannableStringBuilder);
    }
}
