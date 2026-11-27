/*
 *  Copyright (c) 2023-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.cleanupActivity;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.ui.settingsActivity.SettingSectionViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.viewHolders.SeparatorViewHolder;

import java.util.ArrayList;
import java.util.List;

public class TypeCleanUpAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "TypeCleanUpAdapter";
    private static final boolean DEBUG = false;

    public interface OnTypeCleanupClickListener {

        void onLocalCleanUpClick();

        void onBothCleanUpClick();

        void onResetConversationClick();
    }

    private final TypeCleanUpActivity mCleanupActivity;

    private final OnTypeCleanupClickListener mOnTypeCleanupClickListener;

    private static final int INFO = 0;
    private static final int SUBSECTION = 1;
    private static final int SEPARATOR = 2;

    @NonNull
    private final List<UITypeCleanUpItem> mItems = new ArrayList<>();

    public TypeCleanUpAdapter(@NonNull final TypeCleanUpActivity listActivity, @NonNull final OnTypeCleanupClickListener onTypeCleanupClickListener) {

        mCleanupActivity = listActivity;
        mOnTypeCleanupClickListener = onTypeCleanupClickListener;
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

        UITypeCleanUpItem item = mItems.get(position);

        switch (item.getType()) {
            case LOCAL_CLEANUP:
            case BOTH_CLEANUP:
            case RESET_CONVERSATION:
                return SUBSECTION;

            case SEPARATOR:
                return SEPARATOR;

            default:
                return INFO;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        UITypeCleanUpItem item = mItems.get(position);
        int viewType = getItemViewType(position);

        if (viewType == INFO && viewHolder instanceof InformationViewHolder) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(item.getText(), true);
        } else if (viewType == SUBSECTION && viewHolder instanceof SettingSectionViewHolder) {
            SettingSectionViewHolder settingSectionViewHolder = (SettingSectionViewHolder) viewHolder;
            if (item.getType() == UITypeCleanUpItem.TypeCleanupItemType.LOCAL_CLEANUP) {
                settingSectionViewHolder.itemView.setOnClickListener(view -> mOnTypeCleanupClickListener.onLocalCleanUpClick());
                settingSectionViewHolder.onBind(item.getText(), false);
            } else if (item.getType() == UITypeCleanUpItem.TypeCleanupItemType.BOTH_CLEANUP) {
                settingSectionViewHolder.itemView.setOnClickListener(view -> mOnTypeCleanupClickListener.onBothCleanUpClick());
                settingSectionViewHolder.onBind(item.getText(), false);
            } else if (item.getType() == UITypeCleanUpItem.TypeCleanupItemType.RESET_CONVERSATION) {
                settingSectionViewHolder.itemView.setOnClickListener(view -> mOnTypeCleanupClickListener.onResetConversationClick());
                settingSectionViewHolder.onBind(item.getText(), Design.DELETE_COLOR_RED, true);
            }
            settingSectionViewHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, false, false);
        }
    }

    @Override
    @NonNull
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mCleanupActivity.getLayoutInflater();
        View convertView;

        if (viewType == INFO) {
            convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
            return new InformationViewHolder(convertView);
        } else if (viewType == SEPARATOR) {
            convertView = inflater.inflate(org.twinlife.twinme.android.R.layout.separator_item, parent, false);
            return new SeparatorViewHolder(convertView, false);
        } else {
            convertView = inflater.inflate(R.layout.settings_activity_item_section, parent, false);
            return new SettingSectionViewHolder(convertView);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

    }

    private void initItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initItems");
        }

        mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.SEPARATOR, ""));
        mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.LOCAL_CLEANUP, mCleanupActivity.getString(R.string.cleanup_view_local_cleanup)));
        mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.LOCAL_CLEANUP_INFORMATION, mCleanupActivity.getString(R.string.cleanup_view_info)));
        mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.SEPARATOR, ""));
        mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.BOTH_CLEANUP, mCleanupActivity.getString(R.string.cleanup_view_both_clean)));
        mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.BOTH_CLEANUP_INFORMATION, mCleanupActivity.getString(R.string.cleanup_view_info_both)));

        if (mCleanupActivity.showResetConversation()) {
            mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.SEPARATOR, ""));
            mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.RESET_CONVERSATION, mCleanupActivity.getString(R.string.main_view_reset_conversation_title)));
            mItems.add(new UITypeCleanUpItem(UITypeCleanUpItem.TypeCleanupItemType.RESET_CONVERSATION_INFORMATION, mCleanupActivity.getString(R.string.cleanup_view_reset_conversation_message)));
        }
    }
}
