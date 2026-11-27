/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.premiumServicesActivity;

import android.content.res.Resources;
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

public class BottomSheetActionViewHolder extends RecyclerView.ViewHolder {
    private static final String LOG_TAG = "BottomSheetActionViewHolder";
    private static final boolean DEBUG = false;

    private static final float DESIGN_ITEM_HEIGHT = 120;
    private static final float DESIGN_CONTAINER_HORIZONTAL_MARGIN = 34;
    private static final float DESIGN_CONTAINER_VERTICAL_MARGIN = 16;
    private static final float DESIGN_ICON_SIZE = 42;
    private static final float DESIGN_HORIZONTAL_MARGIN = 24;
    private static final float DESIGN_ACCESSORY_SIZE = 26;

    @NonNull
    private final GradientDrawable mBackgroundDrawable;
    @NonNull
    private final ImageView mIconView;
    @NonNull
    private final TextView mTitleView;
    @NonNull
    private final ImageView mAccessoryView;

    public BottomSheetActionViewHolder(@NonNull final View itemView) {
        super(itemView);

        ViewGroup.LayoutParams layoutParams = itemView.getLayoutParams();
        layoutParams.height = (int) (DESIGN_ITEM_HEIGHT * Design.HEIGHT_RATIO);

        View containerView = itemView.findViewById(R.id.bottom_sheet_action_container_view);

        mBackgroundDrawable = new GradientDrawable();
        mBackgroundDrawable.setColor(Design.GREY_ITEM_COLOR);
        mBackgroundDrawable.setCornerRadius(Design.CONTAINER_RADIUS * Resources.getSystem().getDisplayMetrics().density);
        containerView.setBackground(mBackgroundDrawable);

        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) containerView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_CONTAINER_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.rightMargin = marginLayoutParams.leftMargin;
        marginLayoutParams.topMargin = (int) (DESIGN_CONTAINER_VERTICAL_MARGIN * Design.HEIGHT_RATIO);
        marginLayoutParams.bottomMargin = marginLayoutParams.topMargin;

        mIconView = itemView.findViewById(R.id.bottom_sheet_action_icon_view);

        layoutParams = mIconView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_ICON_SIZE * Design.HEIGHT_RATIO);
        layoutParams.height = (int) (DESIGN_ICON_SIZE * Design.HEIGHT_RATIO);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mIconView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.rightMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);

        mTitleView = itemView.findViewById(R.id.bottom_sheet_action_title_view);
        Design.updateTextFont(mTitleView, Design.FONT_MEDIUM34);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mTitleView.getLayoutParams();
        marginLayoutParams.rightMargin = (int) ((DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO * 2) + (DESIGN_ACCESSORY_SIZE * Design.HEIGHT_RATIO));

        mAccessoryView = itemView.findViewById(R.id.bottom_sheet_action_accessory_view);
        mAccessoryView.setColorFilter(Design.BLACK_COLOR);

        layoutParams = mAccessoryView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_ACCESSORY_SIZE * Design.WIDTH_RATIO);
        layoutParams.height = (int) (DESIGN_ACCESSORY_SIZE * Design.HEIGHT_RATIO);
        mAccessoryView.setLayoutParams(layoutParams);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mAccessoryView.getLayoutParams();
        marginLayoutParams.rightMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
    }

    public void bind(@NonNull final UIBottomSheetActionItem item) {
        if (DEBUG) {
            Log.d(LOG_TAG, "bind: " + item.getType());
        }

        mBackgroundDrawable.setColor(item.getBackgroundColor());

        mTitleView.setText(item.getTitle(itemView.getContext()));
        mTitleView.setTextColor(item.getFontColor());

        mAccessoryView.setColorFilter(item.getFontColor());

        mIconView.setImageResource(item.getIconId());
        mIconView.setColorFilter(item.getIconColor());
    }
}
