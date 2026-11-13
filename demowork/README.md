# Labyrinth of the Eclipse Relic
### 2D Top-Down Maze Adventure Game (Java / LibGDX)

A professional, modular 2D top-down dungeon maze adventure built with Java and LibGDX (LWJGL3 backend). Designed for a five-person team architecture with clean separation of concerns, decoupled event-driven systems, continuous AABB collision resolution with corner sliding, and a robust `.properties` map system with Breadth-First Search (BFS) solvability validation.

---

## Quick Start & Execution

Ensure Java 17+ or Java 21+ is available. The repository includes the standalone Gradle wrapper.

```bash
# Launch the game desktop application
./gradlew lwjgl3:run

# Execute full automated test suite (Map validation, BFS, Mechanics)
./gradlew test
```

---

## Game Concept & Objectives

The player explores the subterranean **Catacombs of the Eclipse**:
1. **Navigate the Maze:** Explore winding stone corridors bounded by solid obsidian monoliths.
2. **Survive Perils:**
   - **Gargoyle Sentinels:** Autonomous moving enemies patrolling corridors that reverse upon contacting walls.
   - **Obsidian Spike Pits:** Static floor traps cycling through *Dormant* (safe), *Arming* (warning runes), and *Active* (lethal spikes).
   - **Chrono-Resonance Barrier (Invented Obstacle):** An ancient phase-shifting rift that cycles between *Permeable* (blue rift), *Warning* (crackling purple arcs), and *Lethal* (solid, impassable, damaging violet energy).
3. **Retrieve the Sunstone Key:** Locate the glowing celestial key hidden in the labyrinth depths.
4. **Unlock the Portal of Dawn:** Reach the ancient monolithic exit portal. Step through once unlocked to claim victory!

---

## Controls

| Key / Action | In-Game Function |
| :--- | :--- |
| **W / Up Arrow** | Move North |
| **S / Down Arrow** | Move South |
| **A / Left Arrow** | Move West |
| **D / Right Arrow** | Move East |
| **ESC / Pause Button** | Toggle Pause Overlay / Back |
| **Mouse Left Click** | Interact with UI buttons and Map Selector |

---

## Gameplay Mechanics Specification

- **Kinematics & Corner-Sliding:** Decoupled X and Y axis collision resolution ensures fluid movement along walls without getting snagged on corner edges.
- **Damage Debounce (Invulnerability Window):** When taking damage, the player loses 1 life, suffers subtle knockback away from the hazard, and enters a **1.2-second invulnerability state** with 14Hz sprite flashing. No multi-tick instant deaths can occur.
- **Scoring System:**
  $$\text{Final Score} = \max\Big(0,\; 1000 + 500\text{ (Key)} + (\text{Lives} \times 250) + \max(0, 300 - \text{Time}) - (\text{Damage} \times 150)\Big)$$
- **Topological Solvability (BFS):** Every map loaded is verified using Breadth-First Search pathfinding. Maps where the key or exit is blocked or unreachable are caught before the level can launch, with clear UI error reporting.

---

## Map Specification (`.properties` Format)

Maps are stored in `assets/maps/*.properties` using standard token definitions:

| Token | Semantic Object | Behavior |
| :---: | :--- | :--- |
| **0** | Empty Floor | Walkable pathway |
| **1** | Obsidian Wall | Solid impassable collider |
| **2** | Player Spawn | Starting coordinates (Exactly 1 required) |
| **3** | Sunstone Key | Collectible objective (At least 1 required) |
| **4** | Portal of Dawn | Locked exit door; unlocks when key retrieved (Exactly 1 required) |
| **5** | Hazard Spawn | Cycles between Spike Traps, Gargoyle Enemies, and Chrono-Barriers |

### Example Map File
```properties
map.name=The Whispering Catacomb
map.author=Architect Team
map.version=1.0

width=7
height=6

row.0=1,1,1,1,1,1,1
row.1=1,2,0,0,0,3,1
row.2=1,0,1,1,0,0,1
row.3=1,0,5,0,0,4,1
row.4=1,0,0,0,0,0,1
row.5=1,1,1,1,1,1,1
```

---

## Modular System Architecture & Five-Person Division

```
com.teamname.mazegame
├── core/            # Application lifecycle, ScreenManager, BaseScreen, AppConfig [Member 1]
├── ui/              # Scene2D UI screens (Menu, Pause, Victory, Defeat, MapSelect) [Member 1]
│   └── hud/         # Live HUDOverlay with hearts, score, and key status [Member 3]
├── model/           # Domain data models (No LibGDX drawing calls)
│   ├── world/       # GameWorld, MazeGrid, TileType, GameState [Member 2]
│   ├── entity/      # Player, GargoyleEnemy, SpikeTrap, ChronoBarrier, KeyItem, ExitPortal [Members 3 & 4]
│   └── collision/   # BoundingBox2D, CollisionResult [Member 5]
├── controller/      # PlayerInputController, CollisionEngine, GameController [Members 3 & 5]
├── map/             # MapLoader, MapValidator (BFS reachability), MapData [Member 2]
├── event/           # Decoupled EventManager bus, GameEvent, GameEventType [Member 5]
├── view/            # WorldRenderer, CameraController (lerp/clamp), VisualEffectsManager [Members 3 & 5]
├── audio/           # AudioManager, AudioSynthesizer (PCM WAV music & SFX) [Member 5]
└── lwjgl3/          # LWJGL3 Desktop platform launcher [Member 1]
```

### Team Responsibilities
- **Member 1 (UI/UX & Lifecycle Lead):** Desktop Launcher, `LabyrinthGame`, `ScreenManager`, `BaseScreen`, `MainMenuScreen`, `PauseOverlay`, `VictoryScreen`, `GameOverScreen`, `UIAssetFactory`.
- **Member 2 (World & Map Engine):** `GameWorld`, `MazeGrid`, `TileType`, `GameState`, `MapLoader` (`.properties` parser), `MapValidator` (BFS path solver).
- **Member 3 (Player & Controls):** `Player` entity, `PlayerInputController` (WASD/Arrows), `CameraController` (lerp tracking), `HUDOverlay` (real-time hearts/score).
- **Member 4 (Hazards & Gameplay):** `GargoyleEnemy` (patrol AI), `SpikeTrap` (timing state machine), `ChronoBarrier` (invented obstacle), `KeyItem`, `ExitPortal`.
- **Member 5 (Physics, Events & Audio):** `CollisionEngine` (AABB sliding math), `EventManager` (Pub-Sub bus), `AudioManager` (3 music tracks + SFX), `VisualEffectsManager` (screen shake/flash).

---

## Automated Test Suite

Unit tests in `core/src/test/java/` cover:
1. `MapValidationTest`:
   - Valid map parsing and BFS solvability verification.
   - Missing player spawn detection.
   - Missing locked exit detection.
   - Missing key detection.
   - Walled-off / sealed key detection via BFS reachability analysis.
2. `GameplayMechanicsTest`:
   - Player invulnerability debounce countdown and flashing.
   - Game state life decrement and game over condition at 0 lives.
   - Key collection and score calculation.
   - Spike trap 3-state cycling (*Dormant* $\rightarrow$ *Arming* $\rightarrow$ *Active* $\rightarrow$ *Dormant*).
   - Chrono-Barrier 3-phase cycling (*Permeable* $\rightarrow$ *Warning* $\rightarrow$ *Lethal*).
