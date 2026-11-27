/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.authenticator;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.models.Authenticator;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.SectionTitleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class AuthenticatorAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "AuthenticatorAdapter";
    private static final boolean DEBUG = false;

    private static final int SECTION = 0;
    private static final int AUTHENTICATOR = 1;

    private final AuthenticatorActivity mActivity;

    @NonNull
    private final List<UIAuthenticatorItem> mItems = new ArrayList<>();

    AuthenticatorAdapter(@NonNull AuthenticatorActivity listActivity) {

        mActivity = listActivity;
        setHasStableIds(false);
    }

    public void updateAuthenticators(@NonNull final List<Authenticator> authenticators) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateAuthenticators: authenticators=" + authenticators);
        }

        mItems.clear();
        if (!authenticators.isEmpty()) {
            mItems.add(new UIAuthenticatorItem(UIAuthenticatorItem.AuthenticatorItemType.SECTION, null));
            for (Authenticator authenticator : authenticators) {
                mItems.add(new UIAuthenticatorItem(UIAuthenticatorItem.AuthenticatorItemType.AUTHENTICATOR, authenticator));
            }
        }
        //noinspection notifyDataSetChanged
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {

        return mItems.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: position=" + position);
        }

        UIAuthenticatorItem item = mItems.get(position);
        if (item.getType() == UIAuthenticatorItem.AuthenticatorItemType.SECTION) {
            return SECTION;
        }
        return AUTHENTICATOR;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: viewType=" + viewType);
        }

        LayoutInflater inflater = mActivity.getLayoutInflater();
        if (viewType == SECTION) {
            View view = inflater.inflate(R.layout.section_title_item, parent, false);
            return new SectionTitleViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.authenticator_activity_item, parent, false);
            return new AuthenticatorViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: position=" + position);
        }

        UIAuthenticatorItem item = mItems.get(position);

        if (item.getType() == UIAuthenticatorItem.AuthenticatorItemType.SECTION && viewHolder instanceof SectionTitleViewHolder) {
            SectionTitleViewHolder sectionTitleViewHolder = (SectionTitleViewHolder) viewHolder;
            sectionTitleViewHolder.onBind(mActivity.getString(org.twinlife.twinme.android.R.string.authenticator_view_paired_sites), true);
        } else if (item.getType() == UIAuthenticatorItem.AuthenticatorItemType.AUTHENTICATOR && viewHolder instanceof AuthenticatorViewHolder) {
            Authenticator authenticator = item.getAuthenticator();
            if (authenticator != null) {
                AuthenticatorViewHolder authenticatorViewHolder = (AuthenticatorViewHolder) viewHolder;
                authenticatorViewHolder.onBind(item, position == mItems.size() - 1);
                authenticatorViewHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, position > 1, position < mItems.size() - 1);
            }
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

        if (viewHolder instanceof AuthenticatorViewHolder) {
            ((AuthenticatorViewHolder) viewHolder).onViewRecycled();
        }
    }
}
