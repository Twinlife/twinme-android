/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.subscription;

import android.graphics.Bitmap;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;

public class SubscriptionExternViewHolder extends AbstractViewHolder {
    private static final String LOG_TAG = "SubscriptionExternViewHolder";

    private static final boolean DEBUG = false;
    private static final float DESIGN_HEIGHT = 340;

    @NonNull
    private final ImageView mImageView;

    public SubscriptionExternViewHolder(@NonNull final View view) {
        super(view, 0);
        if (DEBUG) {
            Log.d(LOG_TAG, "SubscriptionExternViewHolder");
        }

        final ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = (int) (DESIGN_HEIGHT * Design.HEIGHT_RATIO);
        view.setLayoutParams(layoutParams);

        mImageView = view.findViewById(R.id.subscription_extern_item_image_view);

    }

    public void onBind(@Nullable final Bitmap image) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBind: image=" + image);
        }

        mImageView.setImageBitmap(image);
    }
}
