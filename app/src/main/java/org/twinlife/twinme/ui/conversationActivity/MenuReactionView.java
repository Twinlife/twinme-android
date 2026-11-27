/*
 *  Copyright (c) 2023-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.conversationActivity;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;

import java.util.ArrayList;
import java.util.List;

public class MenuReactionView extends RelativeLayout {
    private static final String LOG_TAG = "MenuReactionView";
    private static final boolean DEBUG = false;

    private static final float DESIGN_MENU_MARGIN = 12f;
    private static final float DESIGN_REACTION_HEIGHT = 92f;
    private static final float DESIGN_GRADIENT_WIDTH = 32f;
    private static final float GRADIENT_OPACITY = 0.8f;
    private static final float VISIBLE_REACTIONS = 7.5f;
    private static final int[] REACTION_ORDER = {
            UIReaction.ReactionType.LIKE.ordinal(),
            UIReaction.ReactionType.LOVE.ordinal(),
            UIReaction.ReactionType.HUNGER.ordinal(),
            UIReaction.ReactionType.SURPRISED.ordinal(),
            UIReaction.ReactionType.CRY.ordinal(),
            UIReaction.ReactionType.THANKS.ordinal(),
            UIReaction.ReactionType.FIRE.ordinal(),
            UIReaction.ReactionType.APPLAUSE.ordinal(),
            UIReaction.ReactionType.CELEBRATION.ordinal(),
            UIReaction.ReactionType.ANGRY.ordinal(),
            UIReaction.ReactionType.SCREAMING.ordinal(),
            UIReaction.ReactionType.UNLIKE.ordinal()
    };

    private static final long ANIMATION_DURATION = 100;

    private ConversationActivity mConversationActivity;

    private final List<View> animationList = new ArrayList<>();
    private final List<UIReaction> mUIReactions = new ArrayList<>();
    private MenuReactionContentView mMenuView;
    private MenuReactionAdapter mMenuReactionAdapter;
    private LinearLayoutManager mLinearLayoutManager;

    private boolean isAnimationEnded = false;

    public MenuReactionView(Context context) {
        super(context);
    }

    public MenuReactionView(Context context, AttributeSet attrs) {
        super(context, attrs);

        if (DEBUG) {
            Log.d(LOG_TAG, "create");
        }

        mConversationActivity = (ConversationActivity) context;

        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        if (inflater != null) {
            View view;
            view = inflater.inflate(R.layout.conversation_activity_menu_reaction_view, (ViewGroup) getParent());
            view.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            addView(view);

            initViews();
        }
    }

    public MenuReactionView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public void openMenu(int selectedReactionType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "openMenu");
        }

        initReactions(selectedReactionType);
        mLinearLayoutManager.scrollToPosition(0);
        isAnimationEnded = false;

        animationList.clear();
        animationList.add(mMenuView);
    }

    public void animationMenu() {
        if (DEBUG) {
            Log.d(LOG_TAG, "animationMenu");
        }

        if (isAnimationEnded) {
            return;
        }

        PropertyValuesHolder propertyValuesHolderAlpha = PropertyValuesHolder.ofFloat(View.ALPHA, 0.0f, 1.0f);

        List<Animator> animators = new ArrayList<>();

        for (View view : animationList) {
            ObjectAnimator alphaViewAnimator = ObjectAnimator.ofPropertyValuesHolder(view, propertyValuesHolderAlpha);
            alphaViewAnimator.setDuration(ANIMATION_DURATION);
            animators.add(alphaViewAnimator);
        }

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playSequentially(animators);
        animatorSet.start();
        animatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animator) {

            }

            @Override
            public void onAnimationEnd(@NonNull Animator animator) {
                isAnimationEnded = true;
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animator) {

            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animator) {

            }
        });
    }

    public int getMenuWidth() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getMenuWidth");
        }

        return (int) (ReactionViewHolder.getItemWidth() * VISIBLE_REACTIONS) + (int) (DESIGN_MENU_MARGIN * Design.WIDTH_RATIO * 2);
    }

    private void initViews() {
        if (DEBUG) {
            Log.d(LOG_TAG, "initViews");
        }

        mMenuView = findViewById(R.id.menu_reaction_content_view);

        MenuReactionAdapter.OnReactionClickListener onReactionClickListener = uiReaction -> mConversationActivity.onAddReactionItemClick(uiReaction);

        mMenuReactionAdapter = new MenuReactionAdapter(mConversationActivity, onReactionClickListener, mUIReactions);

        mLinearLayoutManager = new LinearLayoutManager(mConversationActivity, RecyclerView.HORIZONTAL, false);
        RecyclerView listView = findViewById(R.id.menu_reaction_list_view);
        listView.setBackgroundColor(Color.TRANSPARENT);
        listView.setLayoutManager(mLinearLayoutManager);
        listView.setItemAnimator(null);
        listView.setAdapter(mMenuReactionAdapter);

        listView.setPadding((int) (DESIGN_MENU_MARGIN * Design.WIDTH_RATIO), 0, (int) (DESIGN_MENU_MARGIN * Design.WIDTH_RATIO), 0);

        ViewGroup.LayoutParams layoutParams = mMenuView.getLayoutParams();
        layoutParams.width = getMenuWidth();
        layoutParams.height = (int) (DESIGN_REACTION_HEIGHT * Design.HEIGHT_RATIO);

        float radius = Design.CONTAINER_RADIUS * Resources.getSystem().getDisplayMetrics().density;
        mMenuView.setCornerRadius(radius);
        float[] outerRadii = new float[]{radius, radius, radius, radius, radius, radius, radius, radius};
        ShapeDrawable menuViewBackground = new ShapeDrawable(new RoundRectShape(outerRadii, null, null));
        menuViewBackground.getPaint().setColor(Design.MENU_REACTION_BACKGROUND_COLOR);
        mMenuView.setBackground(menuViewBackground);

        View leftGradientView = findViewById(R.id.menu_reaction_left_gradient);
        View rightGradientView = findViewById(R.id.menu_reaction_right_gradient);

        int backgroundColor = Design.MENU_REACTION_BACKGROUND_COLOR;
        int gradientColor = Color.argb((int) (Color.alpha(backgroundColor) * GRADIENT_OPACITY),
                Color.red(backgroundColor), Color.green(backgroundColor), Color.blue(backgroundColor));

        GradientDrawable leftGradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{gradientColor, Color.TRANSPARENT});
        leftGradientView.setBackground(leftGradientDrawable);

        GradientDrawable rightGradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.TRANSPARENT, gradientColor});
        rightGradientView.setBackground(rightGradientDrawable);

        int gradientWidth = (int) (DESIGN_GRADIENT_WIDTH * Design.WIDTH_RATIO);

        layoutParams = leftGradientView.getLayoutParams();
        layoutParams.width = gradientWidth;

        layoutParams = rightGradientView.getLayoutParams();
        layoutParams.width = gradientWidth;
    }

    private void initReactions(int selectedReactionType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "initReactions");
        }

        mUIReactions.clear();
        for (int reaction : REACTION_ORDER) {
            mUIReactions.add(new UIReaction(reaction));
        }

        final int insertIndex = (int) VISIBLE_REACTIONS - 1;
        for (int index = insertIndex; index < mUIReactions.size(); index++) {
            if (mUIReactions.get(index).getReactionType().ordinal() == selectedReactionType) {
                UIReaction selectedReaction = mUIReactions.remove(index);
                mUIReactions.add(insertIndex, selectedReaction);
                break;
            }
        }
        mMenuReactionAdapter.setReactions(mUIReactions, selectedReactionType);
    }
}
