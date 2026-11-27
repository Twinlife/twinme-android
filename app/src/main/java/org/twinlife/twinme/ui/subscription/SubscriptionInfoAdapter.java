/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.subscription;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinlife.AccountService;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.viewHolders.SeparatorViewHolder;
import org.twinlife.twinme.ui.viewHolders.SettingIconViewHolder;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;

import java.util.ArrayList;
import java.util.List;

public class SubscriptionInfoAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final String LOG_TAG = "SubscriptionInfoAdapter";
    private static final boolean DEBUG = false;

    private static final int HEADER = 0;
    private static final int INFO = 1;
    private static final int MANAGE = 2;
    private static final int FOOTER = 3;
    private static final int WARNING = 4;
    private static final int EXTERN = 5;

    @NonNull
    private final SubscriptionInfoActivity mActivity;
    @NonNull
    private final List<UISubscriptionInfoItem> mItems = new ArrayList<>();

    public SubscriptionInfoAdapter(@NonNull final SubscriptionInfoActivity activity) {

        mActivity = activity;
        setHasStableIds(false);
    }

    public void updateItems(@NonNull final AccountService.Subscription subscription) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateItems: subscription=" + subscription);
        }

        mItems.clear();
        mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.SEPARATOR, -1));
        mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.HEADER, -1));
        mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.SEPARATOR, -1));
        mItems.add(new UISubscriptionInfoItem(subscription.getMerchant()));
        mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.SUBSCRIPTION_DATE,
                subscription.getValidationDate()));
        mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.EXPIRATION_DATE,
                subscription.getExpirationDate()));

        if (subscription.getMerchant() == AccountService.MerchantIdentification.MERCHANT_GOOGLE ||
                subscription.getMerchant() == AccountService.MerchantIdentification.MERCHANT_HUAWEI) {
            mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.AUTOMATIC_RENEWAL, -1));
            mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.SEPARATOR, -1));
            mItems.add(new UISubscriptionInfoItem( UISubscriptionInfoItem.SubscriptionInfoItemType.MANAGE, -1));
        } else if (subscription.getMerchant() == AccountService.MerchantIdentification.MERCHANT_APPLE) {
            mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.STORE_WARNING, -1));
        } else if (subscription.getMerchant() == AccountService.MerchantIdentification.MERCHANT_EXTERNAL) {
            if (subscription.getStatus() != AccountService.SubscriptionStatus.CANCELED) {
                mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.SEPARATOR, -1));
                mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.CANCEL, -1));
            }

            mItems.add(new UISubscriptionInfoItem(UISubscriptionInfoItem.SubscriptionInfoItemType.SEPARATOR, -1));
            mItems.add(new UISubscriptionInfoItem( UISubscriptionInfoItem.SubscriptionInfoItemType.EXTERN, -1));
        }

        notifyItemRangeChanged(0, mItems.size());
    }

    @Override
    public int getItemCount() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemCount");
        }

        return mItems.size();
    }

    @Override
    public int getItemViewType(final int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: position=" + position);
        }

        UISubscriptionInfoItem item = mItems.get(position);
        switch (item.getType()) {
            case SUBSCRIPTION_DATE:
            case EXPIRATION_DATE:
            case AUTOMATIC_RENEWAL:
            case ORIGIN:
                return INFO;

            case STORE_WARNING:
                return WARNING;

            case EXTERN:
                return EXTERN;

            case MANAGE:
            case CANCEL:
                return MANAGE;

            case SEPARATOR:
                return FOOTER;

            default:
                return HEADER;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: viewType=" + viewType);
        }

        final LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        final View view;
        if (viewType == HEADER) {
            view = inflater.inflate(org.twinlife.device.android.twinme.R.layout.subscription_header_item, parent, false);
            return new SubscriptionHeaderViewHolder(view, v -> mActivity.onSubscriptionInfoClick());
        } else if (viewType == FOOTER) {
            view = inflater.inflate(org.twinlife.twinme.android.R.layout.separator_item, parent, false);
            return new SeparatorViewHolder(view, true);
        } else if (viewType == INFO) {
            view = inflater.inflate(org.twinlife.device.android.twinme.R.layout.subscription_info_item, parent, false);
            return new SubscriptionInfoViewHolder(view);
        } else if (viewType == WARNING) {
            view = inflater.inflate(org.twinlife.device.android.twinme.R.layout.settings_room_activity_information_item, parent, false);
            return new InformationViewHolder(view);
        } else if (viewType == EXTERN) {
            view = inflater.inflate(org.twinlife.device.android.twinme.R.layout.subscription_extern_item, parent, false);
            return new SubscriptionExternViewHolder(view);
        } else {
            view = inflater.inflate(org.twinlife.twinme.android.R.layout.setting_icon_item, parent, false);
            return new SettingIconViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull final RecyclerView.ViewHolder viewHolder, final int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: position=" + position);
        }

        final int viewType = getItemViewType(position);
        final UISubscriptionInfoItem item = mItems.get(position);

        if (viewType == HEADER && viewHolder instanceof SubscriptionHeaderViewHolder) {
            SubscriptionHeaderViewHolder subscriptionHeaderViewHolder = (SubscriptionHeaderViewHolder) viewHolder;
            subscriptionHeaderViewHolder.onBind(mActivity.getString(R.string.in_app_subscription_view_title), mActivity.getSubscriptionPlanAmount());
        } else if (viewType == INFO && viewHolder instanceof SubscriptionInfoViewHolder) {
            SubscriptionInfoViewHolder subscriptionInfoViewHolder = (SubscriptionInfoViewHolder) viewHolder;
            subscriptionInfoViewHolder.onBind(item);
        } else if (viewType == MANAGE && viewHolder instanceof SettingIconViewHolder) {
            SettingIconViewHolder settingIconViewHolder = (SettingIconViewHolder) viewHolder;
            settingIconViewHolder.onBind(item.getTitle(mActivity), Design.FONT_COLOR_DEFAULT, item.getIconResource(), item.getIconColor(), false);
            settingIconViewHolder.itemView.setOnClickListener(view -> {
                if (item.getType() == UISubscriptionInfoItem.SubscriptionInfoItemType.CANCEL) {
                    mActivity.onCancelSubscriptionClick();
                } else {
                    mActivity.onManageSubscriptionClick();
                }
            });
        } else if (viewType == WARNING && viewHolder instanceof InformationViewHolder) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(mActivity.getString(org.twinlife.twinme.android.R.string.subscription_view_origin_warning_part_1)
                    + "\n\n" + mActivity.getString(org.twinlife.twinme.android.R.string.subscription_view_origin_warning_part_2), false);
        } else if (viewType == EXTERN && viewHolder instanceof SubscriptionExternViewHolder) {
            SubscriptionExternViewHolder externViewHolder = (SubscriptionExternViewHolder) viewHolder;
            externViewHolder.onBind(mActivity.getSubscriptionImage());
        }

        if (viewHolder instanceof AbstractViewHolder) {
            final AbstractViewHolder containerHolder = (AbstractViewHolder) viewHolder;
            final boolean hasPrevious = position > 0 && isContainerItem(position - 1);
            final boolean hasNext = position + 1 < mItems.size() && isContainerItem(position + 1);
            containerHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, hasPrevious, hasNext);
        }
    }

    private boolean isContainerItem(final int position) {

        final int viewType = getItemViewType(position);
        return viewType != WARNING && viewType != FOOTER;
    }
}
