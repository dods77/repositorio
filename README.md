# Little Room

A tiny Java 2D game starter inspired by top-down room-based games. It has one
playable character and directional shots. The dungeon is a line of 16 rooms:
you start at the left end and move right through side doors. Every fifth room (5, 10, and 15) is a
treasure room with a collectible item on its pedestal. Items have weighted Portuguese rarity tiers and permanently modify
damage, movement speed, attack speed, or maximum health when collected. Some
items also apply a cosmetic effect or have no gameplay effect.

Normal rooms after the first have 1-5 Gilbertos that chase and damage the player
on contact, plus 1-3 Antonios that approach if the player is out of range and
fire projectiles from random positions.
Both enemies can be defeated with shots. Treasure rooms have no enemies.

Room 16 is the Headmaster's arena. A halo signals an expanding ring of shots.
Gold dots along the top or right wall mark the next bullet curtain. Line up
with the break in the dots to slip through. At half health the rings get
denser and the time between volleys drops from 1.4 to 1.1 seconds. The Headmaster has 3,500 HP and teleports when each curtain launches. A cyan ring marks his landing spot. SQL Injection syringes deal triple shot damage to him. Pantufas and Cabelo can affect him, but need more hits than against regular enemies. Defeat him and click Retry on the congratulations screen to start a fresh run in room 1.

For a compact, AI-oriented map of the architecture, systems, and conventions,
see [`AGENTS.md`](AGENTS.md).

Rooms use a church-inspired stone tile floor with randomized tile details.
The room art shares a two-pixel grid, with full-resolution character and item
labels. Gilberto wears a red hood with amber eyes,
and Antonio wears a purple hood with teal eyes.
Normal rooms also have a changing arrangement of pews, pillars, candle stands,
and flower pots across the room. They are more likely to appear near the top
and bottom borders, but can occasionally appear in the center or along the
outer border. Door approaches stay clear. Props block movement and shots, and
enemies path around them.

At zero HP the game pauses on the Game over screen. Click Retry or press Enter or R to start a fresh run in room 1.

## Requirements

- Java 17 or newer

## Run on Windows (PowerShell)

From the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\main\java\game\*.java
Copy-Item -Recurse -Force src\main\resources\* out
java -cp out game.Main
```

The game art is rendered from PNG sprites in
`src/main/resources/sprites`, grouped by what they are:

- `characters/player`: the player walk frames
- `characters/enemy`: the enemy walk frames
- `environment`: floors, walls, and doors
- `props`: pedestal, treasure rug, and church prop spritesheet
- `projectiles`: shot sprite
- `effects`: melee attack slash sprite
- `ui`: HUD bar sprites

The floor atlas contains four 40x40 tile variants, and the church prop atlas
contains four 64x64 sprites. The build step above copies them into `out` so
they are on the runtime classpath.

## Controls

- **Ctrl+0**: Defeat all enemies in the current room, including the boss.

- **R**: Restart the run from room 1 during play or after victory.

- **WASD**: Move
- **Hold arrow keys**: Shoot in that direction (combine two for diagonal shots)
- **Hold the left mouse button**: Aim at the cursor and shoot continuously
- **Space**: Dash in your movement direction, or facing direction if standing still
- **Right mouse button**: 10x-damage sweeping slash toward the cursor; defeating
  an enemy with it refills the staff magazine

With Capoeira, hold attack for two seconds until the charge bar turns white. Release to surround yourself with a damaging ring.
Each defeated enemy has a 10% chance to drop a Common item. Walk over it to collect it.
Pickups appear at the top for two seconds each. Named keepsakes show the name of the person below the item.
Press **E** to use ready active items. Bolso grants a random item every 15 seconds, Fones emits a shockwave, and Razorblade spends 5 HP on a forward slash. Katana turns held fire into a physical swing. Golden Girl adds a twin who moves and fires with you and shares your health.

Walk into the gap in the left or right wall to move to the next room. Shots do
not carry between rooms. Touch a treasure pedestal's item to collect it.

Some items add melee attacks, root enemies, leave damaging poison clouds, or
grant a companion. The dash has a short cooldown. Right-click swings play three
smaller, symmetric white-and-cyan slash frames quickly in the cursor direction.

## Character attributes

The player starts with 100 HP, moves at 220 units per second, deals 5 damage
per shot, and fires 3 shots per second. The staff has a 64-shot magazine that
recharges at 16 shots per second and overheats for 1 second if emptied by
continuous fire. Keep holding fire to resume shooting after overheat. A melee kill instantly refills the magazine and clears
overheat. HP, speed, damage, and attack speed
(shots per second) are reusable character attributes. Gilberto starts with
100 HP, moves at 165 units per second, and deals 1 contact damage per second.
Antonio has 100 HP, approaches at 90 units per second when the player is more
than 350 units away, and fires 1-damage shots every 1.25 seconds while within
range. He deals no contact damage.

## Structure

- `GameEntity`: shared base for objects updated and drawn by the game.
- `CharacterEntity`: reusable movement base for the player and enemies.
- `PlayerCharacter`: the current playable character.
- `Gilberto`: the chasing enemy found in normal rooms.
- `Antonio`: ranged enemy found in normal rooms after room 1.
- `EnemyShot`: a projectile fired by Antonio that damages the player.
- `Shot`: a projectile with its own movement and drawing behavior.
- `Room`: composites the floor, walls, doors, and pedestal sprites, then draws
  the player, enemy, and active shots.
- `Dungeon`: builds the line of rooms and handles moving between them.
- `RoomType`: identifies normal, treasure, and boss rooms.
- `SchoolItem`: shared item behavior and nested classes for each treasure item.
- `DroneFamiliar`: orbital ranged companion granted by the drone item.
- `CompanionCat`: follows the player and attacks nearby enemies.
- `PoisonCloud`: temporary damaging area left by the poison-trail item.
- `Sprites` and `Facing`: load the PNG sprite set and select the player and
  enemy directional walk frames.
- `GamePanel` and `Main`: Swing window, controls, and game loop.

This keeps characters, projectiles, dungeon layout, and room state separate so
more characters, enemies, and room types can be added without putting their
behavior into the game window.
