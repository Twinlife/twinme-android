/*
 *  Copyright (c) 2022-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.spaces;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.models.Space;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class NotificationSpaceAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "NotificationSpaceA...";
    private static final boolean DEBUG = false;

    @NonNull
    private final NotificationSpaceActivity mListActivity;

    @NonNull
    private final List<UINotificationSpaceItem> mItems = new ArrayList<>();

    private static final int TITLE = 0;
    private static final int CHECKBOX = 1;
    private static final int INFO = 2;

    @Nullable
    private Space mSpace;

    private final SettingSpaceViewHolder.Observer mSettingSpaceViewHolderObserver;

    public NotificationSpaceAdapter(@NonNull NotificationSpaceActivity listActivity, SettingSpaceViewHolder.Observer settingSpaceViewHolderObserver) {

        mListActivity = listActivity;
        mSettingSpaceViewHolderObserver = settingSpaceViewHolderObserver;
        setHasStableIds(true);
        updateItems();
    }

    private void updateItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateItems");
        }

        mItems.clear();
        mItems.add(new UINotificationSpaceItem(UINotificationSpaceItem.Type.INFO,
                mListActivity.getString(R.string.settings_space_view_header_message)));
        mItems.add(new UINotificationSpaceItem(UINotificationSpaceItem.Type.NOTIFICATION_TITLE,
                mListActivity.getString(R.string.notifications_view_title)));
        mItems.add(new UINotificationSpaceItem(UINotificationSpaceItem.Type.ALLOW_NOTIFICATIONS,
                mListActivity.getString(R.string.settings_space_view_allow_notifications)));
        mItems.add(new UINotificationSpaceItem(UINotificationSpaceItem.Type.ALLOW_NOTIFICATIONS_INFO,
                mListActivity.getString(R.string.settings_space_view_allow_notifications_message)));
    }

    public void setSpace(Space space) {

        mSpace = space;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemCount");
        }

        return mItems.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: " + position);
        }

        UINotificationSpaceItem item = mItems.get(position);
        switch (item.getType()) {
            case INFO:
            case ALLOW_NOTIFICATIONS_INFO:
                return INFO;

            case NOTIFICATION_TITLE:
                return TITLE;

            case ALLOW_NOTIFICATIONS:
            default:
                return CHECKBOX;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        int viewType = getItemViewType(position);
        UINotificationSpaceItem item = mItems.get(position);
        if (viewType == INFO) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(item.getTitle(), item.getType() == UINotificationSpaceItem.Type.ALLOW_NOTIFICATIONS_INFO);
        } else if (viewType == TITLE) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getTitle(), false);
        } else if (viewType == CHECKBOX) {
            SettingSpaceViewHolder settingsViewHolder = (SettingSpaceViewHolder) viewHolder;
            String spaceSettingProperty = SpaceSettingProperty.PROPERTY_DISPLAY_NOTIFICATIONS;
            boolean value = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_DISPLAY_NOTIFICATIONS, true);
            settingsViewHolder.onBind(spaceSettingProperty,  item.getTitle(), value, true);
        }

        if (viewHolder instanceof AbstractViewHolder) {
            final AbstractViewHolder containerHolder = (AbstractViewHolder) viewHolder;
            final boolean hasPrevious = position > 0 && isContainerItem(position - 1);
            final boolean hasNext = position + 1 < mItems.size() && isContainerItem(position + 1);
            containerHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, hasPrevious, hasNext);
        }
    }

    private boolean isContainerItem(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "isContainerItem: position=" + position);
        }

        return getItemViewType(position) == CHECKBOX;
    }

    @Override
    @NonNull
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mListActivity.getLayoutInflater();
        View convertView;

        if (viewType == INFO) {
            convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
            return new InformationViewHolder(convertView);
        } else if (viewType == TITLE) {
            convertView = inflater.inflate(R.layout.section_title_item, parent, false);
            return new SectionTitleViewHolder(convertView);
        } else {
            convertView = inflater.inflate(R.layout.settings_activity_item_switch, parent, false);
            return new SettingSpaceViewHolder(convertView, mSettingSpaceViewHolderObserver);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }
    }
}
