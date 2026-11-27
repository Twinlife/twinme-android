/*
 *  Copyright (c) 2020-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.settingsActivity;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;

public class PersonalizationViewHolder extends AbstractViewHolder {

    private final TextView mTitleView;
    private final ImageView mSelectedView;

    private int mDefaultColor;

    public PersonalizationViewHolder(@NonNull View view) {

        super(view, R.id.personalization_activity_item_container_view,
                R.id.personalization_activity_item_separator_view);

        mDefaultColor = Design.getMainStyle();

        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = Design.SECTION_HEIGHT;
        view.setLayoutParams(layoutParams);
        setContainerBackgroundColor(Design.WHITE_COLOR);

        mTitleView = view.findViewById(R.id.personalization_activity_item_name_view);
        Design.updateTextFont(mTitleView, Design.FONT_REGULAR32);
        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);

        mSelectedView = view.findViewById(R.id.personalization_activity_item_selected_image);
        mSelectedView.setColorFilter(mDefaultColor);
    }

    public void onBind(String title, boolean isSelected, int defaultColor) {

        mDefaultColor = defaultColor;

        mTitleView.setText(title);

        if (isSelected) {
            mSelectedView.setVisibility(View.VISIBLE);
        } else {
            mSelectedView.setVisibility(View.INVISIBLE);
        }

        updateFont();
        updateColor();
    }

    private void updateFont() {

        Design.updateTextFont(mTitleView, Design.FONT_REGULAR32);
    }

    private void updateColor() {

        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);
        mSelectedView.setColorFilter(mDefaultColor);
    }
}
