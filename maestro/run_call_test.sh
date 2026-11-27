#!/bin/bash
# Two-device video call test: A calls B, B accepts, the call stays up CALL_SECONDS, A hangs up.
#
# Same setup as run_message_test.sh (debug app, two accounts that are contacts), plus
# camera and microphone permissions already granted on both devices.
#   DEVICE_A, DEVICE_B: adb serials (see `adb devices`)
#   NAME_A: how A appears in B's chat list; NAME_B: how B appears in A's chat list
#   CALL_SECONDS: how long the call stays connected before hanging up (default 20, at least 15:
#                 the media check needs two MEDIA_STATS lines, logged every 5s)
#
# Example:
#   DEVICE_A=emulator-5554 DEVICE_B=4fa2be23 NAME_A="Alice" NAME_B="Bob" ./maestro/run_call_test.sh
set -euo pipefail

: "${DEVICE_A:?set DEVICE_A}" "${DEVICE_B:?set DEVICE_B}" "${NAME_A:?set NAME_A}" "${NAME_B:?set NAME_B}"
CALL_SECONDS=${CALL_SECONDS:-20}

FLOWS="$(cd "$(dirname "$0")" && pwd)/flows"

run() {
    local device=$1; shift
    echo "[$device] $*"
    maestro --device "$device" test "$@"
}

# Check that media flows on $1: the debug build logs cumulative WebRTC counters every 5s
# ("MEDIA_STATS" lines of PeerConnectionImpl, see ENABLE_MEDIA_STATS_LOG); each counter must
# have increased between the first and the last line of the call's peer connection.
check_media() {
    local device=$1
    local lines id counter first last

    lines=$(adb -s "$device" logcat -d -s PeerConnectionImpl:I | grep 'MEDIA_STATS id=' || true)
    if [ -z "$lines" ]; then
        echo "FAIL [$device]: no MEDIA_STATS log line (debug build with ENABLE_MEDIA_STATS_LOG?)"
        exit 1
    fi

    # Keep only the lines of the most recent peer connection.
    id=$(echo "$lines" | tail -1 | sed -E 's/.*MEDIA_STATS id=([^ ]+).*/\1/')
    lines=$(echo "$lines" | grep "MEDIA_STATS id=$id ")

    for counter in audioInBytes videoInFrames videoOutFrames; do
        first=$(echo "$lines" | head -1 | sed -E "s/.* $counter=([0-9]+).*/\1/")
        last=$(echo "$lines" | tail -1 | sed -E "s/.* $counter=([0-9]+).*/\1/")
        echo "[$device] $counter: $first -> $last"
        if [ "$last" -le "$first" ]; then
            echo "FAIL [$device]: $counter did not increase during the call"
            exit 1
        fi
    done
}

# B only needs the app in the foreground to get the incoming call screen.
run "$DEVICE_B" -e PEER_NAME="$NAME_A" "$FLOWS/open_conversation.yaml"
run "$DEVICE_A" -e PEER_NAME="$NAME_B" "$FLOWS/open_conversation.yaml"

# Start from an empty log so only this call's MEDIA_STATS lines are checked.
adb -s "$DEVICE_A" logcat -c
adb -s "$DEVICE_B" logcat -c

run "$DEVICE_A" "$FLOWS/start_video_call.yaml"
# The call is answered from the system notification: open the shade so its buttons are visible.
adb -s "$DEVICE_B" shell cmd statusbar expand-notifications
run "$DEVICE_B" "$FLOWS/accept_call.yaml"

run "$DEVICE_A" "$FLOWS/wait_call_connected.yaml"
run "$DEVICE_B" "$FLOWS/wait_call_connected.yaml"

echo "Call connected, keeping it up for ${CALL_SECONDS}s"
sleep "$CALL_SECONDS"

# Still connected on both sides after CALL_SECONDS: the call didn't drop.
run "$DEVICE_A" "$FLOWS/wait_call_connected.yaml"
run "$DEVICE_B" "$FLOWS/wait_call_connected.yaml"

check_media "$DEVICE_A"
check_media "$DEVICE_B"

run "$DEVICE_A" "$FLOWS/hang_up.yaml"
run "$DEVICE_A" "$FLOWS/wait_call_ended.yaml"
run "$DEVICE_B" "$FLOWS/wait_call_ended.yaml"

echo "PASS: video call connected, audio and video flowed both ways for ${CALL_SECONDS}s, call ended on both devices"
