/*
 *  Copyright (c) 2021-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.contacts;

import android.os.Build;
import android.text.SpannableStringBuilder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.models.schedule.Date;
import org.twinlife.twinme.models.schedule.Time;
import org.twinlife.twinme.models.Zoomable;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.conversationActivity.SelectValueViewHolder;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class CapabilitiesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "CapabilitiesAdapter";
    private static final boolean DEBUG = false;

    private final AbstractCapabilitiesActivity mCapabilitiesActivity;

    @NonNull
    private final List<UICapabilityItem> mItems = new ArrayList<>();

    private static final int SWITCH = 1;
    private static final int SECTION = 2;
    private static final int INFO = 3;
    private static final int VALUE = 4;
    private static final int SCHEDULE = 5;

    public CapabilitiesAdapter(AbstractCapabilitiesActivity listActivity) {

        mCapabilitiesActivity = listActivity;
        setHasStableIds(true);
        loadItems();
    }

    public void refreshItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "refreshItems");
        }

        loadItems();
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
    public long getItemId(int position) {

        return mItems.get(position).getType().ordinal();
    }

    @Override
    public int getItemViewType(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: " + position);
        }

        UICapabilityItem item = mItems.get(position);

        switch (item.getType()) {
            case SECTION_PERMISSION:
            case SECTION_CAMERA_CONTROL:
            case SECTION_ENABLE_SCHEDULE:
            case SECTION_ANSWERING_AUTOMATIC:
                return SECTION;

            case CAMERA_CONTROL_INFORMATION:
            case ENABLE_SCHEDULE_INFORMATION:
            case INFO_ANSWERING_AUTOMATIC:
                return INFO;

            case SELECT_CAMERA_CONTROL:
                return VALUE;

            case SCHEDULE_START:
            case SCHEDULE_END:
                return SCHEDULE;

            default:
                return SWITCH;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        int viewType = getItemViewType(position);
        UICapabilityItem item = mItems.get(position);

        if (viewType == SWITCH && viewHolder instanceof CapabilityViewHolder) {
            CapabilityViewHolder capabilityViewHolder = (CapabilityViewHolder) viewHolder;

            boolean isSelected = false;
            String title = "";
            int switchTag;
            boolean isEnabled = true;

            if (item.getType() == UICapabilityItem.CapabilityItemType.ALLOW_AUDIO_CALL) {
                title = mCapabilitiesActivity.getString(R.string.contact_capabilities_view_information_audio_call);
                switchTag = ContactCapabilitiesActivity.VOICE_CALL_SWITCH;
                isSelected = mCapabilitiesActivity.allowAudioCall();
            } else if (item.getType() == UICapabilityItem.CapabilityItemType.ALLOW_VIDEO_CALL) {
                title = mCapabilitiesActivity.getString(R.string.contact_capabilities_view_information_video_call);
                switchTag = ContactCapabilitiesActivity.VIDEO_CALL_SWITCH;
                isSelected = mCapabilitiesActivity.allowVideoCall();
            } else if (item.getType() == UICapabilityItem.CapabilityItemType.ENABLE_SCHEDULE) {
                title = mCapabilitiesActivity.getString(R.string.show_call_view_settings_limited);
                switchTag = ContactCapabilitiesActivity.SCHEDULE_SWITCH;
                isSelected = mCapabilitiesActivity.scheduleEnable();
            } else if (item.getType() == UICapabilityItem.CapabilityItemType.ALLOW_ANSWERING_AUTOMATIC) {
                title = mCapabilitiesActivity.getString(R.string.contact_capabilities_view_automatic_answering);
                switchTag = ContactCapabilitiesActivity.ANSWERING_AUTOMATIC_SWITCH;
                isSelected = mCapabilitiesActivity.allowAnsweringAutomatic();
            } else {
                switchTag = 0;
            }

            CompoundButton.OnCheckedChangeListener onCheckedChangeListener = (compoundButton, value) -> mCapabilitiesActivity.onSettingChangeValue(switchTag, value);
            capabilityViewHolder.onBind(title, switchTag, isEnabled, isSelected, onCheckedChangeListener);
        } else if (viewType == SCHEDULE && viewHolder instanceof ScheduleViewHolder) {
            ScheduleViewHolder scheduleViewHolder = (ScheduleViewHolder) viewHolder;
            final AbstractCapabilitiesActivity.ScheduleType scheduleType =
                    item.getType() == UICapabilityItem.CapabilityItemType.SCHEDULE_START
                            ? AbstractCapabilitiesActivity.ScheduleType.START
                            : AbstractCapabilitiesActivity.ScheduleType.END;
            final Date date = scheduleType == AbstractCapabilitiesActivity.ScheduleType.START
                    ? mCapabilitiesActivity.getScheduleStartDate() : mCapabilitiesActivity.getScheduleEndDate();
            final Time time = scheduleType == AbstractCapabilitiesActivity.ScheduleType.START
                    ? mCapabilitiesActivity.getScheduleStartTime() : mCapabilitiesActivity.getScheduleEndTime();
            scheduleViewHolder.onBind(mCapabilitiesActivity, scheduleType, date, time,
                    () -> mCapabilitiesActivity.onDateClick(scheduleType),
                    () -> mCapabilitiesActivity.onTimeClick(scheduleType));
        } else if (viewType == SECTION && viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            String title = "";
            Runnable runnable = null;
            if (item.getType() == UICapabilityItem.CapabilityItemType.SECTION_PERMISSION) {
                title = mCapabilitiesActivity.getString(R.string.settings_view_authorization_title);
            } else if (item.getType() == UICapabilityItem.CapabilityItemType.SECTION_CAMERA_CONTROL) {
                title = mCapabilitiesActivity.getString(R.string.call_view_camera_control);
                runnable = () -> mCapabilitiesActivity.showOnboardingView(true);
            } else if (item.getType() == UICapabilityItem.CapabilityItemType.SECTION_ENABLE_SCHEDULE) {
                title = mCapabilitiesActivity.getString(R.string.show_call_view_schedule_call);
            }
            sectionTitleViewHolder.onBind(title, true, null, runnable);
        } else if (viewType == INFO && viewHolder instanceof InformationViewHolder) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;

            String text = "";
            boolean isSubTitle = false;
            if (item.getType() == UICapabilityItem.CapabilityItemType.CAMERA_CONTROL_INFORMATION) {
                text = mCapabilitiesActivity.getString(R.string.contact_capabilities_view_camera_control_information);
                isSubTitle = true;
            } else if (item.getType() == UICapabilityItem.CapabilityItemType.ENABLE_SCHEDULE_INFORMATION) {
                text = mCapabilitiesActivity.isGroup() ? mCapabilitiesActivity.getString(R.string.group_capabilities_view_information_programmed_call) : mCapabilitiesActivity.getString(R.string.contact_capabilities_view_information_programmed_call);
                isSubTitle = true;
            } else {
                SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
                spannableStringBuilder.append(mCapabilitiesActivity.getString(R.string.contact_capabilities_view_automatic_answering_message));
                spannableStringBuilder.append("\n\n");
                spannableStringBuilder.append(mCapabilitiesActivity.getString(R.string.contact_capabilities_view_automatic_answering_restriction));
                text = spannableStringBuilder.toString();
            }

            informationViewHolder.onBind(text, isSubTitle);
        }  else if (viewType == VALUE && viewHolder instanceof SelectValueViewHolder) {
            SelectValueViewHolder selectValueViewHolder = (SelectValueViewHolder) viewHolder;
            selectValueViewHolder.itemView.setOnClickListener(v -> mCapabilitiesActivity.onSelectControlCamera());

            String value;
            if (mCapabilitiesActivity.getZoomable() == Zoomable.NEVER) {
                value = mCapabilitiesActivity.getString(R.string.contact_capabilities_view_camera_control_never);
            } else if (mCapabilitiesActivity.getZoomable() == Zoomable.ALLOW) {
                value = mCapabilitiesActivity.getString(R.string.contact_capabilities_view_camera_control_allow);
            } else {
                value = mCapabilitiesActivity.getString(R.string.contact_capabilities_view_camera_control_ask);
            }

            selectValueViewHolder.onBind(null, value, false, Design.WHITE_COLOR);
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
        return viewType == SWITCH || viewType == VALUE || viewType == SCHEDULE;
    }

    @Override
    @NonNull
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mCapabilitiesActivity.getLayoutInflater();
        View convertView;

        if (viewType == SECTION) {
            convertView = inflater.inflate(R.layout.section_title_item, parent, false);
            return new SectionTitleViewHolder(convertView);
        } else if (viewType == INFO) {
            convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
            return new InformationViewHolder(convertView);
        } else if (viewType == SWITCH) {
            convertView = inflater.inflate(R.layout.contact_capabilities_activity_item, parent, false);
            return new CapabilityViewHolder(convertView);
        } else if (viewType == SCHEDULE) {
            convertView = inflater.inflate(R.layout.contact_capabilities_activity_schedule_item, parent, false);
            return new ScheduleViewHolder(convertView);
        } else {
            convertView = inflater.inflate(R.layout.select_value_item, parent, false);
            return new SelectValueViewHolder(convertView);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }
    }

    private void loadItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "loadItems");
        }

        mItems.clear();
        mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.SECTION_PERMISSION));
        mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.ALLOW_AUDIO_CALL));
        mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.ALLOW_VIDEO_CALL));

        if (!mCapabilitiesActivity.isGroup()) {
            mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.SECTION_CAMERA_CONTROL));
            mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.CAMERA_CONTROL_INFORMATION));
            mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.SELECT_CAMERA_CONTROL));
        }

        mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.SECTION_ENABLE_SCHEDULE));
        mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.ENABLE_SCHEDULE_INFORMATION));
        mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.ENABLE_SCHEDULE));

        if (mCapabilitiesActivity.scheduleEnable()) {
            mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.SCHEDULE_START));
            mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.SCHEDULE_END));
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && !mCapabilitiesActivity.isGroup()) {
            mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.SECTION_ANSWERING_AUTOMATIC));
            mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.ALLOW_ANSWERING_AUTOMATIC));
            mItems.add(new UICapabilityItem(UICapabilityItem.CapabilityItemType.INFO_ANSWERING_AUTOMATIC));
        }
    }
}
