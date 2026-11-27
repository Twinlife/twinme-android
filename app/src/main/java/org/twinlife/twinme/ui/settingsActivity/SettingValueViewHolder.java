/*
 *  Copyright (c) 2020-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.settingsActivity;

import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinlife.DisplayCallsMode;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.Settings;
import org.twinlife.twinme.ui.TwinmeApplication;
import org.twinlife.twinme.utils.Utils;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;

public class SettingValueViewHolder extends AbstractViewHolder {

    private static final float DESIGN_TEXT_WIDTH_PERCENT = 0.56f;
    private static final float DESIGN_TEXT_LARGE_WIDTH_PERCENT = 0.8267f;
    private static final int DESIGN_ICON_WIDTH = 21;
    private static final int DESIGN_ICON_HEIGHT = 34;
    private static final int DESIGN_HORIZONTAL_MARGIN = 34;

    private final TextView mTextView;
    private final TextView mValueView;

    private final ImageView mSelectImageView;

    private UISetting<?> mUISetting;
    private Settings.IntConfig mIntConfig;

    public SettingValueViewHolder(@NonNull View view) {

        super(view, R.id.settings_activity_item_container_view, R.id.settings_activity_item_separator_view);

        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = Design.SECTION_HEIGHT;
        view.setLayoutParams(layoutParams);
        setContainerBackgroundColor(Design.WHITE_COLOR);

        mTextView = view.findViewById(R.id.settings_activity_item_title_view);
        Design.updateTextFont(mTextView, Design.FONT_REGULAR32);
        mTextView.setTextColor(Design.FONT_COLOR_DEFAULT);

        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) mTextView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.rightMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        mTextView.setLayoutParams(marginLayoutParams);

        mValueView = view.findViewById(R.id.settings_activity_item_value_view);
        Design.updateTextFont(mValueView, Design.FONT_REGULAR32);
        mValueView.setTextColor(Design.FONT_COLOR_DEFAULT);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mValueView.getLayoutParams();
        marginLayoutParams.rightMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        mValueView.setLayoutParams(marginLayoutParams);

        mSelectImageView = view.findViewById(R.id.settings_activity_item_image_view);

        layoutParams = mSelectImageView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_ICON_WIDTH * Design.WIDTH_RATIO);
        layoutParams.height = (int) (DESIGN_ICON_HEIGHT * Design.HEIGHT_RATIO);
        mSelectImageView.setLayoutParams(layoutParams);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mSelectImageView.getLayoutParams();
        marginLayoutParams.rightMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        mSelectImageView.setLayoutParams(marginLayoutParams);
    }

    public void onBind(@NonNull UISetting<?> uiSetting, boolean visible, Runnable runnable) {

        if (runnable != null) {
            itemView.setOnClickListener(v -> runnable.run());
        } else {
            itemView.setOnClickListener(null);
        }

        mTextView.setText(uiSetting.getTitle());
        mValueView.setVisibility(View.GONE);
        mSelectImageView.setVisibility(View.VISIBLE);

        String title = uiSetting.getTitle();
        String value = "";
        if (uiSetting.isSetting(Settings.qualityMedia)) {
            if (uiSetting.getInteger() == TwinmeApplication.QualityMedia.STANDARD.ordinal()) {
                title = itemView.getContext().getString(R.string.conversation_view_media_quality_standard);
                value = itemView.getContext().getString(R.string.conversation_view_media_quality_standard_subtitle);
            } else {
                title = itemView.getContext().getString(R.string.conversation_view_media_quality_original);
                value = itemView.getContext().getString(R.string.conversation_view_media_quality_original_subtitle);
            }
        } else if (uiSetting.isSetting(Settings.displayCallsMode)) {
            if (uiSetting.getInteger() == DisplayCallsMode.NONE.ordinal()) {
                value = itemView.getContext().getString(R.string.settings_view_display_call_none);
            } else if (uiSetting.getInteger() == DisplayCallsMode.MISSED.ordinal()) {
                value = itemView.getContext().getString(R.string.calls_view_missed_call_segmented_control);
            } else {
                value = itemView.getContext().getString(R.string.calls_view_all_call_segmented_control);
            }
        }

        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();

        if (!title.isEmpty()) {
            spannableStringBuilder.append(title);
            spannableStringBuilder.setSpan(new ForegroundColorSpan(Design.FONT_COLOR_DEFAULT), 0, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannableStringBuilder.append("\n");
        }

        int startSubTitle = spannableStringBuilder.length();
        spannableStringBuilder.append(value);
        spannableStringBuilder.setSpan(new RelativeSizeSpan(0.9f), startSubTitle, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannableStringBuilder.setSpan(new ForegroundColorSpan(!title.isEmpty() ? Design.FONT_COLOR_GREY : Design.FONT_COLOR_DEFAULT), startSubTitle, spannableStringBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        mTextView.setText(spannableStringBuilder);

        ViewGroup.LayoutParams layoutParams = itemView.getLayoutParams();
        if (visible) {
            layoutParams.height = Design.SECTION_HEIGHT;
        } else {
            layoutParams.height = 0;
        }

        updateFont();
        updateColor();
    }

    public void onBind(String title, long value, boolean visible, Settings.IntConfig intConfig, Runnable runnable) {

        mIntConfig = intConfig;

        mTextView.setText(title);
        mValueView.setVisibility(View.VISIBLE);
        mSelectImageView.setVisibility(View.GONE);
        mValueView.setText(Utils.formatTimeout(mValueView.getContext(), value));

        if (runnable != null) {
            itemView.setOnClickListener(v -> runnable.run());
        } else {
            itemView.setOnClickListener(null);
        }

        ViewGroup.LayoutParams layoutParams = itemView.getLayoutParams();
        if (visible) {
            layoutParams.height = Design.SECTION_HEIGHT;
        } else {
            layoutParams.height = 0;
        }

        float textViewWidth = Design.DISPLAY_WIDTH * DESIGN_TEXT_WIDTH_PERCENT;
        layoutParams = mTextView.getLayoutParams();
        layoutParams.width = (int) textViewWidth;

        updateFont();
        updateColor();
    }

    public void onBind (@NonNull String title, @NonNull String value) {

        mTextView.setText(title);
        mValueView.setText(value);

        mValueView.setVisibility(View.VISIBLE);
        mSelectImageView.setVisibility(View.GONE);
    }

    private void updateFont() {

        Design.updateTextFont(mTextView, Design.FONT_REGULAR32);
    }

    private void updateColor() {

        mTextView.setTextColor(Design.FONT_COLOR_DEFAULT);
    }
}
