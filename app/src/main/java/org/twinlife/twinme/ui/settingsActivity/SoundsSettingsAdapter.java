/*
 *  Copyright (c) 2020-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 *   Stephane Carrez (Stephane.Carrez@twin.life)
 */

package org.twinlife.twinme.ui.settingsActivity;

import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import java.util.ArrayList;
import java.util.List;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.Settings;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

public class SoundsSettingsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "SoundsSettingsAdapter";
    private static final boolean DEBUG = false;

    @NonNull
    private final SoundsSettingsActivity mListActivity;

    private static final int TITLE = 0;
    private static final int SETTING = 1;
    private static final int CHECKBOX = 2;
    private static final int RINGTONE = 3;

    @NonNull
    private final List<UISettingItem> mItems = new ArrayList<>();

    SoundsSettingsAdapter(@NonNull final SoundsSettingsActivity listActivity) {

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
            Log.d(LOG_TAG, "getItemViewType: " + position);
        }

        final UISettingItem item = mItems.get(position);

        switch (item.getType()) {
            case TITLE:
                return TITLE;

            case SETTING:
                return SETTING;

            case RINGTONE:
                return RINGTONE;

            default:
                return CHECKBOX;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        final UISettingItem item = mItems.get(position);
        final int viewType = getItemViewType(position);

        if (viewType == TITLE && viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getTitle(), true);
        } else if (viewType == SETTING  && item.getSettingType() != null && viewHolder instanceof SettingViewHolder) {
            SettingViewHolder settingViewHolder = (SettingViewHolder) viewHolder;
            settingViewHolder.onBind(new UISetting<>(item.getSettingType(), item.getTitle()));
        } else if (viewType == RINGTONE && item.getRingtoneSetting() != null && viewHolder instanceof RingtoneViewHolder) {
            RingtoneViewHolder ringtoneViewHolder = (RingtoneViewHolder) viewHolder;
            final UISetting<String> setting = new UISetting<>(UISetting.TypeSetting.RINGTONE, item.getTitle(), item.getRingtoneSetting());
            ringtoneViewHolder.onBind(setting, getRingtoneName(setting));
        } else if (viewType == CHECKBOX && item.getBooleanSetting() != null && viewHolder instanceof SettingSwitchViewHolder) {
            SettingSwitchViewHolder settingSwitchViewHolder = (SettingSwitchViewHolder) viewHolder;
            final UISetting<Boolean> setting = new UISetting<>(UISetting.TypeSetting.CHECKBOX, item.getTitle(), item.getSubTitle(), item.getBooleanSetting());
            final CompoundButton.OnCheckedChangeListener listener = (compoundButton, value) -> mListActivity.onSettingChangeValue(setting, value);
            settingSwitchViewHolder.onBind(setting, setting.getBoolean(), true, listener);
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
        return viewType != TITLE;
    }

    @Override
    @NonNull
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mListActivity.getLayoutInflater();
        View convertView;

        if (viewType == TITLE) {
            convertView = inflater.inflate(R.layout.section_title_item, parent, false);
            return new SectionTitleViewHolder(convertView);
        } else if (viewType == CHECKBOX) {
            convertView = inflater.inflate(R.layout.settings_activity_item_switch, parent, false);
            return new SettingSwitchViewHolder(convertView);
        } else if (viewType == RINGTONE) {
            convertView = inflater.inflate(R.layout.settings_activity_item_ringtone, parent, false);
            return new RingtoneViewHolder(convertView, mListActivity);
        } else {
            convertView = inflater.inflate(R.layout.settings_activity_item, parent, false);
            return new SettingViewHolder(convertView, mListActivity);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }
    }

    @NonNull
    private String getRingtoneName(@NonNull UISetting<String> setting) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getRingtoneName:  setting=" + setting);
        }

        final String value = setting.getString();
        Uri ringtoneUri = null;
        if (value != null) {
            ringtoneUri = Uri.parse(value);
        }

        boolean enable;
        boolean defaultSound = value != null && value.startsWith("android.resource://");
        if (setting.isSetting(Settings.notificatonRingtone)) {
            enable = Settings.notificationRingEnabled.getBoolean();
            if (!defaultSound) {
                defaultSound = ringtoneUri != null && ringtoneUri.equals(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI);
            }
        } else if (setting.isSetting(Settings.audioCallRingtone)) {
            enable = Settings.audioRingEnabled.getBoolean();
            if (!defaultSound) {
                defaultSound = ringtoneUri != null && ringtoneUri.equals(android.provider.Settings.System.DEFAULT_RINGTONE_URI);
            }
        } else if (setting.isSetting(Settings.videoCallRingtone)) {
            enable = Settings.videoRingEnabled.getBoolean();
            if (!defaultSound) {
                defaultSound = ringtoneUri != null && ringtoneUri.equals(android.provider.Settings.System.DEFAULT_RINGTONE_URI);
            }
        } else {
            return mListActivity.getString(R.string.settings_view_default_sound);
        }

        if (!enable) {
            return mListActivity.getString(R.string.settings_view_silent_sound);
        }

        if (defaultSound || value == null || value.isEmpty()) {
            return mListActivity.getString(R.string.settings_view_default_sound);
        }

        final Ringtone ringtone = RingtoneManager.getRingtone(mListActivity, ringtoneUri);
        if (ringtone != null) {
            String ringtoneName = ringtone.getTitle(mListActivity);
            if (ringtoneName != null) {
                return ringtoneName;
            }
        }

        return mListActivity.getString(R.string.settings_view_default_sound);
    }

    private void initItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initItems");
        }

        mItems.add(UISettingItem.titleItem(mListActivity.getString(R.string.settings_view_sound_vibrations_title)));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.personalization_view_haptic_feedback), mListActivity.getString(R.string.personalization_view_haptic_feedback_message), Settings.hapticFeedbackEnable));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_sound_effects_title), mListActivity.getString(R.string.settings_view_sound_effects_info), Settings.soundEffectsEnable));

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.O) {
            mItems.add(UISettingItem.titleItem(mListActivity.getString(R.string.settings_view_chat_category_title)));
            mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_chat_vibration_title), Settings.notificationVibration));
            mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_chat_title), Settings.notificationRingEnabled));
            mItems.add(UISettingItem.ringtoneItem(mListActivity.getString(R.string.settings_view_chat_ringtone_title), Settings.notificatonRingtone));
        }
        
        mItems.add(UISettingItem.titleItem(mListActivity.getString(R.string.settings_view_audio_call_category_title)));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_audio_call_vibration_title), Settings.audioVibration));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_audio_call_notification_title), Settings.audioRingEnabled));
        mItems.add(UISettingItem.ringtoneItem(mListActivity.getString(R.string.settings_view_audio_call_notification_ringtone_title), Settings.audioCallRingtone));
        mItems.add(UISettingItem.titleItem(mListActivity.getString(R.string.settings_view_video_call_category_title)));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_video_call_vibration_title), Settings.videoVibration));
        mItems.add(UISettingItem.checkboxItem(mListActivity.getString(R.string.settings_view_video_call_notification_title), Settings.videoRingEnabled));
        mItems.add(UISettingItem.ringtoneItem(mListActivity.getString(R.string.settings_view_video_call_notification_ringtone_title), Settings.videoCallRingtone));
    }
}
