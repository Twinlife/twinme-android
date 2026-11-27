/*
 *  Copyright (c) 2020-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.spaces;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;

import java.util.ArrayList;
import java.util.List;

public class ConversationAppearanceAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "ConversationAppearan...";
    private static final boolean DEBUG = false;

    protected static final float DESIGN_MODE_TITLE_HEIGHT = 40f;
    protected static final float DESIGN_SUBSECTION_VIEW_HEIGHT = 80f;
    protected static final float DESIGN_CONVERSATION_VIEW_HEIGHT = 140f;
    protected static final float DESIGN_ITEM_VIEW_HEIGHT = 120f;
    protected static final int MODE_TITLE_HEIGHT;
    protected static final int SUBSECTION_VIEW_HEIGHT;
    protected static final int CONVERSATION_VIEW_HEIGHT;
    protected static final int ITEM_VIEW_HEIGHT;

    static {
        MODE_TITLE_HEIGHT = (int) (DESIGN_MODE_TITLE_HEIGHT * Design.HEIGHT_RATIO);
        SUBSECTION_VIEW_HEIGHT = (int) (DESIGN_SUBSECTION_VIEW_HEIGHT * Design.HEIGHT_RATIO);
        CONVERSATION_VIEW_HEIGHT = (int) (DESIGN_CONVERSATION_VIEW_HEIGHT * Design.HEIGHT_RATIO);
        ITEM_VIEW_HEIGHT = (int) (DESIGN_ITEM_VIEW_HEIGHT * Design.HEIGHT_RATIO);
    }


    private static final int GENERAL_TITLE = 0;
    private static final int SUBSECTION_TITLE = 1;
    private static final int PREVIEW_APPEARANCE = 2;
    private static final int COLOR = 3;
    private static final int RESET_APPEARANCE = 4;
    private static final int INFO = 5;

    public interface OnAppearanceClickListener {

        void onColorClick(@NonNull UIConversationAppearanceItem item, int color, int defaultColor);

        void onResetAppearanceClick();
    }

    private final OnAppearanceClickListener mOnAppearanceClickListener;
    protected final ConversationAppearanceActivity mConversationAppearenceActivity;

    private final boolean mOnlyConversationAppearance;

    private CustomAppearance mCustomAppearance;

    private Bitmap mConversationBackground;

    @NonNull
    private final List<UIConversationAppearanceItem> mItems = new ArrayList<>();

    public ConversationAppearanceAdapter(ConversationAppearanceActivity conversationAppearanceActivity, OnAppearanceClickListener onAppearanceClickListener, CustomAppearance customAppearance, Bitmap conversationBackground, boolean onlyConversationAppearance) {

        mConversationAppearenceActivity = conversationAppearanceActivity;
        mOnAppearanceClickListener = onAppearanceClickListener;
        mOnlyConversationAppearance = onlyConversationAppearance;
        mCustomAppearance = customAppearance;
        mConversationBackground = conversationBackground;
        setHasStableIds(true);
        initItems();
    }

    public void setConversationBackground(Bitmap bitmap) {

        mConversationBackground = bitmap;
    }

    public void setCustomAppearance(CustomAppearance customAppearance) {

        mCustomAppearance = customAppearance;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mConversationAppearenceActivity.getLayoutInflater();
        View convertView;

        switch (viewType) {
            case INFO: {
                convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
                return new InformationViewHolder(convertView);
            }

            case GENERAL_TITLE: {
                convertView = inflater.inflate(R.layout.section_title_item, parent, false);
                ViewGroup.LayoutParams layoutParams = convertView.getLayoutParams();
                layoutParams.height = ITEM_VIEW_HEIGHT;
                convertView.setLayoutParams(layoutParams);
                return new SectionTitleViewHolder(convertView);
            }

            case SUBSECTION_TITLE: {
                convertView = inflater.inflate(R.layout.space_appearance_activity_subsection_item, parent, false);
                ViewGroup.LayoutParams layoutParams = convertView.getLayoutParams();
                layoutParams.height = SUBSECTION_VIEW_HEIGHT;
                convertView.setLayoutParams(layoutParams);
                return new SubSectionViewHolder(convertView);
            }
            case PREVIEW_APPEARANCE: {
                convertView = inflater.inflate(R.layout.space_appearance_activity_preview_appearance_item, parent, false);
                return new PreviewAppearanceViewHolder(convertView);
            }
            case RESET_APPEARANCE: {
                convertView = inflater.inflate(R.layout.space_appearance_activity_reset_appearance_item, parent, false);
                ViewGroup.LayoutParams layoutParams = convertView.getLayoutParams();
                layoutParams.height = ITEM_VIEW_HEIGHT;
                convertView.setLayoutParams(layoutParams);
                return new ResetSettingsViewHolder(convertView);
            }
            case COLOR:
            default: {
                convertView = inflater.inflate(R.layout.space_appearance_activity_appearance_color_item, parent, false);
                ViewGroup.LayoutParams layoutParams = convertView.getLayoutParams();
                layoutParams.height = ITEM_VIEW_HEIGHT;
                convertView.setLayoutParams(layoutParams);
                return new AppearanceColorViewHolder(convertView);
            }
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        int viewType = getItemViewType(position);
        final UIConversationAppearanceItem item = mItems.get(position);

        if (viewType == INFO && viewHolder instanceof InformationViewHolder) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            if (item.getType() == UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_INFORMATION) {
                informationViewHolder.onBind(item.getText(), true);
            } else {
                if (mConversationAppearenceActivity.isUpdateDefaultSettings()) {
                    informationViewHolder.onBind(mConversationAppearenceActivity.getString(R.string.settings_view_default_value_message), false);
                } else {
                    informationViewHolder.onBind(mConversationAppearenceActivity.getString(R.string.settings_space_view_default_value_message), false);
                }
            }

        } else if (viewType == GENERAL_TITLE && viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getText(), false);
        } else if (viewType == SUBSECTION_TITLE && viewHolder instanceof SubSectionViewHolder) {
            SubSectionViewHolder subSectionViewHolder = (SubSectionViewHolder) viewHolder;
            subSectionViewHolder.onBind(item.getText(), true);
        } else if (viewType == PREVIEW_APPEARANCE && viewHolder instanceof PreviewAppearanceViewHolder) {
            PreviewAppearanceViewHolder previewAppearanceViewHolder = (PreviewAppearanceViewHolder) viewHolder;
            previewAppearanceViewHolder.onBind(mCustomAppearance, mConversationBackground);
        } else if (viewType == COLOR && viewHolder instanceof AppearanceColorViewHolder) {
            int color = getColor(item.getType());
            int defaultColor = getDefaultColor(item.getType());
            String colorName = item.getText();
            AppearanceColorViewHolder appearanceColorViewHolder = (AppearanceColorViewHolder) viewHolder;
            appearanceColorViewHolder.itemView.setOnClickListener(view ->
                    mOnAppearanceClickListener.onColorClick(item, color, defaultColor));
            if (item.getType() == UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_COLOR) {
                appearanceColorViewHolder.onBind(color, colorName, mConversationBackground, false);
            } else {
                appearanceColorViewHolder.onBind(color, colorName, null, false);
            }
        } else if (viewType == RESET_APPEARANCE && viewHolder instanceof ResetSettingsViewHolder) {
            ResetSettingsViewHolder resetSettingsViewHolder = (ResetSettingsViewHolder) viewHolder;
            resetSettingsViewHolder.itemView.setOnClickListener(view -> mOnAppearanceClickListener.onResetAppearanceClick());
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
        return viewType == COLOR;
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

        switch (mItems.get(position).getType()) {
            case INFORMATION:
            case BACKGROUND_INFORMATION:
                return INFO;
            case GENERAL_TITLE:
                return GENERAL_TITLE;
            case PREVIEW_TITLE:
            case BACKGROUND_TITLE:
            case ITEM_TITLE:
                return SUBSECTION_TITLE;
            case PREVIEW:
                return PREVIEW_APPEARANCE;
            case RESET:
                return RESET_APPEARANCE;
            default:
                return COLOR;
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

        bindColorViewHolder(viewHolder);
    }

    @Override
    public void onViewAttachedToWindow(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewAttachedToWindow: viewHolder=" + viewHolder);
        }

        super.onViewAttachedToWindow(viewHolder);
        bindColorViewHolder(viewHolder);
    }

    private void bindColorViewHolder(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "bindColorViewHolder: viewHolder=" + viewHolder);
        }

        final int position = viewHolder.getBindingAdapterPosition();
        if (position == RecyclerView.NO_POSITION || getItemViewType(position) != COLOR ||
                !(viewHolder instanceof AppearanceColorViewHolder)) {
            return;
        }

        final UIConversationAppearanceItem item = mItems.get(position);
        final int color = getColor(item.getType());
        final int defaultColor = getDefaultColor(item.getType());
        final String colorName = item.getText();
        AppearanceColorViewHolder colorViewHolder = (AppearanceColorViewHolder) viewHolder;
        colorViewHolder.itemView.setOnClickListener(view ->
                mOnAppearanceClickListener.onColorClick(item, color, defaultColor));
        Bitmap background = item.getType() == UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_COLOR
                ? mConversationBackground : null;
        colorViewHolder.onBind(color, colorName, background, false);
    }

    private void initItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initItems");
        }

        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.INFORMATION, null);

        if (!mOnlyConversationAppearance) {
            addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.GENERAL_TITLE, R.string.space_appearance_view_general_title);
            addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.SPACE_COLOR, R.string.space_appearance_view_theme);
        }

        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PREVIEW_TITLE, R.string.space_appearance_view_preview_title);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PREVIEW, null);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_TITLE, R.string.space_appearance_view_background_title);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_INFORMATION, R.string.space_appearance_view_background_message);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_COLOR, R.string.application_color);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_TEXT, R.string.space_appearance_view_background_text_title);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.ITEM_TITLE, R.string.space_appearance_view_container_title);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.ITEM_BACKGROUND_COLOR, R.string.space_appearance_view_container_background_message);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PEER_ITEM_BACKGROUND_COLOR, R.string.space_appearance_view_container_background_peer_message);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.ITEM_BORDER_COLOR, R.string.space_appearance_view_container_border_message);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PEER_ITEM_BORDER_COLOR, R.string.space_appearance_view_container_border_peer_message);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.ITEM_TEXT_COLOR, R.string.space_appearance_view_container_text_message);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PEER_ITEM_TEXT_COLOR, R.string.space_appearance_view_container_text_peer_message);
        addItem(UIConversationAppearanceItem.ConversationAppearanceItemType.RESET, null);
    }

    private void addItem(@NonNull UIConversationAppearanceItem.ConversationAppearanceItemType type, @Nullable @StringRes Integer textId) {
        if (DEBUG) {
            Log.d(LOG_TAG, "addItem: type=" + type);
        }

        mItems.add(new UIConversationAppearanceItem(type, textId == null ? null : mConversationAppearenceActivity.getString(textId)));
    }

    private int getColor(@NonNull UIConversationAppearanceItem.ConversationAppearanceItemType type) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getColor: type=" + type);
        }

        int color = Color.TRANSPARENT;

        switch (type) {
            case SPACE_COLOR:
                color = mCustomAppearance.getMainColor();
                break;

            case BACKGROUND_COLOR:
                color = mCustomAppearance.getConversationBackgroundColor();
                break;

            case BACKGROUND_TEXT:
                color = mCustomAppearance.getConversationBackgroundText();
                break;

            case ITEM_BACKGROUND_COLOR:
                color = mCustomAppearance.getMessageBackgroundColor();
                break;

            case PEER_ITEM_BACKGROUND_COLOR:
                color = mCustomAppearance.getPeerMessageBackgroundColor();
                break;

            case ITEM_BORDER_COLOR:
                color = mCustomAppearance.getMessageBorderColor();
                break;

            case PEER_ITEM_BORDER_COLOR:
                color = mCustomAppearance.getPeerMessageBorderColor();
                break;

            case ITEM_TEXT_COLOR:
                color = mCustomAppearance.getMessageTextColor();
                break;

            case PEER_ITEM_TEXT_COLOR:
                color = mCustomAppearance.getPeerMessageTextColor();
                break;

            default:
                break;
        }

        return color;
    }

    private int getDefaultColor(@NonNull UIConversationAppearanceItem.ConversationAppearanceItemType type) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getDefaultColor: type=" + type);
        }

        int color = Color.TRANSPARENT;

        switch (type) {
            case SPACE_COLOR:
                color = mCustomAppearance.getMainColor();
                break;

            case BACKGROUND_COLOR:
                color = mCustomAppearance.getConversationBackgroundDefaultColor();
                break;

            case BACKGROUND_TEXT:
                color = mCustomAppearance.getConversationBackgroundTextDefaultColor();
                break;

            case ITEM_BACKGROUND_COLOR:
                color = mCustomAppearance.getMessageBackgroundDefaultColor();
                break;

            case PEER_ITEM_BACKGROUND_COLOR:
                color = mCustomAppearance.getPeerMessageBackgroundDefaultColor();
                break;

            case ITEM_BORDER_COLOR:
                color = mCustomAppearance.getMessageBorderDefaultColor();
                break;

            case PEER_ITEM_BORDER_COLOR:
                color = mCustomAppearance.getPeerMessageBorderDefaultColor();
                break;

            case ITEM_TEXT_COLOR:
                color = mCustomAppearance.getMessageTextDefaultColor();
                break;

            case PEER_ITEM_TEXT_COLOR:
                color = mCustomAppearance.getPeerMessageTextDefaultColor();
                break;

            default:
                break;
        }

        return color;
    }
}
