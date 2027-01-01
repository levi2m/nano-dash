# Helmet headset microphone

Idea: record the rider's Bluetooth helmet headset on the phone while the track runs, so the audio can be lined up with the video in an editor. This file says what is built, what is decided, and what is not proven.

**Status: works on one phone and one headset; the voice setting is still open.** On the first test ride (Samsung SM-S938B, one Bluetooth helmet headset) three short tracks each got an `audio.m4a`, far too loud with the call setting (see "Voice setting"), and the offset to the video was measured on one of them (see "Measured sync"). `Natural`, the default, and `Raw` have not been tried on a ride. Other phones and headsets are untested.

## How it works

- Off by default. Switching it on in Settings asks for the microphone permission (`RECORD_AUDIO`).
- A "Microphone" row on the main screen, shown once the switch is on: `Needs permission`, `Waiting for the headset`, `Headset ready`, `Recording`, `Audio stopped`. The words carry the meaning, not only the light.
- When a track starts, `LoggerService` starts `AudioRecorder` before it waits on the cameras. It routes the call audio to the Bluetooth headset (`setCommunicationDevice` on Android 12 and later; the older SCO calls before that) and records with `MediaRecorder`: AAC, mono, 16 kHz, 32 kbit/s, source chosen in Settings, "Voice" (see below), into `audio.m4a` in the track folder (about 15 MB an hour). Android has no MP3 encoder; MP3 would need a library.
- **If the headset disconnects, the audio stops at that point.** There is no fallback to the phone's microphone. The track, GPS and cameras go on; the row says `Audio stopped` and a note says why.
- If audio cannot start (no permission, no headset, Android refuses it), the track starts without it and says so. A Start from the watch with the phone in a pocket may be refused the microphone service type by Android 14 and later; then the track runs without audio (unchecked).
- `events.jsonl` gets `audio_start` (UTC and elapsed time, the same two clocks as a GPS fix), `audio_stop` (reason `stopped`, `headset_lost` or `error`) or `audio_not_started`. Each `camera_stop` event gets `video_minus_audio_start_ms`: the clip's estimated start minus the audio's start. Positive means the audio began first: trim that much off its front. It is an estimate; see "Not proven".
- `audio.m4a` is part of the track's files: Share, Export and Delete treat it like `gnss.csv`.
- Permissions: `RECORD_AUDIO`, `FOREGROUND_SERVICE_MICROPHONE`, and `MODIFY_AUDIO_SETTINGS` (Android 11 and older only, for the legacy headset link). Still no internet. `ManifestPolicyTest` pins them.

## Voice setting

First test ride (Samsung SM-S938B, Android 17, one Bluetooth helmet headset, three tracks of 1.5 to 5 minutes, source `VOICE_COMMUNICATION`): the rider found the audio far too loud to use. Measured on the files: mean level -15 to -18 dB, and the loudest moment of a second within 1 dB of full scale in 26 to 45 % of seconds, with almost no hard clipping. Likely cause: the call source applies automatic gain. Not confirmed.

So Settings has a "Voice" choice, shown when the headset microphone is on. Each choice is one Android audio source; `events.jsonl` `audio_start` records which (`voice`).
- `Clean`: `VOICE_COMMUNICATION` (call processing: echo, noise reduction, automatic gain).
- `Natural` (default): `VOICE_RECOGNITION`. Untested.
- `Raw`: `MIC`, no processing asked for. Untested.

Whether Natural or Raw sounds better on a ride is not measured: ride once per choice and compare.

Code: `core/audio/MicStatus.kt` (the status rule), `app/.../HeadsetMic.kt` (finds the headset), `app/.../AudioRecorder.kt` (routes and records), `LoggerService.startAudio` and `stopAudio`.

## Measured sync (one ride)

Samsung SM-S938B, one Bluetooth helmet headset, Osmo Nano, track of 5 minutes. The camera's own audio in the full video was matched against `audio.m4a` (correlation of the 300 to 3400 Hz band) at eight points along the track. The video starts 1.892 s after the audio start at the first point and 1.885 s at the last, so the drift is about 7 ms over 5 minutes. The app logged `video_minus_audio_start_ms` = 1762, so its estimate was about 130 ms short. The measured number includes the Bluetooth delay, which is the one an editor needs. Some windows matched weakly (correlation 0.04 to 0.5) but all eight agree within 7 ms. One ride, one phone, one headset, one camera: other rides in the same test varied by about 300 ms in the logged value (1471, 1762, 1537 ms), and their videos are not yet measured.

## Not proven (label as such)

- That Android lists your headset's microphone before a call or recording starts. It did on the test phone, as the app does not record without it; other phones and headsets are unchecked. That the row turns green and back when the headset connects and disconnects is not confirmed.
- That the recording really comes from the headset and not the phone's microphone. Check by listening.
- Music quality while recording. Most headsets switch to call quality (mono) when the microphone opens, so the music in the helmet will sound like a call for the whole track. LE Audio headsets may not.
- How well `video_minus_audio_start_ms` lines up in general. It includes neither the Bluetooth delay (often 100 to 300 ms, not measured on its own) nor the error in the audio start stamp. The one measurement above found it about 130 ms short; that is not enough to trust the number. A clap at the start stays the reliable check.
- Android 11 and older: the headset link opens asynchronously, so the first moments may be silent.
- Whether DJI Mimo can take a separate audio track. Assume not: mix in another editor.
- A track started from the watch while the phone is in a pocket (see above).
- The built-in noise suppressor is not used yet; wind noise is best cleaned in the editor.

## Trying it: the test build

Add the label `test-build` to the pull request. The workflow `test-build.yml` builds debug APKs of the phone and watch apps and publishes them as a GitHub **pre-release** `test-pr<number>-<run>` (remove and add the label again to rebuild after a push). They install next to the real apps as `io.github.levi2m.nanodash.test`, so the phone one keeps its own tracks and needs the camera's approval again; they are not offered by "Check for updates". Install the phone APK by opening it on the phone, and the watch one with `adb install`. Switch off quick start in the real phone app while testing the watch link, because both apps answer on the same Bluetooth service. Delete the pre-release when done. Debug builds are not minified, so size and speed are not the real app's.
