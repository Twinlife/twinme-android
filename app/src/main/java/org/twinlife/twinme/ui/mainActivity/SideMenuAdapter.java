/*
 *  Copyright (c) 2020-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.mainActivity;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.TwinmeApplication;
import org.twinlife.twinme.ui.spaces.UISpace;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class SideMenuAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "SideMenuAdapter";
    private static final boolean DEBUG = false;

    public static final int HEADER = 0;
    public static final int SECTION = 1;
    public static final int SUBSECTION = 2;
    public static final int SUBSCRIBE = 3;
    public static final int WALLET = 4;

    @NonNull
    private final MainActivity mActivity;
    private final List<UISideMenuItem> mItems = new ArrayList<>();
    private final OnMenuClickListener mOnMenuClickListener;
    private final boolean mIsFeatureSubscribed;

    private UISpace mUISpace;

    public interface OnMenuClickListener {

        void onMenuClick(UISideMenuItem menuItem);

        void onBadgeClick(UISideMenuItem menuItem);
    }

    SideMenuAdapter(@NonNull final MainActivity activity, @NonNull final OnMenuClickListener onMenuClickListener) {
        if (DEBUG) {
            Log.d(LOG_TAG, "SideMenuListAdapter");
        }

        mActivity = activity;
        mIsFeatureSubscribed = mActivity.isFeatureSubscribed(TwinmeApplication.Feature.GROUP_CALL);
        mOnMenuClickListener = onMenuClickListener;
        setHasStableIds(false);
        loadItems();
    }

    @Override
    public int getItemCount() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemCount");
        }

        return mItems.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: viewType=" + viewType);
        }

        final View view;
        if (viewType == HEADER) {
            view = mActivity.getLayoutInflater().inflate(R.layout.default_profile_item, parent, false);
            return new DefaultProfileViewHolder(view, mActivity);
        } else if (viewType == SECTION) {
            view = mActivity.getLayoutInflater().inflate(R.layout.section_title_item, parent, false);
            return new SectionTitleViewHolder(view);
        } else if (viewType == SUBSCRIBE) {
            view = mActivity.getLayoutInflater().inflate(R.layout.subscribe_item, parent, false);
            return new SubscribeViewHolder(view);
        } else {
            view = mActivity.getLayoutInflater().inflate(R.layout.side_menu_item, parent, false);
            return new SideMenuViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: position=" + position);
        }

        int viewType = getItemViewType(position);
        final UISideMenuItem menuItem = mItems.get(position);

        if (viewType == SECTION && viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(menuItem.getTitle(), true);
        } else if (viewType == SUBSECTION && viewHolder instanceof SideMenuViewHolder) {
            SideMenuViewHolder sideMenuViewHolder = (SideMenuViewHolder) viewHolder;
            sideMenuViewHolder.onBind(menuItem, mActivity, mOnMenuClickListener);
        } else if (viewType == HEADER && viewHolder instanceof DefaultProfileViewHolder) {
            DefaultProfileViewHolder defaultProfileViewHolder = (DefaultProfileViewHolder) viewHolder;
            defaultProfileViewHolder.onBind(mUISpace);
        } else if (viewType == SUBSCRIBE && viewHolder instanceof SubscribeViewHolder) {
            SubscribeViewHolder subscribeViewHolder = (SubscribeViewHolder) viewHolder;
            subscribeViewHolder.onBind(menuItem, mActivity.isFeatureSubscribed(TwinmeApplication.Feature.GROUP_CALL), mOnMenuClickListener);
            final boolean hasPrevious = position > 0 && isContainerItem(position - 1);
            final boolean hasNext = position + 1 < mItems.size() && isContainerItem(position + 1);
            subscribeViewHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, hasPrevious, hasNext);
        }

        if (viewHolder instanceof AbstractViewHolder) {
            final AbstractViewHolder containerHolder = (AbstractViewHolder) viewHolder;
            final boolean hasPrevious = position > 0 && isContainerItem(position - 1);
            final boolean hasNext = position + 1 < mItems.size() && isContainerItem(position + 1);
            containerHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.FULL_WIDTH, hasPrevious, hasNext);
        }
    }

    private boolean isContainerItem(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "isContainerItem: position=" + position);
        }

        final int viewType = getItemViewType(position);
        return viewType == SUBSECTION || viewType == SUBSCRIBE || viewType == HEADER || viewType == WALLET;
    }

    @Override
    public int getItemViewType(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: position=" + position);
        }

        final UISideMenuItem menuItem = mItems.get(position);
        switch (menuItem.getAction()) {
            case PROFILE:
                return HEADER;

            case SECTION:
                return SECTION;

            case SUBSCRIBE:
                return SUBSCRIBE;

            default:
                return SUBSECTION;
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

        if (viewHolder instanceof DefaultProfileViewHolder) {
            ((DefaultProfileViewHolder) viewHolder).onViewRecycled();
        } else if (viewHolder instanceof SideMenuViewHolder) {
            ((SideMenuViewHolder) viewHolder).onViewRecycled();
        }

        super.onViewRecycled(viewHolder);
    }

    public void setUISpace(UISpace uiSpace) {

        mUISpace = uiSpace;
        loadItems();
    }

    public boolean isFeatureSubscribed() {

        return mIsFeatureSubscribed;
    }

    private void loadItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "loadItems");
        }

        mItems.clear();

        if (mUISpace != null && mUISpace.getSpace().getProfile() != null) {
            mItems.add(new UISideMenuItem(mActivity.getString(R.string.application_profile), UISideMenuItem.MenuItemAction.PROFILE));
            mItems.add(new UISideMenuItem(mActivity.getString(R.string.main_view_add_contact), UISideMenuItem.MenuItemAction.ADD_CONTACT));
        } else {
            mItems.add(new UISideMenuItem(mActivity.getString(R.string.profile_view_add_profile), UISideMenuItem.MenuItemAction.ADD_CONTACT));
        }

        mItems.add(new UISideMenuItem(mActivity.getString(R.string.navigation_view_application_settings), UISideMenuItem.MenuItemAction.SECTION));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.application_appearance), UISideMenuItem.MenuItemAction.PERSONALIZATION));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.conversations_view_title), UISideMenuItem.MenuItemAction.MESSAGE_SETTINGS));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.notifications_view_title), UISideMenuItem.MenuItemAction.NOTIFICATIONS_SETTINGS));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.settings_view_sounds_and_effects_title), UISideMenuItem.MenuItemAction.SOUND_SETTINGS));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.privacy_view_title), UISideMenuItem.MenuItemAction.PRIVACY));

        mItems.add(new UISideMenuItem(mActivity.getString(R.string.settings_advanced_view_title), UISideMenuItem.MenuItemAction.SETTINGS_ADVANCED));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.navigation_view_support), UISideMenuItem.MenuItemAction.SECTION));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.navigation_view_subscribe), UISideMenuItem.MenuItemAction.SUBSCRIBE));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.navigation_view_help), UISideMenuItem.MenuItemAction.HELP));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.account_view_title), UISideMenuItem.MenuItemAction.ACCOUNT));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.diagnostics_view_title), UISideMenuItem.MenuItemAction.DIAGNOSTICS));
        mItems.add(new UISideMenuItem(mActivity.getString(R.string.navigation_view_about_twinme), UISideMenuItem.MenuItemAction.ABOUT_TWINME));

        notifyDataSetChanged();
    }
}
