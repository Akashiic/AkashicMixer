# 2026-12-22: entity sounds through Kunftig in the dev client

Grade: **AUTOMATED (Linux dev client, integrated server)**. Not a dedicated server, not Windows, not the Forbidden pack,
no other sound mods, nobody listened. Positions were read from paulscode (`Library.getSources().get(channel).position`)
at the end of every frame and compared, on the x axis, with the entity as drawn in that frame.

Setup: the change of this commit plus a temporary harness (`Probe`, in a separate worktree, never committed), run with
`./gradlew runClient -PwithKunftig` (Kunftig `ebe0cd7334` from JitPack) and `./gradlew runClient`. Java 8, Xvfb, Mesa
software GL, OpenAL Soft `null` backend, flat creative world, vanilla records as test sounds.

| Run | Sound | Played as | Frames | Entity moved | Mean / max distance (blocks) |
|---|---|---|---|---|---|
| With Kunftig | the player's own, flying at 22 blocks/s | Kunftig `EntitySound` | 137 | 75.9 | 0.00002 / 0.00006 |
| With Kunftig | server sound at a walking pig | Kunftig `EntitySound` | 131 | 35.0 | 0.00003 / 0.00006 |
| Without Kunftig | the player's own | `EntityBoundSound` | 154 | 75.9 | 0.00002 / 0.00006 |
| Without Kunftig | server sound at the pig | `EntityBoundSound` | 139 | 30.0 | 0.00003 / 0.00006 |

Not run: `smoothEveryFrame` off with Kunftig installed (it uses the mixer's own sound, by the code), a Kunftig from
before `KunftigSounds`, and everything listed as not run on 2026-11-03.
