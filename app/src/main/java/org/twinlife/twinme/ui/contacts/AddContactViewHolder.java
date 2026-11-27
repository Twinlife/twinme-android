/*
 *  Copyright (c) 2025-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.contacts;

import android.graphics.Color;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.RoundedView;

public class AddContactViewHolder extends AbstractViewHolder {

    private static final float DESIGN_ROUNDED_VIEW_MARGIN = 14f;
    private static final float DESIGN_ADD_VIEW_SIZE = 86f;
    private static final float DESIGN_ADD_VIEW_MARGIN = 20f;
    private static final float DESIGN_ADD_ICON_SIZE = 74f;
    private static final float DESIGN_TEXT_MARGIN = 8f;
    private static final float DESIGN_ACCESSORY_SIZE = 26;
    private static final int ADD_VIEW_SIZE;
    private static final int ADD_VIEW_MARGIN;
    private static final int ADD_ICON_SIZE;
    private static final int TEXT_MARGIN;

    static {
        ADD_VIEW_SIZE = (int) (DESIGN_ADD_VIEW_SIZE * Design.HEIGHT_RATIO);
        ADD_VIEW_MARGIN = (int) (DESIGN_ADD_VIEW_MARGIN * Design.HEIGHT_RATIO);
        ADD_ICON_SIZE = (int) (DESIGN_ADD_ICON_SIZE * Design.HEIGHT_RATIO);
        TEXT_MARGIN = (int) (DESIGN_TEXT_MARGIN * Design.HEIGHT_RATIO);
    }

    private final View mAddView;
    private final TextView mTitleView;
    private final ImageView mIconView;

    public AddContactViewHolder(@NonNull View view) {

        super(view, R.id.contacts_fragment_add_contact_item_container_view,
                R.id.contacts_fragment_add_contact_item_separator_view);

        setContainerBackgroundColor(Design.WHITE_COLOR);

        mAddView = view.findViewById(R.id.contacts_fragment_add_contact_item_add_view);
        ViewGroup.LayoutParams layoutParams = mAddView.getLayoutParams();
        layoutParams.width = Design.AVATAR_HEIGHT;
        layoutParams.height = Design.AVATAR_HEIGHT;

        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) mAddView.getLayoutParams();
        marginLayoutParams.leftMargin = Design.AVATAR_MARGIN;
        marginLayoutParams.topMargin = ADD_VIEW_MARGIN;
        marginLayoutParams.bottomMargin = ADD_VIEW_MARGIN;

        RoundedView roundedView = view.findViewById(R.id.contacts_fragment_add_contact_item_rounded_view);
        roundedView.setColor(Design.getMainStyle());

        mIconView = view.findViewById(R.id.contacts_fragment_add_contact_item_image_view);
        layoutParams = mIconView.getLayoutParams();
        layoutParams.width = ADD_ICON_SIZE;
        layoutParams.height = ADD_ICON_SIZE;

        mTitleView = view.findViewById(R.id.contacts_fragment_add_contact_item_title_view);
        Design.updateTextFont(mTitleView, Design.FONT_MEDIUM32);
        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mTitleView.getLayoutParams();
        marginLayoutParams.leftMargin = Design.NAME_TRAILING;
        marginLayoutParams.rightMargin = Design.NAME_TRAILING;
        marginLayoutParams.topMargin = TEXT_MARGIN;
        marginLayoutParams.bottomMargin = TEXT_MARGIN;

        ImageView accessoryView = view.findViewById(R.id.contacts_fragment_add_contact_item_accessory_view);
        layoutParams = accessoryView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_ACCESSORY_SIZE * Design.WIDTH_RATIO);
        layoutParams.height = (int) (DESIGN_ACCESSORY_SIZE * Design.HEIGHT_RATIO);
        accessoryView.setLayoutParams(layoutParams);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) accessoryView.getLayoutParams();
        marginLayoutParams.rightMargin = (int) (DESIGN_ADD_VIEW_MARGIN * Design.WIDTH_RATIO);
    }

    public void onBind(String title, String subTitle, int icon, int iconSize) {

        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        spannableStringBuilder.append(title);
        spannableStringBuilder.setSpan(new ForegroundColorSpan(Design.FONT_COLOR_DEFAULT), 0, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannableStringBuilder.append("\n");
        int startInfo = spannableStringBuilder.length();
        spannableStringBuilder.append(subTitle);
        spannableStringBuilder.setSpan(new RelativeSizeSpan(0.87f), startInfo, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannableStringBuilder.setSpan(new ForegroundColorSpan(Design.FONT_COLOR_GREY), startInfo, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        mTitleView.setText(spannableStringBuilder);

        mIconView.setImageDrawable(ResourcesCompat.getDrawable(itemView.getResources(), icon, null));
        mIconView.setColorFilter(Color.WHITE);

        if (iconSize != 0) {
            ViewGroup.LayoutParams layoutParams = mIconView.getLayoutParams();
            layoutParams.width = iconSize;
            layoutParams.height = iconSize;
        }

        if (getDisplayMode() == DisplayMode.INSET) {
            int inset = (int) (DESIGN_ROUNDED_VIEW_MARGIN * Design.WIDTH_RATIO);
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) mAddView.getLayoutParams();
            marginLayoutParams.leftMargin = inset;

            marginLayoutParams = (ViewGroup.MarginLayoutParams) mTitleView.getLayoutParams();
            marginLayoutParams.leftMargin = inset;
        }

        updateColor();
    }

    public void onViewRecycled() {

        updateColor();
    }

    private void updateColor() {

        setContainerBackgroundColor(Design.ADD_CONTAINER_BACKGROUND_COLOR);
    }
}
