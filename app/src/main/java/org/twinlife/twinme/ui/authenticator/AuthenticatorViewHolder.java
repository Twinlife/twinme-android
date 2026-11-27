/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.authenticator;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.models.Authenticator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AuthenticatorViewHolder extends AbstractViewHolder {

    private static final float DESIGN_HORIZONTAL_MARGIN = 32;
    private static final float DESIGN_ITEM_VIEW_SIZE = 124f;
    private static final int ITEM_VIEW_SIZE;

    static {
        ITEM_VIEW_SIZE = (int) (DESIGN_ITEM_VIEW_SIZE * Design.HEIGHT_RATIO);
    }

    private final TextView mServiceView;
    private final TextView mDateView;
    private final View mSeparatorView;

    public AuthenticatorViewHolder(@NonNull View view) {

        super(view, R.id.authenticator_activity_item_container_view, R.id.authenticator_activity_item_separator_view);

        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = ITEM_VIEW_SIZE;
        view.setLayoutParams(layoutParams);
        setContainerBackgroundColor(Design.WHITE_COLOR);

        View infoView = view.findViewById(R.id.authenticator_activity_item_info_view);

        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) infoView.getLayoutParams();
        marginLayoutParams.leftMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.setMarginStart((int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO));
        marginLayoutParams.rightMargin = (int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO);
        marginLayoutParams.setMarginEnd((int) (DESIGN_HORIZONTAL_MARGIN * Design.WIDTH_RATIO));

        mServiceView = view.findViewById(R.id.authenticator_activity_item_service_view);
        Design.updateTextFont(mServiceView, Design.FONT_MEDIUM34);
        mServiceView.setTextColor(Design.FONT_COLOR_DEFAULT);

        mDateView = view.findViewById(R.id.authenticator_activity_item_date_view);
        Design.updateTextFont(mDateView, Design.FONT_REGULAR32);
        mDateView.setTextColor(Design.FONT_COLOR_GREY);

        mSeparatorView = view.findViewById(R.id.authenticator_activity_item_separator_view);
        mSeparatorView.setBackgroundColor(Design.SEPARATOR_COLOR);
    }

    public void onBind(@NonNull UIAuthenticatorItem authenticatorItem, boolean hideSeparator) {

        Authenticator authenticator = authenticatorItem.getAuthenticator();
        if (authenticator == null) {
            return;
        }

        mServiceView.setText(authenticator.getName());

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());
        String creationDate = simpleDateFormat.format(new Date(authenticator.getCreationDate()));

        mDateView.setText(creationDate);
        if (hideSeparator) {
            mSeparatorView.setVisibility(View.GONE);
        } else {
            mSeparatorView.setVisibility(View.VISIBLE);
        }
        updateColor();
    }

    public void onViewRecycled() {

        updateColor();
    }

    private void updateColor() {

        mServiceView.setTextColor(Design.FONT_COLOR_DEFAULT);
        mDateView.setTextColor(Design.FONT_COLOR_GREY);
    }
}
