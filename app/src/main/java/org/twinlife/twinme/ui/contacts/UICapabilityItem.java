/*
 *  Copyright (c) 2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 */

package org.twinlife.twinme.ui.contacts;

import androidx.annotation.NonNull;

public class UICapabilityItem {

    public enum CapabilityItemType {
        SECTION_PERMISSION,
        ALLOW_AUDIO_CALL,
        ALLOW_VIDEO_CALL,
        SECTION_CAMERA_CONTROL,
        CAMERA_CONTROL_INFORMATION,
        SELECT_CAMERA_CONTROL,
        SECTION_ENABLE_SCHEDULE,
        ENABLE_SCHEDULE_INFORMATION,
        ENABLE_SCHEDULE,
        SCHEDULE_START,
        SCHEDULE_END,
        SECTION_ANSWERING_AUTOMATIC,
        ALLOW_ANSWERING_AUTOMATIC,
        INFO_ANSWERING_AUTOMATIC
    }

    @NonNull
    private final CapabilityItemType mType;

    public UICapabilityItem(@NonNull final CapabilityItemType type) {

        mType = type;
    }

    @NonNull
    public CapabilityItemType getType() {

        return mType;
    }
}
