/*
 *  Copyright (c) 2022-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.settingsActivity;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.skin.EmojiSize;
import org.twinlife.twinme.skin.TextStyle;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.viewHolders.SeparatorViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class ConversationSettingsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "PersonalizationList...";
    private static final boolean DEBUG = false;

    public interface OnConversationSettingsClickListener {

        void onUpdateEmojiSize(EmojiSize emojiSize);

        void onColorsAndBackgroundClick();
    }

    private final ConversationSettingsActivity mListActivity;

    private final OnConversationSettingsClickListener mOnConversationSettingsClickListener;

    private static final int TITLE = 0;
    private static final int PERSONALIZATION = 1;
    private static final int SUBSECTION = 2;
    private static final int SEPARATOR = 3;

    @NonNull
    private final List<UIConversationSettingItem> mItems = new ArrayList<>();

    ConversationSettingsAdapter(ConversationSettingsActivity listActivity, OnConversationSettingsClickListener onConversationSettingsClickListener) {

        mListActivity = listActivity;
        mOnConversationSettingsClickListener = onConversationSettingsClickListener;
        setHasStableIds(true);
        initItems();
    }

    public void updateColor() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateColor");
        }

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
    public int getItemViewType(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: " + position);
        }

        switch (mItems.get(position).getType()) {
            case EMOJI_TITLE:
                return TITLE;

            case COLORS_BACKGROUND:
                return SUBSECTION;

            case SEPARATOR:
                return SEPARATOR;

            default:
                return PERSONALIZATION;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        int viewType = getItemViewType(position);
        final UIConversationSettingItem item = mItems.get(position);

        if (viewType == TITLE && viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getText(), true);
        } else if (viewType == SUBSECTION && viewHolder instanceof SettingSectionViewHolder) {
            SettingSectionViewHolder settingSectionViewHolder = (SettingSectionViewHolder) viewHolder;
            settingSectionViewHolder.itemView.setOnClickListener(view -> mOnConversationSettingsClickListener.onColorsAndBackgroundClick());
            settingSectionViewHolder.onBind(mListActivity.getString(R.string.conversation_settings_view_background_colors), true);
        } else if (viewType == PERSONALIZATION && viewHolder instanceof EmojiSizeViewHolder) {
            EmojiSizeViewHolder emojiSizeViewHolder = (EmojiSizeViewHolder) viewHolder;

            final int emojiFontSize = mListActivity.getTwinmeApplication().emojiFontSize();
            EmojiSize emojiSize = EmojiSize.STANDARD;
            if (item.getType() == UIConversationSettingItem.ConversationSettingItemType.EMOJI_SMALL) {
                emojiSize = EmojiSize.SMALL;
            } else if (item.getType() == UIConversationSettingItem.ConversationSettingItemType.EMOJI_LARGE) {
                emojiSize = EmojiSize.LARGE;
            }
            final EmojiSize selectedEmojiSize = emojiSize;
            emojiSizeViewHolder.itemView.setOnClickListener(
                    view -> mOnConversationSettingsClickListener.onUpdateEmojiSize(selectedEmojiSize));
            TextStyle textStyle = Design.getSampleEmojiFont(mListActivity, mListActivity.getTwinmeApplication(), emojiSize);
            emojiSizeViewHolder.onBind(item.getText(), textStyle, emojiFontSize == emojiSize.ordinal());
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
        return viewType != TITLE && viewType != SEPARATOR;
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
        } else if (viewType == SUBSECTION) {
            convertView = inflater.inflate(R.layout.settings_activity_item_section, parent, false);
            return new SettingSectionViewHolder(convertView);
        } else if (viewType == SEPARATOR) {
            convertView = inflater.inflate(org.twinlife.twinme.android.R.layout.separator_item, parent, false);
            return new SeparatorViewHolder(convertView, false);
        } else {
            convertView = inflater.inflate(R.layout.conversation_settings_activity_emoji_size_item, parent, false);
            return new EmojiSizeViewHolder(convertView);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

        int position = viewHolder.getBindingAdapterPosition();
        if (position != RecyclerView.NO_POSITION && getItemViewType(position) == TITLE &&
                viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(mItems.get(position).getText(), true);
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
        if (position != RecyclerView.NO_POSITION && getItemViewType(position) == TITLE &&
                viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(mItems.get(position).getText(), true);
        }
    }

    private void initItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initItems");
        }

        mItems.add(new UIConversationSettingItem(UIConversationSettingItem.ConversationSettingItemType.SEPARATOR, ""));
        mItems.add(new UIConversationSettingItem(UIConversationSettingItem.ConversationSettingItemType.COLORS_BACKGROUND,
                mListActivity.getString(R.string.conversation_settings_view_background_colors)));
        mItems.add(new UIConversationSettingItem(UIConversationSettingItem.ConversationSettingItemType.EMOJI_TITLE,
                mListActivity.getString(R.string.conversation_settings_view_emoji_size)));
        mItems.add(new UIConversationSettingItem(UIConversationSettingItem.ConversationSettingItemType.EMOJI_SMALL,
                mListActivity.getString(R.string.personalization_view_font_small)));
        mItems.add(new UIConversationSettingItem(UIConversationSettingItem.ConversationSettingItemType.EMOJI_STANDARD,
                mListActivity.getString(R.string.conversation_view_reduce_menu_lower)));
        mItems.add(new UIConversationSettingItem(UIConversationSettingItem.ConversationSettingItemType.EMOJI_LARGE,
                mListActivity.getString(R.string.personalization_view_font_large)));
    }
}
