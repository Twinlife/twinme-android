/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.authenticator;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinlife.ErrorCode;
import org.twinlife.twinlife.ImageId;
import org.twinlife.twinme.models.Authenticator;
import org.twinlife.twinme.services.AuthenticateService;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.AbstractTwinmeActivity;
import org.twinlife.twinme.ui.Intents;
import org.twinlife.twinme.ui.contacts.PasteEditText;

import com.google.android.material.imageview.ShapeableImageView;

public class AuthenticatorRequestActivity extends AbstractTwinmeActivity implements AuthenticateService.Observer {
    private static final String LOG_TAG = "AuthenticatorRequestActivity";
    private static final boolean DEBUG = false;

    private static final int ICON_COLOR = Color.rgb(213, 213, 213);

    private static final float DESIGN_TITLE_MARGIN = 20;
    private static final float DESIGN_IMAGE_SIZE = 180f;
    private static final float DESIGN_IMAGE_TOP_MARGIN = 40f;
    private static final float DESIGN_ICON_SIZE = 64f;
    private static final float DESIGN_ICON_IMAGE_SIZE = 36f;
    private static final float DESIGN_ENTER_CODE_TOP_MARGIN = 30f;
    private static final float DESIGN_ENTER_CODE_HEIGHT = 140f;
    private static final float DESIGN_ENTER_CODE_MARGIN = 20f;
    private static final float DESIGN_CONFIRM_TOP_MARGIN = 60f;
    private static final float DESIGN_MESSAGE_TOP_MARGIN = 40f;

    private PasteEditText mEnterCodeOneEditText;
    private PasteEditText mEnterCodeTwoEditText;
    private PasteEditText mEnterCodeThreeEditText;
    private PasteEditText mEnterCodeFourEditText;
    private PasteEditText mEnterCodeFiveEditText;
    private PasteEditText mEnterCodeSixEditText;
    private View mConfirmView;
    private View mOverlayView;

    private boolean mEnableConfirmView = false;

    private AuthenticateService mAuthenticateService;

    @Nullable
    private ImageId mImageId;
    private String mServiceName;
    private boolean mBindRequest;
    private boolean mShowKeyboard = false;
    private long mDeadline;
    private boolean mExpirationAlertShown = false;
    @NonNull
    private final Runnable mDeadlineCheck = this::checkRequestDeadline;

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
        String authRequestId = intent.getStringExtra(Intents.INTENT_AUTHENTICATOR_ID);
        if (authRequestId == null) {
            finish();
        }

        mServiceName = intent.getStringExtra(Intents.INTENT_AUTHENTICATOR_NAME);
        mBindRequest = intent.getBooleanExtra(Intents.INTENT_AUTHENTICATOR_BIND_REQUEST, false);
        mDeadline = intent.getLongExtra(Intents.INTENT_AUTHENTICATE_DEADLINE, 0);

        String imageId = getIntent().getStringExtra(Intents.INTENT_AUTHENTICATOR_IMAGE_ID);
        if (imageId != null) {
            try {
                mImageId = ImageId.fromString(imageId);
            } catch (IllegalArgumentException exception) {
                Log.w(LOG_TAG, "Invalid imageId", exception);
            }
        }

        mAuthenticateService = new AuthenticateService(this, getTwinmeContext(), this, authRequestId);
        initViews();
    }

    //
    // Override Activity methods
    //

    @Override
    public void onResume() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onResume");
        }

        super.onResume();

        if (checkRequestDeadline()) {
            return;
        }

        if (mDeadline > 0) {
            mConfirmView.postDelayed(mDeadlineCheck, mDeadline - System.currentTimeMillis());
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            showKeyboard();
        }
    }

    @Override
    public void onPause() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onPause");
        }

        mConfirmView.removeCallbacks(mDeadlineCheck);
        super.onPause();
    }

    @Override
    public void onApplyInsetsFinish() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onApplyInsetsFinish");
        }

        super.onApplyInsetsFinish();

        if (!mExpirationAlertShown) {
            showKeyboard();
        }
    }

    @Override
    public void onDestroy() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onDestroy");
        }

        super.onDestroy();

        if (mAuthenticateService != null) {
            mAuthenticateService.dispose();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onSaveInstanceState: outState=" + outState);
        }

        super.onSaveInstanceState(outState);
    }

    //
    // AuthenticateService.Observer methods
    //

    @Override
    public void onCreateAuthenticator(@NonNull Authenticator authenticator) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateAuthenticator: authenticator=" + authenticator);
        }

        mOverlayView.setVisibility(View.GONE);
        mProgressBarView.setVisibility(View.GONE);

        finish();
    }

    @Override
    public void onCreateAuthenticatorError(@NonNull ErrorCode errorCode) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreateAuthenticatorError: errorCode=" + errorCode);
        }

        mOverlayView.setVisibility(View.GONE);
        mProgressBarView.setVisibility(View.GONE);

        if (errorCode == ErrorCode.EXPIRED) {
            // The request was dropped: entering another code is pointless.
            showExpirationAlert();
            return;
        }

        error(getString(R.string.enter_invitation_code_view_error_message), this::resetCode);
    }

    //
    // Private methods
    //

    private void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        setContentView(R.layout.authenticator_request_activity);

        setStatusBarColor();

        if (mBindRequest) {
            setTitle(getString(org.twinlife.twinme.android.R.string.authenticator_view_pairing_request));
        } else {
            setTitle(getString(org.twinlife.twinme.android.R.string.authenticator_view_authentication));
        }

        setToolBar(R.id.authenticator_request_activity_tool_bar);
        showToolBar(true);
        showBackButton(false);
        setBackgroundColor(Design.LIGHT_GREY_BACKGROUND_COLOR);

        applyInsets(R.id.authenticator_request_activity_layout, R.id.authenticator_request_activity_tool_bar, R.id.authenticator_request_activity_container_view, Design.TOOLBAR_COLOR, false);

        TextView cancelView = findViewById(R.id.authenticator_request_activity_cancel_view);
        Design.updateTextFont(cancelView, Design.FONT_REGULAR34);
        cancelView.setOnClickListener(view -> onCancelClick());

        View containerView = findViewById(R.id.authenticator_request_activity_container_view);
        containerView.setBackgroundColor(Design.GREY_BACKGROUND_COLOR);

        ShapeableImageView avatarView = findViewById(R.id.authenticator_request_activity_image_view);
        avatarView.setBackgroundColor(Color.WHITE);

        ViewGroup.LayoutParams layoutParams = avatarView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_IMAGE_SIZE * Design.HEIGHT_RATIO);
        layoutParams.height = (int) (DESIGN_IMAGE_SIZE * Design.HEIGHT_RATIO);

        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) avatarView.getLayoutParams();
        marginLayoutParams.topMargin = (int) (DESIGN_IMAGE_TOP_MARGIN * Design.HEIGHT_RATIO);

        View iconView = findViewById(R.id.authenticator_request_activity_icon_view);

        layoutParams = iconView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_ICON_SIZE * Design.HEIGHT_RATIO);
        layoutParams.height = (int) (DESIGN_ICON_SIZE * Design.HEIGHT_RATIO);

        GradientDrawable iconBackgroundDrawable = new GradientDrawable();
        iconBackgroundDrawable.setColor(ICON_COLOR);
        iconBackgroundDrawable.setCornerRadius((int) ((DESIGN_ICON_SIZE * Design.HEIGHT_RATIO) * 0.5));
        iconBackgroundDrawable.setStroke(8, Color.WHITE);
        iconView.setBackground(iconBackgroundDrawable);

        ImageView iconImageView = findViewById(R.id.authenticator_request_activity_icon_image_view);
        layoutParams = iconImageView.getLayoutParams();
        layoutParams.width = (int) (DESIGN_ICON_IMAGE_SIZE * Design.HEIGHT_RATIO);
        layoutParams.height = (int) (DESIGN_ICON_IMAGE_SIZE * Design.HEIGHT_RATIO);

        TextView titleView = findViewById(R.id.authenticator_request_activity_service_view);
        Design.updateTextFont(titleView, Design.FONT_BOLD36);
        titleView.setTextColor(Design.FONT_COLOR_DEFAULT);
        titleView.setText(mServiceName);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) titleView.getLayoutParams();
        marginLayoutParams.topMargin = (int) (DESIGN_TITLE_MARGIN * Design.HEIGHT_RATIO);
        marginLayoutParams.leftMargin = Design.TEXT_MARGIN;
        marginLayoutParams.rightMargin = Design.TEXT_MARGIN;

        if (mImageId != null) {
            mAuthenticateService.getImage(mImageId, (Bitmap avatar) -> {
                if (avatar != null) {
                    avatarView.setImageBitmap(avatar);
                    avatarView.setVisibility(View.VISIBLE);
                    iconView.setVisibility(View.VISIBLE);
                }
            });
        }

        TextView messageView = findViewById(R.id.authenticator_request_activity_message_view);
        Design.updateTextFont(messageView, Design.FONT_REGULAR34);
        messageView.setTextColor(Design.FONT_COLOR_DEFAULT);

        if (mBindRequest) {
            messageView.setText(String.format(getString(org.twinlife.twinme.android.R.string.authenticator_view_pairing_request_message), mServiceName));
        } else {
            messageView.setText(String.format(getString(org.twinlife.twinme.android.R.string.authenticator_view_authenticate_message), mServiceName));
        }

        marginLayoutParams = (ViewGroup.MarginLayoutParams) messageView.getLayoutParams();
        marginLayoutParams.topMargin = (int) (DESIGN_TITLE_MARGIN * Design.HEIGHT_RATIO);
        marginLayoutParams.leftMargin = Design.TEXT_MARGIN;
        marginLayoutParams.rightMargin = Design.TEXT_MARGIN;

        View enterCodeView = findViewById(R.id.authenticator_request_activity_enter_code_view);

        layoutParams = enterCodeView.getLayoutParams();
        layoutParams.width = Design.BUTTON_WIDTH;
        layoutParams.height = (int) (DESIGN_ENTER_CODE_HEIGHT * Design.HEIGHT_RATIO);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) enterCodeView.getLayoutParams();
        marginLayoutParams.topMargin = (int) (DESIGN_ENTER_CODE_TOP_MARGIN * Design.HEIGHT_RATIO);

        int editTextMargin = (int) (DESIGN_ENTER_CODE_MARGIN * Design.WIDTH_RATIO);
        int editTextWidth = (Design.BUTTON_WIDTH - (editTextMargin * 5)) / 6;

        View enterCodeOneView = findViewById(R.id.authenticator_request_activity_enter_code_one_content_view);

        layoutParams = enterCodeOneView.getLayoutParams();
        layoutParams.width = editTextWidth;

        marginLayoutParams = (ViewGroup.MarginLayoutParams) enterCodeOneView.getLayoutParams();
        marginLayoutParams.rightMargin = editTextMargin;

        float radius = Design.CONTAINER_RADIUS * Resources.getSystem().getDisplayMetrics().density;
        float[] outerRadii = new float[]{radius, radius, radius, radius, radius, radius, radius, radius};

        GradientDrawable enterCodeViewBackground = new GradientDrawable();
        enterCodeViewBackground.setColor(Design.BOTTOM_SHEET_BACKGROUND_COLOR);
        enterCodeViewBackground.setCornerRadius((int) (radius));
        enterCodeViewBackground.setStroke(2, Color.BLACK);
        enterCodeOneView.setBackground(enterCodeViewBackground);

        InputFilter alphaNumericFilter = (charSequence, i, i1, spanned, i2, i3) -> {
            try {
                char c = charSequence.charAt(0);
                if (Character.isLetter(c) || Character.isDigit(c)) {
                    return "" + Character.toUpperCase(c);
                } else {
                    return "";
                }
            } catch (Exception e) {
            }

            return null;
        };

        InputFilter lengthFilter = new InputFilter.LengthFilter(1);

        mEnterCodeOneEditText = findViewById(R.id.authenticator_request_activity_enter_code_one_edit_text_view);
        Design.updateTextFont(mEnterCodeOneEditText, Design.FONT_BOLD68);
        mEnterCodeOneEditText.setTextColor(Design.FONT_COLOR_DEFAULT);
        mEnterCodeOneEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        mEnterCodeOneEditText.setFilters(new InputFilter[]{alphaNumericFilter, lengthFilter});
        mEnterCodeOneEditText.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {

                if (!s.toString().isEmpty()) {
                    mEnterCodeTwoEditText.requestFocus();
                    updateViews();
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        mEnterCodeOneEditText.setPasteObserver(this::onPasteText);

        View enterCodeTwoView = findViewById(R.id.authenticator_request_activity_enter_code_two_content_view);

        layoutParams = enterCodeTwoView.getLayoutParams();
        layoutParams.width = editTextWidth;

        marginLayoutParams = (ViewGroup.MarginLayoutParams) enterCodeTwoView.getLayoutParams();
        marginLayoutParams.rightMargin = editTextMargin;

        enterCodeTwoView.setBackground(enterCodeViewBackground);

        mEnterCodeTwoEditText = findViewById(R.id.authenticator_request_activity_enter_code_two_edit_text_view);

        Design.updateTextFont(mEnterCodeTwoEditText, Design.FONT_BOLD68);
        mEnterCodeTwoEditText.setTextColor(Design.FONT_COLOR_DEFAULT);
        mEnterCodeTwoEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        mEnterCodeTwoEditText.setFilters(new InputFilter[]{alphaNumericFilter, lengthFilter});
        mEnterCodeTwoEditText.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {

                if (!s.toString().isEmpty()) {
                    mEnterCodeThreeEditText.requestFocus();
                    updateViews();
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        mEnterCodeTwoEditText.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN && mEnterCodeTwoEditText.getText() != null && mEnterCodeTwoEditText.getText().toString().isEmpty()) {
                mEnterCodeOneEditText.setText("");
                mEnterCodeOneEditText.requestFocus();
                updateViews();
            }
            return false;
        });

        mEnterCodeTwoEditText.setPasteObserver(this::onPasteText);

        View enterCodeThreeView = findViewById(R.id.authenticator_request_activity_enter_code_three_content_view);

        layoutParams = enterCodeThreeView.getLayoutParams();
        layoutParams.width = editTextWidth;

        marginLayoutParams = (ViewGroup.MarginLayoutParams) enterCodeThreeView.getLayoutParams();
        marginLayoutParams.rightMargin = editTextMargin;

        enterCodeThreeView.setBackground(enterCodeViewBackground);

        mEnterCodeThreeEditText = findViewById(R.id.authenticator_request_activity_enter_code_three_edit_text_view);

        Design.updateTextFont(mEnterCodeThreeEditText, Design.FONT_BOLD68);
        mEnterCodeThreeEditText.setTextColor(Design.FONT_COLOR_DEFAULT);
        mEnterCodeThreeEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        mEnterCodeThreeEditText.setFilters(new InputFilter[]{alphaNumericFilter, lengthFilter});
        mEnterCodeThreeEditText.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {

                if (!s.toString().isEmpty()) {
                    mEnterCodeFourEditText.requestFocus();
                    updateViews();
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        mEnterCodeThreeEditText.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN  && mEnterCodeThreeEditText.getText() != null && mEnterCodeThreeEditText.getText().toString().isEmpty()) {
                mEnterCodeTwoEditText.setText("");
                mEnterCodeTwoEditText.requestFocus();
                updateViews();
            }
            return false;
        });

        mEnterCodeThreeEditText.setPasteObserver(this::onPasteText);

        View enterCodeFourView = findViewById(R.id.authenticator_request_activity_enter_code_four_content_view);

        layoutParams = enterCodeFourView.getLayoutParams();
        layoutParams.width = editTextWidth;

        marginLayoutParams = (ViewGroup.MarginLayoutParams) enterCodeFourView.getLayoutParams();
        marginLayoutParams.rightMargin = editTextMargin;

        enterCodeFourView.setBackground(enterCodeViewBackground);

        mEnterCodeFourEditText = findViewById(R.id.authenticator_request_activity_enter_code_four_edit_text_view);

        Design.updateTextFont(mEnterCodeFourEditText, Design.FONT_BOLD68);
        mEnterCodeFourEditText.setTextColor(Design.FONT_COLOR_DEFAULT);
        mEnterCodeFourEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        mEnterCodeFourEditText.setFilters(new InputFilter[]{alphaNumericFilter, lengthFilter});
        mEnterCodeFourEditText.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {

                if (!s.toString().isEmpty()) {
                    mEnterCodeFiveEditText.requestFocus();
                    updateViews();
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        mEnterCodeFourEditText.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN && mEnterCodeFourEditText.getText() != null && mEnterCodeFourEditText.getText().toString().isEmpty()) {
                mEnterCodeThreeEditText.setText("");
                mEnterCodeThreeEditText.requestFocus();
                updateViews();
            }
            return false;
        });

        mEnterCodeFourEditText.setPasteObserver(this::onPasteText);

        View enterCodeFiveView = findViewById(R.id.authenticator_request_activity_enter_code_five_content_view);

        layoutParams = enterCodeFiveView.getLayoutParams();
        layoutParams.width = editTextWidth;

        marginLayoutParams = (ViewGroup.MarginLayoutParams) enterCodeFiveView.getLayoutParams();
        marginLayoutParams.rightMargin = editTextMargin;

        enterCodeFiveView.setBackground(enterCodeViewBackground);

        mEnterCodeFiveEditText = findViewById(R.id.authenticator_request_activity_enter_code_five_edit_text_view);

        Design.updateTextFont(mEnterCodeFiveEditText, Design.FONT_BOLD68);
        mEnterCodeFiveEditText.setTextColor(Design.FONT_COLOR_DEFAULT);
        mEnterCodeFiveEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        mEnterCodeFiveEditText.setFilters(new InputFilter[]{alphaNumericFilter, lengthFilter});
        mEnterCodeFiveEditText.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {

                if (!s.toString().isEmpty()) {
                    mEnterCodeSixEditText.requestFocus();
                    updateViews();
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        mEnterCodeFiveEditText.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN && mEnterCodeFiveEditText.getText() != null && mEnterCodeFiveEditText.getText().toString().isEmpty()) {
                mEnterCodeFourEditText.setText("");
                mEnterCodeFourEditText.requestFocus();
                updateViews();
            }
            return false;
        });

        mEnterCodeFiveEditText.setPasteObserver(this::onPasteText);

        View enterCodeSixView = findViewById(R.id.authenticator_request_activity_enter_code_six_content_view);

        layoutParams = enterCodeSixView.getLayoutParams();
        layoutParams.width = editTextWidth;

        enterCodeSixView.setBackground(enterCodeViewBackground);

        mEnterCodeSixEditText = findViewById(R.id.authenticator_request_activity_enter_code_six_edit_text_view);

        Design.updateTextFont(mEnterCodeSixEditText, Design.FONT_BOLD68);
        mEnterCodeSixEditText.setTextColor(Design.FONT_COLOR_DEFAULT);
        mEnterCodeSixEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        mEnterCodeSixEditText.setFilters(new InputFilter[]{alphaNumericFilter, lengthFilter});
        mEnterCodeSixEditText.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {
                updateViews();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        mEnterCodeSixEditText.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN && mEnterCodeSixEditText.getText() != null && mEnterCodeSixEditText.getText().toString().isEmpty()) {
                mEnterCodeFiveEditText.setText("");
                mEnterCodeFiveEditText.requestFocus();
                updateViews();
            }
            return false;
        });

        mEnterCodeSixEditText.setPasteObserver(this::onPasteText);

        mConfirmView = findViewById(R.id.authenticator_request_activity_confirm_view);
        mConfirmView.setAlpha(0.5f);
        mConfirmView.setOnClickListener(v -> onConfirmClick());

        layoutParams = mConfirmView.getLayoutParams();
        layoutParams.width = Design.BUTTON_WIDTH;
        layoutParams.height = Design.BUTTON_HEIGHT;

        ShapeDrawable saveViewBackground = new ShapeDrawable(new RoundRectShape(outerRadii, null, null));
        saveViewBackground.getPaint().setColor(Design.getMainStyle());
        mConfirmView.setBackground(saveViewBackground);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) mConfirmView.getLayoutParams();
        marginLayoutParams.topMargin = (int) (DESIGN_CONFIRM_TOP_MARGIN * Design.HEIGHT_RATIO);

        TextView confirmTextView = findViewById(R.id.authenticator_request_activity_confirm_title_view);
        Design.updateTextFont(confirmTextView, Design.FONT_BOLD28);
        confirmTextView.setTextColor(Color.WHITE);

        marginLayoutParams = (ViewGroup.MarginLayoutParams) confirmTextView.getLayoutParams();
        marginLayoutParams.leftMargin = Design.TEXT_MARGIN;
        marginLayoutParams.rightMargin = Design.TEXT_MARGIN;

        TextView enterMessageView = findViewById(R.id.authenticator_request_activity_enter_message_view);
        Design.updateTextFont(enterMessageView, Design.FONT_REGULAR32);
        enterMessageView.setTextColor(Design.FONT_COLOR_DEFAULT);

        layoutParams = enterMessageView.getLayoutParams();
        layoutParams.width = Design.BUTTON_WIDTH;

        marginLayoutParams = (ViewGroup.MarginLayoutParams) enterMessageView.getLayoutParams();
        marginLayoutParams.topMargin = (int) (DESIGN_MESSAGE_TOP_MARGIN * Design.HEIGHT_RATIO);

        mOverlayView = findViewById(R.id.authenticator_request_activity_overlay_view);
        mOverlayView.setBackgroundColor(Design.OVERLAY_VIEW_COLOR);

        mProgressBarView = findViewById(R.id.authenticator_request_activity_progress_bar);
    }

    private void updateViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateViews");
        }

        mEnableConfirmView = false;

        if (mEnterCodeOneEditText.getText() == null
                || mEnterCodeTwoEditText.getText() == null
                || mEnterCodeThreeEditText.getText() == null
                || mEnterCodeFourEditText.getText() == null
                || mEnterCodeFiveEditText.getText() == null
                || mEnterCodeSixEditText.getText() == null) {
            return;
        }

        if (!mEnterCodeOneEditText.getText().toString().isEmpty()
                && !mEnterCodeTwoEditText.getText().toString().isEmpty()
                && !mEnterCodeThreeEditText.getText().toString().isEmpty()
                && !mEnterCodeFourEditText.getText().toString().isEmpty()
                && !mEnterCodeFiveEditText.getText().toString().isEmpty()
                && !mEnterCodeSixEditText.getText().toString().isEmpty()) {
            mEnableConfirmView = true;
        }

        mConfirmView.setAlpha(mEnableConfirmView ? 1.0f : 0.5f);
    }

    private void onConfirmClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onConfirmClick");
        }

        if (checkRequestDeadline() || mEnterCodeOneEditText.getText() == null
                || mEnterCodeTwoEditText.getText() == null
                || mEnterCodeThreeEditText.getText() == null
                || mEnterCodeFourEditText.getText() == null
                || mEnterCodeFiveEditText.getText() == null
                || mEnterCodeSixEditText.getText() == null) {
            return;
        }

        if (mEnableConfirmView) {

            int color = ColorUtils.compositeColors(Design.OVERLAY_VIEW_COLOR, Design.TOOLBAR_COLOR);
            setStatusBarColor(color, Design.BOTTOM_SHEET_BACKGROUND_COLOR);

            hideKeyboard();

            String code = "";
            code += mEnterCodeOneEditText.getText().toString();
            code += mEnterCodeTwoEditText.getText().toString();
            code += mEnterCodeThreeEditText.getText().toString();
            code += mEnterCodeFourEditText.getText().toString();
            code += mEnterCodeFiveEditText.getText().toString();
            code += mEnterCodeSixEditText.getText().toString();

            // Block further taps until the service answers: a second tap would run a second
            // executor on the same request (double auth::response, then ITEM_NOT_FOUND error).
            mEnableConfirmView = false;
            mConfirmView.setAlpha(0.5f);
            mOverlayView.setVisibility(View.VISIBLE);
            mProgressBarView.setVisibility(View.VISIBLE);

            if (mBindRequest) {
                mAuthenticateService.acceptBindRequest(code);
            } else {
                mAuthenticateService.acceptAuthenticateRequest(code);
            }
        }
    }

    private void onCancelClick() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCancelClick");
        }

        hideKeyboard();

        if (mBindRequest) {
            mAuthenticateService.declineBindRequest();
        }

        finish();
    }

    private boolean checkRequestDeadline() {
        if (DEBUG) {
            Log.d(LOG_TAG, "checkRequestDeadline: deadline=" + mDeadline);
        }

        if (mDeadline > 0 && mDeadline <= System.currentTimeMillis()) {
            showExpirationAlert();
            return true;
        }
        return mExpirationAlertShown;
    }

    private void showExpirationAlert() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showExpirationAlert");
        }

        if (mExpirationAlertShown) {
            return;
        }

        mExpirationAlertShown = true;
        hideKeyboard();
        error(getString(org.twinlife.twinme.android.R.string.authenticator_view_deadline_request_message), this::finish);
    }

    private void onPasteText() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onPasteText");
        }

        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        if (clipboard.hasPrimaryClip() && clipboard.getPrimaryClipDescription() != null && (clipboard.getPrimaryClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) || clipboard.getPrimaryClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_HTML))) {
            if (clipboard.getPrimaryClip() != null) {
                ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                String code = item.getText().toString();
                if (code.length() > 5) {
                    mEnterCodeOneEditText.setText(code.substring(0,1));
                    mEnterCodeTwoEditText.setText(code.substring(1,2));
                    mEnterCodeThreeEditText.setText(code.substring(2,3));
                    mEnterCodeFourEditText.setText(code.substring(3,4));
                    mEnterCodeFiveEditText.setText(code.substring(4,5));
                    mEnterCodeSixEditText.setText(code.substring(5,6));
                }

            }
        }
    }

    private void hideKeyboard() {
        if (DEBUG) {
            Log.d(LOG_TAG, "hideKeyboard");
        }

        InputMethodManager inputMethodManager = (InputMethodManager) mEnterCodeOneEditText.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(mEnterCodeOneEditText.getWindowToken(), 0);
            inputMethodManager.hideSoftInputFromWindow(mEnterCodeTwoEditText.getWindowToken(), 0);
            inputMethodManager.hideSoftInputFromWindow(mEnterCodeThreeEditText.getWindowToken(), 0);
            inputMethodManager.hideSoftInputFromWindow(mEnterCodeFourEditText.getWindowToken(), 0);
            inputMethodManager.hideSoftInputFromWindow(mEnterCodeFiveEditText.getWindowToken(), 0);
            inputMethodManager.hideSoftInputFromWindow(mEnterCodeSixEditText.getWindowToken(), 0);
        }
    }

    private void resetCode() {
        if (DEBUG) {
            Log.d(LOG_TAG, "resetCode");
        }

        mEnterCodeOneEditText.setText("");
        mEnterCodeTwoEditText.setText("");
        mEnterCodeThreeEditText.setText("");
        mEnterCodeFourEditText.setText("");
        mEnterCodeFiveEditText.setText("");
        mEnterCodeSixEditText.setText("");
        mEnterCodeOneEditText.requestFocus();
    }

    private void showKeyboard() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showKeyboard");
        }

        if (mShowKeyboard) {
            return;
        }

        mShowKeyboard = true;
        mEnterCodeOneEditText.postDelayed(() -> {

            if (mExpirationAlertShown) {
                return;
            }

            mEnterCodeOneEditText.requestFocus();
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                inputMethodManager.showSoftInput(mEnterCodeOneEditText, InputMethodManager.SHOW_IMPLICIT);
            }
        }, 500);
    }
}
