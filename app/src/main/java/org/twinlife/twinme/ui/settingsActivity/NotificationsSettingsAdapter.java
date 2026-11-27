/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.settingsActivity;

import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.Settings;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class NotificationsSettingsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "NotificationsSettingsAdapter";
    private static final boolean DEBUG = false;
    private static final int TITLE = 0;
    private static final int CHECKBOX = 1;
    private static final int SETTING = 2;

    @NonNull
    private final NotificationsSettingsActivity mListActivity;
    @NonNull
    private final List<UISettingItem> mItems = new ArrayList<>();

    NotificationsSettingsAdapter(@NonNull final NotificationsSettingsActivity listActivity) {

        mListActivity = listActivity;
        setHasStableIds(false);
        initItems();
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
            Log.d(LOG_TAG, "getItemViewType: position=" + position);
        }
        final UISettingItem item = mItems.get(position);
        switch (item.getType()) {
            case TITLE:
                return TITLE;
            case SETTING:
                return SETTING;
            default:
                return CHECKBOX;
        }
    }

    @Override
    @NonNull
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }
        final LayoutInflater inflater = mListActivity.getLayoutInflater();
        if (viewType == TITLE) {
            return new SectionTitleViewHolder(inflater.inflate(R.layout.section_title_item, parent, false));
        } else if (viewType == SETTING) {
            return new SettingViewHolder(inflater.inflate(R.layout.settings_activity_item, parent, false), mListActivity);
        } else {
            return new SettingSwitchViewHolder(inflater.inflate(R.layout.settings_activity_item_switch, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: position=" + position);
        }
        final UISettingItem item = mItems.get(position);
        if (viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getTitle(), true);
        } else if (viewHolder instanceof SettingViewHolder && item.getSettingType() != null) {
            SettingViewHolder settingViewHolder = (SettingViewHolder) viewHolder;
            settingViewHolder.onBind(new UISetting<>(item.getSettingType(), item.getTitle()));
        } else if (viewHolder instanceof SettingSwitchViewHolder && item.getBooleanSetting() != null) {
            SettingSwitchViewHolder settingSwitchViewHolder = (SettingSwitchViewHolder) viewHolder;
            final UISetting<Boolean> setting = new UISetting<>(UISetting.TypeSetting.CHECKBOX, item.getTitle(), item.getSubTitle(), item.getBooleanSetting());
            final CompoundButton.OnCheckedChangeListener listener = (button, value) -> mListActivity.onSettingChangeValue(setting, value);
            settingSwitchViewHolder.onBind(setting, setting.getBoolean(), true, listener);
        }
        if (viewHolder instanceof AbstractViewHolder) {
            final AbstractViewHolder containerHolder = (AbstractViewHolder) viewHolder;
            final boolean hasPrevious = position > 0 && mItems.get(position - 1).getType() != UISettingItem.Type.TITLE;
            final boolean hasNext = position + 1 < mItems.size() && mItems.get(position + 1).getType() != UISettingItem.Type.TITLE;
            containerHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR,
                    AbstractViewHolder.DisplayMode.INSET, hasPrevious, hasNext);
        }
    }

    private void initItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initItems");
        }

        mItems.add(UISettingItem.titleItem(mListActivity.getString(R.string.settings_view_system_notifications_title)));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_display_notification_sender_title), Settings.displayNotificationSender));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_display_notification_content_title), Settings.displayNotificationContent));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_display_notification_like_title), Settings.displayNotificationLike));

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
            mItems.add(UISettingItem.titleItem(mListActivity.getString(R.string.settings_view_application_notifications)));
            mItems.add(UISettingItem.settingItem(mListActivity.getString(R.string.settings_view_system_settings_title), UISetting.TypeSetting.SYSTEM));
            mItems.add(UISettingItem.settingItem(mListActivity.getString(R.string.settings_view_reset_preferences_button_title), UISetting.TypeSetting.RESET));
            mItems.add(UISettingItem.titleItem(mListActivity.getString(R.string.settings_view_chat_category_title)));
            mItems.add(UISettingItem.settingItem(mListActivity.getString(R.string.settings_view_system_settings_title), UISetting.TypeSetting.SYSTEM_MESSAGE));
        }
    }
}
