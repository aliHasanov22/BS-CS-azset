# Maze Runner — UML Class Diagrams Document

**Course:** Fundamentals of Programming  
**University:** AZCON School of Engineering and Technology (AZSET)  
**Lecturer:** Ali Khudiyev  
**Group:** 6325AS  
**Team Members:** Ali Hasanov, Maryamkhanim Babayeva, Murad Macidzade, Asmar Yariyeva, Elmar Memmedzade

---

## 1. How the UML Diagrams Are Organized

Putting all 52 Java classes of **Maze Runner** into one giant image makes class names, attributes, and arrows too small to read clearly. Instead, we divided the implemented code into **seven focused UML class diagrams** organized by subsystem:

1. **Diagram 1 (`Figure 1`):** High-Level Package and Main Class Overview
2. **Diagram 2 (`Figure 2`):** Base `GameObject`, `Player`, Maze Tiles, and Collectable Items
3. **Diagram 3 (`Figure 3`):** Core Game Loop (`GameWorld`), `GridMap`, `ObjectFactory`, `CollisionResolver`, and `EventBus`
4. **Diagram 4 (`Figure 4`):** Damaging Obstacles (`Trap`, `TimedSpikeTrap`, `Enemy`) and Four-State Enemy Behaviour
5. **Diagram 5 (`Figure 5`):** File Loading, Two-Pass BFS Validation, Save/Load, Controls, Achievements, and High Scores
6. **Diagram 6 (`Figure 6`):** Desktop Launcher, `MazeRunnerGame`, Five Screens, and HUD
7. **Diagram 7 (`Figure 7`):** Sprite Rendering (`Renderer`, `GameAssets`, `RenderFrame`), Visual Effects (`DamageEffects`), and `AudioManager`

### UML Notation Used

- **Access Modifiers:** `+` public, `-` private, `#` protected, underlined members = `static`.
- **Inheritance (`<|--`):** Solid line with hollow triangle (for example, `Player` extends `GameObject`).
- **Interface Implementation (`<|..`):** Dashed line with hollow triangle (for example, `Key` implements `Collectable`).
- **Composition (`*--`):** Filled diamond showing strong ownership where the part is created and managed by the owner (for example, `GameWorld` creates and owns `Player`, `CollisionResolver`, and `EventBus`).
- **Aggregation (`o--`):** Hollow diamond showing a collection or shared reference passed into a class (for example, `GameWorld` holds a `GridMap` and a list of `collectables`).
- **Association (`-->`):** Solid arrow showing a stored field reference (for example, `Player` holds a current `Direction`).
- **Dependency (`..>`):** Dashed arrow showing a class that creates, calls, or throws another type inside its methods (for example, `ObjectFactory` creates `GameObject` subclasses, and `MapValidator` throws `BadFormatException`).

Every class, field, type, access modifier, method signature, and arrow below was checked directly against the `.java` source files in `core/src/main/java` and `lwjgl3/src/main/java`.

---

## 2. Diagram 1: Package and Main Class Overview

As shown in **Figure 1**, the codebase is grouped into four main areas: Desktop and UI Screens (`lwjgl3`, `screens`, `hud`), Core Gameplay (`core`, `map`, `entities`, `collision`, `events`), Files and Persistence (`data`, `HighScores`), and Graphics and Audio (`graphics`, `audio`).

![Package Overview UML](docs/diagrams/uml_01_package_overview.png)
**Figure 1: High-Level Package and Main Class Overview**
`Lwjgl3Launcher` starts `MazeRunnerGame`, which manages the screens and shared managers. `GameScreen` drives `GameWorld.tick()` each frame and passes visual snapshots (`RenderFrame`) to `Renderer` while `EventBus` notifies audio, damage effects, and achievements.

---

## 3. Diagram 2: Base `GameObject`, `Player`, Tiles, and Collectable Items

**Figure 2** shows the main entity hierarchy in `com.mazerunner.entities` along with the helper types `Direction`, `PowerUpType`, and `GridPosition`.

![Entities Player and Items UML](docs/diagrams/uml_02_entities_player_items.png)
**Figure 2: Base `GameObject`, `Player`, Maze Tiles, and Collectable Items UML Diagram**
All grid objects inherit `(x, y)` coordinates and same-cell collision detection (`collidesWith`) from `GameObject`. `Player` manages lives, keys, movement progress, sprint speed, and active power-up timers, while `Key`, `ExtraLife`, and `PowerUp` implement `Collectable`.

Key implementation details shown in **Figure 2**:
- `GameObject` implements `Collidable` once (`x == other.x && y == other.y`) so subclasses do not repeat coordinate checks.
- `Wall.blocksMovement(hasKey)` always returns `true`, while `Exit.blocksMovement(hasKey)` returns `!hasKey` so locked exits block movement until the player collects a key.
- `GridPosition` is a Java `record(int x, int y)` with `move(Direction)` returning the neighbouring cell `(x + dx, y + dy)`.

---

## 4. Diagram 3: Core Game Loop, Grid Map, Collision, and Events

**Figure 3** shows how `GameWorld` runs a level session and coordinates `GridMap`, `ObjectFactory`, `CollisionResolver`, `EventBus`, and `GameEvent`.

![Core Loop and Events UML](docs/diagrams/uml_03_core_loop_and_events.png)
**Figure 3: Core Game Loop, Map, Factory, Collision, and Event System UML Diagram**
`GameWorld` composes `Player`, `CollisionResolver`, and `EventBus`, aggregates `GridMap` and `collectables`, and publishes `GameEvent` messages whenever score, lives, items, or win/loss states change.

Key implementation details shown in **Figure 3**:
- `GridMap` owns a 2D array `cells : GameObject[][]` (`width x height`) initially filled with `FreePath` tiles, plus an `enemies : List<Enemy>` list.
- `ObjectFactory.create(typeId, x, y)` instantiates grid objects from integer map IDs (`0` = `FreePath`, `1` = `Wall`, `2` = `Entry`, `3` = `Exit`, `4` = `Trap`, `5` = `Enemy`, `10` = `TimedSpikeTrap`).
- `CollisionResolver` stores `cooldownRemaining : float` (`HIT_COOLDOWN_SECONDS = 1.0f`) and `lastHazard : GameObject` so standing on a hazard removes 1 life per contact instead of draining lives every frame.
- `EventBus` uses `HashMap<String, ArrayList<Consumer<GameEvent>>>` so core classes can publish events without importing any screen, HUD, or audio classes.

---

## 5. Diagram 4: Damaging Obstacles and Four-State Enemy Behaviour

**Figure 4** focuses on the `Damaging` interface and the three hazard classes (`Trap`, `TimedSpikeTrap`, and `Enemy`) together with the `EnemyState` enum.

![Obstacles and Enemy AI UML](docs/diagrams/uml_04_obstacles_and_enemy_ai.png)
**Figure 4: Damaging Obstacles and Four-State Enemy Classes UML Diagram**
`Trap`, `TimedSpikeTrap`, and `Enemy` all extend `GameObject` and implement `Damaging`. `Enemy` holds its home spawn `(startX, startY)`, current `EnemyState`, and `lastPosition` to switch between `PATROL`, `ATTACK`, `EVADE`, and `RETREAT`.

Key implementation details shown in **Figure 4**:
- `Trap.getDamageAmount()` always returns `1`.
- `TimedSpikeTrap` flips `active` every `2.0f` seconds in `update(...)`, returning `1` when active and `0` when off.
- `Enemy` updates every `0.8f` seconds (`SECONDS_PER_STEP`), checking `world.canEnemyEnter(pos, this)` and using `DETECTION_RANGE = 5` (Manhattan distance) to chase (`ATTACK`), flee from an active shield (`EVADE`), or walk home (`RETREAT`) before resuming `PATROL`.

---

## 6. Diagram 5: File Loading, Validation, Saving, Controls, and Scores

**Figure 5** shows all file-handling and configuration classes in `com.mazerunner.data` along with `HighScores`.

![Data and Persistence UML](docs/diagrams/uml_05_data_and_persistence.png)
**Figure 5: File Loading, BFS Validation, Save/Load, Key Bindings, Achievements, and High Scores UML Diagram**
`MapCatalog` uses `MapLoader` and `MapValidator` to return `MapInfo` validation results. `SaveManager` saves and rebuilds `GameWorld` state, `KeyBindings` maps `Action` values to key codes, `AchievementManager` unlocks `Achievement` objects from `EventBus`, and `HighScores` stores the top 5 scores.

Key implementation details shown in **Figure 5**:
- Both `MapLoader` and `SaveManager` own an `ObjectFactory` instance to reconstruct grid tiles from integer codes.
- `MapValidator.runBfs(map, start, hasKey)` runs twice (`hasKey = false` for keys, `hasKey = true` for border exits) and throws `BadFormatException` when a map cannot be solved.
- `KeyBindings` defines the inner enum `KeyBindings.Action` (`UP`, `DOWN`, `LEFT`, `RIGHT`, `SPRINT`, `PAUSE`).

---

## 7. Diagram 6: Launcher, Main Game Controller, Screens, and HUD

**Figure 6** shows the desktop entry point (`Lwjgl3Launcher` and `StartupHelper`), the central `MazeRunnerGame` class, all five screen classes in `com.mazerunner.screens`, and the HUD classes (`Hud` and `HudMath`).

![Screens and HUD UML](docs/diagrams/uml_06_screens_and_hud.png)
**Figure 6: Desktop Launcher, `MazeRunnerGame`, Five Screens, and HUD UML Diagram**
`MazeRunnerGame` holds shared resources and switches between `MenuScreen`, `MapSelectScreen`, `GameScreen`, `HighScoreScreen`, and `EndScreen`. `GameScreen` owns `Hud`, which calls `HudMath` to format `MM:SS` time and calculate the exit-arrow angle.

---

## 8. Diagram 7: Sprite Rendering, Visual Effects, and Audio

**Figure 7** shows how `GameScreen` interacts with `com.mazerunner.graphics` (`Renderer`, `GameAssets`, `DamageEffects`, `RenderFrame`, `RenderItem`, `RenderItem.Type`) and `com.mazerunner.audio` (`AudioManager`).

![Graphics and Audio UML](docs/diagrams/uml_07_graphics_and_audio.png)
**Figure 7: Sprite Renderer, Frame Snapshot, Damage Effects, and Audio Manager UML Diagram**
`GameScreen` builds a `RenderFrame` list of `RenderItem` objects each frame and passes it to `Renderer.render(frame, delta)`. `Renderer` uses `GameAssets` textures and owns `DamageEffects`, while `AudioManager` controls the three music tracks and four sound effects.
