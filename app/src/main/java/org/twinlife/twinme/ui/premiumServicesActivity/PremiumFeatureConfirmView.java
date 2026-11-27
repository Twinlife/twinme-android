/*
 *  Copyright (c) 2024-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.premiumServicesActivity;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.TwinmeApplicationImpl;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.TwinmeApplication;
import org.twinlife.twinme.utils.AbstractBottomSheetView;

public class PremiumFeatureConfirmView extends AbstractBottomSheetView {
    private static final String LOG_TAG = "PremiumFeatureCon...";
    private static final boolean DEBUG = false;

    private static final int DESIGN_IMAGE_WIDTH = 400;
    private static final int DESIGN_IMAGE_HEIGHT = 240;
    private static final int DESIGN_ACTION_HEIGHT = 120;

    private ImageView mPremiumFeatureImageView;

    public PremiumFeatureConfirmView(Context context) {
        super(context);
    }

    public PremiumFeatureConfirmView(Context context, AttributeSet attrs) {
        super(context, attrs);

        if (DEBUG) {
            Log.d(LOG_TAG, "create");
        }

        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        inflater.inflate(R.layout.premium_feature_confirm_view, this, true);
        initViews();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            mPremiumFeatureImageView.setVisibility(GONE);
        } else {
            mPremiumFeatureImageView.setVisibility(VISIBLE);
        }

        show();
    }

    public void initWithPremiumFeature(UIPremiumFeature uiPremiumFeature, TwinmeApplication twinmeApplication) {
        if (DEBUG) {
            Log.d(LOG_TAG, "initWithPremiumFeature: " + uiPremiumFeature);
        }

        if (mTitleView != null) {
            mTitleView.setText(uiPremiumFeature.getTitle());
        }

        if (mPremiumFeatureImageView != null) {
            mPremiumFeatureImageView.setImageDrawable(ResourcesCompat.getDrawable(getContext().getResources(), uiPremiumFeature.getImageId(), null));
        }

        PremiumFeatureConfirmAdapter premiumFeatureConfirmAdapter = new PremiumFeatureConfirmAdapter(this::onActionClick, twinmeApplication.showWallet());
        RecyclerView actionListView = findViewById(R.id.premium_feature_confirm_view_action_list_view);
        actionListView.setAdapter(premiumFeatureConfirmAdapter);
        actionListView.setLayoutManager(new LinearLayoutManager(getContext()) {
            @Override
            public boolean canScrollVertically() {
                return false;
            }
        });

        actionListView.getLayoutParams().height = (int) (premiumFeatureConfirmAdapter.getItemCount() * DESIGN_ACTION_HEIGHT * Design.HEIGHT_RATIO);
    }

    public void redirectStore() {
        if (DEBUG) {
            Log.d(LOG_TAG, "redirectStore");
        }

        PremiumServicesActivity.redirectToInAppSubscription(getContext());
        animationCloseConfirmView();
    }

    public void hideOverlay() {
        if (DEBUG) {
            Log.d(LOG_TAG, "hideOverlay");
        }

        if (mOverlayView != null) {
            mOverlayView.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    @Override
    protected void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        mOverlayView = findViewById(R.id.premium_feature_confirm_view_overlay_view);
        mActionView = findViewById(R.id.premium_feature_confirm_view_action_view);
        mSlideMarkView = findViewById(R.id.premium_feature_confirm_view_slide_mark_view);
        mPremiumFeatureImageView = findViewById(R.id.premium_feature_confirm_view_feature_image_view);
        mTitleView = findViewById(R.id.premium_feature_confirm_view_title_view);
        mMessageView = findViewById(R.id.premium_feature_confirm_view_message_view);
        mConfirmView = findViewById(R.id.premium_feature_confirm_view_confirm_view);
        mConfirmTextView = findViewById(R.id.premium_feature_confirm_view_confirm_text_view);
        mCancelView = findViewById(R.id.premium_feature_confirm_view_cancel_view);
        mCancelTextView = findViewById(R.id.premium_feature_confirm_view_cancel_text_view);

        super.initViews();

        mPremiumFeatureImageView.setMaxWidth((int) (DESIGN_IMAGE_WIDTH * Design.WIDTH_RATIO));
        mPremiumFeatureImageView.setMaxHeight((int) (DESIGN_IMAGE_HEIGHT * Design.HEIGHT_RATIO));

        int orientation = getContext().getResources().getConfiguration().orientation;
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            mPremiumFeatureImageView.setVisibility(GONE);
        } else {
            mPremiumFeatureImageView.setVisibility(VISIBLE);
        }

        MarginLayoutParams marginLayoutParams = (MarginLayoutParams) mPremiumFeatureImageView.getLayoutParams();
        marginLayoutParams.topMargin = (int) (DESIGN_TITLE_MARGIN * Design.HEIGHT_RATIO);

        mConfirmView.setVisibility(GONE);
    }

    private void onActionClick(@NonNull UIBottomSheetActionItem item) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onActionClick: " + item.getType());
        }

        switch (item.getType()) {
            case STORE:
                redirectStore();
                break;

            case PREMIUM:
                PremiumServicesActivity.redirectToPremiumServices(getContext());
                animationCloseConfirmView();
                break;
        }


    }
}
