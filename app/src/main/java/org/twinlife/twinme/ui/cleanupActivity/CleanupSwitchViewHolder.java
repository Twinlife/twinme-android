/*
 *  Copyright (c) 2025-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.cleanupActivity;

import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SwitchView;

public class CleanupSwitchViewHolder extends AbstractViewHolder {

    public interface Observer {

        void onCleanupExpirationChangeValue(boolean value);
    }

    private static final int DESIGN_LEFT_MARGIN = 34;
    private static final int DESIGN_RIGHT_MARGIN = 32;
    private static final int DESIGN_VERTICAL_MARGIN = 3;
    private static final float DESIGN_ITEM_VIEW_HEIGHT = 120f;
    private static final int ITEM_VIEW_HEIGHT;

    static {
        ITEM_VIEW_HEIGHT = (int) (DESIGN_ITEM_VIEW_HEIGHT * Design.HEIGHT_RATIO);
    }

    private final Observer mObserver;

    private final SwitchView mSwitchView;

    private final CompoundButton.OnCheckedChangeListener mOnCheckedChangeListener;

    public CleanupSwitchViewHolder(@NonNull View view, Observer observer) {

        super(view, R.id.settings_activity_item_container_view, R.id.settings_activity_item_separator_view);

        mObserver = observer;

        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = ITEM_VIEW_HEIGHT;
        view.setLayoutParams(layoutParams);

        mSwitchView = view.findViewById(R.id.settings_activity_item_checkbox);
        Design.updateTextFont(mSwitchView, Design.FONT_REGULAR32);
        mSwitchView.setTextColor(Design.FONT_COLOR_DEFAULT);

        mOnCheckedChangeListener = (compoundButton, value) -> mObserver.onCleanupExpirationChangeValue(value);
        mSwitchView.setOnCheckedChangeListener(mOnCheckedChangeListener);

        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) mSwitchView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_LEFT_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.rightMargin = (int) (DESIGN_RIGHT_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.topMargin = (int) (DESIGN_VERTICAL_MARGIN * Design.HEIGHT_RATIO);
        marginLayoutParams.bottomMargin = (int) (DESIGN_VERTICAL_MARGIN * Design.HEIGHT_RATIO);
    }

    public void onBind(String title, boolean isSelected) {

        mSwitchView.setText(title);
        mSwitchView.setOnCheckedChangeListener(null);
        mSwitchView.setChecked(isSelected);
        mSwitchView.setOnCheckedChangeListener(mOnCheckedChangeListener);

        updateFont();
        updateColor();
    }

    private void updateFont() {

        Design.updateTextFont(mSwitchView, Design.FONT_REGULAR32);
    }

    private void updateColor() {

        mSwitchView.setTextColor(Design.FONT_COLOR_DEFAULT);
    }
}
