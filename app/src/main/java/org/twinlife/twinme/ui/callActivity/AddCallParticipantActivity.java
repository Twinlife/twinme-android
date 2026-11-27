/*
 *  Copyright (c) 2022-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.callActivity;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.imageview.ShapeableImageView;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinlife.util.Utils;
import org.twinlife.twinme.models.Contact;
import org.twinlife.twinme.models.Space;
import org.twinlife.twinme.services.CallParticipantService;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.AbstractTwinmeActivity;
import org.twinlife.twinme.ui.Intents;
import org.twinlife.twinme.ui.spaces.SpacesActivity;
import org.twinlife.twinme.ui.users.OnContactTouchListener;
import org.twinlife.twinme.ui.users.UIContact;
import org.twinlife.twinme.ui.users.UIContactListAdapter;
import org.twinlife.twinme.ui.users.UISelectableContact;
import org.twinlife.twinme.ui.users.UISelectableContactListAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class AddCallParticipantActivity extends AbstractTwinmeActivity implements OnContactTouchListener.OnContactObserver, CallParticipantService.Observer {
    private static final String LOG_TAG = "AddCallParticipant...";
    private static final boolean DEBUG = false;

    private static final float DESIGN_ITEM_ROUND_CORNER_RADIUS_DP = 8f;

    private static final int CHANGE_SPACE = 1;

    private static final float DESIGN_ITEM_VIEW_HEIGHT = 120f;
    private static int ITEM_VIEW_HEIGHT;

    private boolean mUIInitialized = false;
    private boolean mUIPostInitialized = false;
    private UISelectableContactListAdapter mUIContactListAdapter;
    private UIContactListAdapter mSelectedUIContactListAdapter;
    private View mBottomView;
    private ShapeableImageView mSpaceAvatarView;
    private View mNoAvatarView;
    private TextView mSpaceNameView;
    private GradientDrawable mNoAvatarGradientDrawable;
    private RecyclerView mSelectedUIContactRecyclerView;
    private RecyclerView mUIContactRecyclerView;
    private EditText mSearchEditText;
    private View mClearSearchView;
    private final List<UISelectableContact> mUIContacts = new ArrayList<>();
    private final List<UIContact> mSelectedUIContact = new ArrayList<>();
    private final List<UUID> mParticipantsUUID = new ArrayList<>();

    private CallParticipantService mCallParticipantService;

    private Space mSpace;

    private int mMaxMemberCount = 0;

    //
    // Override TwinmeActivityImpl methods
    //

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreate: savedInstanceState=" + savedInstanceState);
        }

        super.onCreate(savedInstanceState);
        Intent intent = getIntent();

        mMaxMemberCount = intent.getIntExtra(Intents.INTENT_MAX_NUMBER_COUNT, 0);
        String selectedParticipants = intent.getStringExtra(Intents.INTENT_CONTACT_SELECTION);

        if (selectedParticipants != null) {
            String[] list = selectedParticipants.split(",");
            for (String item : list) {
                UUID participantPeerTwincodeOutboundId = Utils.UUIDFromString(item);
                mParticipantsUUID.add(participantPeerTwincodeOutboundId);
            }
        }


        initViews();
    }

    @Override
    protected void onPause() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onPause");
        }

        super.onPause();

        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(mSearchEditText.getWindowToken(), 0);
        }
    }

    @Override
    protected void onResume() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onResume");
        }

        super.onResume();
    }

    @Override
    public void onApplyInsetsFinish() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onApplyInsetsFinish");
        }

        super.onApplyInsetsFinish();

        if (mBottomView != null) {
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) mBottomView.getLayoutParams();
            int bottomMargin = getBarBottomInset();
            if (marginLayoutParams.bottomMargin != bottomMargin) {
                marginLayoutParams.bottomMargin = bottomMargin;
                mBottomView.requestLayout();
            }

            marginLayoutParams = (ViewGroup.MarginLayoutParams) mUIContactRecyclerView.getLayoutParams();
            if (mSelectedUIContact.isEmpty()) {
                marginLayoutParams.bottomMargin = bottomMargin;
            } else {
                marginLayoutParams.bottomMargin = 0;
            }
        }
    }

    //
    // Override Activity methods
    //

    @Override
    protected void onDestroy() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onDestroy");
        }

        mCallParticipantService.dispose();

        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onSaveInstanceState: outState=" + outState);
        }

        super.onSaveInstanceState(outState);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onWindowFocusChanged: hasFocus=" + hasFocus);
        }

        if (hasFocus && mUIInitialized && !mUIPostInitialized) {
            postInitViews();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(@NonNull Menu menu) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateOptionsMenu: menu=" + menu);
        }

        super.onCreateOptionsMenu(menu);

        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.add_call_participant_menu, menu);

        MenuItem menuItem = menu.findItem(R.id.space_action);
        View actionView = menuItem.getActionView();
        if (actionView == null) {
            return true;
        }
        if (mCallParticipantService.numberSpaces(false) <= 1) {
            menuItem.setVisible(false);
            return true;
        }

        actionView.setPadding(Design.TOOLBAR_IMAGE_ITEM_PADDING, 0, Design.TOOLBAR_IMAGE_ITEM_PADDING, 0);
        actionView.setOnClickListener(view -> onSpaceClick());

        mSpaceAvatarView = actionView.findViewById(R.id.toolbar_space_item_avatar_view);
        if (mSpaceAvatarView != null) {
            float corner = DESIGN_ITEM_ROUND_CORNER_RADIUS_DP * Resources.getSystem().getDisplayMetrics().density;
            mSpaceAvatarView.setShapeAppearanceModel(
                    mSpaceAvatarView.getShapeAppearanceModel()
                            .toBuilder()
                            .setAllCornerSizes(corner)
                            .build());

            mSpaceAvatarView.setOnClickListener(view -> onSpaceClick());
        }

        mNoAvatarView = actionView.findViewById(R.id.toolbar_space_item_no_avatar_view);
        if (mNoAvatarView != null) {
            mNoAvatarGradientDrawable = new GradientDrawable();
            mNoAvatarGradientDrawable.mutate();
            mNoAvatarGradientDrawable.setStroke((int) (2 * Resources.getSystem().getDisplayMetrics().density), Color.WHITE);
            mNoAvatarGradientDrawable.setColor(Design.BACKGROUND_COLOR_GREY);
            mNoAvatarGradientDrawable.setShape(GradientDrawable.RECTANGLE);
            mNoAvatarView.setBackground(mNoAvatarGradientDrawable);
            mNoAvatarView.setOnClickListener(view -> onSpaceClick());
        }

        mSpaceNameView = actionView.findViewById(R.id.toolbar_space_item_no_avatar_text_view);
        if (mSpaceNameView != null) {
            mSpaceNameView.setTypeface(Design.FONT_BOLD36.typeface);
            mSpaceNameView.setTextSize(TypedValue.COMPLEX_UNIT_PX, Design.FONT_BOLD36.size);
            mSpaceNameView.setTextColor(Color.WHITE);
        }

        if (mSpace != null) {
            updateSpace();
        }

        return true;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onActivityResult requestCode=" + requestCode + " resultCode=" + resultCode + " data=" + data);
        }

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CHANGE_SPACE) {
            String value = data != null ? data.getStringExtra(Intents.INTENT_SPACE_SELECTION) : null;
            if (value != null) {
                mCallParticipantService.getSpace(UUID.fromString(value));
            }
        }
    }

    //
    // Override TwinmeActivityImpl methods
    //

    @Override
    public void onGetSpace(@NonNull Space space, @Nullable Bitmap avatar) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onGetSpace: space=" + space);
        }

        mSpace = space;

        updateSpace();

        mCallParticipantService.getContacts();
    }

    /**
     * Get the list of contacts and build the UI contact list selector.
     *
     * @param contacts the list of contacts.
     */
    @Override
    public void onGetContacts(@NonNull List<Contact> contacts) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onGetContacts contacts=" + contacts);
        }

        mUIContacts.clear();

        // Setup the list of contacts and mark those that are selected.
        for (Contact contact : contacts) {
            if (contact.hasPeer()) {

                UISelectableContact uiContact = mUIContactListAdapter.updateUIContact(contact, null);

                boolean isContactInUISelected = containsContact(mSelectedUIContact, contact);
                if (mParticipantsUUID.contains(contact.getPeerTwincodeOutboundId()) && !isContactInUISelected) {
                    uiContact.setSelected(true);
                    uiContact.setInvited(true);
                    mSelectedUIContact.add(uiContact);
                } else if (isContactInUISelected) {
                    uiContact.setSelected(true);
                }
            }
        }

        hideProgressIndicator();
        notifyContactListChanged();
    }

    //
    // Private methods
    //

    private void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        setActivityTheme(getTwinmeApplication());
        setContentView(R.layout.add_call_participant_activity);

        setStatusBarColor();
        setToolBar(R.id.add_call_participant_activity_tool_bar);
        showToolBar(true);
        showBackButton(true);
        setTitle(getString(R.string.add_call_participant_view_title));
        setBackgroundColor(Design.LIGHT_GREY_BACKGROUND_COLOR);

        applyInsets(R.id.add_call_participant_activity_layout, R.id.add_call_participant_activity_tool_bar, R.id.add_call_participant_activity_background, Design.TOOLBAR_COLOR, false);

        View backgroundView = findViewById(R.id.add_call_participant_activity_background);
        backgroundView.setBackgroundColor(Design.WHITE_COLOR);

        View searchView = findViewById(R.id.add_call_participant_activity_search_view);
        searchView.setBackgroundColor(Design.TOOLBAR_COLOR);

        ViewGroup.LayoutParams layoutParams = searchView.getLayoutParams();
        layoutParams.height = Design.SEARCH_VIEW_HEIGHT;

        mClearSearchView = findViewById(R.id.add_call_participant_activity_clear_image_view);
        mClearSearchView.setVisibility(View.GONE);
        mClearSearchView.setOnClickListener(v -> {
            mSearchEditText.setText("");
            mClearSearchView.setVisibility(View.GONE);
        });

        mSearchEditText = findViewById(R.id.add_call_participant_activity_search_edit_text_view);
        Design.updateTextFont(mSearchEditText, Design.FONT_REGULAR34);
        mSearchEditText.setTextColor(Design.EDIT_TEXT_TEXT_COLOR);
        mSearchEditText.setHintTextColor(Design.GREY_COLOR);
        mSearchEditText.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {

                if (s.length() > 0) {
                    mClearSearchView.setVisibility(View.VISIBLE);
                } else {
                    mClearSearchView.setVisibility(View.GONE);
                }
                mCallParticipantService.findContactsByName(s.toString());
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        mSearchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                mSearchEditText.clearFocus();
                InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (inputMethodManager != null) {
                    inputMethodManager.hideSoftInputFromWindow(mSearchEditText.getWindowToken(), 0);
                }

                return true;
            }

            return false;
        });

        mBottomView = findViewById(R.id.add_call_participant_activity_bottom_view);
        mBottomView.setBackgroundColor(Design.WHITE_COLOR);

        View separatorView = findViewById(R.id.add_call_participant_activity_bottom_header_view);
        separatorView.setBackgroundColor(Design.SEPARATOR_COLOR);

        View doneView = findViewById(R.id.add_call_participant_activity_done_view);
        doneView.setOnClickListener(view -> onAddParticipantClicked());

        layoutParams = doneView.getLayoutParams();
        layoutParams.height = Design.BUTTON_HEIGHT;

        ViewGroup.MarginLayoutParams doneLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
        doneLayoutParams.rightMargin = Design.TOOLBAR_IMAGE_ITEM_PADDING;

        float radius = (int) (Design.BUTTON_HEIGHT * 0.5) * Resources.getSystem().getDisplayMetrics().density;
        float[] outerRadii = new float[]{radius, radius, radius, radius, radius, radius, radius, radius};

        ShapeDrawable doneBackground = new ShapeDrawable(new RoundRectShape(outerRadii, null, null));
        doneBackground.getPaint().setColor(Design.getMainStyle());
        doneView.setBackground(doneBackground);

        TextView doneTextView = findViewById(R.id.add_call_participant_activity_done_text_view);
        Design.updateTextFont(doneTextView, Design.FONT_BOLD36);
        doneTextView.setTextColor(Color.WHITE);

        ViewGroup.MarginLayoutParams doneMarginLayoutParams = (ViewGroup.MarginLayoutParams) doneTextView.getLayoutParams();
        doneMarginLayoutParams.leftMargin = Design.TEXT_MARGIN;
        doneMarginLayoutParams.rightMargin = Design.TEXT_MARGIN;

        // List of contacts the user has.
        LinearLayoutManager uiContactLinearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        mUIContactRecyclerView = findViewById(R.id.add_call_participant_activity_list_view);
        mUIContactRecyclerView.setLayoutManager(uiContactLinearLayoutManager);
        mUIContactRecyclerView.setItemViewCacheSize(Design.ITEM_LIST_CACHE_SIZE);
        mUIContactRecyclerView.setItemAnimator(null);
        mUIContactRecyclerView.setBackgroundColor(Design.LIGHT_GREY_BACKGROUND_COLOR);
        OnContactTouchListener onContactTouchListener = new OnContactTouchListener(this, mUIContactRecyclerView, this);
        mUIContactRecyclerView.addOnItemTouchListener(onContactTouchListener);

        LinearLayoutManager selectedUIContactLinearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        mSelectedUIContactRecyclerView = findViewById(R.id.add_call_participant_activity_selected_list_view);
        mSelectedUIContactRecyclerView.setLayoutManager(selectedUIContactLinearLayoutManager);
        mSelectedUIContactRecyclerView.setItemViewCacheSize(Design.ITEM_LIST_CACHE_SIZE);
        mSelectedUIContactRecyclerView.setItemAnimator(null);

        ViewGroup.LayoutParams selectedLayoutParams = mSelectedUIContactRecyclerView.getLayoutParams();
        selectedLayoutParams.height = Design.SELECTED_ITEM_VIEW_HEIGHT;

        ViewGroup.MarginLayoutParams selectedMarginLayoutParams = (ViewGroup.MarginLayoutParams) selectedLayoutParams;
        selectedMarginLayoutParams.rightMargin = Design.SELECTED_ITEM_VIEW_HEIGHT + (2 * Design.TOOLBAR_IMAGE_ITEM_PADDING);

        mProgressBarView = findViewById(R.id.add_call_participant_activity_progress_bar);

        // Setup the service after the view is initialized but before the adapters!
        mCallParticipantService = new CallParticipantService(this, getTwinmeContext(), this);
        mUIContactListAdapter = new UISelectableContactListAdapter(this, mCallParticipantService, ITEM_VIEW_HEIGHT, mUIContacts,
                R.layout.add_group_member_contact_item, R.id.add_group_member_activity_contact_item_name_view,
                R.id.add_group_member_activity_contact_item_avatar_view,  R.id.add_group_member_activity_contact_item_certified_image_view, R.id.add_group_member_activity_contact_item_separator_view);
        mUIContactRecyclerView.setAdapter(mUIContactListAdapter);

        mSelectedUIContactListAdapter = new UIContactListAdapter(this, mCallParticipantService, Design.SELECTED_ITEM_VIEW_HEIGHT, mSelectedUIContact,
                R.layout.add_group_member_selected_contact, 0, R.id.add_group_member_activity_contact_item_avatar_view, 0, 0, 0, 0);
        mSelectedUIContactRecyclerView.setAdapter(mSelectedUIContactListAdapter);

        mUIInitialized = true;
    }

    private void onAddParticipantClicked() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onAddParticipantClicked");
        }

        StringBuilder stringBuilder = new StringBuilder();
        List<UUID> contactsId = getNewSelectedContacts();
        for (UUID contactId : contactsId) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(",");
            }
            stringBuilder.append(contactId.toString());
        }

        Intent data = new Intent();
        data.putExtra(Intents.INTENT_CONTACT_SELECTION, stringBuilder.toString());
        setResult(RESULT_OK, data);
        finish();
    }

    private void notifyContactListChanged() {
        if (DEBUG) {
            Log.d(LOG_TAG, "notifyContactListChanged");
        }

        if (mUIInitialized) {
            mUIContactListAdapter.notifyDataSetChanged();

            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) mUIContactRecyclerView.getLayoutParams();
            int bottomMargin = getBarBottomInset();
            if (mSelectedUIContact.isEmpty()) {
                mUIContactRecyclerView.requestLayout();
                mBottomView.setVisibility(View.GONE);
                marginLayoutParams.bottomMargin = bottomMargin;
            } else {
                mBottomView.setVisibility(View.VISIBLE);
                mSelectedUIContactListAdapter.notifyDataSetChanged();
                marginLayoutParams.bottomMargin = 0;
            }
        }
    }

    private void postInitViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "postInitViews");
        }

        mUIPostInitialized = true;
    }

    private void onSpaceClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onSwitchSpaceClick");
        }

        Intent intent = new Intent();
        intent.putExtra(Intents.INTENT_PICKER_MODE, true);
        intent.setClass(this, SpacesActivity.class);

        startActivityForResult(intent, CHANGE_SPACE);
    }

    private void updateSpace() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateSpace");
        }

        if (mSpace == null || mSpaceAvatarView == null || mNoAvatarView == null || mSpaceNameView == null) {
            return;
        }

        float corner = DESIGN_ITEM_ROUND_CORNER_RADIUS_DP * Resources.getSystem().getDisplayMetrics().density;
        float[] radii = new float[8];
        Arrays.fill(radii, corner);
        if (mSpace.hasSpaceAvatar()) {
            mSpaceAvatarView.setVisibility(View.VISIBLE);
            mNoAvatarView.setVisibility(View.GONE);
            mCallParticipantService.getSpaceImage(mSpace, avatar -> mSpaceAvatarView.setImageBitmap(avatar));
            mSpaceNameView.setVisibility(View.GONE);
        } else {
            mNoAvatarGradientDrawable.setCornerRadii(radii);
            mSpaceAvatarView.setVisibility(View.GONE);
            mNoAvatarView.setVisibility(View.VISIBLE);
            mSpaceNameView.setVisibility(View.VISIBLE);
            String name = mSpace.getName();
            if (!name.isEmpty()) {
                mSpaceNameView.setText(name.substring(0, 1).toUpperCase());
            }
            mNoAvatarGradientDrawable.setColor(Design.getDefaultColor(mSpace.getSpaceSettings().getStyle()));
        }
    }

    /**
     * A click action is made on a contact: enable or disable the contact selection.
     *
     * @param recyclerView the contact list that holds the contact.
     * @param position     the contact position.
     * @return true if the click was handled.
     */
    @Override
    public boolean onUIContactClick(RecyclerView recyclerView, int position) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onUIContactClick position=" + position);
        }

        if (position >= 0 && position < mUIContacts.size()) {

            final UISelectableContact contact = mUIContacts.get(position);

            if (contact.isInvited()) {
                return false;
            }

            if (contact.isSelected()) {
                contact.setSelected(false);
                mSelectedUIContact.remove(contact);

            } else {
                List<UUID> contactsId = getNewSelectedContacts();
                int countParticipants = mParticipantsUUID.size() + contactsId.size() + 1;

                if (countParticipants >= mMaxMemberCount && mMaxMemberCount != 0) {
                    showAlertMessageView(R.id.add_call_participant_activity_layout, getString(org.twinlife.twinme.android.R.string.deleted_account_view_warning), String.format(getString(R.string.call_view_max_participant_message), mMaxMemberCount), false, null);

                    return false;
                }

                contact.setSelected(true);
                mSelectedUIContact.add(contact);
            }
            notifyContactListChanged();

            mSelectedUIContactRecyclerView.scrollToPosition(mSelectedUIContact.size() - 1);
            return true;

        } else {
            return false;
        }
    }

    @Override
    public boolean onUIContactFling(RecyclerView recyclerView, int position, OnContactTouchListener.Direction direction) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onUIContactFling position=" + position + " direction=" + direction);
        }

        return false;
    }

    private boolean containsContact(List<UIContact> uiContacts, Contact contact) {

        boolean contains = false;
        for (UIContact uiContact : uiContacts) {

            if (uiContact.getId().equals(contact.getId())) {
                contains = true;
                break;
            }
        }

        return contains;
    }

    private List<UUID>getNewSelectedContacts() {

        List<UUID> selectedContacts = new ArrayList<>();
        for (UIContact uiContact : mSelectedUIContact) {
            Contact contact = (Contact) uiContact.getContact();
            if (!mParticipantsUUID.contains(contact.getPeerTwincodeOutboundId())) {
                selectedContacts.add(contact.getId());
            }
        }

        return selectedContacts;
    }

    @Override
    public void setupDesign() {
        if (DEBUG) {
            Log.d(LOG_TAG, "setupDesign");
        }

        ITEM_VIEW_HEIGHT = (int) (DESIGN_ITEM_VIEW_HEIGHT * Design.HEIGHT_RATIO);
    }
}
