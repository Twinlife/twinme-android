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
import org.twinlife.twinme.ui.mainActivity.UISideMenuItem;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.ui.settingsActivity.SettingSectionViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class SettingsSpaceAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "SettingsSpaceAdapter";
    private static final boolean DEBUG = false;

    public interface OnSettingsSpaceClickListener {

        void onSettingsAppearanceClick();

        void onSettingsMessageClick();

        void onSettingsNotificationClick();
    }

    @NonNull
    private final SettingsSpaceActivity mListActivity;

    @NonNull
    private final List<UISettingSpaceItem> mItems = new ArrayList<>();

    private static final int TITLE = 0;
    private static final int CHECKBOX = 1;
    private static final int INFO = 2;
    private static final int SUBSECTION = 3;

    @Nullable
    private Space mSpace;

    private final OnSettingsSpaceClickListener mOnSettingsSpaceClickListener;

    private final SettingSpaceViewHolder.Observer mSettingSpaceViewHolderObserver;

    public SettingsSpaceAdapter(@NonNull SettingsSpaceActivity listActivity, OnSettingsSpaceClickListener onSettingsSpaceClickListener, SettingSpaceViewHolder.Observer settingSpaceViewHolderObserver) {

        mListActivity = listActivity;
        mOnSettingsSpaceClickListener = onSettingsSpaceClickListener;
        mSettingSpaceViewHolderObserver = settingSpaceViewHolderObserver;
        setHasStableIds(true);
        updateItems();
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

        UISettingSpaceItem item = mItems.get(position);
        switch (item.getType()) {
            case INFO:
                return INFO;

            case SECTION:
                return TITLE;

            case APPEARANCE_SETTINGS:
            case MESSAGE_SETTINGS:
            case NOTIFICATION_SETTINGS:
                return SUBSECTION;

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
        UISettingSpaceItem item = mItems.get(position);
        UISettingSpaceItem.Type itemType = item.getType();

        if (viewType == INFO) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(item.getTitle(), false);
        } else if (viewType == TITLE) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getTitle(), true);
        } else if (viewType == SUBSECTION) {
            SettingSectionViewHolder settingSectionViewHolder = (SettingSectionViewHolder) viewHolder;
            boolean value = false;
            if (itemType == UISettingSpaceItem.Type.MESSAGE_SETTINGS) {
                settingSectionViewHolder.itemView.setOnClickListener(view -> mOnSettingsSpaceClickListener.onSettingsMessageClick());
                value = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_DEFAULT_MESSAGE_SETTINGS, true);
            } else if (itemType == UISettingSpaceItem.Type.APPEARANCE_SETTINGS) {
                settingSectionViewHolder.itemView.setOnClickListener(view -> mOnSettingsSpaceClickListener.onSettingsAppearanceClick());
                value = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_DEFAULT_APPEARANCE_SETTINGS, true);
            } else if (itemType == UISettingSpaceItem.Type.NOTIFICATION_SETTINGS) {
                settingSectionViewHolder.itemView.setOnClickListener(view -> mOnSettingsSpaceClickListener.onSettingsNotificationClick());
                value = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_DEFAULT_NOTIFICATION_SETTINGS, true);
            }
            settingSectionViewHolder.onBind(item.getTitle(), !value);
        } else if (viewType == CHECKBOX) {
            SettingSpaceViewHolder settingsViewHolder = (SettingSpaceViewHolder) viewHolder;

            String spaceSettingProperty = null;
            boolean value = false;

            switch (itemType) {
                case APPEARANCE_DEFAULT:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_DEFAULT_APPEARANCE_SETTINGS;
                    value = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_DEFAULT_APPEARANCE_SETTINGS, true);
                    break;

                case MESSAGE_DEFAULT:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_DEFAULT_MESSAGE_SETTINGS;
                    value = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_DEFAULT_MESSAGE_SETTINGS, true);
                    break;

                case NOTIFICATION_DEFAULT:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_DEFAULT_NOTIFICATION_SETTINGS;
                    value = mSpace != null && mSpace.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_DEFAULT_NOTIFICATION_SETTINGS, true);
                    break;

                case PERMISSION_SHARE_SPACE_CARD:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_PERMISSION_SHARE_SPACE_CARD;
                    value = mSpace != null && mSpace.hasPermission(Space.Permission.SHARE_SPACE_CARD);
                    break;

                case PERMISSION_CREATE_CONTACT:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_PERMISSION_CREATE_CONTACT;
                    value = mSpace != null && mSpace.hasPermission(Space.Permission.CREATE_CONTACT);
                    break;

                case PERMISSION_MOVE_CONTACT:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_PERMISSION_MOVE_CONTACT;
                    value = mSpace != null && mSpace.hasPermission(Space.Permission.MOVE_CONTACT);
                    break;

                case PERMISSION_CREATE_GROUP:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_PERMISSION_CREATE_GROUP;
                    value = mSpace != null && mSpace.hasPermission(Space.Permission.CREATE_GROUP);
                    break;

                case PERMISSION_MOVE_GROUP:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_PERMISSION_MOVE_GROUP;
                    value = mSpace != null && mSpace.hasPermission(Space.Permission.MOVE_GROUP);
                    break;

                case PERMISSION_UPDATE_IDENTITY:
                    spaceSettingProperty = SpaceSettingProperty.PROPERTY_PERMISSION_UPDATE_IDENTITY;
                    value = mSpace != null && mSpace.hasPermission(Space.Permission.UPDATE_IDENTITY);
                    break;

                default:
                    break;
            }

            settingsViewHolder.onBind(spaceSettingProperty, item.getTitle(), value, true);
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
        return viewType == CHECKBOX || viewType == SUBSECTION;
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
        } else if (viewType == SUBSECTION) {
            convertView = inflater.inflate(R.layout.settings_activity_item_section, parent, false);
            return new SettingSectionViewHolder(convertView);
        } else {
            convertView = inflater.inflate(R.layout.space_appearance_activity_appearance_color_item, parent, false);
            return new AppearanceColorViewHolder(convertView);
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
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.INFO, mListActivity.getString(R.string.settings_space_view_header_message)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.SECTION, mListActivity.getString(R.string.personalization_view_customization)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.APPEARANCE_DEFAULT, mListActivity.getString(R.string.navigation_view_application_settings)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.APPEARANCE_SETTINGS, mListActivity.getString(R.string.settings_space_view_default_value_title)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.SECTION, mListActivity.getString(R.string.conversations_view_title)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.MESSAGE_DEFAULT, mListActivity.getString(R.string.navigation_view_application_settings)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.MESSAGE_SETTINGS, mListActivity.getString(R.string.settings_space_view_default_value_title)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.SECTION, mListActivity.getString(R.string.notifications_view_title)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.NOTIFICATION_DEFAULT, mListActivity.getString(R.string.navigation_view_application_settings)));
        mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.NOTIFICATION_SETTINGS, mListActivity.getString(R.string.settings_space_view_default_value_title)));

        // next permissions are not displayed for now, only for old space managed
        final boolean displaySpacePermissions = false;
        if (displaySpacePermissions) {
            mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.SECTION, mListActivity.getString(R.string.settings_view_permissions_title)));
            mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.PERMISSION_SHARE_SPACE_CARD, mListActivity.getString(R.string.settings_space_view_permission_share_space_card)));
            mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.PERMISSION_CREATE_CONTACT, mListActivity.getString(R.string.settings_space_view_permission_create_contact)));
            mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.PERMISSION_MOVE_CONTACT, mListActivity.getString(R.string.settings_space_view_permission_move_contact)));
            mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.PERMISSION_CREATE_GROUP, mListActivity.getString(R.string.settings_space_view_permission_create_group)));
            mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.PERMISSION_MOVE_GROUP, mListActivity.getString(R.string.settings_space_view_permission_move_group)));
            mItems.add(new UISettingSpaceItem(UISettingSpaceItem.Type.PERMISSION_UPDATE_IDENTITY, mListActivity.getString(R.string.settings_space_view_permission_update_identity)));
        }
    }
}
