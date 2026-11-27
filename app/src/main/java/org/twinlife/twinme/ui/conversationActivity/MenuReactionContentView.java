/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *   Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.conversationActivity;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.Log;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class MenuReactionContentView extends RelativeLayout {
    private static final String LOG_TAG = "MenuReactionContentView";
    private static final boolean DEBUG = false;

    private float mCornerRadius;

    public MenuReactionContentView(@NonNull final Context context, @Nullable final AttributeSet attrs) {
        super(context, attrs);
    }

    public void setCornerRadius(final float cornerRadius) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setCornerRadius " + cornerRadius);
        }

        mCornerRadius = cornerRadius;
        invalidate();
    }

    @Override
    protected void dispatchDraw(@NonNull final Canvas canvas) {
        if (DEBUG) {
            Log.d(LOG_TAG, "dispatchDraw");
        }

        if (mCornerRadius <= 0) {
            super.dispatchDraw(canvas);
            return;
        }

        final int saveCount = canvas.save();
        final Path clipPath = new Path();
        clipPath.addRoundRect(new RectF(0, 0, getWidth(), getHeight()), mCornerRadius, mCornerRadius, Path.Direction.CW);
        canvas.clipPath(clipPath);
        super.dispatchDraw(canvas);
        canvas.restoreToCount(saveCount);
    }
}
