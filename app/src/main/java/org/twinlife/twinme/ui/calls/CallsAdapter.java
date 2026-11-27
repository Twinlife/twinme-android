/*
 *  Copyright (c) 2019-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.calls;

import android.graphics.Bitmap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.models.CallReceiver;
import org.twinlife.twinme.models.Originator;
import org.twinlife.twinme.models.Profile;
import org.twinlife.twinme.services.AbstractTwinmeService;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.TwinmeApplication;
import org.twinlife.twinme.ui.externalCallActivity.UICallReceiver;
import org.twinlife.twinme.ui.mainActivity.MainActivity;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.users.UIContactViewHolder;
import org.twinlife.twinme.ui.users.UIOriginator;
import org.twinlife.twinme.ui.viewHolders.SeparatorViewHolder;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

public class CallsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "CallsAdapter";
    private static final boolean DEBUG = false;

    private static final int NB_CALL_RECEIVER = 3;

    private static final float DESIGN_ITEM_VIEW_HEIGHT = 126f;

    @NonNull
    private final OnCallClickListener mOnCallClickListener;

    @NonNull
    private final MainActivity mListActivity;

    @NonNull
    private final AbstractTwinmeService mService;

    @NonNull
    private final List<UICall> mUICalls;
    @NonNull
    private final List<UICallReceiver> mUICallReceivers;
    @Nullable
    private UICallReceiver mCallReceiverTransfer;
    @NonNull
    private final List<UICallItem> mItems = new ArrayList<>();

    private static final int TITLE = 0;
    private static final int ADD_EXTERNAL_CALL = 1;
    private static final int EXTERNAL_CALL = 2;
    private static final int CALL = 3;
    private static final int SEPARATOR = 4;

    private boolean mDisplayAllCallReceiver = false;
    private int mNbCallReceiverToDisplay = 0;

    public interface OnCallClickListener {

        void onCallClick(UICall uiCall);

        void onAddExternalCallClick();

        void onDisplayAllExternalCallClick();

        void onExternalCallClick(UICallReceiver uiCallReceiver);
    }

    public CallsAdapter(@NonNull MainActivity listActivity, @NonNull AbstractTwinmeService service,
                        @NonNull List<UICall> uiCalls, @NonNull List<UICallReceiver> uiCallReceivers, @NonNull OnCallClickListener onCallClickListener) {

        mService = service;
        mOnCallClickListener = onCallClickListener;
        mListActivity = listActivity;
        mUICalls = uiCalls;
        mUICallReceivers = uiCallReceivers;

        setHasStableIds(false);
        updateItems();
    }

    public void refresh() {
        if (DEBUG) {
            Log.d(LOG_TAG, "refresh");
        }

        updateItems();
        notifyDataSetChanged();
    }

    public int getFirstCallPosition() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getFirstCallPosition");
        }

        return mNbCallReceiverToDisplay + 4 + (mCallReceiverTransfer == null ? 0 : 2);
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

        UICallItem item = mItems.get(position);
        switch (item.getType()) {
            case SECTION_EXTERNAL_CALLS:
            case SECTION_TRANSFER_CALL:
            case SECTION_LAST_CALLS:
                return TITLE;

            case ADD_EXTERNAL_CALL:
                return ADD_EXTERNAL_CALL;

            case EXTERNAL_CALL:
            case TRANSFER_CALL:
                return EXTERNAL_CALL;

            case SEPARATOR:
                return SEPARATOR;

            default:
                return CALL;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mListActivity.getLayoutInflater();
        View convertView;

        if (viewType == TITLE) {
            convertView = inflater.inflate(R.layout.calls_fragment_section_call_item, parent, false);
            return new SectionCallViewHolder(convertView, mOnCallClickListener);
        } else if (viewType == ADD_EXTERNAL_CALL) {
            convertView = inflater.inflate(R.layout.calls_fragment_add_external_call_item, parent, false);
            return new AddExternalCallViewHolder(convertView);
        } else if (viewType == EXTERNAL_CALL) {
            convertView = inflater.inflate(org.twinlife.twinme.android.R.layout.contacts_fragment_contact_item, parent, false);
            ViewGroup.LayoutParams layoutParams = convertView.getLayoutParams();
            layoutParams.height = (int) (DESIGN_ITEM_VIEW_HEIGHT * Design.HEIGHT_RATIO);
            convertView.setLayoutParams(layoutParams);
            return new UIContactViewHolder<>(mService, convertView,
                    org.twinlife.twinme.android.R.id.contacts_fragment_contact_item_container_view, org.twinlife.twinme.android.R.id.contacts_fragment_contact_item_name_view,
                    org.twinlife.twinme.android.R.id.contacts_fragment_contact_item_avatar_view, 0, 0,
                    org.twinlife.twinme.android.R.id.contacts_fragment_contact_item_tag_image_view,
                    org.twinlife.twinme.android.R.id.contacts_fragment_contact_item_conference_image_view,
                    org.twinlife.twinme.android.R.id.contacts_fragment_contact_item_certified_image_view,
                    org.twinlife.twinme.android.R.id.contacts_fragment_contact_item_separator_view, Design.FONT_REGULAR34);
        } else if (viewType == SEPARATOR) {
            convertView = inflater.inflate(org.twinlife.twinme.android.R.layout.separator_item, parent, false);
            return new SeparatorViewHolder(convertView, false);
        } else {
            convertView = inflater.inflate(R.layout.calls_fragment_call_item, parent, false);
            return new CallViewHolder(mService, convertView);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        int viewType = getItemViewType(position);
        UICallItem item = mItems.get(position);

        if (viewType == TITLE && viewHolder instanceof SectionCallViewHolder) {
            SectionCallViewHolder sectionCallViewHolder = (SectionCallViewHolder) viewHolder;
            if (item.getType() == UICallItem.CallItemType.SECTION_TRANSFER_CALL) {
                sectionCallViewHolder.onBind(mListActivity.getString(R.string.premium_services_view_transfert_title), false, false, true);
            } else if (item.getType() == UICallItem.CallItemType.SECTION_EXTERNAL_CALLS) {
                boolean showRightView = !mDisplayAllCallReceiver && mUICallReceivers.size() > NB_CALL_RECEIVER;
                sectionCallViewHolder.onBind(mListActivity.getString(R.string.premium_services_view_click_to_call_title), showRightView, mNbCallReceiverToDisplay == 0, true);
                sectionCallViewHolder.mRightView.setOnClickListener(v -> {
                    mDisplayAllCallReceiver = true;
                    updateIndexes();
                    notifyDataSetChanged();
                });
            } else {
                sectionCallViewHolder.onBind(mListActivity.getString(R.string.show_contact_view_history_title), false, false, true);
            }
        } else if (viewType == ADD_EXTERNAL_CALL && viewHolder instanceof AddExternalCallViewHolder) {
            AddExternalCallViewHolder addExternalCallViewHolder = (AddExternalCallViewHolder) viewHolder;
            addExternalCallViewHolder.itemView.setOnClickListener(view -> mOnCallClickListener.onAddExternalCallClick());
            addExternalCallViewHolder.onBind(mListActivity.getString(R.string.calls_view_create_call_link_title), mListActivity.getString(R.string.calls_view_create_call_link_subtitle));
            addExternalCallViewHolder.configureContainer(Design.ADD_CONTAINER_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, false, false);
        } else if (viewType == EXTERNAL_CALL && viewHolder instanceof UIContactViewHolder) {
            UIContactViewHolder<UIOriginator> externalCallViewHolder = (UIContactViewHolder<UIOriginator>) viewHolder;
            UICallReceiver callReceiver = item.getCallReceiver();
            final boolean hasNext = position + 1 < mItems.size() & isExternalItem(position + 1);
            if (callReceiver != null) {
                externalCallViewHolder.itemView.setOnClickListener(v -> mOnCallClickListener.onExternalCallClick(callReceiver));
                externalCallViewHolder.onBind(mListActivity, callReceiver, !hasNext);
            }
            configureContainer(externalCallViewHolder, position, Design.WHITE_COLOR);

        } else {
            if (!(viewHolder instanceof CallViewHolder)) {
                return;
            }

            CallViewHolder callViewHolder = (CallViewHolder) viewHolder;
            boolean hideSeparator = position == mItems.size() - 1;
            UICall call = item.getCall();
            if (call != null) {
                callViewHolder.itemView.setOnClickListener(v -> mOnCallClickListener.onCallClick(call));
                callViewHolder.onBind(mListActivity, call, hideSeparator);
                configureContainer(callViewHolder, position, Design.WHITE_COLOR);
            }
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

        if (viewHolder instanceof CallViewHolder) {
            ((CallViewHolder) viewHolder).onViewRecycled();
        }
    }

    private void configureContainer(@NonNull AbstractViewHolder viewHolder, int position, int color) {
        if (DEBUG) {
            Log.d(LOG_TAG, "configureContainer: position=" + position);
        }

        final boolean hasPrevious = position > 0 && isContainerItem(position - 1);
        final boolean hasNext = position + 1 < mItems.size() & isContainerItem(position + 1);
        viewHolder.configureContainer(color, AbstractViewHolder.DisplayMode.FULL_WIDTH, hasPrevious, hasNext);
    }

    private boolean isContainerItem(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "isContainerItem: position=" + position);
        }

        if (position < 0 || position >= mItems.size()) {
            return false;
        }

        final UICallItem.CallItemType type = mItems.get(position).getType();
        return type == UICallItem.CallItemType.ADD_EXTERNAL_CALL;
    }

    private boolean isExternalItem(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "isContainerItem: position=" + position);
        }

        if (position < 0 || position >= mItems.size()) {
            return false;
        }

        final UICallItem.CallItemType type = mItems.get(position).getType();
        return type == UICallItem.CallItemType.TRANSFER_CALL || type == UICallItem.CallItemType.EXTERNAL_CALL;
    }

    public void setCallReceivers(@NonNull List<CallReceiver> callReceivers) {

        mNbCallReceiverToDisplay = 0;
        mUICallReceivers.clear();
        for (CallReceiver callReceiver : callReceivers) {
            updateUICallReceiver(callReceiver);
        }

        updateIndexes();
    }

    public void setCallReceiverTransfer(@Nullable CallReceiver callReceiver) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setCallReceiverTransfer: callReceiver=" + callReceiver);
        }

        mCallReceiverTransfer = callReceiver == null ? null : create(mListActivity.getTwinmeApplication(), callReceiver, null);
        updateItems();
    }

    /**
     * Update the callReceiver in the list.
     *
     * @param callReceiver the callReceiver to update or add.
     */
    public void updateUICallReceiver(CallReceiver callReceiver) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateUICallReceiver: callReceiver=" + callReceiver);
        }

        UICallReceiver uiCallReceiver = null;
        for (UICallReceiver lUICallReceiver : mUICallReceivers) {
            if (lUICallReceiver.getContact().getId().equals(callReceiver.getId())) {
                uiCallReceiver = lUICallReceiver;
                break;
            }
        }

        if (uiCallReceiver != null) {
            mUICallReceivers.remove(uiCallReceiver);
            uiCallReceiver.update(mListActivity.getTwinmeApplication(), callReceiver, null);
        } else {
            uiCallReceiver = create(mListActivity.getTwinmeApplication(), callReceiver, null);
        }

        boolean added = false;
        int size = mUICallReceivers.size();

        long callReceiverDate = callReceiver.getCreationDate();
        for (int i = 0; i < size; i++) {
            CallReceiver lCallReceiver = (CallReceiver) mUICallReceivers.get(i).getContact();
            if (lCallReceiver.getCreationDate() < callReceiverDate) {
                mUICallReceivers.add(i, uiCallReceiver);
                added = true;
                break;
            }
        }

        if (!added) {
            mUICallReceivers.add(uiCallReceiver);
        }

        updateIndexes();
    }

    public UICallReceiver create(TwinmeApplication application, Originator originator, Bitmap avatar) {

        return new UICallReceiver(application, originator, avatar);
    }

    public void removeUICallReceiver(UUID originatorId) {
        if (DEBUG) {
            Log.d(LOG_TAG, "removeUICallReceiver: originatorId=" + originatorId);
        }

        for (UICallReceiver uiCallReceiver : mUICallReceivers) {
            if (uiCallReceiver.getContact().getId().equals(originatorId)) {
                mUICallReceivers.remove(uiCallReceiver);
                break;
            }
        }

        updateIndexes();
    }

    private void updateIndexes() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateIndexes");
        }

        if (!mDisplayAllCallReceiver && mUICallReceivers.size() > NB_CALL_RECEIVER) {
            mNbCallReceiverToDisplay = NB_CALL_RECEIVER;
        } else {
            mNbCallReceiverToDisplay = mUICallReceivers.size();
        }

        refresh();
    }

    private void updateItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateItems");
        }

        mItems.clear();

        Profile profile = mListActivity.getProfile();
        if (profile == null) {
            return;
        }

        mItems.add(new UICallItem(UICallItem.CallItemType.SEPARATOR, null, null));
        mItems.add(new UICallItem(UICallItem.CallItemType.ADD_EXTERNAL_CALL, null, null));

        if (mCallReceiverTransfer != null) {
            mItems.add(new UICallItem(UICallItem.CallItemType.SECTION_TRANSFER_CALL, null, null));
            mItems.add(new UICallItem(UICallItem.CallItemType.TRANSFER_CALL, mCallReceiverTransfer, null));
        }

        mItems.add(new UICallItem(UICallItem.CallItemType.SECTION_EXTERNAL_CALLS, null, null));

        final int nbCallReceivers = Math.min(mNbCallReceiverToDisplay, mUICallReceivers.size());
        for (int i = 0; i < nbCallReceivers; i++) {
            mItems.add(new UICallItem(UICallItem.CallItemType.EXTERNAL_CALL, mUICallReceivers.get(i), null));
        }

        if (!mUICalls.isEmpty()) {
            mItems.add(new UICallItem(UICallItem.CallItemType.SECTION_LAST_CALLS, null, null));
            for (UICall call : mUICalls) {
                mItems.add(new UICallItem(UICallItem.CallItemType.CALL, null, call));
            }
        }
    }

    /**
     * Get the list of call receiver.
     *
     * @return the list of call receiver.
     */
    public List<UICallReceiver> getCallReceivers() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getCallReceivers");
        }

        return mUICallReceivers;
    }

    @Nullable
    public UICallReceiver getCallReceiver(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getCallReceiver: position=" + position);
        }

        if (position < 0 || position >= mItems.size()) {
            return null;
        }
        return mItems.get(position).getCallReceiver();
    }

    public boolean isTransferCall(int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "isTransferCall: position=" + position);
        }

        return position >= 0 && position < mItems.size() && mItems.get(position).getType() == UICallItem.CallItemType.TRANSFER_CALL;
    }
}
