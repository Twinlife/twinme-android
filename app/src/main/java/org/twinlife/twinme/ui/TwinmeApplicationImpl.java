/*
 *  Copyright (c) 2012-2026 twinlife SA.
 *  SPDX-License-Identifier: AGPL-3.0-only
 *
 *  Contributors:
 *   Christian Jacquemot (Christian.Jacquemot@twinlife-systems.com)
 *   Stephane Carrez (Stephane.Carrez@twin.life)
 *   Fabrice Trescartes (Fabrice.Trescartes@twin.life)
 *   Romain Kolb (romain.kolb@skyrock.com)
 */

package org.twinlife.twinme.ui;

import static org.twinlife.twinme.utils.Utils.getScaledAvatar;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.os.SystemClock;
import android.os.strictmode.Violation;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.bumptech.glide.Glide;

import org.twinlife.device.android.twinme.BuildConfig;
import org.twinlife.device.android.twinme.R;
import org.twinlife.twinlife.ConfigurationService;
import org.twinlife.twinlife.ConnectionStatus;
import org.twinlife.twinlife.ConversationService;
import org.twinlife.twinlife.DisplayCallsMode;
import org.twinlife.twinlife.ErrorCode;
import org.twinlife.twinlife.ImageId;
import org.twinlife.twinlife.JobService;
import org.twinlife.twinlife.PeerConnectionService;
import org.twinlife.twinlife.ShareInvitationMode;
import org.twinlife.twinlife.Twincode;
import org.twinlife.twinlife.util.Logger;
import org.twinlife.twinme.NotificationCenter;
import org.twinlife.twinme.TwinmeContext;
import org.twinlife.twinme.calls.CallService;
import org.twinlife.twinme.configuration.Configuration;
import org.twinlife.twinme.glide.FileDescriptorLoader;
import org.twinlife.twinme.glide.MediaInfoImageLoader;
import org.twinlife.twinme.glide.MediaInfoVideoThumbnailLoader;
import org.twinlife.twinme.glide.TwinlifeImageLoader;
import org.twinlife.twinme.models.Profile;
import org.twinlife.twinme.models.Space;
import org.twinlife.twinme.models.SpaceSettings;
import org.twinlife.twinme.notificationCenter.NotificationCenterImpl;
import org.twinlife.twinme.services.AdminService;
import org.twinlife.twinme.services.PeerService;
import org.twinlife.twinme.skin.DisplayMode;
import org.twinlife.twinme.skin.EmojiSize;
import org.twinlife.twinme.skin.FontSize;
import org.twinlife.twinme.ui.spaces.SpaceSettingProperty;
import org.twinlife.twinme.ui.conversationActivity.UIReaction;
import org.twinlife.twinme.utils.AppStateInfo;
import org.twinlife.twinme.utils.FileInfo;
import org.twinlife.twinme.utils.InCallInfo;
import org.twinlife.twinme.utils.TwinmeActivityImpl;
import org.twinlife.twinme.utils.coachmark.CoachMark;
import org.twinlife.twinme.utils.coachmark.CoachMarkManager;
import org.twinlife.twinme.utils.update.LastVersion;
import org.twinlife.twinme.utils.update.LastVersionAction;
import org.twinlife.twinme.utils.update.LastVersionImpl;

import java.io.File;
import java.io.InputStream;
import java.lang.ref.WeakReference;

import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;
import java.util.List;

public class TwinmeApplicationImpl extends org.twinlife.twinme.TwinmeApplicationImpl implements TwinmeApplication, JobService.Observer {
    private static final String LOG_TAG = "TwinmeApplicationImpl";
    private static final boolean DEBUG = false;

    private static final long CALL_QUALITY_MIN_DURATION = 5 * 60;
    private static final long CALL_QUALITY_ASK_FREQUENCY = 10;
    private static final long CALL_QUALITY_INTERVAL_DATE = 10 * 60 * 60 * 24;
    private static final long BACKUP_ASK_FREQUENCY = 60 * 60 * 24 * 30;

    private static final int SHOW_CLICK_TO_CALL_DESCRIPTION_MAX = 5;
    private static final float AUDIO_PLAYER_SPEED_SLOW = 0.5f;
    private static final float AUDIO_PLAYER_SPEED_NORMAL = 1.0f;
    private static final float AUDIO_PLAYER_SPEED_FAST= 1.5f;
    private static final float AUDIO_PLAYER_SPEED_VERY_FAST = 2.0f;

    // Grace period before locking, so that a quick switch out and back (task switcher, system dialog) does not lock.
    // Matches the previous behavior, inherited from LifecycleCallbacksImpl.ENTER_BACKGROUND_DELAY.
    private static final long LOCK_BACKGROUND_DELAY = 700; // ms

    private Bitmap mAnonymousAvatar;
    private Bitmap mDefaultAvatar;
    private Bitmap mDefaultGroupAvatar;
    private NotificationCenterImpl mNotificationCenter;

    private State mState = State.STARTING;

    private volatile InCallInfo mInCallInfo;
    @Nullable
    private volatile AppStateInfo mAppInfo;

    @Nullable
    private volatile AdminService mAdminService;
    @Nullable
    private volatile JobService mJobService;
    private CoachMarkManager mCoachMarkManager;
    private boolean mShowConnectedMessage = true;
    private boolean mIsInBackground = true;
    private WeakReference<TwinmeActivityImpl> mCurrentActivity;

    // Lock screen state, only accessed from the main thread.
    private boolean mLocked = false;
    private int mStartedActivityCount = 0;
    private long mBackgroundStartTime = 0; // SystemClock.elapsedRealtime() when the last activity stopped, 0 if never

    private static WeakReference<TwinmeApplicationImpl> sInstance;

    /**
     * Get the TwinmeApplication instance from the context.
     * <p>
     * We have found that the Activity.getApplication() sometimes does not return the expected TwinmeApplication instance.
     * We are having ClassCastException when we try to convert it to a TwinmeApplication class desipite a correct
     * setup in the Android manifest.
     *
     * @param context the context.
     * @return the Twinme application instance.
     */
    public static TwinmeApplicationImpl getInstance(@Nullable Context context) {

        for (int retry = 0; retry < 10; retry++) {
            if (context instanceof TwinmeApplicationImpl) {
                return (TwinmeApplicationImpl) context;
            }

            if (sInstance != null) {
                TwinmeApplicationImpl app = sInstance.get();
                if (app != null) {
                    return app;
                }
            }

            if (context != null) {
                Context appContext = context.getApplicationContext();
                if (appContext instanceof TwinmeApplicationImpl) {
                    return (TwinmeApplicationImpl) appContext;
                }
            }

            // Try to wait to let Android initialize the application (not sure it will help...).
            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {

            }
        }
        return null;
    }

    //
    // Implement TwinmeApplication interface
    //

    @Override
    @NonNull
    public String getAnonymousName() {

        return getString(R.string.application_unknown_name);
    }

    @Override
    @NonNull
    public Bitmap getAnonymousAvatar() {

        if (mAnonymousAvatar == null) {
            mAnonymousAvatar = getScaledAvatar(getResources(), R.drawable.anonymous_avatar);
        }
        return mAnonymousAvatar;
    }

    @Override
    @NonNull
    public Bitmap getDefaultAvatar() {

        if (mDefaultAvatar == null) {
            mDefaultAvatar = getScaledAvatar(getResources(), R.drawable.default_avatar);
        }
        return mDefaultAvatar;
    }

    @Override
    @NonNull
    public Bitmap getDefaultGroupAvatar() {

        if (mDefaultGroupAvatar == null) {
            mDefaultGroupAvatar = getScaledAvatar(getResources(), R.drawable.anonymous_group_avatar);
        }
        return mDefaultGroupAvatar;
    }

    @Override
    public void setDefaultProfile(@Nullable Profile profile) {

    }

    @Override
    @NonNull
    public NotificationCenter newNotificationCenter(@NonNull TwinmeContext twinmeContext) {

        mNotificationCenter = new NotificationCenterImpl(this, this, twinmeContext);
        return mNotificationCenter;
    }

    @Override
    public void resetPreferences() {
        if (DEBUG) {
            Log.d(LOG_TAG, "resetPreferences");
        }

        Settings.soundEnabled.reset();
        Settings.audioVibration.reset();
        Settings.videoVibration.reset();
        Settings.notificationVibration.reset();
        Settings.audioRingEnabled.reset();
        Settings.videoRingEnabled.reset();
        Settings.notificationRingEnabled.reset();
        Settings.notificatonRingtone.reset();
        Settings.audioCallRingtone.reset();
        Settings.videoCallRingtone.reset().save();
        mNotificationCenter.resetNotificationChannels();
    }

    public static int errorToMessageId(ErrorCode errorCode) {

        int message;
        switch (errorCode) {
            case BAD_REQUEST:
            case FEATURE_NOT_IMPLEMENTED:
            case SERVER_ERROR:
            case LIBRARY_ERROR:
                message = R.string.fatal_error_view_error_code_message;
                break;

            case FEATURE_NOT_SUPPORTED_BY_PEER:
                message = R.string.conversation_view_feature_not_supported_by_peer;
                break;

            case WRONG_LIBRARY_CONFIGURATION:
            case LIBRARY_TOO_OLD:
            case RESTORE_IN_PROGRESS: // TODO BKP: error messages, see enum for error code meaning
                message = R.string.application_wrong_configuration;
                break;

            case ACCOUNT_RESTORED:
                message = R.string.application_account_restored_error;
                break;
                
            case SERVICE_UNAVAILABLE:
            case TWINLIFE_OFFLINE:
                message = org.twinlife.twinme.android.R.string.application_not_connected;
                break;

            case WEBRTC_ERROR:
                message = R.string.application_webrtc_failure;
                break;

            case NO_STORAGE_SPACE:
                message = R.string.application_error_no_storage_space;
                break;

            case FILE_NOT_FOUND:
                message = R.string.application_error_file_not_found;
                break;

            case FILE_NOT_SUPPORTED:
                message = R.string.application_error_media_not_supported;
                break;

            case DATABASE_ERROR:
                message = R.string.application_database_error;
                break;

            case ACCOUNT_DELETED:
                message = R.string.application_account_deleted;
                break;

            case DATABASE_DOWNGRADE_ERROR:
                message = R.string.fatal_error_view_error_database_downgrade;
                break;

            default:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;
        }

        return message;
    }

    @Override
    public void checkLastVersion(@NonNull LastVersion mLastVersion) {

        final TwinmeContext twinmeContext = getTwinmeContext();
        if (twinmeContext != null) {
            LastVersionAction lastVersionAction = new LastVersionAction(twinmeContext, mLastVersion, BuildConfig.CHECK_VERSION_URL);
            lastVersionAction.start();
        }
    }

    @Override
    @NonNull
    public String errorToString(ErrorCode errorCode) {

        int message;
        switch (errorCode) {
            case BAD_REQUEST:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;

            case FEATURE_NOT_IMPLEMENTED:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;

            case FEATURE_NOT_SUPPORTED_BY_PEER:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;

            case ITEM_NOT_FOUND:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;

            case FILE_NOT_FOUND:
                message = R.string.application_error_file_not_found;
                break;

            case FILE_NOT_SUPPORTED:
                message = R.string.application_error_media_not_supported;
                break;

            case LIBRARY_ERROR:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;

            case LIBRARY_TOO_OLD:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;

            case SERVER_ERROR:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;

            case SERVICE_UNAVAILABLE:
                message = R.string.application_no_service;
                break;

            case TWINLIFE_OFFLINE:
                TwinmeContext twinmeContext = getTwinmeContext();
                final ConnectionStatus connectionStatus = twinmeContext != null ? twinmeContext.getConnectionStatus() : ConnectionStatus.NO_SERVICE;
                if (connectionStatus == ConnectionStatus.NO_INTERNET) {
                    message = R.string.application_no_network_connectivity;
                } else if (connectionStatus == ConnectionStatus.CONNECTING) {
                    message = org.twinlife.twinme.android.R.string.application_not_connected;
                } else {
                    message = R.string.application_not_signed_in;
                }
                break;

            case WEBRTC_ERROR:
                message = R.string.application_webrtc_failure;
                break;

            case NO_STORAGE_SPACE:
                message = R.string.application_error_no_storage_space;
                break;

            case DATABASE_ERROR:
                message = R.string.application_database_error;
                break;

            case TIMEOUT_ERROR:
                message = R.string.application_server_timeout;
                break;

            case NOT_AUTHORIZED_OPERATION:
            case NO_PERMISSION:
                message = R.string.application_not_authorized_operation;
                break;

            default:
                message = org.twinlife.twinme.android.R.string.application_operation_failure;
                break;
        }

        return getString(message);
    }

    @Override
    public void onError(@NonNull final Activity activity, ErrorCode errorCode, @Nullable String message, @Nullable Runnable errorCallback) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onError: activity=" + activity + " errorCode=" + errorCode + " message=" + message + " errorCallback=" + errorCallback);
        }

        if (message == null) {
            message = errorToString(errorCode);
        }

        if (errorCallback == null) {
            errorCallback = activity::finish;
        }
        ((TwinmeActivity) activity).error(message, errorCallback);
    }

    @Override
    public boolean showWelcomeScreen() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showWelcomeScreen");
        }

        return Settings.showWelcomeScreen.getBoolean();
    }

    @SuppressLint("ApplySharedPref")
    @Override
    public void hideWelcomeScreen() {
        if (DEBUG) {
            Log.d(LOG_TAG, "hideWelcomeScreen");
        }

        Settings.showWelcomeScreen.setBoolean(false).save();
    }

    @Override
    public void restoreWelcomeScreen() {
        if (DEBUG) {
            Log.d(LOG_TAG, "restoreWelcomeScreen");
        }

        Settings.showWelcomeScreen.setBoolean(true).save();
    }

    @Override
    public void setFirstInstallation() {
        if (DEBUG) {
            Log.d(LOG_TAG, "setFirstInstallation");
        }

        if (Settings.firstInstallation.getLong() == 0) {
            Settings.firstInstallation.setLong(new Date().getTime() / 1000).save();
        }
    }

    @Override
    public boolean showUpgradeScreen() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showUpgradeScreen");
        }

        if (isFeatureSubscribed(org.twinlife.twinme.TwinmeApplication.Feature.GROUP_CALL) || !canShowUpgradeScreen()) {
            return false;
        }

        long oneDay = 60 * 60 * 24;
        long threeDay = 3 * oneDay;
        long fifteenDay = 15 * oneDay;
        long oneWeek = 7 * oneDay;

        long timeInterval = new Date().getTime() / 1000;

        long firstInstallation = Settings.firstInstallation.getLong();
        long firstShowUpgradeScreen = Settings.firstShowUpgradeScreen.getLong();
        if (firstInstallation > 0 && firstShowUpgradeScreen == 0) {
            long diffTimeSinceFirstInstallation = timeInterval - firstInstallation;
            if (diffTimeSinceFirstInstallation < oneDay) {
                return false;
            }
        }

        if (firstShowUpgradeScreen == 0) {
            Settings.firstShowUpgradeScreen.setLong(timeInterval);
            Settings.lastShowUpgradeScreen.setLong(timeInterval).save();

            return true;
        }

        boolean showScreen = false;

        long lastShowUpgradeScreen = Settings.lastShowUpgradeScreen.getLong();
        long diffTimeSinceFirstShow = timeInterval - firstShowUpgradeScreen;
        long diffTimeSinceLastShow = timeInterval - lastShowUpgradeScreen;

        if (diffTimeSinceFirstShow < oneWeek && diffTimeSinceLastShow > threeDay) {
            showScreen = true;
        }  else if (diffTimeSinceLastShow > fifteenDay) {
            showScreen = true;
        }

        if (showScreen) {
            Settings.lastShowUpgradeScreen.setLong(timeInterval).save();
        }

        return showScreen;
    }
    @Override
    public boolean canShowUpgradeScreen() {
        if (DEBUG) {
            Log.d(LOG_TAG, "canShowUpgradeScreen");
        }

        return Settings.canShowUpgradeScreen.getBoolean();
    }

    @Override
    public void setCanShowUpgradeScreen() {
        if (DEBUG) {
            Log.d(LOG_TAG, "setCanShowUpgradeScreen");
        }

        Settings.canShowUpgradeScreen.setBoolean(true).save();
    }

    @Override
    public boolean askPostNotifications() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showWelcomeScreen");
        }

        return Settings.askPostNotificationsPermissions.getBoolean();
    }

    @Override
    public void setAskPostNotifications(boolean value) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setAskPostNotifications");
        }

        Settings.askPostNotificationsPermissions.setBoolean(value).save();
    }

    @Override
    public int fontSize() {
        if (DEBUG) {
            Log.d(LOG_TAG, "fontSize");
        }

        return Settings.fontSize.getInt();
    }

    @Override
    public void updateFontSize(FontSize fontSize) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateFontSize: fontSize=" + fontSize);
        }

        Settings.fontSize.setInt(fontSize.ordinal()).save();
    }

    @Override
    public int mainStyle() {
        if (DEBUG) {
            Log.d(LOG_TAG, "mainStyle");
        }

        return Settings.mainStyle.getColor();
    }

    @Override
    public String mainStyleString() {
        if (DEBUG) {
            Log.d(LOG_TAG, "mainStyleString");
        }

        return Settings.mainStyle.getString();
    }

    @Override
    public void updateMainStyle(String color) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateMainStyle: color=" + color);
        }

        Settings.mainStyle.setString(color).save();
    }

    @Override
    public int emojiFontSize() {
        if (DEBUG) {
            Log.d(LOG_TAG, "emojiFontSize");
        }

        return Settings.emojiSize.getInt();
    }

    @Override
    public void updateEmojiFontSize(EmojiSize emojiSize) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateEmojiFontSize: emojiSize=" + emojiSize);
        }

        Settings.emojiSize.setInt(emojiSize.ordinal()).save();
    }

    @Override
    public boolean visualizationLink() {
        if (DEBUG) {
            Log.d(LOG_TAG, "visualizationLink");
        }

        return Settings.visualizationLink.getBoolean();
    }

    @Override
    public boolean visualizationMap() {
        if (DEBUG) {
            Log.d(LOG_TAG, "visualizationMap");
        }

        return Settings.visualizationMap.getBoolean();
    }

    @Override
    public boolean hapticFeedbackModeEnable() {
        if (DEBUG) {
            Log.d(LOG_TAG, "hapticFeedbackModeEnable");
        }

        return Settings.hapticFeedbackEnable.getBoolean();
    }

    @Override
    public boolean soundEffectsEnable() {
        if (DEBUG) {
            Log.d(LOG_TAG, "soundEffectsEnable");
        }

        return Settings.soundEffectsEnable.getBoolean();
    }

    @Override
    public int defaultTab() {
        if (DEBUG) {
            Log.d(LOG_TAG, "defaultTab");
        }

        return Settings.defaultTab.getInt();
    }

    @Override
    public void updateDefaultTab(DefaultTab defaultTab) {

        Settings.defaultTab.setInt(defaultTab.ordinal()).save();
    }

    @Override
    public void updateDisplayMode(DisplayMode displayMode) {

        Settings.displayMode.setInt(displayMode.ordinal()).save();
    }

    @Override
    public int displayMode() {
        if (DEBUG) {
            Log.d(LOG_TAG, "displayMode");
        }

        final int defaultDisplayMode = Settings.displayMode.getInt();

        final Space currentSpace = getCurrentSpace();
        if (currentSpace != null) {
            final SpaceSettings spaceSettings = currentSpace.getSpaceSettings();
            if (!spaceSettings.getBoolean(SpaceSettingProperty.PROPERTY_DEFAULT_APPEARANCE_SETTINGS, true)) {
                return Integer.parseInt(spaceSettings.getString(SpaceSettingProperty.PROPERTY_DISPLAY_MODE, Settings.displayMode.getInt() + ""));
            }
        }

        final TwinmeContext twinmeContext = getTwinmeContext();
        if (twinmeContext != null) {
            return Integer.parseInt(twinmeContext.getDefaultSpaceSettings().getString(SpaceSettingProperty.PROPERTY_DISPLAY_MODE, defaultDisplayMode + ""));
        }

        return defaultDisplayMode;
    }

    @Override
    public boolean messageCopyAllowed() {
        if (DEBUG) {
            Log.d(LOG_TAG, "messageCopyAllowed");
        }

        Space space = getCurrentSpace();
        if (space != null) {
            return space.messageCopyAllowed();
        }

        return Settings.messageCopyAllowed.getBoolean();
    }

    @Override
    public boolean fileCopyAllowed() {
        if (DEBUG) {
            Log.d(LOG_TAG, "fileCopyAllowed");
        }

        Space space = getCurrentSpace();
        if (space != null) {
            return space.fileCopyAllowed();
        }

        return Settings.fileCopyAllowed.getBoolean();
    }

    @Override
    public boolean imageCopyAllowed() {
        if (DEBUG) {
            Log.d(LOG_TAG, "imageCopyAllowed");
        }

        return fileCopyAllowed();
    }

    @Override
    public boolean audioCopyAllowed() {
        if (DEBUG) {
            Log.d(LOG_TAG, "audioCopyAllowed");
        }

        return fileCopyAllowed();
    }

    @Override
    public boolean videoCopyAllowed() {
        if (DEBUG) {
            Log.d(LOG_TAG, "videoCopyAllowed");
        }

        return fileCopyAllowed();
    }

    @Override
    public DisplayCallsMode displayCallsMode() {

        return DisplayCallsMode.fromInteger(Settings.displayCallsMode.getInt());
    }

    @Override
    public void setDisplayCallsMode(DisplayCallsMode displayCallsMode) {

        Settings.displayCallsMode.setInt(DisplayCallsMode.toInteger(displayCallsMode)).save();
    }

    @NonNull
    public PeerConnectionService.IceTransportMode getIceTransportMode() {

        return Settings.iceTransportMode.getEnum();
    }

    @Override
    public void setIceTransportMode(@NonNull PeerConnectionService.IceTransportMode iceTransportMode) {

        Settings.iceTransportMode.setEnum(iceTransportMode).save();
    }

    @NonNull
    public ShareInvitationMode getShareInvitationMode() {

        return Settings.shareInvitationMode.getEnum();
    }

    @Override
    public void setShareInvitationMode(@NonNull ShareInvitationMode shareInvitationMode) {

        Settings.shareInvitationMode.setEnum(shareInvitationMode).save();
    }

    @Override
    public int updateProfileMode() {

        return Settings.profileUpdateMode.getInt();
    }

    @Override
    public void setUpdateProfileMode(Profile.UpdateMode updateProfileMode) {

        Settings.profileUpdateMode.setInt(updateProfileMode.ordinal()).save();
    }

    @Override
    public String defaultDirectoryToSaveFiles() {
        if (DEBUG) {
            Log.d(LOG_TAG, "defaultDirectoryToSaveFiles");
        }

        String userDefaultDir = Settings.defaultDirectoryToSave.getString();
        File defaultDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (userDefaultDir == null) {
            return defaultDir.getPath();
        }

        if (userDefaultDir.startsWith("/")) {
            File userDir = new File(userDefaultDir);
            if (userDir.exists()) {
                return userDefaultDir;
            }
            return defaultDir.getPath();
        }

        File userDir = new File(defaultDir.getParentFile(), userDefaultDir);
        if (userDir.exists()) {
            return userDir.getPath();
        }
        return defaultDir.getPath();
    }

    @Override
    public String defaultDirectoryToExportFiles() {
        if (DEBUG) {
            Log.d(LOG_TAG, "defaultDirectoryToExportFiles");
        }

        String userDefaultDir = Settings.defaultDirectoryToExport.getString();
        File defaultDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (userDefaultDir == null) {
            return defaultDir.getPath();
        }

        if (userDefaultDir.startsWith("/")) {
            File userDir = new File(userDefaultDir);
            if (userDir.exists()) {
                return userDefaultDir;
            }
            return defaultDir.getPath();
        }

        File userDir = new File(defaultDir.getParentFile(), userDefaultDir);
        if (userDir.exists()) {
            return userDir.getPath();
        }
        return defaultDir.getPath();
    }

    @Override
    public Uri defaultUriToSaveFiles() {
        if (DEBUG) {
            Log.d(LOG_TAG, "defaultUriToSaveFiles");
        }

        String documentId = Settings.defaultDocumentIdToSave.getString();
        if (documentId.isEmpty()) {
            return MediaStore.Files.getContentUri("external");
        }

        String authority = Settings.defaultUriAuthorityToSave.getString();
        if (authority == null) {
            authority = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath();
        }

        return DocumentsContract.buildDocumentUri(authority, documentId);
    }

    @Override
    public int qualityMedia() {

        return Settings.qualityMedia.getInt();
    }

    @Override
    public void setQualityMedia(QualityMedia qualityMedia) {

        Settings.qualityMedia.setInt(qualityMedia.ordinal()).save();
    }

    public State getState() {

        return mState;
    }

    public void setReady() {

        mState = State.READY;
    }

    @Override
    public InCallInfo inCallInfo() {

        return mInCallInfo;
    }

    @Override
    public void setInCallInfo(InCallInfo inCallInfo) {

        mInCallInfo = inCallInfo;
    }

    @Override
    public boolean screenLocked() {
        if (DEBUG) {
            Log.d(LOG_TAG, "screenLocked");
        }

        return Settings.privacyActivityScreenLock.getBoolean();
    }

    @Override
    public void setScreenLocked(boolean lock) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setScreenLocked: lock=" + lock);
        }

        Settings.privacyActivityScreenLock.setBoolean(lock).save();

        TwinmeContext twinmeContext = getTwinmeContext();
        if (twinmeContext != null) {
            twinmeContext.setDynamicShortcuts();
        }
    }

    @Override
    public int screenLockTimeout() {
        if (DEBUG) {
            Log.d(LOG_TAG, "screenLockTimeout");
        }

        return Settings.privacyScreenLockTimeout.getInt();
    }

    @Override
    public void updateScreenLockTimeout(int time) {

        Settings.privacyScreenLockTimeout.setInt(time).save();
    }

    @Override
    public boolean lastScreenHidden() {
        if (DEBUG) {
            Log.d(LOG_TAG, "lastScreenHidden");
        }

        return Settings.privacyHideLastScreen.getBoolean();
    }

    @Override
    public void setLastScreenHidden(boolean hide) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setLastScreenHidden: hide=" + hide);
        }

        Settings.privacyHideLastScreen.setBoolean(hide).save();
    }

    @Override
    public boolean showLockScreen() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showLockScreen");
        }

        return mLocked;
    }

    @Override
    public void unlockScreen() {
        if (DEBUG) {
            Log.d(LOG_TAG, "unlockScreen");
        }

        mLocked = false;
    }

    public boolean isVideoInFitMode() {
        if (DEBUG) {
            Log.d(LOG_TAG, "isVideoInFitMode");
        }

        return Settings.videoCallInFitMode.getBoolean();
    }

    @Override
    public void setVideoInFitMode(boolean fitMode) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setVideoInFitMode: fitMode=" + fitMode);
        }

        Settings.videoCallInFitMode.setBoolean(fitMode).save();
    }

    @Override
    public boolean askCallQualityWithCallDuration(long duration) {
        if (DEBUG) {
            Log.d(LOG_TAG, "askCallQualityWithCallDuration");
        }

        if (duration > CALL_QUALITY_MIN_DURATION) {
            int callCount = Settings.callQualityCount.getInt() + 1;
            boolean askCallQuality = false;
            long timeInterval = new Date().getTime() / 1000;
            if (Settings.callQualityLastDate.getLong() == 0) {
                askCallQuality = true;
            } else {
                long callQualityLastDate = Settings.callQualityLastDate.getLong();
                long diffTimeSinceLastDate = timeInterval - callQualityLastDate;
                if (diffTimeSinceLastDate > CALL_QUALITY_INTERVAL_DATE || callCount >= CALL_QUALITY_ASK_FREQUENCY) {
                    askCallQuality = true;
                }
            }

            if (askCallQuality) {
                callCount = 0;
                Settings.callQualityLastDate.setLong(timeInterval).save();
            }

            Settings.callQualityCount.setInt(callCount).save();

            return askCallQuality;
        }

        return false;
    }

    //
    // Reaction
    //

    @Override
    public List<Integer> getReactionOrder() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getReactionOrder");
        }

        final UIReaction.ReactionType[] reactions = UIReaction.ReactionType.values();
        final List<Integer> order = new ArrayList<>();
        final String savedOrder = Settings.reactionOrder.getString();

        if (savedOrder != null) {
            for (String component : savedOrder.split("-")) {
                try {
                    final int reaction = Integer.parseInt(component);
                    if (reaction >= 0 && reaction < reactions.length && !order.contains(reaction)) {
                        order.add(reaction);
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore invalid entries and append missing reactions below.
                }
            }
        }

        // Append any missing reactions to the end of the order list.
        for (int reaction = 0; reaction < reactions.length; reaction++) {
            if (!order.contains(reaction)) {
                order.add(reaction);
            }
        }

        // Save the order if it was not previously saved.
        if (savedOrder == null) {
            saveReactionOrder(order);
        }

        return order;
    }

    @Override
    public void updateReactionOrder(int reaction) {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateReactionOrder: reaction=" + reaction);
        }

        if (reaction < 0 || reaction >= UIReaction.ReactionType.values().length) {
            return;
        }

        final List<Integer> order = getReactionOrder();
        order.remove(Integer.valueOf(reaction));
        order.add(0, reaction);
        saveReactionOrder(order);
    }

    private void saveReactionOrder(List<Integer> order) {
        if (DEBUG) {
            Log.d(LOG_TAG, "saveReactionOrder: order=" + order);
        }

        final StringBuilder builder = new StringBuilder();
        for (int i = 0; i < order.size(); i++) {
            if (i > 0) {
                builder.append("-");
            }
            builder.append(order.get(i));
        }
        Settings.reactionOrder.setString(builder.toString()).save();
    }

    //
    // Backup
    //

    @Override
    public boolean showBackupWarning() {

        long timeInterval = new Date().getTime() / 1000;
        long lastBackupDateLong = Settings.lastBackupDate.getLong();
        long firstInstallationBackupDateLong = Settings.firstInstallationBackupDate.getLong();
        long diffTimeSinceLastBackup = timeInterval - lastBackupDateLong;
        long diffTimeFirstInstallationBackup = timeInterval - firstInstallationBackupDateLong;

        if ((diffTimeSinceLastBackup > BACKUP_ASK_FREQUENCY && lastBackupDateLong != 0) || (diffTimeFirstInstallationBackup > BACKUP_ASK_FREQUENCY)) {
            long lastBackupAlertDateLong = Settings.lastBackupAlertDate.getLong();
            if (lastBackupAlertDateLong == 0) {
                return true;
            }

            long diffTimeSinceLastBackupBackupAlert = timeInterval - lastBackupAlertDateLong;
            return diffTimeSinceLastBackupBackupAlert > BACKUP_ASK_FREQUENCY;
        }

        return false;
    }

    @Override
    public void setLastBackupAlertDate() {

        Settings.lastBackupAlertDate.setLong(new Date().getTime() / 1000).save();
    }

    @Override
    public void setLastBackupDate() {

        Settings.lastBackupDate.setLong(new Date().getTime() / 1000).save();
    }

    @Override
    public long getLastBackupDate() {

        return Settings.lastBackupDate.getLong();
    }

    @Override
    public void clearLastBackupDate() {

        Settings.lastBackupDate.setLong(0).save();
    }

    @Override
    public void setFirstInstallationBackupDate() {
        if (DEBUG) {
            Log.d(LOG_TAG, "setFirstInstallationBackupDate");
        }

        if (Settings.firstInstallationBackupDate.getLong() == 0) {
            Settings.firstInstallationBackupDate.setLong(new Date().getTime() / 1000).save();
        }
    }

    //
    // Authentication Section
    //

    @Override
    public boolean showAuthenticationSection() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showAuthenticationSection");
        }

        return Settings.showAuthenticationSection.getBoolean();
    }

    @Override
    public void setAuthenticationSectionVisibility(boolean value) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setAuthenticationSectionVisibility: " + value);
        }

        Settings.showAuthenticationSection.setBoolean(value).save();
    }

    //
    // Conversation Management
    //

    @Override
    public float audioItemPlaybackSpeed() {

        return Settings.audioItemPlaybackSpeed.getFloat();
    }

    @Override
    public  void updateAudioItemPlaybackSpeed() {

        float speed = Settings.audioItemPlaybackSpeed.getFloat();
        if (speed == AUDIO_PLAYER_SPEED_NORMAL) {
            speed = AUDIO_PLAYER_SPEED_FAST;
        } else  if (speed == AUDIO_PLAYER_SPEED_FAST) {
            speed = AUDIO_PLAYER_SPEED_VERY_FAST;
        } else  if (speed == AUDIO_PLAYER_SPEED_VERY_FAST) {
            speed = AUDIO_PLAYER_SPEED_SLOW;
        } else {
            speed = AUDIO_PLAYER_SPEED_NORMAL;
        }
        Settings.audioItemPlaybackSpeed.setFloat(speed).save();
    }

    //
    //  App Info Management
    //

    @Override
    @Nullable
    public AppStateInfo appInfo() {
        if (DEBUG) {
            Log.d(LOG_TAG, "appInfo");
        }

        return mAppInfo;
    }

    @Override
    public void setAppInfo(@Nullable AppStateInfo appInfo) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setAppInfo: " + appInfo);
        }

        mAppInfo = appInfo;
    }

    //
    //  Ephemeral Message
    //

    @Override
    public int ephemeralExpireTimeout(){
        if (DEBUG) {
            Log.d(LOG_TAG, "ephemeralExpireTimeout");
        }

        return Settings.ephemeralMessageExpireTimeout.getInt();
    }

    public void onConnectionStatusChange(@NonNull ConnectionStatus connectionStatus) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onConnectionStatusChange " + connectionStatus);
        }

        final TwinmeActivityImpl activity;
        synchronized (this) {
            if (mCurrentActivity == null) {
                activity = null;
            } else {
                activity = mCurrentActivity.get();
            }
        }
        if (activity != null) {
            activity.runOnUiThread(() -> activity.onConnectionStatusChange(connectionStatus));
        }
    }

    @Override
    public boolean showConnectedMessage() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showConnectedMessage");
        }

        return mShowConnectedMessage;
    }

    @Override
    public void setShowConnectedMessage(boolean show) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setShowConnectedMessage: show=" + show);
        }

        mShowConnectedMessage = show;
    }

    //
    // Override TwinmeApplicationImpl methods
    //

    @Override
    public void onCreate() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onCreate");
        }

        sInstance = new WeakReference<>(this);

        mAnonymousAvatar = getScaledAvatar(getResources(), R.drawable.anonymous_avatar);
        mDefaultAvatar = getScaledAvatar(getResources(), R.drawable.default_avatar);
        mDefaultGroupAvatar = getScaledAvatar(getResources(), R.drawable.anonymous_group_avatar);

        try (InputStream is = getResources().openRawResource(R.raw.tool)) {
            setTwinlifeConfiguration(new Configuration(), is);
        } catch (Exception ex) {
            if (Logger.DEBUG) {
                Log.e(LOG_TAG, "Error in configuration", ex);
            }
            setTwinlifeConfiguration(new Configuration(), null);
        }

        // should be done after initialization
        super.onCreate();

        if (org.twinlife.twinlife.BuildConfig.ENABLE_CHECKS) {
            StrictMode.enableDefaults();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Replace the enableDefaults() thread policy to filter violations reported by system code.
                StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
                        .detectAll()
                        .penaltyListener(Runnable::run, TwinmeApplicationImpl::onThreadViolation)
                        .build());
            }
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
                    .detectLeakedClosableObjects()
                    .detectLeakedSqlLiteObjects()
                    .detectLeakedRegistrationObjects()
                    .penaltyLog()
                    .build());
        }

        final ConfigurationService configurationService = initialize(this::setup);
        Settings.init(configurationService);

        // Registered after Settings.init(): the lock screen state is computed from the settings.
        registerActivityLifecycleCallbacks(new LockScreenLifecycleCallbacks());

        mCoachMarkManager = new CoachMarkManager();
    }

    /**
     * Deferred setup executed from the twinlife executor thread, BEFORE the library is
     * configured.
     * @param twinmeContext the twinme context.
     */
    private void setup(@NonNull TwinmeContext twinmeContext) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setup");
        }

        final JobService jobService = twinmeContext.getJobService();
        mJobService = jobService;
        jobService.setObserver(this);

        setFirstInstallationBackupDate();

        // Setup so that the 'description' and 'capabilities' attributes are copied from the Profile
        // when a new relation is created.
        twinmeContext.registerSharedTwincodeAttribute(Twincode.DESCRIPTION, Twincode.DESCRIPTION);
        twinmeContext.registerSharedTwincodeAttribute(Twincode.CAPABILITIES, Twincode.CAPABILITIES);
        mAdminService = new AdminService(twinmeContext, this);

        // Create the default space settings based on the user's current settings.
        SpaceSettings defaultSettings = new SpaceSettings(getResources().getString(R.string.space_appearance_view_general_title));
        defaultSettings.setMessageCopyAllowed(Settings.messageCopyAllowed.getBoolean());
        defaultSettings.setFileCopyAllowed(Settings.fileCopyAllowed.getBoolean());
        twinmeContext.setDefaultSpaceSettings(defaultSettings, getResources().getString(R.string.application_default));

        Glide glide = Glide.get(this);
        glide.getRegistry()
                .append(ImageId.class, Bitmap.class, TwinlifeImageLoader.Factory.create(twinmeContext))
                .append(ConversationService.FileDescriptor.class, InputStream.class, FileDescriptorLoader.Factory.create(twinmeContext))
                .append(FileInfo.class, InputStream.class, MediaInfoImageLoader.Factory.create())
                .append(FileInfo.class, Bitmap.class, MediaInfoVideoThumbnailLoader.Factory.create(this));

        twinmeContext.executeImage(glide::clearDiskCache);
    }

    @Override
    public void onEnterBackground() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onEnterBackground");
        }

        final JobService jobService = mJobService;
        mIsInBackground = true;
        boolean isIdle = jobService == null || jobService.isIdle();
        if (!isIdle && !CallService.isRunning()) {
            PeerService.startService(this, -1, System.currentTimeMillis());
        }
    }

    @Override
    public void onEnterForeground() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onEnterForeground");
        }

        mIsInBackground = false;
    }

    @Override
    public void onBackgroundNetworkStart() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBackgroundNetworkStart");
        }
    }

    @Override
    public void onBackgroundNetworkStop() {
        if (DEBUG) {
            Log.d(LOG_TAG, "onBackgroundNetworkStop");
        }
    }

    @Override
    public void onActivePeers(int count) {
        if (DEBUG) {
            Log.d(LOG_TAG, "onActivePeers count=" + count);
        }
    }

    //
    // Implement TwinmeApplication Methods
    //

    @Override
    @Nullable
    public Uri getRingtone(RingtoneType ringtoneType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getRingtone: ringtoneType=" + ringtoneType);
        }

        if (!Settings.soundEnabled.getBoolean()) {
            return null;
        }
        boolean hasRingtone = false;
        switch (ringtoneType) {
            case AUDIO_RINGTONE:
                hasRingtone = Settings.audioRingEnabled.getBoolean();
                break;

            case VIDEO_RINGTONE:
                hasRingtone = Settings.videoRingEnabled.getBoolean();
                break;

            case NOTIFICATION_RINGTONE:
                hasRingtone = Settings.notificationRingEnabled.getBoolean();
                break;
        }

        if (!hasRingtone) {

            return null;
        }

        String ringtone = null;
        switch (ringtoneType) {
            case AUDIO_RINGTONE:
                ringtone = Settings.audioCallRingtone.getString();
                break;

            case VIDEO_RINGTONE:
                ringtone = Settings.videoCallRingtone.getString();
                break;

            case NOTIFICATION_RINGTONE:
                ringtone = Settings.notificatonRingtone.getString();
                break;
        }

        Uri ringtoneUri = null;
        if (ringtone != null) {
            ringtoneUri = Uri.parse(ringtone);

            // Refuse a file:// because this is not allowed on SDK 24 and higher.
            // We will get the FileUriExposedException when the notification is created.
            // This concerns only Android 7 and Android 7.1 since Android 8 and above use notification channels.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && ringtoneUri.toString().startsWith("file://")) {
                ringtoneUri = null;
            }
        }
        switch (ringtoneType) {
            case AUDIO_RINGTONE:
                if (ringtoneUri == null || ringtoneUri.equals(android.provider.Settings.System.DEFAULT_RINGTONE_URI)) {
                    ringtoneUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.audio_call_ringtone);
                }
                break;

            case VIDEO_RINGTONE:
                if (ringtoneUri == null || ringtoneUri.equals(android.provider.Settings.System.DEFAULT_RINGTONE_URI)) {
                    ringtoneUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.video_call_ringtone);
                }
                break;

            case NOTIFICATION_RINGTONE:
                if (ringtoneUri == null || ringtoneUri.equals(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)) {
                    ringtoneUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.notification_ringtone);
                }
                break;
        }

        Uri mediaUri = null;
        if (ringtoneUri != null && android.provider.Settings.AUTHORITY.equals(ringtoneUri.getAuthority())) {
            try (Cursor cursor = getContentResolver().query(ringtoneUri, new String[]{android.provider.Settings.NameValueTable.VALUE}, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    String value = cursor.getString(0);
                    mediaUri = Uri.parse(value);
                }
            } catch (Exception exception) {
                mediaUri = null;
            }
        } else {
            mediaUri = ringtoneUri;
        }

        return mediaUri;
    }

    @Override
    public boolean getVibration(RingtoneType ringtoneType) {
        if (DEBUG) {
            Log.d(LOG_TAG, "getVibration: ringtoneType=" + ringtoneType);
        }

        if (!Settings.soundEnabled.getBoolean()) {
            return false;
        }
        boolean vibration = true;
        switch (ringtoneType) {
            case AUDIO_RINGTONE:
                vibration = Settings.audioVibration.getBoolean();
                break;

            case VIDEO_RINGTONE:
                vibration = Settings.videoVibration.getBoolean();
                break;

            case NOTIFICATION_RINGTONE:
                vibration = Settings.notificationVibration.getBoolean();
                break;
        }
        return vibration;
    }

    @Override
    public boolean getDisplayNotificationSender() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getDisplayNotificationSender");
        }

        return Settings.displayNotificationSender.getBoolean();
    }

    @Override
    public boolean getDisplayNotificationContent() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getDisplayNotificationContent");
        }

        return Settings.displayNotificationContent.getBoolean();
    }

    @Override
    public boolean getDisplayNotificationLike() {
        if (DEBUG) {
            Log.d(LOG_TAG, "getDisplayNotificationLike");
        }

        return Settings.displayNotificationLike.getBoolean();
    }

    @NonNull
    @Override
    public String getApplicationName() {
        return getString(R.string.application_name);
    }

    @Override
    @Nullable
    public LastVersion loadLastVersion(){
        return LastVersionImpl.load(this);
    }

    @Override
    @Nullable
    public synchronized LastVersion getLastVersion() {
        final AdminService adminService = mAdminService;
        if (adminService == null) {
            return null;
        }

        LastVersion lastVersion = adminService.getLastVersion();
        if (lastVersion == null) {
            lastVersion = loadLastVersion();
            adminService.setLastVersion(lastVersion);
        }

        return lastVersion;
    }

    @Override
    public boolean hasNewVersion() {

        LastVersion lastVersion = getLastVersion();
        return lastVersion != null && lastVersion.hasNewVersion();
    }

    @Override
    public boolean showWhatsNew() {

        long oneDay = 60 * 60 * 24;
        long period = 20 * oneDay;

        long timeInterval = new Date().getTime() / 1000;

        long firstInstallation = Settings.firstInstallation.getLong();
        if (firstInstallation > 0) {
            long diffTimeSinceFirstInstallation = timeInterval - firstInstallation;
            if (diffTimeSinceFirstInstallation < period) {
                return false;
            }
        }

        LastVersion lastVersion = getLastVersion();
        return lastVersion != null && lastVersion.isVersionUpdated();
    }

    @Override
    public boolean showEnableNotificationScreen() {

        long oneDay = 60 * 60 * 24;

        long timeInterval = new Date().getTime() / 1000;
        boolean showScreen = false;

        long lastShowEnableNotificationScreen = Settings.lastShowEnableNotificationScreen.getLong();
        long diffTimeSinceLastShow = timeInterval - lastShowEnableNotificationScreen;

        if (diffTimeSinceLastShow > oneDay) {
            showScreen = true;
        }

        if (showScreen) {
            Settings.lastShowEnableNotificationScreen.setLong(timeInterval).save();
        }

        return showScreen;
    }

    //
    // Invitation subscription
    //
    @Override
    public String getInvitationSubscriptionImage() {

        return Settings.premiumSubscriptionInvitationImage.getString();
    }

    @Override
    public void setInvitationSubscriptionImage(String image) {

        Settings.premiumSubscriptionInvitationImage.setString(image).save();
    }

    @Override
    public String getInvitationSubscriptionTwincode() {

        return Settings.premiumSubscriptionInvitationTwincode.getString();
    }

    @Override
    public void setInvitationSubscriptionTwincode(String twincode) {

        Settings.premiumSubscriptionInvitationTwincode.setString(twincode).save();
    }

    //
    // Coach Mark
    //

    @Override
    public boolean showCoachMark() {

        return mCoachMarkManager.showCoachMark();
    }

    @Override
    public void setShowCoachMark(boolean showCoachMark) {

        mCoachMarkManager.setShowCoachMark(showCoachMark);
    }

    @Override
    public boolean showCoachMark(CoachMark.CoachMarkTag coachMarkTag) {

        return mCoachMarkManager.showCoachMark(coachMarkTag);
    }

    @Override
    public void hideCoachMark(CoachMark.CoachMarkTag coachMarkTag) {

        mCoachMarkManager.hideCoachMark(coachMarkTag);
    }

    //
    // current space
    //
    @Override
    public boolean isCurrentSpace(UUID spaceId) {
        Space currentSpace = getCurrentSpace();
        return currentSpace != null && currentSpace.getId().equals(spaceId);
    }

    @Override
    public boolean hasCurrentSpace() {

        return getCurrentSpace() != null;
    }

    @Override
    public Space getCurrentSpace() {
        AdminService adminService = mAdminService;
        if (adminService == null) {
            return null;
        }
        return adminService.getCurrentSpace();
    }

    //
    // background
    //
    @Override
    public boolean isInBackground() {

        return mIsInBackground;
    }

    //
    // Group call animation
    //

    @Override
    public boolean showGroupCallAnimation() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showGroupCallAnimation");
        }

        return Settings.showGroupCallAnimation.getBoolean();
    }

    @SuppressLint("ApplySharedPref")
    @Override
    public void hideGroupCallAnimation() {
        if (DEBUG) {
            Log.d(LOG_TAG, "hideGroupCallAnimation");
        }

        Settings.showGroupCallAnimation.setBoolean(false).save();
    }

    //
    // Click to call description
    //
    @Override
    public boolean showClickToCallDescription() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showClickToCallDescription");
        }

        int showClickToCallDescriptionCount = Settings.showClickToCallDescriptionCount.getInt();
        if (showClickToCallDescriptionCount < SHOW_CLICK_TO_CALL_DESCRIPTION_MAX) {
            Settings.showClickToCallDescriptionCount.setInt(showClickToCallDescriptionCount + 1).save();
            return true;
        }

        return false;
    }

    //
    // Space description
    //
    @Override
    public boolean showSpaceDescription() {
        if (DEBUG) {
            Log.d(LOG_TAG, "showSpaceDescription");
        }

        return Settings.showSpaceDescription.getBoolean();
    }

    @SuppressLint("ApplySharedPref")
    @Override
    public void hideSpaceDescription() {
        if (DEBUG) {
            Log.d(LOG_TAG, "hideSpaceDescription");
        }

        Settings.showSpaceDescription.setBoolean(false).save();
    }

    //
    // Telecom
    //

    @Override
    public boolean isTelecomEnable() {
        if (DEBUG) {
            Log.d(LOG_TAG, "isTelecomEnable");
        }

        return Settings.useTelecom.getBoolean();
    }

    @Override
    public void setUseTelecom(boolean enable) {
        if (DEBUG) {
            Log.d(LOG_TAG, "setUseTelecom");
        }

        Settings.useTelecom.setBoolean(enable).save();
    }

    //
    // Onboarding
    //

    @Override
    public boolean startCallRestrictionMessage() {

        return Settings.showCallRestrictionMessage.getBoolean();
    }

    @Override
    public void setShowCallRestrictionMessage(boolean show) {

        Settings.showCallRestrictionMessage.setBoolean(show).save();
    }

    @Override
    public boolean startOnboarding(OnboardingType onboardingType) {

        switch (onboardingType) {
            case CERTIFIED_RELATION:
                return Settings.showCertifiedRelationOnboarding.getBoolean();

            case SPACE:
                return Settings.showSpaceOnboarding.getBoolean();

            case PROFILE:
                return Settings.showProfileOnboarding.getBoolean();

            case EXTERNAL_CALL:
                return Settings.showExternalCallOnboarding.getBoolean();

            case TRANSFER:
                return Settings.showTransferOnboarding.getBoolean();

            case ENTER_MINI_CODE:
                return Settings.showEnterMiniCodeOnboarding.getBoolean();

            case MINI_CODE:
                return Settings.showMiniCodeOnboarding.getBoolean();

            case REMOTE_CAMERA:
                return Settings.showRemoteCameraOnboarding.getBoolean();

            case REMOTE_CAMERA_SETTING:
                return Settings.showRemoteCameraSettingOnboarding.getBoolean();

            case TRANSFER_CALL:
                return Settings.showTransferCallOnboarding.getBoolean();

            case PROXY:
                return Settings.showProxyOnboarding.getBoolean();

            case BACKUP:
                return Settings.showBackupOnboarding.getBoolean();

            case RESTORE:
                return Settings.showRestoreOnboarding.getBoolean();

            case VERIFY_BACKUP:
                return Settings.showVerifyBackupOnboarding.getBoolean();

            case BACKUP_BETA:
                return Settings.showBetaBackupOnboarding.getBoolean();

            case SHARE_CONTACT:
                return Settings.showShareContactOnboarding.getBoolean();

            default:
                return false;
        }
    }

    @Override
    public void setShowOnboardingType(OnboardingType onboardingType, boolean state) {

        switch (onboardingType) {
            case CERTIFIED_RELATION:
                Settings.showCertifiedRelationOnboarding.setBoolean(state).save();
                break;

            case SPACE:
                Settings.showSpaceOnboarding.setBoolean(state).save();
                break;

            case PROFILE:
                Settings.showProfileOnboarding.setBoolean(state).save();
                break;

            case EXTERNAL_CALL:
                Settings.showExternalCallOnboarding.setBoolean(state).save();
                break;

            case TRANSFER:
                Settings.showTransferOnboarding.setBoolean(state).save();
                break;

            case ENTER_MINI_CODE:
                Settings.showEnterMiniCodeOnboarding.setBoolean(state).save();
                break;

            case MINI_CODE:
                Settings.showMiniCodeOnboarding.setBoolean(state).save();
                break;

            case REMOTE_CAMERA:
                Settings.showRemoteCameraOnboarding.setBoolean(state).save();
                break;

            case REMOTE_CAMERA_SETTING:
                Settings.showRemoteCameraSettingOnboarding.setBoolean(state).save();
                break;

            case TRANSFER_CALL:
                Settings.showTransferCallOnboarding.setBoolean(state).save();
                break;

            case PROXY:
                Settings.showProxyOnboarding.setBoolean(state).save();

            case BACKUP:
                Settings.showBackupOnboarding.setBoolean(state).save();
                break;

            case RESTORE:
                Settings.showRestoreOnboarding.setBoolean(state).save();
                break;

            case VERIFY_BACKUP:
                Settings.showVerifyBackupOnboarding.setBoolean(state).save();
                break;

            case BACKUP_BETA:
                Settings.showBetaBackupOnboarding.setBoolean(state).save();
                break;

            case SHARE_CONTACT:
                Settings.showShareContactOnboarding.setBoolean(state).save();
                break;

            default:
                break;
        }
    }

    @Override
    public void resetOnboarding() {

        Settings.showCertifiedRelationOnboarding.setBoolean(true).save();
        Settings.showSpaceOnboarding.setBoolean(true).save();
        Settings.showProfileOnboarding.setBoolean(true).save();
        Settings.showExternalCallOnboarding.setBoolean(true).save();
        Settings.showTransferOnboarding.setBoolean(true).save();
        Settings.showEnterMiniCodeOnboarding.setBoolean(true).save();
        Settings.showMiniCodeOnboarding.setBoolean(true).save();
        Settings.showRemoteCameraOnboarding.setBoolean(true).save();
        Settings.showRemoteCameraSettingOnboarding.setBoolean(true).save();
        Settings.showTransferCallOnboarding.setBoolean(true).save();
        Settings.showProxyOnboarding.setBoolean(true).save();
        Settings.showBackupOnboarding.setBoolean(true).save();
        Settings.showRestoreOnboarding.setBoolean(true).save();
        Settings.showVerifyBackupOnboarding.setBoolean(true).save();
        Settings.showBetaBackupOnboarding.setBoolean(true).save();
        Settings.showShareContactOnboarding.setBoolean(true).save();
    }

    @Override
    public boolean startWarningLocationBackground() {

        return Settings.showWarningBackgroundLocation.getBoolean();
    }

    @Override
    public void setShowWarningLocationBackground(boolean show) {

        Settings.showWarningBackgroundLocation.setBoolean(show).save();
    }

    @Override
    public boolean startWarningLocationExact() {

        return Settings.showWarningExactLocation.getBoolean();
    }

    @Override
    public void setShowWarningLocationExact(boolean show) {

        Settings.showWarningExactLocation.setBoolean(show).save();
    }

    @Override
    public boolean startWarningEditMessage() {

        return Settings.showWarningEditMessage.getBoolean();
    }

    @Override
    public void setShowWarningEditMessage(boolean show) {

        Settings.showWarningEditMessage.setBoolean(show).save();
    }

    public void setCurrentActivity(@NonNull TwinmeActivityImpl activity) {

        synchronized (this) {
            mCurrentActivity = new WeakReference<>(activity);
        }
    }

    /**
     * StrictMode thread policy listener: ignore violations raised by system code executed on our
     * behalf through a Binder call (for example, Samsung Knox reading its database in
     * PackageManagerService while we call startActivity()).  We cannot fix them.
     *
     * @param violation the violation.
     */
    @RequiresApi(api = Build.VERSION_CODES.P)
    private static void onThreadViolation(@NonNull Violation violation) {

        for (StackTraceElement element : violation.getStackTrace()) {
            final String className = element.getClassName();
            if (className.startsWith("com.android.server.") || className.startsWith("com.samsung.")) {
                return;
            }
        }

        // Same tag and message as StrictMode penaltyLog().
        Log.d("StrictMode", "StrictMode policy violation", violation);
    }

    /**
     * Called from the main thread when the first activity is started, before its onResume(),
     * so that AbstractTwinmeActivity.onResume() reads an up-to-date showLockScreen().
     * The lock screen settings are in the SharedPreferences: the twinlife library does not need to be ready.
     */
    private void updateLockOnFirstActivityStart() {
        if (DEBUG) {
            Log.d(LOG_TAG, "updateLockOnFirstActivityStart");
        }

        if (!screenLocked()) {
            mLocked = false;
            return;
        }

        // Still locked: the lock screen was left without unlocking.
        if (mLocked) {
            return;
        }

        // New process: lock.
        if (mBackgroundStartTime == 0) {
            mLocked = true;
            return;
        }

        final long backgroundDuration = SystemClock.elapsedRealtime() - mBackgroundStartTime;
        mLocked = backgroundDuration >= LOCK_BACKGROUND_DELAY + screenLockTimeout() * 1000L;
    }

    /**
     * Track the started activities on the main thread to compute the lock screen state synchronously
     * (the LifecycleCallbacksImpl reports the foreground and background changes on the twinlife executor).
     */
    private final class LockScreenLifecycleCallbacks implements Application.ActivityLifecycleCallbacks {

        @Override
        public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle bundle) {
        }

        @Override
        public void onActivityStarted(@NonNull Activity activity) {

            mStartedActivityCount++;
            if (mStartedActivityCount == 1) {
                updateLockOnFirstActivityStart();
            }
        }

        @Override
        public void onActivityResumed(@NonNull Activity activity) {
        }

        @Override
        public void onActivityPaused(@NonNull Activity activity) {
        }

        @Override
        public void onActivityStopped(@NonNull Activity activity) {

            mStartedActivityCount--;
            if (mStartedActivityCount == 0) {
                mBackgroundStartTime = SystemClock.elapsedRealtime();
            }
        }

        @Override
        public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {
        }

        @Override
        public void onActivityDestroyed(@NonNull Activity activity) {
        }
    }
}
