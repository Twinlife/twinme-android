/*
 *  Copyright (c) 2022-2026 twinlife SA.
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

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;

public class SettingSectionViewHolder extends AbstractViewHolder {

    private final TextView mTextView;
    private final ImageView mAccessoryView;

    public SettingSectionViewHolder(@NonNull View view) {

        super(view, R.id.settings_activity_item_section_container_view,
                R.id.settings_activity_item_section_separator_view);

        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = Design.SECTION_HEIGHT;
        view.setLayoutParams(layoutParams);
        setContainerBackgroundColor(Design.WHITE_COLOR);

        mTextView = view.findViewById(R.id.settings_activity_item_section_title_view);
        Design.updateTextFont(mTextView, Design.FONT_REGULAR32);
        mTextView.setTextColor(Design.FONT_COLOR_DEFAULT);

        mAccessoryView = view.findViewById(R.id.settings_activity_item_section_accessory_view);
    }

    public void onBind(String title) {

        mTextView.setText(title);
        mTextView.setTextColor(Design.FONT_COLOR_DEFAULT);

        mAccessoryView.setVisibility(View.VISIBLE);

        updateFont();
        updateColor();
    }

    public void onBind(String title, boolean isEnabled) {

        onBind(title);

        if (isEnabled) {
            mTextView.setAlpha(1.0f);
            mAccessoryView.setAlpha(1.0f);
        } else {
            mTextView.setAlpha(0.5f);
            mAccessoryView.setAlpha(0.5f);
        }
    }

    public void onBind(String title, int color, boolean hideAccessory) {

        mTextView.setText(title);
        mTextView.setTextColor(color);

        if (hideAccessory) {
            mAccessoryView.setVisibility(View.GONE);
        } else {
            mAccessoryView.setVisibility(View.VISIBLE);
        }

        updateFont();
        updateColor();
    }

    private void updateFont() {

        Design.updateTextFont(mTextView, Design.FONT_REGULAR32);
    }

    private void updateColor() {

    }
}
