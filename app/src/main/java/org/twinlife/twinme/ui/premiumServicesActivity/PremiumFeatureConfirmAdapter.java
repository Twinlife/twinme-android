/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.premiumServicesActivity;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.ui.Settings;

import java.util.ArrayList;
import java.util.List;

public class PremiumFeatureConfirmAdapter extends RecyclerView.Adapter<BottomSheetActionViewHolder> {
    private static final String LOG_TAG = "PremiumFeatureConfirmAdapter";
    private static final boolean DEBUG = false;

    public interface PremiumFeatureListener {
        void onActionClick(@NonNull UIBottomSheetActionItem item);
    }

    @NonNull
    private final PremiumFeatureListener mListener;

    private boolean mShowWallet;

    @NonNull
    private final List<UIBottomSheetActionItem> mItems = new ArrayList<>();

    public PremiumFeatureConfirmAdapter(@NonNull final PremiumFeatureListener listener, boolean showWallet) {

        mListener = listener;
        mShowWallet = showWallet;

        loadItems();
    }

    @NonNull
    @Override
    public BottomSheetActionViewHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: " + viewType);
        }

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.bottom_sheet_action_item, parent, false);
        return new BottomSheetActionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final BottomSheetActionViewHolder viewHolder, final int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: " + position);
        }

        UIBottomSheetActionItem item = mItems.get(position);
        viewHolder.bind(item);
        viewHolder.itemView.setOnClickListener(view -> mListener.onActionClick(item));
    }

    @Override
    public int getItemCount() {

        return mItems.size();
    }

    private void loadItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "loadItems");
        }

        mItems.add(new UIBottomSheetActionItem(UIBottomSheetActionItem.Type.STORE));

        if (mShowWallet) {
            mItems.add(new UIBottomSheetActionItem(UIBottomSheetActionItem.Type.WALLET));
        }

        mItems.add(new UIBottomSheetActionItem(UIBottomSheetActionItem.Type.PREMIUM));
    }
}
