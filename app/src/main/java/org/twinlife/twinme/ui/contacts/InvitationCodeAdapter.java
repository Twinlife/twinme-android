/*
 *  Copyright (c) 2025-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.contacts;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.calls.SectionCallViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.viewHolders.SeparatorViewHolder;

import java.util.ArrayList;
import java.util.List;

public class InvitationCodeAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "InvitationCodeAdapter";
    private static final boolean DEBUG = false;

    @NonNull
    private final OnInvitationCodeListener mOnInvitationCodeListener;

    @NonNull
    private final InvitationCodeActivity mInvitationCodeActivity;

    @NonNull
    private final List<UIInvitationCode> mUIInvitationCode;
    @NonNull
    private final List<UIInvitationCodeItem> mItems = new ArrayList<>();

    private static final int TITLE = 0;
    private static final int ADD_INVITATION_CODE = 1;
    private static final int INVITATION_CODE = 2;
    private static final int SEPARATOR = 3;

    public interface OnInvitationCodeListener {

        void onInvitationCodeClick(UIInvitationCode uiInvitationCode);

        void onAddInvitationCodeClick();
    }

    public InvitationCodeAdapter(@NonNull InvitationCodeActivity listActivity,
                        @NonNull List<UIInvitationCode> uiInvitationCodes, @NonNull OnInvitationCodeListener onInvitationCodeListener) {

        mOnInvitationCodeListener = onInvitationCodeListener;
        mInvitationCodeActivity = listActivity;
        mUIInvitationCode = new ArrayList<>(uiInvitationCodes);

        setHasStableIds(false);
        updateItems();
    }

    public void updateInvitationCodes(final @NonNull List<UIInvitationCode> uiInvitationCodes) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateInvitationCodes: uiInvitationCodes=" + uiInvitationCodes);
        }

        mUIInvitationCode.clear();
        mUIInvitationCode.addAll(uiInvitationCodes);
        updateItems();
    }

    @Override
    public int getItemCount() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemCount");
        }

        return mItems.size();
    }

    @Nullable
    public UIInvitationCodeItem getItem(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItem: position=" + position);
        }

        if (position < 0 || position >= mItems.size()) {
            return null;
        }

        return mItems.get(position);
    }

    @Override
    public int getItemViewType(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getItemViewType: " + position);
        }

        switch (mItems.get(position).getType()) {
            case SECTION_INVITATION_CODE:
                return TITLE;

            case ADD_INVITATION_CODE:
                return ADD_INVITATION_CODE;

            case SEPARATOR:
                return SEPARATOR;

            default:
                return INVITATION_CODE;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mInvitationCodeActivity.getLayoutInflater();
        View convertView;

        if (viewType == TITLE) {
            convertView = inflater.inflate(R.layout.calls_fragment_section_call_item, parent, false);
            return new SectionCallViewHolder(convertView, null);
        } else if (viewType == ADD_INVITATION_CODE) {
            convertView = inflater.inflate(R.layout.invitation_code_activity_add_code_item, parent, false);
            return new AddInvitationCodeViewHolder(convertView);
        } else if (viewType == SEPARATOR) {
            convertView = inflater.inflate(org.twinlife.twinme.android.R.layout.separator_item, parent, false);
            return new SeparatorViewHolder(convertView, false);
        } else {
            convertView = inflater.inflate(R.layout.invitation_code_activity_code_item, parent, false);
            return new InvitationCodeViewHolder(convertView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        int viewType = getItemViewType(position);
        UIInvitationCodeItem item = mItems.get(position);

        if (viewType == TITLE && viewHolder instanceof SectionCallViewHolder) {
            SectionCallViewHolder sectionCallViewHolder = (SectionCallViewHolder) viewHolder;
            sectionCallViewHolder.onBind(mInvitationCodeActivity.getString(R.string.invitation_code_view_history), false, false, true);
        } else if (viewType == ADD_INVITATION_CODE && viewHolder instanceof AddInvitationCodeViewHolder) {
            AddInvitationCodeViewHolder addInvitationCodeViewHolder = (AddInvitationCodeViewHolder) viewHolder;
            addInvitationCodeViewHolder.itemView.setOnClickListener(view -> mOnInvitationCodeListener.onAddInvitationCodeClick());
            String subTitle = mInvitationCodeActivity.getString(R.string.invitation_code_view_create_code_subtitle);
            if (mInvitationCodeActivity.isAuthenticatorMode()) {
                subTitle = mInvitationCodeActivity.getString(org.twinlife.twinme.android.R.string.authenticator_view_authentication_application);
            }
            addInvitationCodeViewHolder.onBind(mInvitationCodeActivity.getString(R.string.invitation_code_view_create_code), subTitle);
            addInvitationCodeViewHolder.configureContainer(Design.ADD_CONTAINER_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, false, false);
        } else if (viewType == INVITATION_CODE && viewHolder instanceof InvitationCodeViewHolder) {
            InvitationCodeViewHolder invitationCodeViewHolder = (InvitationCodeViewHolder) viewHolder;
            boolean hideSeparator = position == mItems.size() - 1;
            UIInvitationCode invitationCode = item.getInvitationCode();
            if (invitationCode != null) {
                invitationCodeViewHolder.itemView.setOnClickListener(v -> {
                    mOnInvitationCodeListener.onInvitationCodeClick(invitationCode);
                });
                invitationCodeViewHolder.onBind(invitationCode, hideSeparator);
            }

            final AbstractViewHolder containerHolder = (AbstractViewHolder) viewHolder;
            containerHolder.configureContainer(Design.BOTTOM_SHEET_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.FULL_WIDTH, false, false);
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
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

    }

    private void updateItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateItems");
        }

        mItems.clear();

        mItems.add(new UIInvitationCodeItem(UIInvitationCodeItem.InvitationCodeItemType.SEPARATOR, null));
        mItems.add(new UIInvitationCodeItem(UIInvitationCodeItem.InvitationCodeItemType.ADD_INVITATION_CODE, null));

        if (!mUIInvitationCode.isEmpty()) {
            mItems.add(new UIInvitationCodeItem(UIInvitationCodeItem.InvitationCodeItemType.SECTION_INVITATION_CODE, null));
            for (UIInvitationCode invitationCode : mUIInvitationCode) {
                mItems.add(new UIInvitationCodeItem(UIInvitationCodeItem.InvitationCodeItemType.INVITATION_CODE, invitationCode));
            }
        }

        notifyItemRangeChanged(0, mItems.size());
    }
}
