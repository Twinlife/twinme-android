/*
 *  Copyright (c) 2024-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.groups;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.viewHolders.SeparatorViewHolder;

import java.util.ArrayList;
import java.util.List;

public class SettingsGroupAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "SettingsGroupAdapter";
    private static final boolean DEBUG = false;

    @NonNull
    private final SettingsGroupActivity mActivity;
    @NonNull
    private final List<UISettingGroupItem> mItems = new ArrayList<>();

    private static final int SWITCH = 1;
    private static final int SEPARATOR = 2;
    private static final int INFO = 3;
    private static final int HEADER = 4;


    public SettingsGroupAdapter(@NonNull final SettingsGroupActivity activity) {

        mActivity = activity;
        setHasStableIds(true);
        loadItems();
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

        UISettingGroupItem item = mItems.get(position);
        switch (item.getType()) {
            case SEPARATOR:
                return SEPARATOR;

            case HEADER:
                return HEADER;

            case INFO:
                return INFO;

            default:
                return SWITCH;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        final UISettingGroupItem item = mItems.get(position);
        final int viewType = getItemViewType(position);

        if (viewType == SWITCH && viewHolder instanceof SettingsGroupViewHolder) {
            SettingsGroupViewHolder settingsGroupViewHolder = (SettingsGroupViewHolder) viewHolder;

            final int switchTag;
            final boolean isSelected;
            switch (item.getType()) {
                case ALLOW_INVITATION:
                    switchTag = SettingsGroupActivity.ALLOW_INVITATION_SWITCH;
                    isSelected = mActivity.allowInvitation();
                    break;

                case ALLOW_MESSAGE:
                    switchTag = SettingsGroupActivity.ALLOW_MESSAGE_SWITCH;
                    isSelected = mActivity.allowMessage();
                    break;

                case INVITE_MEMBER_AS_CONTACT:
                    switchTag = SettingsGroupActivity.ALLOW_INVITE_MEMBER_AS_CONTACT_SWITCH;
                    isSelected = mActivity.allowInviteMemberAsContact();
                    break;

                default:
                    return;
            }

            settingsGroupViewHolder.onBind(item.getText(), switchTag, isSelected);
            settingsGroupViewHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR,
                    AbstractViewHolder.DisplayMode.INSET, false, false);
        } else if (viewType == INFO && viewHolder instanceof InformationViewHolder) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(item.getText(), false);
        }
    }

    private void loadItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "loadItems");
        }

        mItems.clear();
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.HEADER, ""));
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.ALLOW_INVITATION,
                mActivity.getString(R.string.create_group_view_member_allow_invitation_title)));
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.INFO,
                mActivity.getString(R.string.create_group_view_member_allow_invitation_message)));
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.SEPARATOR, ""));
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.ALLOW_MESSAGE,
                mActivity.getString(R.string.create_group_view_member_allow_post_title)));
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.INFO,
                mActivity.getString(R.string.create_group_view_member_allow_post_message)));
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.SEPARATOR, ""));
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.INVITE_MEMBER_AS_CONTACT,
                mActivity.getString(R.string.create_group_view_member_allow_invite_member_as_contact_title)));
        mItems.add(new UISettingGroupItem(UISettingGroupItem.Type.INFO,
                mActivity.getString(R.string.create_group_view_member_allow_invite_member_as_contact_message)));
    }

    @Override
    @NonNull
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mActivity.getLayoutInflater();
        View convertView;

        if (viewType == SEPARATOR || viewType == HEADER) {
            convertView = inflater.inflate(org.twinlife.twinme.android.R.layout.separator_item, parent, false);
            return new SeparatorViewHolder(convertView, viewType == SEPARATOR);
        } else if (viewType == INFO) {
            convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
            return new InformationViewHolder(convertView);
        } else {
            convertView = inflater.inflate(R.layout.settings_group_activity_item, parent, false);
            return new SettingsGroupViewHolder(convertView, mActivity);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }
    }
}
