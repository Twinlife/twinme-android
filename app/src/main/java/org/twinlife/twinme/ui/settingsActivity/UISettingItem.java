/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.settingsActivity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.twinlife.twinme.ui.Settings;

public class UISettingItem {

    public enum Type {
        TITLE,
        SETTING,
        CHECKBOX,
        RINGTONE
    }

    @NonNull
    private final Type mType;
    @NonNull
    private final String mTitle;
    @Nullable
    private final String mSubTitle;
    @Nullable
    private final UISetting.TypeSetting mSettingType;
    @Nullable
    private final Settings.BooleanConfig mBooleanSetting;
    @Nullable
    private final Settings.StringConfig mRingtoneSetting;

    private UISettingItem(@NonNull final Type type,
                          @NonNull final String title,
                          @Nullable final String subTitle,
                          @Nullable final UISetting.TypeSetting settingType,
                          @Nullable final Settings.BooleanConfig booleanSetting,
                          @Nullable final Settings.StringConfig ringtoneSetting) {

        mType = type;
        mTitle = title;
        mSubTitle = subTitle;
        mSettingType = settingType;
        mBooleanSetting = booleanSetting;
        mRingtoneSetting = ringtoneSetting;
    }

    @NonNull
    public static UISettingItem titleItem(@NonNull final String title) {

        return new UISettingItem(Type.TITLE, title, null, null, null, null);
    }

    @NonNull
    public static UISettingItem settingItem(@NonNull final String title, @NonNull final UISetting.TypeSetting type) {

        return new UISettingItem(Type.SETTING, title, null, type, null, null);
    }

    @NonNull
    public static UISettingItem checkboxItem(@NonNull final String title, @NonNull final Settings.BooleanConfig setting) {

        return new UISettingItem(Type.CHECKBOX, title, null,null, setting, null);
    }

    @NonNull
    public static UISettingItem checkboxItem(@NonNull final String title, @NonNull final String subTitle, @NonNull final Settings.BooleanConfig setting) {

        return new UISettingItem(Type.CHECKBOX, title, subTitle, null, setting, null);
    }

    @NonNull
    public static UISettingItem ringtoneItem(@NonNull final String title, @NonNull final Settings.StringConfig setting) {

        return new UISettingItem(Type.RINGTONE, title, null, null, null, setting);
    }

    @NonNull
    public Type getType() {

        return mType;
    }

    @NonNull
    public String getTitle() {

        return mTitle;
    }

    @Nullable
    public String getSubTitle() {

        return mSubTitle;
    }

    @Nullable
    public UISetting.TypeSetting getSettingType() {

        return mSettingType;
    }

    @Nullable
    public Settings.BooleanConfig getBooleanSetting() {

        return mBooleanSetting;
    }

    @Nullable
    public Settings.StringConfig getRingtoneSetting() {

        return mRingtoneSetting;
    }
}
