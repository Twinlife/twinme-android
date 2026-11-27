/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.subscription;

import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;

public class SubscriptionExternViewHolder extends RecyclerView.ViewHolder {
    private static final String LOG_TAG = "SubscriptionExternViewHolder";

    private static final boolean DEBUG = false;
    private static final float DESIGN_HEIGHT = 340;
    private static final float DESIGN_HORIZONTAL_MARGIN = 34;

    @NonNull
    private final ImageView mImageView;

    public SubscriptionExternViewHolder(@NonNull final View view) {
        super(view);
        if (DEBUG) {
            Log.d(LOG_TAG, "SubscriptionExternViewHolder");
        }

        final ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = (int) (DESIGN_HEIGHT * Design.HEIGHT_RATIO);
        view.setLayoutParams(layoutParams);

        mImageView = view.findViewById(R.id.subscription_extern_item_image_view);

        final ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) mImageView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.rightMargin = marginLayoutParams.leftMargin;
        mImageView.setLayoutParams(marginLayoutParams);

        final GradientDrawable background = new GradientDrawable();
        background.setColor(Design.BOTTOM_SHEET_BACKGROUND_COLOR);
        background.setCornerRadius(Design.CONTAINER_RADIUS * view.getResources().getDisplayMetrics().density);
        mImageView.setBackground(background);
        mImageView.setClipToOutline(true);
    }

    public void onBind(@Nullable final Bitmap image) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBind: image=" + image);
        }

        mImageView.setImageBitmap(image);
    }
}
