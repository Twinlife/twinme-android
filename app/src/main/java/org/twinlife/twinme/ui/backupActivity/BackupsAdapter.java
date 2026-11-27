/*
 *  Copyright (c) 2025-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.backupActivity;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.viewHolders.SeparatorViewHolder;

import java.util.ArrayList;
import java.util.List;

public class BackupsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "BackupsAdapter";
    private static final boolean DEBUG = false;

    private static final int SEPARATOR = 0;
    private static final int BACKUP = 1;

    @NonNull
    private final BackupsActivity mBackupsActivity;

    @NonNull
    private final List<UIBackupInfoItem> mItems = new ArrayList<>();

    public BackupsAdapter(@NonNull final BackupsActivity backupsActivity, @NonNull final List<UIBackupInfo> backupInfos) {

        mBackupsActivity = backupsActivity;
        setBackupInfos(backupInfos);
        setHasStableIds(true);
    }

    public void setBackupInfos(@NonNull final List<UIBackupInfo> backupInfos) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setBackupInfos");
        }

        mItems.clear();
        mItems.add(new UIBackupInfoItem(null));
        for (final UIBackupInfo backupInfo : backupInfos) {
            mItems.add(new UIBackupInfoItem(backupInfo));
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
    public int getItemViewType(final int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: position=" + position);
        }

        return mItems.get(position).getBackupInfo() == null ? SEPARATOR : BACKUP;
    }

    @Override
    public void onBindViewHolder(@NonNull final RecyclerView.ViewHolder viewHolder, final int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        final UIBackupInfoItem item = mItems.get(position);
        final UIBackupInfo backupInfo = item.getBackupInfo();
        if (backupInfo != null && viewHolder instanceof BackupViewHolder) {
            final BackupViewHolder backupViewHolder = (BackupViewHolder) viewHolder;
            backupViewHolder.onBind(backupInfo);
            backupViewHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET,
                    position > 1, position < mItems.size() - 1);
        }
    }

    @Override
    @NonNull
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = (LayoutInflater) mBackupsActivity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        if (viewType == SEPARATOR) {
            final View view = inflater.inflate(org.twinlife.twinme.android.R.layout.separator_item, parent, false);
            return new SeparatorViewHolder(view, false);
        }
        final View view = inflater.inflate(R.layout.backups_activity_item, parent, false);
        return new BackupViewHolder(view);
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

    }
}
