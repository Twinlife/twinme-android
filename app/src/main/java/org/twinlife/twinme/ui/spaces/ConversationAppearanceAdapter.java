/*
 *  Copyright (c) 2020-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.spaces;

import android.graphics.Color;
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

import java.util.ArrayList;
import java.util.List;

public class ConversationAppearanceAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "ConversationAppearan...";
    private static final boolean DEBUG = false;

    protected static final float DESIGN_MODE_TITLE_HEIGHT = 80f;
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

    private static final int MODE_TITLE = 0;
    private static final int SUBSECTION_TITLE = 1;
    private static final int PREVIEW_APPEARANCE = 2;
    private static final int COLOR = 3;
    private static final int RESET_APPEARANCE = 4;
    private static final int INFORMATION = 5;

    public interface OnAppearanceClickListener {

        void onColorClick(int position, String color);

        void onResetAppearanceClick();
    }

    private final OnAppearanceClickListener mOnAppearanceClickListener;
    protected final ConversationAppearanceActivity mConversationAppearanceActivity;

    @NonNull
    private final List<UIConversationAppearanceItem> mItems = new ArrayList<>();

    public ConversationAppearanceAdapter(ConversationAppearanceActivity conversationAppearanceActivity, OnAppearanceClickListener onAppearanceClickListener) {

        mConversationAppearanceActivity = conversationAppearanceActivity;
        mOnAppearanceClickListener = onAppearanceClickListener;
        setHasStableIds(true);
        initItems();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mConversationAppearanceActivity.getLayoutInflater();
        View convertView;

        switch (viewType) {
            case MODE_TITLE: {
                convertView = inflater.inflate(R.layout.space_appearance_activity_subsection_item, parent, false);
                ViewGroup.LayoutParams layoutParams = convertView.getLayoutParams();
                layoutParams.height = MODE_TITLE_HEIGHT;
                convertView.setLayoutParams(layoutParams);
                return new SubSectionViewHolder(convertView, MODE_TITLE_HEIGHT);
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
            case INFORMATION: {
                convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
                return new InformationViewHolder(convertView);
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

        if ((viewType == MODE_TITLE || viewType == SUBSECTION_TITLE) && viewHolder instanceof SubSectionViewHolder) {
            SubSectionViewHolder subSectionViewHolder = (SubSectionViewHolder) viewHolder;
            subSectionViewHolder.onBind(item.getText(), true);
        } else if (viewType == PREVIEW_APPEARANCE && viewHolder instanceof PreviewAppearanceViewHolder) {
            PreviewAppearanceViewHolder previewAppearanceViewHolder = (PreviewAppearanceViewHolder) viewHolder;
            previewAppearanceViewHolder.onBind();
        } else if (viewType == INFORMATION && viewHolder instanceof InformationViewHolder) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(item.getText(), true);
        } else if (viewType == COLOR && viewHolder instanceof AppearanceColorViewHolder) {
            int color = getColor(item.getType());
            String colorName = item.getText();
            AppearanceColorViewHolder appearanceColorViewHolder = (AppearanceColorViewHolder) viewHolder;
            appearanceColorViewHolder.itemView.setOnClickListener(view -> mOnAppearanceClickListener.onColorClick(position, colorName));
            appearanceColorViewHolder.onBind(color, colorName, null, false);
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
            case PREVIEW:
                return PREVIEW_APPEARANCE;

            case PREVIEW_TITLE:
            case BACKGROUND_TITLE:
            case ITEM_TITLE:
                return SUBSECTION_TITLE;

            case RESET:
                return RESET_APPEARANCE;

            case BACKGROUND_INFORMATION:
                return INFORMATION;

            default:
                return COLOR;
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

        int position = viewHolder.getBindingAdapterPosition();
        if (position != RecyclerView.NO_POSITION && getItemViewType(position) == COLOR &&
                viewHolder instanceof AppearanceColorViewHolder) {
            UIConversationAppearanceItem item = mItems.get(position);
            int color = getColor(item.getType());
            String colorName = item.getText();
            AppearanceColorViewHolder appearanceColorViewHolder = (AppearanceColorViewHolder) viewHolder;
            appearanceColorViewHolder.itemView.setOnClickListener(view -> mOnAppearanceClickListener.onColorClick(position, colorName));
            appearanceColorViewHolder.onBind(color, colorName, null, false);
        }
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewDetachedFromWindow: viewHolder=" + viewHolder);
        }

        super.onViewDetachedFromWindow(viewHolder);
    }

    @Override
    public void onViewAttachedToWindow(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewAttachedToWindow: viewHolder=" + viewHolder);
        }

        super.onViewAttachedToWindow(viewHolder);

        int position = viewHolder.getBindingAdapterPosition();
        if (position != RecyclerView.NO_POSITION && getItemViewType(position) == COLOR &&
                viewHolder instanceof AppearanceColorViewHolder) {
            UIConversationAppearanceItem item = mItems.get(position);
            int color = getColor(item.getType());
            String colorName = item.getText();
            AppearanceColorViewHolder appearanceColorViewHolder = (AppearanceColorViewHolder) viewHolder;
            appearanceColorViewHolder.itemView.setOnClickListener(view -> mOnAppearanceClickListener.onColorClick(position, colorName));
            appearanceColorViewHolder.onBind(color, colorName, null, false);
        }
    }

    private void initItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initItems");
        }

        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PREVIEW_TITLE, mConversationAppearanceActivity.getString(R.string.space_appearance_view_preview_title)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PREVIEW, null));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_TITLE, mConversationAppearanceActivity.getString(R.string.space_appearance_view_background_title)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_INFORMATION, mConversationAppearanceActivity.getString(R.string.space_appearance_view_background_message)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_COLOR, mConversationAppearanceActivity.getString(R.string.application_color)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.BACKGROUND_TEXT, mConversationAppearanceActivity.getString(R.string.space_appearance_view_background_text_title)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.ITEM_TITLE, mConversationAppearanceActivity.getString(R.string.space_appearance_view_container_title)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.ITEM_BACKGROUND_COLOR, mConversationAppearanceActivity.getString(R.string.space_appearance_view_container_background_message)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PEER_ITEM_BACKGROUND_COLOR, mConversationAppearanceActivity.getString(R.string.space_appearance_view_container_background_peer_message)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.ITEM_BORDER_COLOR, mConversationAppearanceActivity.getString(R.string.space_appearance_view_container_border_message)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PEER_ITEM_BORDER_COLOR, mConversationAppearanceActivity.getString(R.string.space_appearance_view_container_border_peer_message)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.ITEM_TEXT_COLOR, mConversationAppearanceActivity.getString(R.string.space_appearance_view_container_text_message)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.PEER_ITEM_TEXT_COLOR, mConversationAppearanceActivity.getString(R.string.space_appearance_view_container_text_peer_message)));
        mItems.add(new UIConversationAppearanceItem(UIConversationAppearanceItem.ConversationAppearanceItemType.RESET, null));
    }

    private int getColor(@NonNull UIConversationAppearanceItem.ConversationAppearanceItemType type) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getColor: type=" + type);
        }

        int color = Color.TRANSPARENT;

        switch (type) {
            case BACKGROUND_COLOR:
                color = Design.CONVERSATION_BACKGROUND_COLOR;
                break;

            case BACKGROUND_TEXT:
                color = Design.TIME_COLOR;
                break;

            case ITEM_BACKGROUND_COLOR:
                color = Design.getMainStyle();
                break;

            case PEER_ITEM_BACKGROUND_COLOR:
                color = Design.GREY_ITEM_COLOR;
                break;

            case ITEM_TEXT_COLOR:
                color = Color.WHITE;
                break;

            case PEER_ITEM_TEXT_COLOR:
                color = Design.FONT_COLOR_DEFAULT;
                break;

            default:
                break;
        }

        return color;
    }
}
