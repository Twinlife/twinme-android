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

public class MessageSettingsSpaceAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "MessageSettingsS...";
    private static final boolean DEBUG = false;

    @NonNull
    private final MessageSettingsSpaceActivity mListActivity;

    @NonNull
    private final List<UIMessageSettingsSpaceItem> mItems = new ArrayList<>();

    private static final int TITLE = 0;
    private static final int CHECKBOX = 1;
    private static final int INFO = 2;
    private static final int VALUE = 3;

    @Nullable
    private Space mSpace;

    private final SettingSpaceViewHolder.Observer mSettingSpaceViewHolderObserver;

    private final SettingValueSpaceViewHolder.Observer mSettingValueSpaceViewHolderObserver;

    MessageSettingsSpaceAdapter(@NonNull MessageSettingsSpaceActivity listActivity, SettingSpaceViewHolder.Observer settingSpaceViewHolderObserver, SettingValueSpaceViewHolder.Observer settingValueSpaceViewHolderObserver) {

        mListActivity = listActivity;
        mSettingSpaceViewHolderObserver = settingSpaceViewHolderObserver;
        mSettingValueSpaceViewHolderObserver = settingValueSpaceViewHolderObserver;
        setHasStableIds(false);
        updateItems();
    }

    public void refresh() {
        if (DEBUG) {
            Log.d(LOG_TAG, "refresh");
        }

        updateItems();
    }

    public void setSpace(Space space) {

        mSpace = space;
        updateItems();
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

        UIMessageSettingsSpaceItem item = mItems.get(position);
        switch (item.getType()) {
            case INFO:
            case COPY_INFORMATION:
            case EPHEMERAL_INFORMATION:
                return INFO;

            case COPY_TITLE:
            case EPHEMERAL_TITLE:
                return TITLE;

            case TIMEOUT_EPHEMERAL:
                return VALUE;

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
        UIMessageSettingsSpaceItem item = mItems.get(position);
        UIMessageSettingsSpaceItem.Type itemType = item.getType();

        if (viewType == INFO) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(item.getTitle(), itemType != UIMessageSettingsSpaceItem.Type.INFO);
        } else if (viewType == TITLE) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getTitle(), true);
        } else if (viewType == CHECKBOX) {
            SettingSpaceViewHolder settingsViewHolder = (SettingSpaceViewHolder) viewHolder;

            String spaceSettingProperty = "";
            boolean value = false;

            switch (itemType) {
                case ALLOW_COPY_TEXT:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_ALLOW_COPY_TEXT;
                    value = mSpace != null && mSpace.getSpaceSettings().messageCopyAllowed();
                    break;

                case ALLOW_COPY_FILE:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_ALLOW_COPY_FILE;
                    value = mSpace != null && mSpace.getSpaceSettings().fileCopyAllowed();
                    break;

                case ALLOW_EPHEMERAL:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_ALLOW_EPHEMERAL_MESSAGE;
                    value = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_ALLOW_EPHEMERAL_MESSAGE, false);
                    break;
            }
            settingsViewHolder.onBind(spaceSettingProperty,  item.getTitle(), value, true);
        } else if (viewType == VALUE) {
            SettingValueSpaceViewHolder settingValueViewHolder = (SettingValueSpaceViewHolder) viewHolder;
            boolean allowEphemeral = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_ALLOW_EPHEMERAL_MESSAGE, false);
            long expireTimeout = mSpace != null ? Long.parseLong(mSpace.getSpaceSettings().getString(SpaceSettingProperty.PROPERTY_TIMEOUT_EPHEMERAL_MESSAGE, SpaceSettingProperty.DEFAULT_TIMEOUT_MESSAGE + "")) : SpaceSettingProperty.DEFAULT_TIMEOUT_MESSAGE;
            settingValueViewHolder.onBind(SpaceSettingProperty.PROPERTY_TIMEOUT_EPHEMERAL_MESSAGE, item.getTitle(), expireTimeout, allowEphemeral);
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

        final int viewType = getItemViewType(position);
        return viewType == CHECKBOX || viewType == VALUE;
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
        } else if (viewType == CHECKBOX) {
            convertView = inflater.inflate(R.layout.settings_activity_item_switch, parent, false);
            return new SettingSpaceViewHolder(convertView, mSettingSpaceViewHolderObserver);
        } else {
            convertView = inflater.inflate(R.layout.setting_activity_item_value, parent, false);
            return new SettingValueSpaceViewHolder(convertView, mSettingValueSpaceViewHolderObserver);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }
    }

    private void updateItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateItems");
        }

        mItems.clear();
        mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.INFO,
                mListActivity.getString(R.string.settings_space_view_default_value_message)));
        mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.COPY_TITLE,
                mListActivity.getString(R.string.settings_view_permissions_title)));
        mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.COPY_INFORMATION,
                mListActivity.getString(R.string.settings_view_allow_copy_category_title)));
        mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.ALLOW_COPY_TEXT,
                mListActivity.getString(R.string.settings_view_allow_copy_text_title)));
        mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.ALLOW_COPY_FILE,
                mListActivity.getString(R.string.settings_view_allow_copy_file_title)));
        mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.EPHEMERAL_TITLE,
                mListActivity.getString(R.string.settings_view_ephemeral_section_title)));
        mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.EPHEMERAL_INFORMATION,
                mListActivity.getString(R.string.settings_view_ephemeral_message)));
        mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.ALLOW_EPHEMERAL,
                mListActivity.getString(R.string.settings_view_ephemeral_title)));

        if (mListActivity.isAllowEphemeral()) {
            mItems.add(new UIMessageSettingsSpaceItem(UIMessageSettingsSpaceItem.Type.TIMEOUT_EPHEMERAL,
                    mListActivity.getString(R.string.application_timeout)));
        }

        notifyItemRangeChanged(0, mItems.size());
    }
}
