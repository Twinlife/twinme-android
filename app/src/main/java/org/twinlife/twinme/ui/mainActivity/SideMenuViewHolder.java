/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.mainActivity;

import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.twinlife.device.android.twinme.R;
import org.twinlife.twinme.skin.Design;
import org.twinlife.twinme.ui.viewHolders.AbstractViewHolder;
import org.twinlife.twinme.utils.RoundedView;
import org.twinlife.twinme.utils.Utils;

public class SideMenuViewHolder extends AbstractViewHolder {
    private static final String LOG_TAG = "SideMenuViewHolder";
    private static final boolean DEBUG = false;
    private static final float DESIGN_HEIGHT = 110;
    private static final float DESIGN_NOTIFICATION_SIZE = 16;
    private static final float DESIGN_NOTIFICATION_MARGIN = 6;
    private static final float DESIGN_TITLE_MARGIN = 24;
    private static final float DESIGN_ICON_SIZE = 42;
    private static final float DESIGN_ICON_MARGIN = 24;
    private static final float DESIGN_ACCESSORY_WIDTH = 16;
    private static final float DESIGN_ACCESSORY_HEIGHT = 26;
    private static final float DESIGN_ACCESSORY_MARGIN = 32;

    @NonNull
    private final TextView mTitleView;
    @NonNull
    private final ImageView mIconView;
    @NonNull
    private final TextView mBadgeView;
    @NonNull
    private final RoundedView mNotificationView;

    public SideMenuViewHolder(@NonNull final View view) {
        super(view, R.id.side_menu_item_container_view, R.id.side_menu_item_separator_view);
        if (DEBUG) {
            Log.d(LOG_TAG, "SideMenuViewHolder");
        }

        setContainerBackgroundColor(Design.WHITE_COLOR);
        final ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = (int) (DESIGN_HEIGHT * Design.HEIGHT_RATIO);
        view.setLayoutParams(layoutParams);

        mIconView = view.findViewById(R.id.side_menu_item_icon_view);

        final ViewGroup.MarginLayoutParams iconParams = (ViewGroup.MarginLayoutParams) mIconView.getLayoutParams();
        iconParams.width = (int) (Design.HEIGHT_RATIO * DESIGN_ICON_SIZE);
        iconParams.height = (int) (Design.HEIGHT_RATIO * DESIGN_ICON_SIZE);
        iconParams.setMarginStart((int) (Design.WIDTH_RATIO * DESIGN_ICON_MARGIN));

        mTitleView = view.findViewById(R.id.side_menu_item_title);
        Design.updateTextFont(mTitleView, Design.FONT_REGULAR32);
        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);

        final ViewGroup.MarginLayoutParams titleMargins = (ViewGroup.MarginLayoutParams) mTitleView.getLayoutParams();
        titleMargins.setMarginStart((int) (Design.WIDTH_RATIO * DESIGN_TITLE_MARGIN));

        mNotificationView = view.findViewById(R.id.side_menu_item_notification_rounded_view);
        mNotificationView.setColor(Design.DELETE_COLOR_RED);

        final ViewGroup.LayoutParams notificationParams = mNotificationView.getLayoutParams();
        notificationParams.width = (int) (Design.HEIGHT_RATIO * DESIGN_NOTIFICATION_SIZE);
        notificationParams.height = (int) (Design.HEIGHT_RATIO * DESIGN_NOTIFICATION_SIZE);

        final ViewGroup.MarginLayoutParams notificationMargins = (ViewGroup.MarginLayoutParams) notificationParams;
        notificationMargins.setMarginStart((int) (Design.WIDTH_RATIO * DESIGN_NOTIFICATION_MARGIN));

        mBadgeView = view.findViewById(R.id.side_menu_item_badge_view);
        Design.updateTextFont(mBadgeView, Design.FONT_MEDIUM30);
        mBadgeView.setTextColor(Color.WHITE);
        mBadgeView.setPadding(Design.NEW_FEATURE_PADDING, 0, Design.NEW_FEATURE_PADDING, 0);

        final ViewGroup.LayoutParams badgeParams = mBadgeView.getLayoutParams();
        badgeParams.height = Design.NEW_FEATURE_HEIGHT;

        final ViewGroup.MarginLayoutParams badgeMargins = (ViewGroup.MarginLayoutParams) badgeParams;
        badgeMargins.leftMargin = Design.NEW_FEATURE_MARGIN;
        badgeMargins.rightMargin = Design.NEW_FEATURE_MARGIN;

        final float radius = Design.CONTAINER_RADIUS * Resources.getSystem().getDisplayMetrics().density;
        final float[] radii = new float[]{radius, radius, radius, radius, radius, radius, radius, radius};
        final ShapeDrawable badgeBackground = new ShapeDrawable(new RoundRectShape(radii, null, null));
        badgeBackground.getPaint().setColor(Design.getMainStyle());
        mBadgeView.setBackground(badgeBackground);

        View accessoryView = view.findViewById(R.id.side_menu_item_accessory_view);

        final ViewGroup.LayoutParams accessoryParams = accessoryView.getLayoutParams();
        accessoryParams.width = (int) (Design.WIDTH_RATIO * DESIGN_ACCESSORY_WIDTH);
        accessoryParams.height = (int) (Design.HEIGHT_RATIO * DESIGN_ACCESSORY_HEIGHT);

        final ViewGroup.MarginLayoutParams accessoryMargins = (ViewGroup.MarginLayoutParams) accessoryParams;
        accessoryMargins.setMarginEnd((int) (Design.WIDTH_RATIO * DESIGN_ACCESSORY_MARGIN));
    }

    public void onBind(@NonNull UISideMenuItem item, @NonNull final MainActivity activity, @NonNull final SideMenuAdapter.OnMenuClickListener onMenuClickListener) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBind: item=" + item);
        }

        mTitleView.setText(Utils.capitalizeString(item.getTitle()));

        if (item.getIcon() != 0) {
            mIconView.setImageResource(item.getIcon());
            mIconView.setVisibility(View.VISIBLE);
        } else {
            mIconView.setImageDrawable(null);
            mIconView.setVisibility(View.GONE);
        }

        itemView.setOnClickListener(view -> onMenuClickListener.onMenuClick(item));
        mBadgeView.setOnClickListener(view -> onMenuClickListener.onBadgeClick(item));

        final UISideMenuItem.MenuItemAction action = item.getAction();
        final boolean showNotification = (action == UISideMenuItem.MenuItemAction.ABOUT_TWINME && activity.getTwinmeApplication().hasNewVersion())
                || (action == UISideMenuItem.MenuItemAction.ACCOUNT && activity.getTwinmeApplication().showBackupWarning());
        mNotificationView.setVisibility(showNotification ? View.VISIBLE : View.GONE);
        mBadgeView.setVisibility(action == UISideMenuItem.MenuItemAction.ACCOUNT ? View.VISIBLE : View.GONE);

        updateColor();
    }

    public void onViewRecycled() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onViewRecycled");
        }

        itemView.setOnClickListener(null);
        mBadgeView.setOnClickListener(null);
    }

    private void updateColor() {

        mTitleView.setTextColor(Design.FONT_COLOR_DEFAULT);
        mIconView.setColorFilter(Design.BLACK_COLOR);
    }
}
