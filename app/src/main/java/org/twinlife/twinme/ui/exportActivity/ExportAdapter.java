/*
 *  Copyright (c) 2023-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 *   Stephane Carrez (Stephane.Carrez@twin.life)
 */

package org.twinlife.twinme.ui.exportActivity;

import android.annotation.SuppressLint;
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
import org.twinlife.twinme.ui.rooms.InformationViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class ExportAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "ExportAdapter";
    private static final boolean DEBUG = false;

    public interface OnExportClickListener {

        void onExportContentClick(UIExport export);
    }

    private final ExportActivity mExportActivity;
    private final OnExportClickListener mOnExportClickListener;

    @NonNull
    private final List<UIExportItem> mItems = new ArrayList<>();
    @NonNull
    private List<UIExport> mExports;

    private boolean mIsExportInProgress = false;
    private int mProgress = 0;

    private static final int TITLE = 0;
    private static final int INFO = 1;
    private static final int EXPORT_CONTENT = 2;
    private static final int EXPORT_ACTION = 3;
    private static final int EXPORT_PROGRESS = 4;

    ExportAdapter(@NonNull final ExportActivity listActivity,
                  @NonNull final List<UIExport> exports,
                  @NonNull final OnExportClickListener onExportClickListener) {

        mExportActivity = listActivity;
        mExports = exports;
        mOnExportClickListener = onExportClickListener;
        loadItems();
    }

    void setExportProgress(int progress) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setExportProgress");
        }

        if (!mIsExportInProgress) {
            mIsExportInProgress = true;
            loadItems();
            notifyItemInserted(mItems.size() - 2);
        }

        mProgress = progress;
        notifyItemChanged(mItems.size() - 2);
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setExports(List<UIExport> exports) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setExports: " + exports);
        }

        mExports = exports;
        loadItems();
        notifyDataSetChanged();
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

        UIExportItem item = mItems.get(position);

        switch (item.getType()) {
            case CONTENT_TITLE:
                return TITLE;

            case CONTENT_INFORMATION:
            case CONTENT_INFORMATION_FOOTER:
                return INFO;

            case EXPORT_PROGRESS:
                return EXPORT_PROGRESS;

            case EXPORT_ACTION:
                return EXPORT_ACTION;

            default:
                return EXPORT_CONTENT;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        UIExportItem item = mItems.get(position);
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
            if (item.getType() == UIExportItem.ExportItemType.CONTENT_INFORMATION_FOOTER) {
                informationViewHolder.onBind(mExportActivity.getExportInformation(), false);
            } else {
                informationViewHolder.onBind(item.getText(), true);
            }
        } else if (viewType == EXPORT_CONTENT && viewHolder instanceof ExportContentViewHolder) {
            ExportContentViewHolder exportContentViewHolder = (ExportContentViewHolder) viewHolder;
            UIExport export = item.getExport();
            if (export != null) {
                Drawable drawable = ResourcesCompat.getDrawable(mExportActivity.getResources(), export.getImage(),
                        mExportActivity.getTheme());
                exportContentViewHolder.itemView.setOnClickListener(view -> mOnExportClickListener.onExportContentClick(export));
                exportContentViewHolder.onBind(export, drawable);
            }
        } else if (viewType == EXPORT_ACTION && viewHolder instanceof ExportActionViewHolder) {
            ExportActionViewHolder exportActionViewHolder = (ExportActionViewHolder) viewHolder;
            exportActionViewHolder.onBind(mExportActivity.canExport(), mExportActivity.isExportInProgress());
        } else if (viewType == EXPORT_PROGRESS && viewHolder instanceof ExportProgressViewHolder) {
            ExportProgressViewHolder exportProgressViewHolder = (ExportProgressViewHolder) viewHolder;
            exportProgressViewHolder.onBind(mProgress, item.getText());
        }
    }

    @Override
    @NonNull
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mExportActivity.getLayoutInflater();
        View convertView;

        if (viewType == TITLE) {
            convertView = inflater.inflate(R.layout.section_title_item, parent, false);
            return new SectionTitleViewHolder(convertView);
        } else if (viewType == INFO) {
            convertView = inflater.inflate(R.layout.settings_room_activity_information_item, parent, false);
            return new InformationViewHolder(convertView);
        } else if (viewType == EXPORT_CONTENT) {
            convertView = inflater.inflate(R.layout.export_activity_content_item, parent, false);
            return new ExportContentViewHolder(convertView);
        } else if (viewType == EXPORT_ACTION) {
            convertView = inflater.inflate(R.layout.export_activity_action_item, parent, false);
            return new ExportActionViewHolder(convertView, mExportActivity);
        } else {
            convertView = inflater.inflate(R.layout.export_activity_progress_item, parent, false);
            return new ExportProgressViewHolder(convertView);
        }
    }

    private boolean isContainerItem(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "isContainerItem: position=" + position);
        }

        final int viewType = getItemViewType(position);
        return viewType == EXPORT_CONTENT;
    }

    private void loadItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initItems");
        }

        mItems.clear();
        mItems.add(new UIExportItem(UIExportItem.ExportItemType.CONTENT_TITLE, mExportActivity.getString(R.string.export_view_content_title)));
        mItems.add(new UIExportItem(UIExportItem.ExportItemType.CONTENT_INFORMATION, mExportActivity.getString(R.string.export_view_select_content)));

        for (UIExport export : mExports) {
            mItems.add(new UIExportItem(export));
        }

        mItems.add(new UIExportItem(UIExportItem.ExportItemType.CONTENT_INFORMATION_FOOTER, null));

        if (mIsExportInProgress) {
            mItems.add(new UIExportItem(UIExportItem.ExportItemType.EXPORT_PROGRESS, mExportActivity.getString(R.string.export_view_do_not_leave_screen)));
        }

        mItems.add(new UIExportItem(UIExportItem.ExportItemType.EXPORT_ACTION, null));
    }
}
