/*
 *  Copyright (c) 2023-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.cleanupActivity;

import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.exportActivity.ExportContentViewHolder;
import org.twinlife.twinme.ui.exportActivity.UIExport;
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.List;
import java.util.ArrayList;

public class CleanUpAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "CleanUpAdapter";
    private static final boolean DEBUG = false;

    public interface OnCleanupClickListener {

        void onContentClick(UIExport export);

        void onSelectExpiration();
    }

    private final CleanUpActivity mCleanupActivity;

    private final OnCleanupClickListener mOnCleanupClickListener;

    private static final int TITLE = 0;
    private static final int INFO = 1;
    private static final int CONTENT = 2;
    private static final int ACTION = 3;
    private static final int STORAGE = 4;
    private static final int STORAGE_CHART = 5;
    private static final int VALUE = 6;
    private static final int SWITCH = 7;

    @NonNull
    private final List<UICleanUpItem> mItems = new ArrayList<>();
    @NonNull
    private List<UIExport> mExports;
    @NonNull
    private List<UIStorage> mStorages;
    @NonNull
    private UICleanUpExpiration mUICleanUpExpiration;
    private final CleanupSwitchViewHolder.Observer mCleanupExpirationSwitchObserver;

    public CleanUpAdapter(@NonNull final CleanUpActivity listActivity,
                          @NonNull final List<UIExport> exports,
                          @NonNull final List<UIStorage> storages,
                          @NonNull final UICleanUpExpiration cleanUpExpiration,
                          @NonNull final OnCleanupClickListener onCleanupClickListener,
                          @NonNull final CleanupSwitchViewHolder.Observer cleanupExpirationSwitchObserver) {

        mCleanupActivity = listActivity;
        mExports = exports;
        mStorages = storages;
        mUICleanUpExpiration = cleanUpExpiration;
        mOnCleanupClickListener = onCleanupClickListener;
        mCleanupExpirationSwitchObserver = cleanupExpirationSwitchObserver;

        loadItems();
    }

    public void updateData(List<UIExport> exports, List<UIStorage> storages) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setExports: " + exports);
        }

        mExports = exports;
        mStorages = storages;
        loadItems();
        notifyItemRangeChanged(0, mItems.size());
    }

    public void setCleanUpExpiration(UICleanUpExpiration cleanUpExpiration) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setCleanUpExpiration: " + cleanUpExpiration);
        }

        mUICleanUpExpiration = cleanUpExpiration;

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
    public int getItemViewType(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: " + position);
        }

        UICleanUpItem item = mItems.get(position);

        switch (item.getType()) {
            case STORAGE_TITLE:
            case CONTENT_TITLE:
            case EXPIRATION_TITLE:
                return TITLE;

            case CONTENT_INFORMATION:
            case CONTENT_FILE_INFORMATION:
            case CONTENT_MESSAGES_INFORMATION:
                return INFO;

            case STORAGE_CHART:
                return STORAGE_CHART;

            case CLEAN_ACTION:
                return ACTION;

            case EXPIRATION_ALL:
                return SWITCH;

            case EXPIRATION_CUSTOM:
                return VALUE;

            case CONTENT:
                return CONTENT;

            default:
                return STORAGE;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        UICleanUpItem item = mItems.get(position);
        int viewType = getItemViewType(position);

        if (viewHolder instanceof AbstractViewHolder) {
            final AbstractViewHolder containerHolder = (AbstractViewHolder) viewHolder;
            final boolean hasPrevious = position > 0 && isContainerItem(position - 1);
            final boolean hasNext = position + 1 < mItems.size() && isContainerItem(position + 1);
            containerHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, hasPrevious, hasNext);
        }

        if (viewType == TITLE && viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(item.getText(), true);
        } else if (viewType == INFO && viewHolder instanceof InformationViewHolder) {
            InformationViewHolder informationViewHolder = (InformationViewHolder) viewHolder;
            informationViewHolder.onBind(item.getText(), true);
        } else if (viewType == CONTENT && viewHolder instanceof ExportContentViewHolder) {
            ExportContentViewHolder exportContentViewHolder = (ExportContentViewHolder) viewHolder;
            UIExport export = item.getExport();
            if (export != null) {
                Drawable drawable = ResourcesCompat.getDrawable(mCleanupActivity.getResources(), export.getImage(), mCleanupActivity.getTheme());
                exportContentViewHolder.itemView.setOnClickListener(view -> mOnCleanupClickListener.onContentClick(export));
                exportContentViewHolder.onBind(export, drawable);
            }
        } else if (viewType == STORAGE && viewHolder instanceof StorageViewHolder) {
            StorageViewHolder storageViewHolder = (StorageViewHolder) viewHolder;
            UIStorage storage = item.getStorage();
            if (storage != null) {
                storageViewHolder.onBind(storage);
            }
        } else if (viewType == STORAGE_CHART && viewHolder instanceof StorageChartViewHolder) {
            StorageChartViewHolder storageChartViewHolder = (StorageChartViewHolder) viewHolder;
            storageChartViewHolder.onBind(mStorages);
        } else if (viewType == SWITCH && viewHolder instanceof CleanupSwitchViewHolder) {
            CleanupSwitchViewHolder cleanupSwitchViewHolder = (CleanupSwitchViewHolder) viewHolder;
            cleanupSwitchViewHolder.onBind(item.getText(), mUICleanUpExpiration.getExpirationType() == UICleanUpExpiration.ExpirationType.ALL);
        } else if (viewType == VALUE && viewHolder instanceof ExpirationViewHolder) {
            ExpirationViewHolder expirationViewHolder = (ExpirationViewHolder) viewHolder;
            expirationViewHolder.itemView.setOnClickListener(view -> mOnCleanupClickListener.onSelectExpiration());
            expirationViewHolder.onBind(mUICleanUpExpiration.getTitle(mCleanupActivity), mUICleanUpExpiration.getValue(mCleanupActivity));
        } else if (viewType == ACTION && viewHolder instanceof CleanUpActionViewHolder) {
            CleanUpActionViewHolder cleanUpActionViewHolder = (CleanUpActionViewHolder) viewHolder;
            cleanUpActionViewHolder.onBind(mCleanupActivity.canCleanup());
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

        if (viewType == TITLE) {
            convertView = inflater.inflate(R.layout.section_title_item, parent, false);
            return new SectionTitleViewHolder(convertView);
        } else if (viewType == INFO) {
            convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
            return new InformationViewHolder(convertView);
        } else if (viewType == CONTENT) {
            convertView = inflater.inflate(R.layout.export_activity_content_item, parent, false);
            return new ExportContentViewHolder(convertView);
        } else if (viewType == STORAGE_CHART) {
            convertView = inflater.inflate(R.layout.cleanup_activity_storage_chart_item, parent, false);
            return new StorageChartViewHolder(convertView);
        } else if (viewType == VALUE) {
            convertView = inflater.inflate(R.layout.cleanup_activity_value_item, parent, false);
            return new ExpirationViewHolder(convertView);
        } else if (viewType == SWITCH) {
            convertView = inflater.inflate(R.layout.settings_activity_item_switch, parent, false);
            return new CleanupSwitchViewHolder(convertView, mCleanupExpirationSwitchObserver);
        } else if (viewType == ACTION) {
            convertView = inflater.inflate(R.layout.cleanup_activity_action_item, parent, false);
            return new CleanUpActionViewHolder(convertView, mCleanupActivity);
        } else {
            convertView = inflater.inflate(R.layout.cleanup_activity_storage_item, parent, false);
            return new StorageViewHolder(convertView);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

        int position = viewHolder.getBindingAdapterPosition();
        if (position != RecyclerView.NO_POSITION && getItemViewType(position) == ACTION && viewHolder instanceof CleanUpActionViewHolder) {
            CleanUpActionViewHolder cleanUpActionViewHolder = (CleanUpActionViewHolder) viewHolder;
            cleanUpActionViewHolder.onBind(mCleanupActivity.canCleanup());
        }
    }

    private boolean isContainerItem(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "isContainerItem: position=" + position);
        }

        final int viewType = getItemViewType(position);
        return viewType != TITLE && viewType != INFO && viewType != ACTION;
    }

    private void loadItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initItems");
        }

        mItems.clear();
        mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.STORAGE_TITLE, mCleanupActivity.getString(R.string.cleanup_view_storage_title)));
        mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.STORAGE_CHART, null));

        for (UIStorage storage : mStorages) {
            mItems.add(new UICleanUpItem(storage));
        }

        mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.CONTENT_TITLE, mCleanupActivity.getString(R.string.export_view_content_title)));
        mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.CONTENT_INFORMATION, mCleanupActivity.getString(R.string.cleanup_view_select_content)));

        if (!mExports.isEmpty()) {
            mItems.add(new UICleanUpItem(mExports.get(0)));
            mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.CONTENT_FILE_INFORMATION,
                    mCleanupActivity.getString(mCleanupActivity.isLocalCleanUpOnly() ? R.string.cleanup_view_medias_and_files_info : R.string.cleanup_view_medias_and_files_info_both)));
        }

        if (mExports.size() > 1) {
            mItems.add(new UICleanUpItem(mExports.get(1)));
            mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.CONTENT_MESSAGES_INFORMATION, mCleanupActivity.getString(R.string.cleanup_view_messages_info)));

        }

        mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.EXPIRATION_TITLE, mCleanupActivity.getString(R.string.cleanup_view_expiration)));
        mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.EXPIRATION_ALL, mCleanupActivity.getString(R.string.cleanup_view_all)));

        if (mUICleanUpExpiration.getExpirationType() != UICleanUpExpiration.ExpirationType.ALL) {
            mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.EXPIRATION_CUSTOM, null));
        }

        mItems.add(new UICleanUpItem(UICleanUpItem.CleanUpItemType.CLEAN_ACTION, null));
    }
}
