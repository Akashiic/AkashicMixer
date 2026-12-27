# 2026-12-27: changing the output device without restarting the sound engine

Grades: **BUILD** and **AUTOMATED (Linux dev client)**. Not observed on Windows, with a real headset, or in the
Forbidden pack. Nobody listened to the audio.

## Why

A restart of the engine is a silence for every sound, and AkashicVoiceChat has to find the new context first. Measured
with voice playing into two virtual outputs (PulseAudio null sinks, OpenAL Soft 1.25.2, LWJGL 3.4.3, Paulscode's real
engine, simulated game thread):

| Way to follow the new default | Silence in the recording |
|---|---|
| restart (`SoundSystem.cleanup` and a new engine) | 1.41 s, plus the watchdog's grace |
| `alcReopenDeviceSOFT` on the running device | about 25 ms |

## Dev client

`runClient21` (Zulu 21, lwjgl3ify 3.1.2, Hodgepodge 2.7.206, AkashicVoiceChat's dev jar), Xvfb, main menu. The default
output was switched three times between two null sinks, then the one in use was removed. `pactl list sink-inputs` showed
where the game was playing.

| Hodgepodge's `outputdevicemanagement.enabled` | Who moved the engine | Time after the switch | Engine restarts |
|---|---|---|---|
| true (its default) | Hodgepodge, 4 of 4 | 1.0 to 1.4 s | 0 |
| false | the mixer, 4 of 4 | 3.3 to 4.2 s | 0 |

The mixer handled the removal as a changed default too (its log names both devices), so the 1 s path for
`ALC_CONNECTED = false` is unit-tested only.

## Not run

The move on LWJGL 2 is impossible (no binding), and the restart it falls back to is unchanged. It was not run again.
