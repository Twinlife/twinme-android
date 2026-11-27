/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.mainActivity;

import android.graphics.Bitmap;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.CircularImageDescriptor;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.spaces.UISpace;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.CircularImageView;

public class DefaultProfileViewHolder extends AbstractViewHolder {
    private static final String LOG_TAG = "DefaultProfileViewHolder";
    private static final boolean DEBUG = false;

    private static final float DESIGN_ITEM_HEIGHT = 160;
    private static final float DESIGN_AVATAR_SIZE = 110;
    private static final float DESIGN_AVATAR_MARGIN = 16;
    private static final float DESIGN_NAME_MARGIN = 16;

    @NonNull
    private final MainActivity mActivity;
    @NonNull
    private final CircularImageView mAvatarView;
    @NonNull
    private final TextView mNameView;

    public DefaultProfileViewHolder(@NonNull final View view, @NonNull final MainActivity activity) {
        super(view, R.id.default_profile_item_container_view, R.id.default_profile_item_separator_view);

        mActivity = activity;

        final ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = (int) (DESIGN_ITEM_HEIGHT * Design.HEIGHT_RATIO);
        view.setLayoutParams(layoutParams);

        mAvatarView = view.findViewById(R.id.default_profile_item_avatar_view);
        mAvatarView.setOnClickListener(v -> mActivity.showProfile());

        final ViewGroup.LayoutParams avatarLayoutParams = mAvatarView.getLayoutParams();
        avatarLayoutParams.width = (int) (DESIGN_AVATAR_SIZE * Design.HEIGHT_RATIO);
        avatarLayoutParams.height = (int) (DESIGN_AVATAR_SIZE * Design.HEIGHT_RATIO);
        mAvatarView.setLayoutParams(avatarLayoutParams);

        final ViewGroup.MarginLayoutParams avatarMargins = (ViewGroup.MarginLayoutParams) mAvatarView.getLayoutParams();
        avatarMargins.setMarginStart((int) (Design.WIDTH_RATIO * DESIGN_AVATAR_MARGIN));

        mNameView = view.findViewById(R.id.default_profile_item_name_view);
        Design.updateTextFont(mNameView, Design.FONT_REGULAR34);
        mNameView.setTextColor(Design.FONT_COLOR_DEFAULT);
        mNameView.setOnClickListener(v -> mActivity.showProfile());

        final ViewGroup.MarginLayoutParams nameMargins = (ViewGroup.MarginLayoutParams) mNameView.getLayoutParams();
        nameMargins.setMarginStart((int) (Design.WIDTH_RATIO * DESIGN_NAME_MARGIN));
        nameMargins.setMarginEnd((int) (Design.WIDTH_RATIO * DESIGN_NAME_MARGIN));
        mNameView.setLayoutParams(nameMargins);
    }

    public void onBind(@Nullable final UISpace space) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBind: space=" + space);
        }

        if (space != null && space.getSpace().getProfile() != null) {
            Bitmap avatar = space.getAvatar();
            mAvatarView.setImage(mActivity, null, new CircularImageDescriptor(avatar, 0.5f, 0.5f, 0.5f));
            mNameView.setText(space.getNameProfile());
        } else {
            Bitmap avatar = mActivity.getTwinmeApplication().getAnonymousAvatar();
            mAvatarView.setImage(mActivity, null, new CircularImageDescriptor(avatar, 0.5f, 0.5f, 0.5f));
            mNameView.setText(mActivity.getResources().getString(R.string.profile_view_add_profile));
        }

        updateColor();
    }

    public void onViewRecycled() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled");
        }

        mAvatarView.dispose();
    }

    private void updateColor() {

        mNameView.setTextColor(Design.FONT_COLOR_DEFAULT);
    }
}
