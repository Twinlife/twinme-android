/*
 *  Copyright (c) 2019-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 *   Stephane Carrez (Stephane.Carrez@twin.life)
 */

package org.twinlife.twinme.ui.spaces;

import android.graphics.Bitmap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.models.Space;
import org.twinlife.twinme.models.SpaceSettings;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.AbstractTwinmeActivity;
import org.twinlife.twinme.ui.calls.SectionCallViewHolder;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.ui.viewHolders.SeparatorViewHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SpacesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String LOG_TAG = "SpacesAdapter";
    private static final boolean DEBUG = false;

    @NonNull
    protected final AbstractTwinmeActivity mListActivity;
    protected final int mItemHeight;
    protected final List<UISpace> mUISpaces;
    @NonNull
    private final List<UISpaceItem> mItems = new ArrayList<>();
    @NonNull
    private final OnSpaceClickListener mOnSpaceClickListener;
    @Nullable
    private final OnSpaceLongClickListener mOnSpaceLongClickListener;
    @NonNull
    private final View.OnClickListener mOnAddSpaceClickListener;
    private boolean mShowAddSpace = true;

    private static final int ADD_SPACE = 0;
    private static final int SPACE = 1;
    private static final int TITLE = 2;
    private static final int SEPARATOR = 3;

    public interface OnSpaceClickListener {
        void onSpaceClick(int position);
    }

    public interface OnSpaceLongClickListener {
        void onSpaceLongClick(int position);
    }

    public SpacesAdapter(@NonNull AbstractTwinmeActivity listActivity, int itemHeight, @NonNull List<UISpace> uiSpaces,
                         @NonNull OnSpaceClickListener onSpaceClickListener,
                         @Nullable OnSpaceLongClickListener onSpaceLongClickListener) {

        this(listActivity, itemHeight, uiSpaces, onSpaceClickListener, onSpaceLongClickListener, view -> { });
        mShowAddSpace = false;
        updateItems();
    }

    public SpacesAdapter(@NonNull AbstractTwinmeActivity listActivity, int itemHeight, @NonNull List<UISpace> uiSpaces,
                         @NonNull OnSpaceClickListener onSpaceClickListener, @Nullable OnSpaceLongClickListener onSpaceLongClickListener,
                         @NonNull View.OnClickListener onAddSpaceClickListener) {

        mOnSpaceClickListener = onSpaceClickListener;
        mOnAddSpaceClickListener = onAddSpaceClickListener;
        mOnSpaceLongClickListener = onSpaceLongClickListener;
        mListActivity = listActivity;
        mItemHeight = itemHeight;
        mUISpaces = uiSpaces;

        setHasStableIds(false);
        updateItems();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateViewHolder: parent=" + parent + " viewType=" + viewType);
        }

        LayoutInflater inflater = mListActivity.getLayoutInflater();
        if (viewType == SEPARATOR) {
            View convertView = inflater.inflate(org.twinlife.twinme.android.R.layout.separator_item, parent, false);
            return new SeparatorViewHolder(convertView, false);
        } else if (viewType == TITLE) {
            View convertView = inflater.inflate(R.layout.calls_fragment_section_call_item, parent, false);
            return new SectionCallViewHolder(convertView, null);
        } else if (viewType == ADD_SPACE) {
            View convertView = inflater.inflate(R.layout.spaces_fragment_add_space_item, parent, false);
            convertView.setOnClickListener(mOnAddSpaceClickListener);
            return new AddSpaceViewHolder(convertView);
        } else {
            View convertView = inflater.inflate(R.layout.spaces_activity_space_item, parent, false);
            SpaceViewHolder uiSpaceViewHolder = new SpaceViewHolder(convertView);

            convertView.setOnClickListener(v -> {
                int position = uiSpaceViewHolder.getBindingAdapterPosition();
                if (position >= 0 && position < mItems.size()) {
                    UISpace uiSpace = mItems.get(position).getSpace();
                    if (uiSpace != null) {
                        int spacePosition = mUISpaces.indexOf(uiSpace);
                        if (spacePosition >= 0) {
                            mOnSpaceClickListener.onSpaceClick(spacePosition);
                        }
                    }
                }
            });

            convertView.setOnLongClickListener(v -> {
                int position = uiSpaceViewHolder.getBindingAdapterPosition();
                if (position >= 0 && position < mItems.size() && mOnSpaceLongClickListener != null) {
                    UISpace uiSpace = mItems.get(position).getSpace();
                    if (uiSpace != null) {
                        int spacePosition = mUISpaces.indexOf(uiSpace);
                        if (spacePosition >= 0) {
                            mOnSpaceLongClickListener.onSpaceLongClick(spacePosition);
                        }
                    }
                }
                return true;
            });

            return uiSpaceViewHolder;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBindViewHolder: viewHolder=" + viewHolder + " position=" + position);
        }

        if (viewHolder instanceof SectionCallViewHolder) {
            ((SectionCallViewHolder) viewHolder).onBind(mListActivity.getString(R.string.spaces_view_title),
                    false, false, true);
        } else if (viewHolder instanceof AddSpaceViewHolder) {
            AddSpaceViewHolder addSpaceViewHolder = (AddSpaceViewHolder) viewHolder;
            addSpaceViewHolder.setDisplayMode(AbstractViewHolder.DisplayMode.INSET);
            addSpaceViewHolder.onBind(mListActivity.getString(R.string.spaces_view_create_new_space), mListActivity.getString(R.string.premium_services_view_space_subtitle), R.drawable.action_bar_add_space, 0);
            addSpaceViewHolder.configureContainer(Design.ADD_CONTAINER_BACKGROUND_COLOR, AbstractViewHolder.DisplayMode.INSET, false, false);
        } else if (viewHolder instanceof SpaceViewHolder) {
            SpaceViewHolder spaceViewHolder = (SpaceViewHolder) viewHolder;
            UISpace uiSpace = mItems.get(position).getSpace();
            if (uiSpace != null) {
                boolean hideSeparator = position + 1 == mItems.size();
                spaceViewHolder.onBind(uiSpace, hideSeparator);
            }
        }
    }

    @Override
    public int getItemCount() {

        updateItems();
        return mItems.size();
    }

    @Override
    public int getItemViewType(int position) {

        switch (mItems.get(position).getType()) {
            case SEPARATOR:
                return SEPARATOR;

            case ADD_SPACE:
                return ADD_SPACE;

            case TITLE:
                return TITLE;

            default:
                return SPACE;
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder viewHolder) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled: viewHolder=" + viewHolder);
        }

        if (viewHolder instanceof SectionCallViewHolder) {
            ((SectionCallViewHolder) viewHolder).onViewRecycled();
        } else if (viewHolder instanceof AddSpaceViewHolder) {
            ((AddSpaceViewHolder) viewHolder).onViewRecycled();
        } else if (viewHolder instanceof SpaceViewHolder) {
            ((SpaceViewHolder) viewHolder).onViewRecycled();
        }
    }

    public void setShowAddSpace(boolean showAddSpace) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setShowAddSpace: showAddSpace=" + showAddSpace);
        }

        mShowAddSpace = showAddSpace;
        updateItems();
    }

    public List<UISpace> getUISpaces() {
        return mUISpaces;
    }

    private void updateItems() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateItems");
        }

        mItems.clear();
        if (mShowAddSpace && !mUISpaces.isEmpty()) {
            mItems.add(new UISpaceItem(UISpaceItem.SpaceItemType.SEPARATOR, null));
            mItems.add(new UISpaceItem(UISpaceItem.SpaceItemType.ADD_SPACE, null));
            mItems.add(new UISpaceItem(UISpaceItem.SpaceItemType.TITLE, null));
        }
        for (UISpace uiSpace : mUISpaces) {
            mItems.add(new UISpaceItem(UISpaceItem.SpaceItemType.SPACE, uiSpace));
        }
    }

    /**
     * Update the contact in the list.
     *
     * @param space the contact to update or add.
     * @return the UI space that was created.
     */
    public UISpace updateUISpace(Space space, Bitmap avatar, Bitmap profileAvatar) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateUISpace: space=" + space);
        }

        UISpace uiSpace = null;
        for (UISpace lUISpace : mUISpaces) {
            if (lUISpace.getSpace().getId().equals(space.getId())) {
                uiSpace = lUISpace;

                break;
            }
        }

        SpaceSettings spaceSettings = space.getSpaceSettings();
        if (space.getSpaceSettings().getBoolean(SpaceSettingProperty.PROPERTY_DEFAULT_APPEARANCE_SETTINGS, true)) {
            spaceSettings = mListActivity.getTwinmeContext().getDefaultSpaceSettings();
        }

        if (uiSpace != null) {
            mUISpaces.remove(uiSpace);
            uiSpace.update(mListActivity.getTwinmeApplication(), space, avatar, profileAvatar, spaceSettings);
        } else {
            uiSpace = new UISpace(mListActivity.getTwinmeApplication(), space, avatar, profileAvatar, spaceSettings);
        }

        boolean added = false;
        String spaceName = uiSpace.getNameSpace();
        if (spaceName !=  null) {

            // TBD Sort using id order when name are equals
            int size = mUISpaces.size();
            for (int i = 0; i < size; i++) {
                String name = mUISpaces.get(i).getNameSpace();
                if (name != null && name.compareToIgnoreCase(spaceName) > 0) {
                    mUISpaces.add(i, uiSpace);
                    added = true;
                    break;
                }
            }
        }

        if (!added) {
            mUISpaces.add(uiSpace);
        }
        updateItems();
        return uiSpace;
    }

    /**
     * Remove the contact from the list.
     *
     * @param space the contact to remove.
     * @return True if the contact was removed and false if it was not found.
     */
    public boolean removeUISpace(@NonNull Space space) {

        return removeUISpace(space.getId());
    }

    public boolean removeUISpace(UUID spaceId) {
        if (DEBUG) {
            Log.d(LOG_TAG, "removeUISpace: spaceId=" + spaceId);
        }

        for (UISpace item : mUISpaces) {
            if (item.getSpace().getId().equals(spaceId)) {
                mUISpaces.remove(item);
                updateItems();
                return true;
            }
        }
        return false;
    }

    /**
     * Get the list of spaces.
     *
     * @return the list of spaces.
     */
    @NonNull
    public List<Space> getSpaces() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getSpaces");
        }

        final List<Space> result = new ArrayList<>();

        for (UISpace item : mUISpaces) {
            result.add(item.getSpace());
        }
        return result;
    }
}
