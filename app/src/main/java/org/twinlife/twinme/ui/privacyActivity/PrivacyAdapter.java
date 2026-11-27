/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 *   Stephane Carrez (Stephane.Carrez@twin.life)
 */

package org.twinlife.twinme.ui.privacyActivity;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.ui.Settings;
import org.twinlife.twinlife.ShareInvitationMode;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.conversationActivity.SelectValueViewHolder;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.ui.settingsActivity.SettingSwitchViewHolder;
import org.twinlife.twinme.ui.settingsActivity.SettingValueViewHolder;
import org.twinlife.twinme.ui.settingsActivity.UISetting;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class PrivacyAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "PrivacyAdapter";
    private static final boolean DEBUG = false;

    @NonNull
    private final PrivacyActivity mPrivacyActivity;

    private final List<UIPrivacyItem> mPrivacyItems =  new ArrayList<>();

    private static final int TITLE = 0;
    private static final int CHECKBOX = 1;
    private static final int VALUE = 2;
    private static final int INFO = 3;
    private static final int TIMEOUT = 4;

    PrivacyAdapter(@NonNull PrivacyActivity listActivity) {

        mPrivacyActivity = listActivity;
        setHasStableIds(false);
        loadItems();
    }

    public void updateTimeout() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateTimeout");
        }

        for (UIPrivacyItem item : mPrivacyItems) {
            if (item.getType() == UIPrivacyItem.PrivacyItemType.LOCKSCREEN_TIMEOUT) {
                notifyItemChanged(mPrivacyItems.indexOf(item));
                break;
            }
        }
    }

    public void updateSettings() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateSettings");
        }

        loadItems();
        notifyItemChanged(0, mPrivacyItems.size());
    }

    public void updateShareInvitationMode() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateShareInvitationMode");
        }

        for (UIPrivacyItem item : mPrivacyItems) {
            if (item.getType() == UIPrivacyItem.PrivacyItemType.SHARE_INVITATION_MODE) {
                notifyItemChanged(mPrivacyItems.indexOf(item));
            }
        }
    }

    @Override
    public int getItemCount() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemCount");
        }

        return mPrivacyItems.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: " + position);
        }

        UIPrivacyItem item = mPrivacyItems.get(position);
        switch (item.getType()) {
            case SECTION:
                return TITLE;

            case ALLOW_SCREENSHOT:
            case LOCKSCREEN_ENABLE:
                return CHECKBOX;

            case LOCKSCREEN_TIMEOUT:
                return TIMEOUT;

            case SHARE_INVITATION_MODE:
                return VALUE;

            default:
                return INFO;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        int viewType = getItemViewType(position);
        UIPrivacyItem item = mPrivacyItems.get(position);

        if (viewType == INFO && viewHolder instanceof InformationViewHolder) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(item.getText(), false);
        } else if (viewType == TITLE && viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getText(), true);
        } else if (viewType == CHECKBOX && viewHolder instanceof SettingSwitchViewHolder) {
            SettingSwitchViewHolder settingsViewHolder = (SettingSwitchViewHolder) viewHolder;
            UISetting<Boolean> uiSetting = null;
            if (item.getType() == UIPrivacyItem.PrivacyItemType.LOCKSCREEN_ENABLE) {
                uiSetting = new UISetting<>(UISetting.TypeSetting.CHECKBOX, item.getText(), Settings.privacyActivityScreenLock);
            } else if (item.getType() == UIPrivacyItem.PrivacyItemType.ALLOW_SCREENSHOT) {
                uiSetting = new UISetting<>(UISetting.TypeSetting.CHECKBOX, item.getText(), Settings.privacyHideLastScreen);
            }

            if (uiSetting != null) {
                if (!mPrivacyActivity.isDeviceSecure()) {
                    settingsViewHolder.itemView.setOnClickListener(v -> mPrivacyActivity.onDeviceSecureMessage());
                    settingsViewHolder.onBind(uiSetting, uiSetting.getBoolean(), false, null);
                } else {
                    UISetting<Boolean> finalUiSetting = uiSetting;
                    CompoundButton.OnCheckedChangeListener onCheckedChangeListener = (buttonView, isChecked) -> mPrivacyActivity.onSettingChangeValue(finalUiSetting, isChecked);
                    settingsViewHolder.onBind(uiSetting, uiSetting.getBoolean(), true, onCheckedChangeListener);
                }
            }
        } else if (viewType == TIMEOUT  && viewHolder instanceof SettingValueViewHolder) {
            SettingValueViewHolder settingValueViewHolder = (SettingValueViewHolder) viewHolder;
            Runnable runnable = () -> mPrivacyActivity.onSettingClick(Settings.privacyScreenLockTimeout);
            settingValueViewHolder.onBind(item.getText(), mPrivacyActivity.getTwinmeApplication().screenLockTimeout(), true, Settings.privacyScreenLockTimeout, runnable);
        } else if (viewType == VALUE  && viewHolder instanceof SelectValueViewHolder) {
            SelectValueViewHolder selectValueViewHolder = (SelectValueViewHolder) viewHolder;
            selectValueViewHolder.itemView.setOnClickListener(v -> mPrivacyActivity.onSelectShareInvitationModeClick());

            final ShareInvitationMode shareInvitationMode = mPrivacyActivity.getTwinmeApplication().getShareInvitationMode();
            String value = "";
            if (shareInvitationMode == ShareInvitationMode.NEVER) {
                value = mPrivacyActivity.getString(R.string.contact_capabilities_view_camera_control_never);
            } else if (shareInvitationMode == ShareInvitationMode.ASK) {
                value = mPrivacyActivity.getString(R.string.privacy_view_share_invitation_ask);
            } else if (shareInvitationMode == ShareInvitationMode.AUTOMATIC) {
                value = mPrivacyActivity.getString(R.string.contact_capabilities_view_camera_control_allow);
            }

            selectValueViewHolder.onBind(item.getText(), value, false, Design.BOTTOM_SHEET_BACKGROUND_COLOR);
        }

        if (viewHolder instanceof AbstractViewHolder) {
            final AbstractViewHolder containerHolder = (AbstractViewHolder) viewHolder;
            final boolean hasPrevious = position > 0 && isContainerItem(position - 1);
            final boolean hasNext = position + 1 < mPrivacyItems.size() && isContainerItem(position + 1);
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

        LayoutInflater inflater = mPrivacyActivity.getLayoutInflater();
        View convertView;

        if (viewType == INFO) {
            convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
            return new InformationViewHolder(convertView);
        } else if (viewType == TITLE) {
            convertView = inflater.inflate(R.layout.section_title_item, parent, false);
            return new SectionTitleViewHolder(convertView);
        } else if (viewType == CHECKBOX) {
            convertView = inflater.inflate(R.layout.settings_activity_item_switch, parent, false);
            return new SettingSwitchViewHolder(convertView);
        } else if (viewType == TIMEOUT) {
            convertView = inflater.inflate(R.layout.settings_activity_item_value, parent, false);
            return new SettingValueViewHolder(convertView);
        } else {
            convertView = inflater.inflate(R.layout.select_value_item, parent, false);
            return new SelectValueViewHolder(convertView);
        }
    }

    private void loadItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "loadItems");
        }

        mPrivacyItems.clear();

        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.SECTION, mPrivacyActivity.getString(R.string.settings_advanced_view_security_title)));
        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.LOCKSCREEN_ENABLE, mPrivacyActivity.getString(R.string.privacy_view_lock_screen_title)));
        if (mPrivacyActivity.getTwinmeApplication().screenLocked()) {
            mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.LOCKSCREEN_TIMEOUT, mPrivacyActivity.getString(R.string.privacy_view_lock_screen_timeout)));
        }
        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.INFO, mPrivacyActivity.getString(R.string.privacy_view_lock_screen_message)));

        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.SECTION, mPrivacyActivity.getString(R.string.privacy_view_app_switcher)));
        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.ALLOW_SCREENSHOT, mPrivacyActivity.getString(R.string.privacy_view_hide_last_screen_title)));
        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.INFO, mPrivacyActivity.getString(R.string.privacy_view_hide_last_screen_message)));

        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.SECTION, mPrivacyActivity.getString(R.string.privacy_view_share_invitation_title)));
        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.SHARE_INVITATION_MODE, mPrivacyActivity.getString(R.string.privacy_view_share_invitation_setting)));
        mPrivacyItems.add(new UIPrivacyItem(UIPrivacyItem.PrivacyItemType.INFO, mPrivacyActivity.getString(R.string.privacy_view_share_invitation_info)));
    }
}
