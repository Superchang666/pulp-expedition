# Pulp Expedition

Pathway-inspired 2D tactics / expedition game built with **libGDX**.

## Platforms

| Target | Module | Status |
|--------|--------|--------|
| Steam / Desktop (Win/Linux/macOS) | `lwjgl3` | Active — primary development target |
| Android phones | `android` | Scaffolded — enable with Android SDK |
| iOS | — | Later (add RoboVM / moe module when ready) |

## Requirements

- JDK **17+** (21 recommended)
- For Android builds: Android SDK 34 + `local.properties` with `sdk.dir=...`

## Run (desktop)

```bash
./gradlew :lwjgl3:run
```

Pack a fat JAR (Steam upload starting point):

```bash
./gradlew :lwjgl3:jar
# -> lwjgl3/build/libs/PulpExpedition-0.1.0-SNAPSHOT.jar
```

## Android

1. Install Android SDK and create `local.properties`:
   ```
   sdk.dir=/path/to/Android/Sdk
   ```
2. Re-open / sync Gradle (the `android` module is included only when SDK is detected).
3. `./gradlew :android:assembleDebug`

## P0 controls

- Click / tap a **blue** unit to select
- Click a highlighted tile to **move**
- Click a red-highlighted enemy to **shoot** (cover reduces damage)
- **E** — end actions for current unit
- **Space** — end player turn (enemies act)
- **Esc** — back to menu

## Project layout

```
core/      shared game logic (Steam + Android)
lwjgl3/   desktop launcher
android/  Android launcher + manifest
assets/   shared assets root
```

See also the design plan in the Cursor project store:
`docs/pathway-libgdx-plan.md`
