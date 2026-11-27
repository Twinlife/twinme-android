#!/bin/bash
# Two-device message test: A sends to B, then B replies to A.
#
# Both devices run the debug app with an account, and the two accounts are already contacts.
#   DEVICE_A, DEVICE_B: adb serials (see `adb devices`)
#   NAME_A: how A appears in B's chat list; NAME_B: how B appears in A's chat list
#
# Example:
#   DEVICE_A=emulator-5554 DEVICE_B=emulator-5556 NAME_A="Alice" NAME_B="Bob" ./maestro/run_message_test.sh
set -euo pipefail

: "${DEVICE_A:?set DEVICE_A}" "${DEVICE_B:?set DEVICE_B}" "${NAME_A:?set NAME_A}" "${NAME_B:?set NAME_B}"

FLOWS="$(cd "$(dirname "$0")" && pwd)/flows"
STAMP=$(date +%Y%m%d-%H%M%S)

run() {
    local device=$1; shift
    echo "[$device] $*"
    maestro --device "$device" test "$@"
}

run "$DEVICE_A" -e PEER_NAME="$NAME_B" "$FLOWS/open_conversation.yaml"
run "$DEVICE_B" -e PEER_NAME="$NAME_A" "$FLOWS/open_conversation.yaml"

MSG_A="maestro A to B $STAMP"
run "$DEVICE_A" -e MESSAGE="$MSG_A" "$FLOWS/send_message.yaml"
run "$DEVICE_B" -e MESSAGE="$MSG_A" "$FLOWS/wait_message.yaml"

MSG_B="maestro B to A $STAMP"
run "$DEVICE_B" -e MESSAGE="$MSG_B" "$FLOWS/send_message.yaml"
run "$DEVICE_A" -e MESSAGE="$MSG_B" "$FLOWS/wait_message.yaml"

echo "PASS: messages delivered both ways ($STAMP)"
