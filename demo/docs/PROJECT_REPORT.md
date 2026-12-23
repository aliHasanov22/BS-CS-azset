# Maze Runner — Final Project Report

**Course:** Fundamentals of Programming  
**University:** AZCON School of Engineering and Technology (AZSET)  
**Lecturer:** Ali Khudiyev  
**Group:** 6325AS  
**Team Members:** Ali Hasanov, Maryamkhanim Babayeva, Murad Macidzade, Asmar Yariyeva, Elmar Memmedzade  
**Java & Library Stack:** Java 17, libGDX 1.14.2 (`lwjgl3` desktop backend), JUnit 5.10.2

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Team Division of Work](#2-team-division-of-work)
3. [How We Organized the Code](#3-how-we-organized-the-code)
4. [Player Movement, Collisions, and Scoring](#4-player-movement-collisions-and-scoring)
5. [Obstacles and Four-State Enemy Behaviour](#5-obstacles-and-four-state-enemy-behaviour)
6. [Map Files, Two-Pass BFS Validation, and Saving](#6-map-files-two-pass-bfs-validation-and-saving)
7. [Screens, HUD, Camera, Visual Effects, and Audio](#7-screens-hud-camera-visual-effects-and-audio)
8. [Testing and Checking Edge Cases](#8-testing-and-checking-edge-cases)
9. [Main Problems We Faced, Limitations, and What We Learned](#9-main-problems-we-faced-limitations-and-what-we-learned)

---

## 1. Project Overview

For our Fundamentals of Programming final project, our group built **Maze Runner**, a 2D top-down maze game in Java using libGDX. In each level, the player starts on an entry tile with 3 lives, walks or sprints through maze corridors, avoids traps and moving enemies, picks up at least one key to unlock an exit on the outer border of the map, and reaches the open exit before losing all lives.

When the game starts, it opens in a resizable `960 x 640` desktop window on the main menu, as shown in **Figure 1**. From there, the player can start playing immediately, pick any valid level from the map list (**Figure 2**), view saved high scores and achievements, or switch between windowed mode and fullscreen (`F11`).

![Main Menu Screen](docs/screenshots/01_main_menu.png)
**Figure 1: Main Menu Screen on Startup**
When the game opens, `MenuScreen` displays buttons to continue into a level, open the map list, check high scores and achievements, toggle fullscreen (`F11`), or close the application.

![Map Selection Screen](docs/screenshots/02_map_select.png)
**Figure 2: Map Selection Screen Listing Validated Levels**
`MapSelectScreen` calls `MapCatalog.listMaps()` to scan `assets/maps/` at runtime and creates a button for every `.properties` map that passes format and reachability checks.

We included four levels (`level-1.properties` through `level-4.properties`) ranging from a small `9 x 7` starter maze up to a `15 x 11` maze with two exits and two patrolling enemies. Alongside the basic movement and key-exit rules, we implemented:
- Three different obstacle types: static spike traps (`Trap`), moving enemies (`Enemy`), and timed spike traps (`TimedSpikeTrap`) that switch on and off every 2 seconds.
- Collectable items: keys (`Key`), extra hearts (`ExtraLife`), and temporary power-ups (`SPEED_BOOST` and `SHIELD`).
- Saving and loading an active game (`SaveManager`), custom keyboard controls (`KeyBindings`), an event system (`EventBus` and `GameEvent`), five external achievements (`AchievementManager`), and a saved top-5 high-score list (`HighScores`).

---

## 2. Team Division of Work

We split the project into five parts so each group member had a clear set of classes to write and explain, while still connecting everything into one working game:

| Team Member | Main Area | Classes Written and Shared Work |
|---|---|---|
| **Ali Hasanov** | Core Gameplay & Integration | Base `GameObject`, interfaces (`Collidable`, `Damaging`, `Collectable`), `Player`, `Wall`, `FreePath`, `Entry`, `Exit`, `Key`, `ExtraLife`, `PowerUp`, `Direction`, `PowerUpType`, `GridPosition`, `GridMap`, `GameState`, `EventBus`, `GameEvent`; main logic in `GameWorld`, `CollisionResolver`, `ObjectFactory`, and `Trap`; integration fixes in `MenuScreen`, `MapSelectScreen`, `Renderer`, and `AudioManager`. |
| **Maryamkhanim Babayeva** | Map Files, Validation & Persistence | `MapValidator`, `MapCatalog`, `MapInfo`, `KeyBindings`, `AchievementManager`, `Achievement`, `BadFormatException`, `.properties` map parsing in `MapLoader`, game saving in `SaveManager`, the four level files, and achievement UI wiring in `Hud` and `HighScoreScreen`. |
| **Murad Macidzade** | Obstacles & Enemy Behaviour | `Enemy` (4-state movement logic), `EnemyState`, `TimedSpikeTrap` (2-second toggle), plus connecting ID `10` and enemy state saving into `ObjectFactory`, `GameWorld`, `CollisionResolver`, `MapLoader`, and `SaveManager`. |
| **Asmar Yariyeva** | Graphics, Visual Effects & Audio | `GameAssets`, `Renderer`, `RenderFrame`, `RenderItem`, `DamageEffects`, `AudioManager`, custom PNG sprites and WAV sound files, plus camera zoom, fullscreen handling, and event listeners in `GameScreen`. |
| **Elmar Memmedzade** | Screens, HUD & Documentation | `MazeRunnerGame`, `MenuScreen`, `MapSelectScreen`, `GameScreen`, `HighScoreScreen`, `EndScreen`, `Hud`, `HudMath`, `HighScores`, `Lwjgl3Launcher`, and project documentation. |

In total, the project contains 51 student-written Java classes across `core` and `lwjgl3` (plus `StartupHelper`, which comes with the standard libGDX desktop template).

---

## 3. How We Organized the Code

Early on, we decided not to put game rules directly inside the libGDX screen classes. If movement, collisions, and enemy logic depended on OpenGL textures or windows, it would have been much harder to test our rules or work on different parts at the same time.

Instead, we separated the project into three main layers, illustrated in **Figure 3**:

1. **Core Gameplay Layer (`core`, `entities`, `collision`, `map`, `events`, `input`, `items`):** Written in plain Java with no `com.badlogic.gdx` imports. All positions use integer grid coordinates `(x, y)` stored in `GridPosition`, and timers use `float` seconds.
2. **File and Data Layer (`data`, `HighScores`):** Reads and writes `.properties` text files for maps, saved games, keyboard controls, achievements, and high scores.
3. **Screens, Graphics, and Audio Layer (`screens`, `hud`, `graphics`, `audio`, `MazeRunnerGame`, `lwjgl3`):** Uses libGDX to read keyboard/mouse input, call `world.tick(step)` each frame, draw sprites and UI widgets, and play music and sound effects.

![Three-Layer Project Structure](docs/diagrams/flow_01_architecture_layers.png)
**Figure 3: Three-Layer Project Structure and Data Flow**
`GameScreen` sends player movement and frame time into `GameWorld`. `GameWorld` updates tiles, enemies, collisions, and events in plain Java, while `Renderer`, `Hud`, `AudioManager`, and `AchievementManager` display and react to the results.

**Figure 4** shows the overall UML package overview of how the main classes across these four package groups connect. (For full class details of every subsystem, see Section 4 through Section 7 below and the separate `UML_CLASS_DIAGRAMS.pdf` document.)

![Package Overview UML](docs/diagrams/uml_01_package_overview.png)
**Figure 4: Package and Main Class Overview UML Diagram**
`MazeRunnerGame` coordinates the five screens and shared managers (`GameAssets`, `AudioManager`, `SaveManager`, `KeyBindings`, `AchievementManager`, `HighScores`), while `GameScreen` connects `GameWorld` to `Renderer` and `Hud`.

### Entity Inheritance Hierarchy

Every object placed on the maze grid extends the abstract class `GameObject`, which implements `Collidable`. **Figure 5** shows `GameObject`, `Player`, the four map tile classes, the three collectable item classes, and the coordinate helper types.

![Entity Hierarchy UML](docs/diagrams/uml_02_entities_player_items.png)
**Figure 5: UML Class Diagram for `GameObject`, `Player`, Tiles, and Collectable Items**
`GameObject` stores `(x, y)` coordinates and implements same-cell collision (`collidesWith`). `Wall` and `Exit` override `blocksMovement(hasKey)`, while `Key`, `ExtraLife`, and `PowerUp` implement the `Collectable` interface.

Using one common base class kept our grid logic simple:
- `GameObject.blocksMovement(boolean hasKey)` returns `false` by default, so `FreePath`, `Entry`, traps, and items can be walked onto without repeating code.
- `Wall` overrides `blocksMovement(hasKey)` to always return `true`.
- `Exit` overrides `blocksMovement(hasKey)` to return `!hasKey`. This means a locked exit acts just like a wall until the player picks up at least one key (`keyCount > 0`).
- We also created two small interfaces so `CollisionResolver` does not need long chains of type checks: `Collectable` (for `Key`, `ExtraLife`, and `PowerUp`) and `Damaging` (for `Trap`, `TimedSpikeTrap`, and `Enemy`).

---

## 4. Player Movement, Collisions, and Scoring

**Figure 6** shows an active run on Level 1 (`9 x 7`), where the player has stepped right from the green `Entry` tile toward the yellow `Key`, while a `TimedSpikeTrap`, a static `Trap`, a moving `Enemy`, and a purple locked `Exit` wait inside the corridors.

![Active Gameplay on Level 1](docs/screenshots/03_gameplay_level1.png)
**Figure 6: Active Gameplay on Level 1 (`level-1.properties`)**
The maze view shows the green entry arrow, blue player sprite, yellow key, orange timed trap, silver floor spikes, red enemy, and purple locked exit. At the top, `Hud` shows remaining lives, key status, the yellow `EXIT` direction arrow, current score, and elapsed time.

**Figure 7** shows the core game-loop classes (`GameWorld`, `GameState`, `GridMap`, `ObjectFactory`, `CollisionResolver`, `EventBus`, and `GameEvent`), and **Figure 8** traces the exact steps inside one `GameWorld.tick(deltaSeconds)` call.

![Core Loop and Events UML](docs/diagrams/uml_03_core_loop_and_events.png)
**Figure 7: UML Class Diagram for `GameWorld`, `GridMap`, `ObjectFactory`, `CollisionResolver`, and `EventBus`**
`GameWorld` owns one `Player`, one `CollisionResolver`, and one `EventBus`, holds a `GridMap` and the active `collectables` list, and tracks `GameState`, `score`, and `elapsedSeconds`.

![GameWorld Tick Flowchart](docs/diagrams/flow_02_game_tick_collision.png)
**Figure 8: Flowchart of `GameWorld.tick()` and `CollisionResolver.resolve()`**
Each running frame updates timers, toggles timed traps, moves enemies, steps the player cell by cell when `movementProgress > 1.0f`, applies item pickups and 1-second damage cooldown rules, and checks whether the player has reached an unlocked exit.

### How Grid Movement Works (`Player.java`)

Because our map is a 2D array of cells (`GameObject[][] cells` in `GridMap`), the player moves one integer grid cell at a time using a floating-point progress counter (`movementProgress`):
- Base walking speed is `NORMAL_SPEED = 4.0f` cells per second, and holding `Shift` uses `SPRINT_SPEED = 7.0f` cells per second.
- If a `SPEED_BOOST` power-up is active (`speedBoostTime > 0`), the speed is multiplied by `1.5f` (`6.0` cells/s walking, `10.5` cells/s sprinting).
- `movementProgress` starts at `1.0f` (and refills back up to `1.0f` whenever no movement key is held), so pressing an arrow key moves the first step right away instead of feeling delayed.
- If the target cell is blocked by a `Wall` or a locked `Exit`, `clearMovementTime()` caps `movementProgress` back to `1.0f` so the player can turn down another corridor immediately.

### How Collision Cooldown Prevents Instant Death (`CollisionResolver.java`)

Because the game renders at around 60 frames per second, standing on a trap for even a twentieth of a second overlaps the trap across several frames. Without protection, all 3 lives would disappear almost instantly.

To guarantee that **one hazard hit removes 1 life**, `CollisionResolver` combines two checks:
1. **`lastHazard` tracking:** It remembers the `GameObject` currently touching the player. While the player remains on that same hazard, no second hit is triggered (`hit != lastHazard` is false). When the player steps onto safe floor (or when a `TimedSpikeTrap` retracts and returns `0` damage), `lastHazard` resets to `null`.
2. **1.0-second cooldown (`HIT_COOLDOWN_SECONDS = 1.0f`):** After taking damage, `cooldownRemaining` is set to `1.0f` seconds and counts down every frame. Even if the player touches another hazard right away, they cannot lose another life until the 1-second cooldown finishes. Also, if `player.hasShield()` is true, `GameWorld.damagePlayer(...)` ignores the hit completely.

When a valid hit occurs, `player.loseLives(1)` reduces lives by 1 and `GameWorld` publishes `GameEvent.LIFE_LOST`, triggering the red player flash, screen shake, orange particles, and `life_lost.wav` sound shown in **Figure 9**.

![Damage Feedback Screenshot](docs/screenshots/05_damage_feedback.png)
**Figure 9: Hazard Collision and Visual Damage Feedback on Level 3**
Stepping onto the spike trap at `(8, 4)` reduces the HUD life counter from `3 / 5` to `2 / 5` and triggers `DamageEffects`, tinting the player sprite red while `CollisionResolver` starts its 1.0-second hit cooldown.

### Collectables and Score Calculation

Picking up items or escaping updates the score through `GameWorld.addScore(points, reason)`:
- **`Key`:** Adds 1 key (`keyCount++`), unlocks all exits on the map, gives **`+100` points**, and publishes `KEY_COLLECTED` (**Figure 10**).
- **`ExtraLife`:** Adds `+1` life (up to `MAX_LIVES = 5`) and **`+150` points**. If the player already has 5 lives, it gives **`+300` bonus points** instead so picking it up is still rewarding.
- **`PowerUp`:** Activates `SPEED_BOOST` (`1.5x` speed) or `SHIELD` (blocks damage) for `5.0` seconds and gives **`+200` points**.
- **Victory Score Bonus (`GameWorld.finishVictory()`):** Stepping onto an unlocked `Exit` finishes the level and awards:
  ```text
  Victory Bonus = 500 + max(0, 600 - (int) elapsedSeconds) * 5 + (lives * 100)
  ```
  Finishing faster and keeping more lives gives a noticeably higher score for the leaderboard.

![Key Collected and Achievement Banner](docs/screenshots/04_key_and_achievement.png)
**Figure 10: Collecting a Key Unlocks the Border Exit and Shows an Achievement Banner**
On Level 4, picking up the key changes the HUD label to `Key: Collected` in gold, switches the top border exit from a purple padlock to a glowing green open portal, adds 100 points, and shows a 3-second gold achievement banner.

---

## 5. Obstacles and Four-State Enemy Behaviour

All three hazards extend `GameObject` and implement `Damaging`, as shown in **Figure 11**. Notice in `GridMap.setTile(GameObject)` that when a map places an `Enemy`, `GridMap` adds the enemy to its `enemies` list and puts a walkable `FreePath` tile underneath so the floor sprite is still drawn under the moving enemy.

![Obstacles and Enemy AI UML](docs/diagrams/uml_04_obstacles_and_enemy_ai.png)
**Figure 11: UML Class Diagram for `Damaging`, `Trap`, `TimedSpikeTrap`, `Enemy`, and `EnemyState`**
All three obstacles implement `getDamageAmount()`. `TimedSpikeTrap` toggles its `active` boolean on a 2-second timer, while `Enemy` steps every `0.8` seconds according to its current `EnemyState`.

### The Three Obstacle Types

1. **`Trap` (Map ID `4`):** A permanent floor spike tile that always returns `getDamageAmount() = 1`.
2. **`TimedSpikeTrap` (Map ID `10`):** Our custom third obstacle. In `update(deltaSeconds, world)`, it adds frame time to `timer`; every `2.0` seconds (`TOGGLE_INTERVAL_SECONDS = 2.0f`), it flips `active = !active`. When `active` is `true`, `GameScreen` draws the orange lightning trap sprite and `getDamageAmount()` returns `1`. When `active` is `false`, `getDamageAmount()` returns `0` and the hazard sprite is hidden so the player can walk across safely.
3. **`Enemy` (Map ID `5`):** Moves one grid cell every `0.8` seconds (`SECONDS_PER_STEP = 0.8f`) and checks `world.canEnemyEnter(next, this)` so enemies never walk into walls, exits, outside the map, or onto another enemy.

### Four-State Enemy Movement Logic

Each enemy measures Manhattan distance to the player, `|enemyX - playerX| + |enemyY - playerY|`, with `DETECTION_RANGE = 5`, and switches between four `EnemyState` values as shown in **Figure 12**:

- **`PATROL`:** Used when the player is more than 5 steps away. The enemy walks in a clockwise loop (`RIGHT -> DOWN -> LEFT -> UP`), rotating to the next direction whenever a wall blocks its path.
- **`ATTACK`:** Entered when distance `<= 5` and the player does not have a shield. The enemy checks its four neighbouring cells and steps to the walkable cell with the smallest Manhattan distance to the player. To stop the enemy from getting stuck bouncing back and forth behind a 1-tile wall, `stepToward` adds a `+2` distance penalty to `lastPosition` (the cell it just came from).
- **`EVADE`:** Entered when distance `<= 5` and `player.hasShield()` is true. Instead of chasing, the enemy picks the walkable neighbour that *increases* its Manhattan distance from the shielded player.
- **`RETREAT`:** Triggered right after hitting the player (`goingHome = true`) or when the player escapes beyond distance 5 while the enemy is away from its spawn point `(startX, startY)`. The enemy walks back to `(startX, startY)` and returns to `PATROL`.

![Four-State Enemy AI Diagram](docs/diagrams/flow_04_enemy_ai_states.png)
**Figure 12: State Diagram of the Four-State Enemy Behaviour**
Enemies patrol while the player is far away, chase within Manhattan distance 5, run away if the player activates a shield, and walk back to `(startX, startY)` after landing a hit or losing sight of the player.

---

## 6. Map Files, Two-Pass BFS Validation, and Saving

All data files in the project use standard `.properties` key-value text files so they are easy to read, edit in a text editor, and load without external libraries. **Figure 13** shows the classes in `com.mazerunner.data` plus `HighScores`.

![Data and Persistence UML](docs/diagrams/uml_05_data_and_persistence.png)
**Figure 13: UML Class Diagram for Map Loading, Validation, Save/Load, Key Bindings, Achievements, and High Scores**
`MapCatalog` combines `MapLoader` and `MapValidator` to check every `.properties` file in `assets/maps/`. `SaveManager`, `KeyBindings`, `AchievementManager`, and `HighScores` handle disk persistence.

### Map Format and Why We Needed Two BFS Passes (`MapLoader` & `MapValidator`)

Map files list cell coordinates in the form `x,y = typeId` (`0` = FreePath, `1` = Wall, `2` = Entry, `3` = Exit, `4` = Trap, `5` = Enemy, `6` = Key, `7` = ExtraLife, `8` = SpeedBoost, `9` = Shield, `10` = TimedSpikeTrap). Any coordinate inside `(maxX + 1) x (maxY + 1)` that is left out of the file defaults to `0` (`FreePath`).

When validating whether a map can actually be beaten, we noticed a subtle bug with a single Breadth-First Search (BFS) from `Entry` to `Exit`: if a map puts its only `Key` *behind* a locked `Exit`, a single BFS that treats exits as open will say the map is solvable, even though in real gameplay `Exit.blocksMovement(false)` blocks the player like a wall!

To prevent this, `MapValidator.validate(world)` checks maps in the steps shown in **Figure 14**:
1. Checks that there is one `Entry` and at least one `Exit`, and that **every** `Exit` lies on the outer border (`x == 0`, `y == 0`, `x == width - 1`, or `y == height - 1`).
2. **BFS Pass 1 (`hasKey = false`):** Both walls and locked exits block movement (`tile.blocksMovement(false)` is `true`). At least one `Key` on the map must be reached in this pass.
3. **BFS Pass 2 (`hasKey = true`):** Exits are now open (`tile.blocksMovement(true)` is `false`). At least one border `Exit` must be reached in this pass.

If any rule fails, `BadFormatException` is thrown. `MapCatalog.checkStream` catches it so broken map files never crash the game — `MapSelectScreen` simply skips invalid files and displays a short gray note telling the user how many invalid files were skipped.

![Two-Stage BFS Validation Flowchart](docs/diagrams/flow_03_bfs_validation.png)
**Figure 14: Two-Stage BFS Map Validation Steps**
Running BFS twice — first with exits locked (`hasKey = false`) to reach a key, and second with exits unlocked (`hasKey = true`) to reach an outer-border exit — guarantees every listed map can actually be won.

### Saving Games, Controls, Achievements, and High Scores

- **Mid-Game Save and Load (`SaveManager`):** Pressing `Esc` during a run pauses the game and opens the pause menu (**Figure 15**), which reveals **Save Game** and (when `savegame.properties` exists) **Load Saved Game**. `SaveManager` saves the map dimensions, every tile code (`0..4, 10`), every enemy's `x,y,startX,startY,STATE`, all uncollected items with their coordinates and durations, player coordinates, lives, keys, remaining shield and speed-boost seconds, current score, and `world.elapsed`.
- **Custom Controls (`KeyBindings`):** Reads `up`, `down`, `left`, `right`, `sprint`, and `pause` from `keybindings.properties`. If a key name is missing or misspelled, `KeyBindings.read` keeps the default key (`UP`, `DOWN`, `LEFT`, `RIGHT`, `SHIFT_LEFT`, `ESCAPE`) so bad config text cannot break movement.
- **Achievements and Top-5 Scores (`AchievementManager` & `HighScores`):** `assets/achievements.properties` defines 5 achievements (`first_key`, `extra_heart`, `power_up`, `high_score` at 500+ points, and `first_win`). `AchievementManager` subscribes directly to `EventBus`, saves unlocked flags to `achievements_progress.properties`, and displays them alongside the top 5 scores from `highscores.properties` on `HighScoreScreen` (**Figure 18**).

![Pause and Save Menu Screenshot](docs/screenshots/06_pause_save_menu.png)
**Figure 15: Pause Menu Showing Save Game and Load Saved Game Buttons**
Pressing `Esc` freezes `GameWorld` (`GameState.PAUSED`), switches music to `pause.wav`, and opens `MenuScreen` with options to continue, save the current run to `savegame.properties`, or load a saved run.

---

## 7. Screens, HUD, Camera, Visual Effects, and Audio

We divided the libGDX presentation classes into two clean UML diagrams so every class is easy to read: **Figure 16** covers the launcher, `MazeRunnerGame`, the five screens, and the HUD, while **Figure 17** covers sprite rendering, damage effects, and audio.

![Screens and HUD UML](docs/diagrams/uml_06_screens_and_hud.png)
**Figure 16: UML Class Diagram for `Lwjgl3Launcher`, `MazeRunnerGame`, Five Screens, `Hud`, and `HudMath`**
`MazeRunnerGame` manages screen switching and keeps a reference to `activeGame` while paused so pressing Continue returns to the exact same gameplay session.

![Graphics and Audio UML](docs/diagrams/uml_07_graphics_and_audio.png)
**Figure 17: UML Class Diagram for `Renderer`, `GameAssets`, `RenderFrame`, `RenderItem`, `DamageEffects`, and `AudioManager`**
Each frame, `GameScreen.buildRenderFrame()` converts the current `GameWorld` tiles, items, enemies, and player coordinates into a `RenderFrame` object for `Renderer.render(frame, delta)`.

### Two Separate Viewports (`FitViewport` + `ScreenViewport`)

One practical problem we solved was keeping HUD text clear when the player zooms the maze camera in (`+` / mouse wheel up) or out (`-` / mouse wheel down) between `0.5x` and `2.0x`, or resizes the window:
- **`Renderer`** uses an `OrthographicCamera` inside a `16 x 9` world-unit `FitViewport` (where `1` unit = `1` tile) centered on the player at `(playerX + 0.5f, playerY + 0.5f)` plus any active camera-shake offset from `DamageEffects`. Before drawing each frame, `Renderer` calls `viewport.apply()` so the maze projection is restored cleanly.
- **`Hud`** uses its own `ScreenViewport` (`scale = height < 540 ? 1.0f : Math.min(2.0f, height / 640f)`). Because `Hud` draws on its own screen-space stage, zooming the maze never shrinks or stretches the HUD labels.
- **Rotating Exit Arrow:** `Hud.update(world)` finds the closest border exit with `world.getMap().findNearestExit(player.getPosition())` and rotates a 32x32 yellow triangle texture using `HudMath.angleBetween(from, to)`, which computes `Math.toDegrees(Math.atan2(to.y() - from.y(), to.x() - from.x()))`.

### Visual Effects, Music Resume, and End Screens

- **Hit Feedback (`DamageEffects`):** When `EventBus` fires `LIFE_LOST`, `DamageEffects.start(x, y)` activates a `0.25s` red sprite flash, a `0.18s` camera shake (`±0.09` tiles), and `8` orange particle circles moving outward at `45°` angles.
- **Music and Sound (`AudioManager`):** Plays 3 looping background tracks (`menu.wav`, `gameplay.wav`, and `pause.wav`) and 4 sound effects (`life_lost.wav`, `key_collected.wav`, `victory.wav`, `game_over.wav`). When pausing, `playPauseMusic()` saves `currentMusic.getPosition()` in `previousMusicPosition`, so `resumePreviousMusic()` continues `gameplay.wav` from the same spot instead of restarting the song from `0:00`.
- **High Scores and End Screens (`HighScoreScreen` & `EndScreen`):** **Figure 18** shows the two-column high-score and achievement screen, and **Figure 19** and **Figure 20** show the `Victory!` and `Game Over` summary screens with final score, formatted `MM:SS` play time, `Play Again`, and `Return to Menu`.

![Scores and Achievements Screen](docs/screenshots/07_scores_achievements.png)
**Figure 18: High Scores and Achievements Screen (`HighScoreScreen`)**
The left column lists up to the top 5 saved scores from `highscores.properties`, while the right column shows all 5 achievements from `achievements.properties` highlighted in gold when unlocked and gray when locked.

![Victory Screen](docs/screenshots/08_victory_screen.png)
**Figure 19: Victory Summary Screen (`EndScreen` with `won = true`)**
Reaching an unlocked exit switches to `EndScreen`, saves the final score (including the victory, remaining-time, and remaining-lives bonus), plays `victory.wav`, and lets the player replay the level or return to the menu.

![Game Over Screen](docs/screenshots/09_gameover_screen.png)
**Figure 20: Game Over Summary Screen (`EndScreen` with `won = false`)**
When lives reach `0`, `GameWorld` switches to `GAME_OVER` and opens `EndScreen` in red, showing the player's score and survival time with buttons to play again or return to the main menu.

---

## 8. Testing and Checking Edge Cases

Because our core game logic and file loaders do not require opening an OpenGL window, we tested both normal gameplay and broken input files across all main subsystems:

| Area Checked | Classes Checked | What We Verified |
|---|---|---|
| **Map File Parsing** | `MapLoader`, `ObjectFactory` | Loading `x,y = typeId` maps (`0..10`), ignoring `#` comments and blank lines, filling omitted cells with `FreePath` (`0`), and rejecting negative coordinates, non-numbers, duplicate cells, unknown IDs, or multiple entries with `BadFormatException`. |
| **Two-Pass BFS Validation** | `MapValidator`, `MapCatalog` | Rejecting maps with no key, interior (non-border) exits, keys walled off from `Entry`, keys placed behind a locked `Exit`, or walled-off exits, while skipping invalid files safely in `MapSelectScreen`. |
| **Movement & Hit Cooldown** | `GameWorld`, `Player`, `CollisionResolver` | Walking (`4.0f`) vs sprinting (`7.0f`) vs speed boost (`1.5x`), wall and locked-exit blocking, losing only 1 life when standing still on a trap (`lastHazard` + `1.0s` cooldown), shield blocking damage, 3-hit `GAME_OVER`, and key-to-exit `VICTORY` bonus math. |
| **Obstacles & Enemy States** | `Trap`, `TimedSpikeTrap`, `Enemy` | `TimedSpikeTrap` flipping between `1` and `0` damage every `2.0s`; `Enemy` switching across `PATROL`, `ATTACK` (distance `<= 5`), `EVADE` (when player has `SHIELD`), and `RETREAT` (after hitting the player or losing range), plus stepping around 1-tile walls. |
| **Saving, Settings & Scores** | `SaveManager`, `KeyBindings`, `AchievementManager`, `HighScores` | Saving and loading full map, enemy states, items, timers, lives, keys, and score; falling back to default keys on invalid key names; unlocking achievements through `EventBus`; keeping the top 5 sorted scores; and building `MazeRunner-1.0.0.jar` with zero JavaDoc warnings. |

---

## 9. Main Problems We Faced, Limitations, and What We Learned

### Hardest Problems We Solved
1. **Keys Hidden Behind Locked Exits:** At first, checking map reachability with one BFS pass seemed enough, until we realized a locked exit acts like a wall until a key is picked up. Running BFS twice (`hasKey = false` for keys, then `hasKey = true` for border exits) solved this cleanly.
2. **Losing All Lives in Three Frames:** At 60 FPS, touching a trap overlaps it on many consecutive frames. Tracking `lastHazard` together with a `1.0s` cooldown in `CollisionResolver` — and forcing an attacking enemy into `RETREAT` right after it hits the player — made every hazard take 1 life as intended.
3. **Keeping HUD Text Readable During Zoom and Window Resize:** Sharing one camera between the maze and UI text made labels tiny when zooming out. Giving `Renderer` a `16 x 9` `FitViewport` and `Hud` its own `ScreenViewport` kept the HUD sharp at every zoom level (`0.5x` to `2.0x`) and in `F11` fullscreen.

### Known Limitations
- **Cell-by-Cell Grid Stepping:** Characters move one full grid tile per step rather than smoothly sliding pixel-by-pixel between tiles, so the camera follows in one-tile steps.
- **Simple Enemy Pathfinding:** Enemies step toward the player using Manhattan distance plus a `+2` penalty on their previous tile. This lets them walk around short walls, though a deep U-shaped dead end can still block them compared to a full `A*` search.
- **Single Save File & Shared Power-Up Icon:** `SaveManager` uses one `savegame.properties` save slot, and both `SPEED_BOOST` and `SHIELD` use the same blue lightning orb sprite (`speed_power_up.png`) on the floor before pickup.

### What We Learned
- Keeping game rules (`GameWorld`, `GridMap`, `Player`, `Enemy`, `CollisionResolver`, `EventBus`) completely separate from `libGDX` rendering classes made the code much easier to read, test, and connect as a five-person group.
- Checking external `.properties` files carefully at load time (`MapLoader`, `MapValidator`, and `KeyBindings` fallbacks) prevents bad text files from crashing the program during gameplay.
