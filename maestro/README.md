# Maestro end-to-end tests

Two-device UI tests of the twinme **debug** app, driven by [Maestro](https://maestro.mobile.dev)
from a host shell script:

| Script | What it tests |
|---|---|
| `run_message_test.sh` | A sends a message to B, B replies to A: each message must show up on the other device. |
| `run_call_test.sh` | A starts a video call, B accepts it, the call stays connected `CALL_SECONDS`, audio and video flow both ways, A hangs up and the call ends on both devices. |

Each script stops at the first failing step with a non-zero exit code, and prints `PASS` only when every step succeeded.

## Prerequisites

### On the host

- `adb` (Android SDK platform tools) in the `PATH`.
- Maestro CLI, with Java 17 or later:
  - Arch Linux: the `maestro` AUR package,
  - others: `curl -fsSL "https://get.maestro.mobile.dev" | bash`.

### Two devices

Any mix of emulators and phones works. Run `adb devices` to get their serials.

- **Emulator ABI**: an x86_64 emulator needs `webrtc-framework/src/main/jniLibs/x86_64/libjingle_peerconnection_so.so`
  (built by `twinlife/bin/build-release-x64.sh` in the WebRTC repo). On an Apple Silicon Mac, use an
  arm64-v8a system image, which loads the regular arm64 library.
- **Debug app installed on both**, with camera and microphone permissions granted (`-g`):

  ```bash
  ./gradlew :app:assembleTwinmeFreeGoogleDebug
  adb -s <serial> install -r -g app/build/outputs/apk/twinmeFreeGoogle/debug/app-twinme-free-google-debug.apk
  ```

  The flows use the debug application ID `org.twinlife.device.android.twinme.debug`.
  The call test also needs the debug build for its media check: only debug builds log the
  `MEDIA_STATS` lines (`ENABLE_MEDIA_STATS_LOG` in `twinlife-framework/build.gradle`).
- **One account per device, already contacts of each other.** The tests don't create accounts or
  invitations. Set this up once by hand, then save an emulator snapshot to start each run from that state.
- **Device language English or French**: a few buttons are only matched by their label
  (`Video call` / `Appel vidéo`, and the system `Video` / `Vidéo` call notification button).
- No app lock, passcode or other screen showing when the app starts.

## Running the tests

From the top of the twinme-android project:

```bash
DEVICE_A=emulator-5554 DEVICE_B=emulator-5556 NAME_A="Alice" NAME_B="Bob" ./maestro/run_message_test.sh
DEVICE_A=emulator-5554 DEVICE_B=emulator-5556 NAME_A="Alice" NAME_B="Bob" ./maestro/run_call_test.sh
```

| Variable | Meaning |
|---|---|
| `DEVICE_A`, `DEVICE_B` | adb serials of the two devices. |
| `NAME_A` | How A's contact appears in B's chat list. |
| `NAME_B` | How B's contact appears in A's chat list. |
| `CALL_SECONDS` | Call test only: how long the call stays connected before hanging up. Default 20, at least 15: the media check needs two `MEDIA_STATS` lines, which are logged every 5s. |

Names are matched as regular expressions: escape characters such as `(`, `+` or `.`.

## How the call test checks the media

The call test clears logcat on both devices before the call. During the call, the debug app logs cumulative WebRTC counters every 5s:

```
I PeerConnectionImpl: MEDIA_STATS id=<peer connection id> audioInBytes=… videoInBytes=… videoInFrames=… videoOutFrames=…
```

Before hanging up, the script keeps the lines of the latest peer connection on each device and
checks that `audioInBytes`, `videoInFrames` and `videoOutFrames` increased between the first and the last line.
A failure tells which side and which direction is broken: no `videoOutFrames` points at the
sender's camera or encoder, no `videoInFrames` at reception or decoding.

## Flows

The scripts chain single-device flows from `flows/`, each run with `maestro --device <serial> test`:

| Flow | Does |
|---|---|
| `open_conversation.yaml` | Restarts the app and opens the conversation with `PEER_NAME` from the chat tab. |
| `send_message.yaml` | Types and sends `MESSAGE` in the open conversation, and checks it appears in the message list. |
| `wait_message.yaml` | Waits up to 30s for `MESSAGE` in the open conversation. |
| `start_video_call.yaml` | Taps the video call button of the open conversation. |
| `accept_call.yaml` | Accepts the call with the `Video` button of the system call notification (the script opens the notification shade first). |
| `show_call_controls.yaml` | Taps the middle of the call screen if its controls auto-hid. |
| `wait_call_connected.yaml` | Waits for the call duration chronometer, shown once the call is connected. |
| `hang_up.yaml` | Hangs up the call. |
| `wait_call_ended.yaml` | Waits for the call screen to close. |

To debug a failing step, run its flow alone, e.g.
`maestro --device <serial> test -e PEER_NAME="Bob" maestro/flows/open_conversation.yaml`,
and use `maestro studio` or `maestro --device <serial> hierarchy` to see the elements on screen.
