# AGENTS.md

Compact, AI-oriented map of this project. Read this before the source tree.
The code is the source of truth; update this file when behavior changes.

## What this is

"Little Room" is a small Java 2D top-down, room-based game inspired by The
Binding of Isaac. One playable character, directional auto-fire, melee attacks,
familiars, and a linear dungeon of rooms with collectible school
items. Pure Java + Swing/AWT, no external dependencies, no build tool, no test
framework.

- Language level: Java 17+
- Package root: `game` (all classes in `src/main/java/game`)
- Entry point: `game.Main` -> `GamePanel` -> `Dungeon`
- Window/room size: 800x600, non-resizable
- Assets: PNGs in `src/main/resources/sprites`

## Build and run (PowerShell, from repo root)

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\main\java\game\*.java
Copy-Item -Recurse -Force src\main\resources\* out
java -cp out game.Main
```

- `out/` is generated and not gitignored; do not commit it.
- Resources must be copied for the packaged run. `Sprites` also falls back to
  `src/main/resources/sprites` relative to the working directory, which is why
  running from the repo root works even without the copy step.

## Architecture at a glance

```
Main -> GamePanel (Swing Timer, 16 ms ~= 60 fps)
          |  reads keyboard/mouse input -> movement/aim/shoot/dash/melee
          v
       Dungeon (list of Room, currentRoomIndex, door transitions)
          |
          v
        Room (background image, enemies, shots, item pedestals, poison clouds)
          |-- Gilberto (enemy, A* grid pathfinding toward player)
          |-- Antonio (ranged enemy that advances when outside firing range)
          |-- Shot (velocity-based projectile)
          |-- EnemyShot (Antonio's damaging projectile)
          |-- ItemDisplay (SchoolItem + position + collected flag)
          |-- PoisonCloud (damage-over-time area)
          v
       PlayerCharacter (stats, shooting, dash, melee, companions, sprites)
```

- `GamePanel.tick()` clamps delta time to 0.05 s, updates the Dungeon, repaints.
- Player staff uses a 64-shot regenerating magazine; exhausting it triggers a
  1 s overheat lockout while the magazine recharges.
- Input is a `Set<String>` of pressed keys; arrow keys set aim and auto-fire
  while held; **Space** dashes once per key press; right mouse performs a
  directional melee attack.
- Room 1 is the starting room at dungeon index 0.

## File map

| File | Responsibility |
| --- | --- |
| `Main.java` | Creates the Swing frame and `GamePanel`. |
| `GamePanel.java` | Game loop, keyboard/mouse bindings, HUD text/bars, room label, item info. |
| `Dungeon.java` | Builds the room list (16 rooms), handles door transitions and room bookkeeping. |
| `Room.java` | Per-room simulation and drawing: 16 px A* grid for enemies, church props and obstacle collisions, shots, items, poison, and prerendered background; also updates Antonio and enemy shots. |
| `RoomType.java` | `NORMAL`, `TREASURE`, `BOSS` (+ display names). |
| `GameEntity.java` | Base: center position `x/y`, `width/height`, `setPosition`, abstract `update`/`draw`. |
| `CharacterEntity.java` | Health, max health, heal, move speed, damage, attack speed, movement clamping, stat mutations with validation. |
| `PlayerCharacter.java` | Player stats/actions: shooting, dash, melee, drone, cat, slash visuals. |
| `Gilberto.java` | Enemy: chases via `Room.getNextWaypoint`, contact damage, sleep/root status, shot handling. |
| `Headmaster.java` | Teleporting Gilberto variant in room 16 with 3,500 HP, alternating radial volleys and gapped bullet curtains. After each curtain he jumps to the marked spot unless rooted. Volleys fire every 1.4 s, then every 1.1 s with denser rings at half health. Defeat opens the victory screen. Retry or Enter rebuilds the dungeon. |
| `Antonio.java` | Ranged enemy: 1-3 per normal room, random spawn positions, approaches beyond firing range, no contact damage. |
| `EnemyShot.java` | Antonio's projectile: deals damage to the player and disappears outside the room. |
| `Shot.java` | Projectile: velocity, size, syringe/sleep/root flags, sprite drawing (`syringe` drawn pink). |
| `SchoolItem.java` | Abstract item + 36 nested item classes, rarity, stat modifiers, special effects, random pools. |
| `CompanionCat.java` | Familiar that follows the player and melees nearby enemies (not a `GameEntity`). |
| `DroneFamiliar.java` | Orbiting familiar that shoots the nearest enemy (not a `GameEntity`). |
| `PoisonCloud.java` | Temporary poison area spawned by the Malagetas item. |
| `Sprites.java` | Loads/caches all PNGs; directional frame lookup; classpath-then-source fallback. |
| `Facing.java` | `DOWN`, `UP`, `LEFT`, `RIGHT` sprite direction keys. |

## Dungeon and rooms

- 16 numbered rooms (1..16).
- Player spawns in room 1 and exits to the right.
- Every 5th room (5, 10, 15) is `TREASURE`: treasure rug + pedestal baked into
  the background, one random item displayed at `(width/2, height/2 + 60)`.
- Normal rooms with `number > 1` spawn 1..5 Gilbertos and 1..3 Antonios at random
  positions clear of solid props and door approaches; treasure
  rooms are excluded. Room 1 has no enemies.
- Doors: `number < roomCount` gives a right door. Rooms numbered above 1 have a left door.
- `Dungeon.moveThroughDoor` clears shots (and poison) on both rooms, changes
  index by +/-1, and places the player just inside the opposite door.
- `Room` prerenders randomized church stone tiles, walls, doors, props, and
  treasure decor once in `createBackground()`; normal rooms distribute solid
  pews, pillars, candles, and planters across the room, favoring the upper and
  lower areas while allowing occasional props in the center band and near the
  perimeter. Door approaches stay clear. Props block movement, enemy paths,
  and shots. Runtime drawing adds entities, items, and poison on top.

## Player, enemy, and room constants

| Value | Player | Gilberto | Antonio |
| --- | --- | --- | --- |
| Size | 20x29 hitbox | 20x31 hitbox | 20x31 hitbox |
| Health | 100 | 100 | 100 |
| Move speed | 220 u/s | 165 u/s | 90 u/s when beyond range |
| Damage | 5 per shot | 1 contact damage (1 s cooldown) | 1 per projectile |
| Attack speed | 3 shots/s | unused (3) | one shot every 1.25 s |

- Shot: speed 420 u/s, default size 10 px (`SHOT_SIZE`), sprite drawn scaled.
- Antonio approaches when farther than 350 px; `EnemyShot` speed is 260 u/s.
- Dash: 550 u/s for 0.14 s, with a 0.75 s cooldown.
- Right-click melee: 10x player damage, 80 px range, 120° arc, 0.22 s cooldown;
  three large white-and-cyan slash frames follow the cursor direction. A kill
  refills the magazine and clears overheat.
- Room: 800x600; wall thickness 20; door half-height 48; A* cell size 16 px.
- Walk animation runs at 8 fps (player) and 7 fps (enemy).
- Damage is an `int`; movement/positions are `double`; entity coordinates are
  centers, not top-left corners.

## Items

`SchoolItem` is an abstract class with nested `static final` item classes.
Rarity tiers (name + color) are: `COMUM` gray, `INCOMUM` green, `RARO` blue,
`LENDARIO` gold. Items apply additive and multiplicative stat changes plus an
optional `applySpecialEffect(PlayerCharacter)` hook.

Rarity roll in `randomTreasureItem()`: 50% common, 30% uncommon, 15% rare,
5% legendary.

The item pool contains 14 church-themed items and 22 named keepsakes.
SchoolItem defines their Portuguese display names, person-name flavor text,
effects and rarity pools. PlayerCharacter queues pickup notices for two
seconds each. GamePanel draws the notice above the room at native resolution.

E activates all ready items (Bolso, Fones, Razorblade). Space dashes.
Katana replaces held fire with directional melee. Golden Girl adds a twin
with linked movement and aim and a shared health pool.

Other systems:

- SQL Injection: 2% of shots become syringes; a syringe kills normal enemies on hit and deals 3x shot damage to the Headmaster.
- Pantufas: sleep hit counter per enemy; 5 hits sleep normal enemies for 2 s, 15 hits sleep the Headmaster.
- Cabelo: 4 hits root normal enemies for 2 s; the Headmaster requires 12 hits.
- Capoeira charges during held fire (2 s). Release at full charge for a moving
  64 px radius ring that pulses every 0.2 s for 0.8 s against both enemy types.
- Malagetas: while moving >= 2 px, spawn a cloud every 0.3 s; cloud radius 30,
  lifetime 3 s, 2 damage every 0.75 s.
- Drone: orbits at 42 px, 2.2 rad/s, shoots nearest enemy every 0.8 s at 320 u/s.
- Cat: follows 34 px behind-left, 260 u/s, 8 damage every 1 s within 38 px.

Item pools:

- `SchoolItem.allItems()`: all 36 items.
- `SchoolItem.randomTreasureItem()`: weighted rarity roll.
- When adding an item: create the subclass, then add it to `randomTreasureItem()`
  and `allItems()`.

## Sprites and resource layout

The live Gilberto and Antonio sprites are procedural. `Sprites.cultist`
draws each directional pose at 64x64 and caches its 32x32 display frame.
GamePanel draws the world to a shared 400x300 buffer and enlarges it to
800x600 with nearest-neighbor sampling. Character names, item names and
initials, HUD text, and menu overlays draw afterward at full resolution.

```
src/main/resources/sprites/
  characters/player/   player_{down,up,left,right}_{0,1}.png   32x32
  characters/enemy/    enemy_{down,up,left,right}_{0,1}.png    32x32
  environment/         church_floor.png                       2x2 tiles, 40x40
                       floor_normal.png, floor_treasure.png    40x40
                       wall_horizontal.png                    40x20
                       wall_vertical.png                      20x40
                       door.png                               20x96
  props/               pedestal.png                           96x96
                       treasure_rug.png                       240x144
                       church_props.png                       4x64x64
  projectiles/         shot.png                               16x16
  effects/             melee_slash.png, melee_swing_{0,1,2}.png 96x96
  ui/                  hud_bar_background.png, hud_bar_fill.png 160x14
```

- `Sprites` is package-private and static: constants for single images,
  extracted church floor/prop sprite-sheet frames, and
  `EnumMap<Facing, BufferedImage[]>` for 2-frame walk cycles.
- `Sprites.player(facing, frame)` / `Sprites.enemy(facing, frame)` wrap frames
  with `Math.floorMod`.
- To add art: place the PNG in the right subfolder and add a `load(...)` entry
  (and a frame array entry if directional/animated). Missing files throw with
  the expected path.
- Sprites are loaded via `getResourceAsStream("/sprites/<name>")`, then fall
  back to the source-resources path.

At zero HP the game pauses on the Game over screen. Click Retry or press Enter or R to start a fresh run in room 1.

## HUD (drawn over the room each frame)

During play, Ctrl+0 (top row or numpad) defeats the current room's enemies
through its usual drop logic, clears enemy shots, and checks for victory.

R starts a fresh dungeon during play or victory through GamePanel.retry().

Fixed coordinates in `GamePanel` (800x600): title (16,26); room label right
aligned at x=784, y=26; controls y=48; room type right aligned y=48 (treasure
only); shot count y=68; health bar at (16,82) using the 160x14 sprite; stats
y=118; highlighted item line y=142.

The top ~150 px of the room is visually covered by HUD text, so keep important
room content below it.

## Conventions and invariants

- Keep the game dependency-free: JDK only (Swing/AWT, `java.awt.image`,
  `javax.imageio`).
- Style: 4-space indent, K&R braces, ~80-column lines, no wildcard imports,
  `final` fields where possible, braces even for one-line `if`s.
- Validate inputs in constructors/setters with `IllegalArgumentException`
  (positive sizes/speeds, non-negative damage, positive multipliers).
- Entities are updated with `deltaSeconds`; never assume a fixed frame rate.
- Enemies are `Gilberto`; `Room` owns per-room `List<Gilberto>`, `List<Shot>`,
  and poison clouds. Remove dead enemies with `removeIf(...)` or iterator
  removal, never while iterating with a for-each.
- `Room` uses iterator removal for shots/clouds; keep that pattern.
- Room layouts are computed from room width/height where practical.
- New room types: add to `RoomType`, handle in `Room` (constructor + background
  + draw), place it in `Dungeon`, and adjust the HUD label.
- New companion: follow the `CompanionCat`/`DroneFamiliar` pattern: owned by
  `PlayerCharacter`, updated from `Room.update`, drawn from `PlayerCharacter.draw`.
- README is player-facing; this file is agent-facing. Keep both current.

## Verification

There is no automated test suite. Minimum check after a change:

```powershell
javac -d out src\main\java\game\*.java
```

For logic/navigation checks, a headless harness works well: construct the
`Dungeon`, set movement/aim, call `update(1/60.0)` in a loop, and assert on room
type, positions, health, or item effects. For visual checks, render a `Room`
(or a whole frame) into a `BufferedImage` and write it with `ImageIO`:

```java
Room room = new Room(800, 600, 5, RoomType.TREASURE, true, true, player);
BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB);
Graphics2D g = image.createGraphics();
room.draw(g);
g.dispose();
ImageIO.write(image, "png", new File("preview.png"));
```

This requires running from the repo root so the sprite source fallback resolves.
The images can then be inspected directly.

## Gotchas

- `Room.background` is cached at construction. Changes to floor/wall/door/
  church-prop/treasure-decor drawing need a new `Room` instance to show up;
  randomized tile and prop choices stay fixed for that room instance.
- Treasure items use `ItemDisplay` positions and are collected on contact.
- Level transitions clear shots and poison clouds but not item effects.
- **Space** triggers a dash; right mouse performs directional melee, and a
  melee kill refills the staff magazine.
- Room rolls once per defeated enemy for a 10% Common item drop at its position.
