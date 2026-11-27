/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.subscription;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinlife.ErrorCode;
import org.twinlife.twinme.services.SubscriptionService;
import org.twinlife.twinlife.AccountService;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.AbstractTwinmeActivity;
import org.twinlife.twinme.ui.premiumServicesActivity.PremiumServicesActivity;
import org.twinlife.twinme.utils.AbstractBottomSheetView;
import org.twinlife.twinme.utils.DefaultConfirmView;

public class SubscriptionInfoActivity extends AbstractTwinmeActivity implements SubscriptionService.Observer {
    private static final String LOG_TAG = "SubscriptionInfoActivity";
    private static final boolean DEBUG = false;

    private SubscriptionInfoAdapter mSubscriptionInfoAdapter;
    private SubscriptionService mSubscriptionService;

    @Nullable
    private AccountService.Subscription mCurrentSubscription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreate: savedInstanceState=" + savedInstanceState);
        }

        super.onCreate(savedInstanceState);

        mSubscriptionService = new SubscriptionService(this, getTwinmeContext(), this);
        initViews();
    }

    @Override
    protected void onDestroy() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onDestroy");
        }

        super.onDestroy();
        mSubscriptionService.dispose();
    }

    @Override
    protected void onResume() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onResume");
        }

        super.onResume();
        mSubscriptionService.getCurrentSubscription();
    }

    //
    // SubscriptionService.Observer methods
    //
    @Override
    public void onGetCurrentSubscription(@NonNull ErrorCode errorCode, @Nullable AccountService.Subscription subscription) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onGetCurrentSubscription errorCode=" + errorCode + " subscription=" + subscription);
        }

        // TODO: display an error message.
        if (subscription == null) {
            // SUCCESS with a null subscription means there is no subscription: not an error.
            if (errorCode != ErrorCode.SUCCESS) {
                toast(getTwinmeApplication().errorToString(errorCode));
            }
            finish();
            return;
        }

        mCurrentSubscription = subscription;
        mSubscriptionInfoAdapter.updateItems(subscription);
    }

    @Override
    public void onCancelSubscription(@NonNull ErrorCode errorCode, @Nullable AccountService.Subscription subscription) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCancelSubscription errorCode=" + errorCode + " subscription=" + subscription);
        }

        if (errorCode != ErrorCode.SUCCESS) {
            String message = getTwinmeApplication().errorToString(errorCode);
            toast(message);
            return;
        }

        mCurrentSubscription = subscription;
        mSubscriptionInfoAdapter.updateItems(subscription);
    }

    @Override
    public void onGetSubscriptionImage(@NonNull Bitmap image) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onGetSubscriptionImage: " + image);
        }
    }

    public String getSubscriptionPlanName() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getSubscriptionPlanName");
        }

        if (mCurrentSubscription == null || mCurrentSubscription.getPlan() == null) {
            return "";
        }

        return mCurrentSubscription.getPlan().getName();
    }

    public String getSubscriptionPlanAmount() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getSubscriptionPlanName");
        }

        return "";
    }

    @Nullable
    public Bitmap getSubscriptionImage() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getSubscriptionImage");
        }

        final String imagePath = getTwinmeApplication().getInvitationSubscriptionImage();
        if (imagePath != null && !imagePath.isEmpty()) {
            return BitmapFactory.decodeFile(imagePath);
        }

        return null;
    }

    public void onManageSubscriptionClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onManageSubscriptionClick");
        }

        final AccountService.Subscription subscription = mCurrentSubscription;
        if (subscription == null || subscription.getMerchant() != AccountService.MerchantIdentification.MERCHANT_GOOGLE) {
            return;
        }

        final AccountService.SubscriptionPlan plan = subscription.getPlan();
        final Uri.Builder uriBuilder = Uri.parse("https://play.google.com/store/account/subscriptions").buildUpon();
        if (plan != null && !plan.getId().isEmpty()) {
            uriBuilder.appendQueryParameter("sku", plan.getId());
            uriBuilder.appendQueryParameter("package", getString(R.string.skred_app_id));
        }

        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uriBuilder.build()));
        } catch (ActivityNotFoundException exception) {
            Log.e(LOG_TAG, "Unable to open Google Play subscriptions", exception);
        }
    }

    public void onCancelSubscriptionClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCancelSubscriptionClick");
        }

        final AccountService.Subscription subscription = mCurrentSubscription;
        if (subscription == null
                || subscription.getMerchant() != AccountService.MerchantIdentification.MERCHANT_EXTERNAL
                || subscription.getStatus() == AccountService.SubscriptionStatus.CANCELED) {
            return;
        }

        final ViewGroup viewGroup = findViewById(R.id.subscription_info_activity_layout);
        final DefaultConfirmView confirmView = new DefaultConfirmView(this, null);
        confirmView.setTitle(getString(R.string.in_app_subscription_view_cancel_subscription));
        confirmView.setMessage(getString(R.string.in_app_subscription_view_cancel_subscription_confirmation));
        confirmView.setImage(null);
        confirmView.setConfirmTitle(getString(org.twinlife.twinme.android.R.string.application_confirm));
        confirmView.setObserver(new AbstractBottomSheetView.Observer() {
            @Override
            public void onConfirmClick() {
                confirmView.animationCloseConfirmView();
            }

            @Override
            public void onCancelClick() {
                confirmView.animationCloseConfirmView();
            }

            @Override
            public void onDismissClick() {
                confirmView.animationCloseConfirmView();
            }

            @Override
            public void onCloseViewAnimationEnd(boolean fromConfirmAction) {
                viewGroup.removeView(confirmView);
                setStatusBarColor();
                if (fromConfirmAction) {
                    mSubscriptionService.cancelFeature(subscription.getPurchaseToken());
                }
            }
        });
        viewGroup.addView(confirmView);
        confirmView.show();

        int color = ColorUtils.compositeColors(Design.OVERLAY_VIEW_COLOR, Design.TOOLBAR_COLOR);
        setStatusBarColor(color, Design.BOTTOM_SHEET_BACKGROUND_COLOR);
    }

    public void onSubscriptionInfoClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onSubscriptionInfoClick");
        }

        final Intent intent = new Intent(this, PremiumServicesActivity.class);
        intent.putExtra(PremiumServicesActivity.INTENT_INFORMATION_ONLY, true);
        startActivity(intent);
    }

    //
    // Private methods
    //

    private void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        setActivityTheme(getTwinmeApplication());
        setContentView(org.twinlife.device.android.twinme.R.layout.subscription_info_activity);
        setStatusBarColor();
        setToolBar(org.twinlife.device.android.twinme.R.id.subscription_info_activity_tool_bar);
        showToolBar(true);
        showBackButton(true);
        setTitle(getString(org.twinlife.twinme.android.R.string.in_app_subscription_view_subscription_title));

        setBackgroundColor(Design.LIGHT_GREY_BACKGROUND_COLOR);
        applyInsets(org.twinlife.device.android.twinme.R.id.subscription_info_activity_layout, org.twinlife.device.android.twinme.R.id.subscription_info_activity_tool_bar, org.twinlife.device.android.twinme.R.id.subscription_info_activity_list_view, Design.TOOLBAR_COLOR, false);

        mSubscriptionInfoAdapter = new SubscriptionInfoAdapter(this);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, RecyclerView.VERTICAL, false);
        RecyclerView recyclerView = findViewById(org.twinlife.device.android.twinme.R.id.subscription_info_activity_list_view);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(mSubscriptionInfoAdapter);
        recyclerView.setItemAnimator(null);
        recyclerView.setBackgroundColor(Design.LIGHT_GREY_BACKGROUND_COLOR);
    }
}
