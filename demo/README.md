# Maze Runner

2D top-down maze game written in **Java 17** with **libGDX** for **Fundamentals of Programming** at **AZCON School of Engineering and Technology (AZSET)** by **Group 6325AS**.

The player spawns on the entry tile with 3 lives, moves through maze corridors while avoiding static traps, timed spike traps, and moving enemies, collects extra lives and power-ups, picks up at least one key to unlock an outer-border exit, and escapes before running out of lives.

### Project Documents
- **Project Report:** [PROJECT_REPORT.md](PROJECT_REPORT.md) | [PROJECT_REPORT.pdf](PROJECT_REPORT.pdf)
- **UML Class Diagrams Document:** [UML_CLASS_DIAGRAMS.md](UML_CLASS_DIAGRAMS.md) | [UML_CLASS_DIAGRAMS.pdf](UML_CLASS_DIAGRAMS.pdf)
- **Presentation Slides:** [MazeRunner_Presentation.pptx](MazeRunner_Presentation.pptx) | [MazeRunner_Presentation.pdf](MazeRunner_Presentation.pdf)

---

## 1. Requirements & Libraries Used

- **Java:** JDK **17+** (`sourceCompatibility = 17`, `targetCompatibility = 17`).
- **Build Tool:** Included Gradle Wrapper (`./gradlew` on Linux/macOS, `gradlew.bat` on Windows).
- **Libraries Used:**
  - `com.badlogicgames.gdx:gdx:1.14.2` (core 2D rendering, audio, input, Scene2D UI)
  - `com.badlogicgames.gdx:gdx-backend-lwjgl3:1.14.2` and `gdx-platform:1.14.2:natives-desktop` (desktop window, OpenGL, OpenAL)
  - `org.lwjgl:lwjgl:3.4.3` (desktop LWJGL3 natives constraint for newer JDK versions)
  - `org.junit.jupiter:junit-jupiter:5.10.2` (unit testing)
- No extra external runtime libraries are used. All maps, saves, controls, achievements, and high scores use standard Java `.properties` text files.

---

## 2. How to Build and Run

Run these commands from the project root folder:

```bash
# Compile and build the project
./gradlew clean build

# Start the desktop game (960x640 resizable window)
./gradlew lwjgl3:run

# Build and run the standalone JAR file
./gradlew lwjgl3:dist
java -jar lwjgl3/build/libs/MazeRunner-1.0.0.jar

# Generate HTML JavaDoc for all classes
./gradlew :core:javadoc :lwjgl3:javadoc
```

---

## 3. Controls & Custom Key Bindings

Default controls are stored in [`assets/keybindings.properties`](assets/keybindings.properties) (you can also place a `keybindings.properties` file next to the JAR to customize keys):

| Action | Default Key | Property Name | Description |
|---|---|---|---|
| Move Up | `UP` (or `W`) | `up` | Step 1 cell up (`y + 1`) |
| Move Down | `DOWN` (or `S`) | `down` | Step 1 cell down (`y - 1`) |
| Move Left | `LEFT` (or `A`) | `left` | Step 1 cell left (`x - 1`) |
| Move Right | `RIGHT` (or `D`) | `right` | Step 1 cell right (`x + 1`) |
| Sprint | `SHIFT_LEFT` | `sprint` | Move faster (`7.0` instead of `4.0` cells/s) |
| Pause / Menu | `ESCAPE` | `pause` | Pause game, switch to pause music, open pause menu |
| Zoom Camera | `+`/`=`, `-`, `0`, or Mouse Wheel | *(built-in)* | Zoom in/out between `0.5x` and `2.0x` (`0` resets to `1.0x`) |
| Fullscreen | `F11` (or Menu Button) | *(built-in)* | Switch between fullscreen and `960x640` window |

If a key name in `keybindings.properties` is missing or invalid, `KeyBindings` automatically falls back to the default key for that action without crashing.

---

## 4. Gameplay Rules

- **Lives and 1-Second Hit Cooldown:** The player starts with 3 lives (up to 5 maximum). Touching an active hazard removes 1 life and starts a `1.0s` cooldown while remembering `lastHazard` so standing on the same trap does not drain extra lives. An active `SHIELD` blocks damage completely.
- **Three Obstacle Types:**
  1. `Trap` (ID `4`): Static floor spikes dealing 1 life of damage.
  2. `Enemy` (ID `5`): Steps every `0.8s` and switches between `PATROL`, `ATTACK` (chases within Manhattan distance 5), `EVADE` (moves away when the player has an active `SHIELD`), and `RETREAT` (walks back to its spawn tile after hitting the player or losing range).
  3. `TimedSpikeTrap` (ID `10`): Switches between active (`1` damage) and off (`0` damage, safe to cross) every `2.0` seconds.
- **Items and Score:**
  - `Key` (ID `6`): Unlocks all border exits and adds `+100` points.
  - `ExtraLife` (ID `7`): Adds `+1` life and `+150` points (or `+300` points if already at 5 lives).
  - `PowerUp` (ID `8` = `SPEED_BOOST`, ID `9` = `SHIELD`): Lasts `5.0` seconds (`1.5x` movement speed or damage immunity) and adds `+200` points.
  - **Victory Bonus:** `500 + max(0, 600 - (int) elapsedSeconds) * 5 + (lives * 100)`.

---

## 5. Map Format (`.properties`) & Validation

Maps live in `assets/maps/` (`level-1.properties` to `level-4.properties`) and use `x,y = typeId` lines (any omitted coordinate inside the map bounds defaults to `0` = `FreePath`):

- `0` = `FreePath`, `1` = `Wall`, `2` = `Entry` (1 required), `3` = `Exit` (at least 1 required, must be on outer border)
- `4` = `Trap`, `5` = `Enemy`, `6` = `Key` (at least 1 required), `7` = `ExtraLife`, `8` = `SPEED_BOOST`, `9` = `SHIELD`, `10` = `TimedSpikeTrap`

`MapValidator` runs two BFS checks from `Entry` — first with exits locked (`hasKey = false`) to confirm a `Key` can be reached, and second with exits unlocked (`hasKey = true`) to confirm an outer-border `Exit` can be reached. Invalid `.properties` files are skipped safely in `MapSelectScreen` without crashing.

---

## 6. Project Layout & Visual Assets

- `core/src/main/java/com/mazerunner/` — Core game logic (`core`, `entities`, `collision`, `map`, `events`, `input`, `items`), `.properties` data managers (`data`, `HighScores`), graphics (`graphics`), audio (`audio`), HUD (`hud`), and screens (`screens`).
- `lwjgl3/src/main/java/com/game/MazeRunner/lwjgl3/` — Desktop launcher (`Lwjgl3Launcher`).
- `assets/` — 4 `.properties` maps, 12 PNG sprites, 7 WAV audio files, Scene2D UI skin, `keybindings.properties`, and `achievements.properties`.
- `docs/diagrams/` — Split, readable UML class diagrams (`uml_01` to `uml_07`) and architecture/process flowcharts (`flow_01` to `flow_04`).
- `docs/screenshots/` — Application screenshots (`01_main_menu.png` to `09_gameover_screen.png`).

---

## 7. Known Limitations & Team Members

### Known Limitations
- Characters move one grid tile per step rather than smooth sub-pixel sliding between cells.
- Enemies chase using Manhattan distance with a `+2` anti-backtrack penalty rather than full `A*` pathfinding in deep dead-end corridors.
- `SaveManager` saves one active `savegame.properties` slot, and both power-up types share the `speed_power_up.png` sprite on the floor before pickup.

### Group 6325AS Members
- **Ali Hasanov:** Core gameplay (`GameObject` hierarchy, interfaces, `Player`, tiles, items, `GridMap`, `GameWorld`, `CollisionResolver`, `EventBus`) and module integration.
- **Maryamkhanim Babayeva:** Map parsing & two-pass BFS validation (`MapLoader`, `MapValidator`, `MapCatalog`), `SaveManager`, `KeyBindings`, `AchievementManager`, and level files.
- **Murad Macidzade:** Obstacles and enemy states (`Enemy`, `EnemyState`, `TimedSpikeTrap`, `Trap`, and ID `10` map/save support).
- **Asmar Yariyeva:** Sprite rendering, camera zoom, hit visual effects, audio (`GameAssets`, `Renderer`, `RenderFrame`, `DamageEffects`, `AudioManager`), and PNG/WAV assets.
- **Elmar Memmedzade:** Screens, HUD, high scores (`MazeRunnerGame`, `MenuScreen`, `MapSelectScreen`, `GameScreen`, `HighScoreScreen`, `EndScreen`, `Hud`, `HudMath`, `HighScores`, `Lwjgl3Launcher`), and documentation.
