# Visual Checklist: NeoForge 1.21.1 Port

## Status

- 2026-11-29 — `placement` checked by the owner — P1 to P3 by real clicks,
  in the requesting player's pack, on the owner's own build (last
  section). The owner's review of the first pass's pairs is still to do.
- 2026-11-28 — First pass run by machine — 15 of the 18 entries, each picture beside its
  Fabric reference; no defect found (last section). The owner's own run, and the three
  `placement` entries, are still to do.
- 2026-11-28 — Draft — written from the Fabric build's client game tests for slice 4 of the port; not yet run in game.

## What This Is

The Fabric build has client game tests. They open a real game window, build
scenes, check them and save screenshots. NeoForge 1.21.1 has nothing to run
them, so they are not ported
([ADR-004](../../adrs/004-neoforge-1211-tests.md), decision 4). This list is
their checks, written for a person.

- **Who runs it:** the owner, in game.
- **When:** in slices 7, 8 and 10 of
  [the build plan](neoforge-1211-build-plan.md). Slices 7 and 10 run the
  whole list. Slice 8 runs the entries marked for it. Each entry has a
  **Runs in** line.
- **Against what:** the Fabric build's screenshots, side by side.

The list has 18 entries, one per scene of the four client scenarios:
`placement` 3, `fire-particles` 4, `art` 8, `wall-corners` 3. The Fabric
tests save 42 screenshots of them. One scene (F3) has none.

Where it comes from: every scene, id, number and screenshot name was read on
2026-11-28 from the test code of release 1.2.0, in
`src/gametest/java/com/dai/mcbraziers/gametest/`: `ClientScenarios`,
`BrazierPlacementClientGameTest`, `FireParticleClientGameTest` and
`BrazierArtClientGameTest`. The copies on this branch were compared with
`main` and are the same. Block and item ids were checked against the port's
`src/main`. No command below has been tried in game.

## Reference Screenshots

The Fabric build makes them
(the project's verification rules, `lore/policies/verification.md`, Rule 1
addendum and Rule 5; that file is kept outside the repository):

1. In the Fabric build's folder (the working folder of `main`), run
   `./gradlew runClientGameTest` for all four scenarios, or
   `./gradlew runClientGameTest -Pscenario=<name>` for one.
2. The screenshots are saved in `build/run/clientGameTest/screenshots/`
   inside that folder.

What to know about the files:

- **Names.** A file is `NNNN_<name>.png`. `<name>` is the name the test gives
  the screenshot, and is what this list quotes. `NNNN` is a count the Fabric
  test library puts in front, starting at `0000` each time the game starts.
  A full run numbers the files `0000` to `0041`. A one-scenario run starts
  again at `0000`. Go by the name after the underscore.
- **The file names in this list are a full run's.** They were read from that
  folder on 2026-11-28, where a full run of release 1.2.0 had left 42 files.
- **Old files stay.** Nothing in the tests or the test library removes them,
  so after runs of different kinds the folder can hold two files with the
  same number.
- **Not in the repository.** The folder is under `build/`, and a clean build
  removes it.
- **`wall-corners` is part of `art`.** An `art` run saves 28 screenshots, the
  nine corner ones included. A `wall-corners` run saves only those nine.
- **Two names mislead.** The `placement` scenario's screenshots are named
  `art-wall-…`. The `slice6-…` screenshots are named after slice 6 of the
  Fabric build's
  [behaviors plan](../behaviors/behaviors-build-plan.md), not slice 6 of this
  port.
- **Sizes.** Most are 1280 × 720, set by the test. The `slice6-…`,
  `crying-tears-…`, `art-copper-items` and `art-bars-items` screenshots take
  the game window's size; the files of 2026-11-28 are 854 × 480.
- **Older copies.** [The art plan](../art/copper-brazier-art.md) names
  `temp/art/screenshots/`. That folder holds copies kept by hand during
  earlier work, some of scenes the tests no longer save. Use a fresh run.

## How to Build a Scene

- **World.** On Fabric each scenario runs in its own new flat world, with the
  day, the weather and mob spawning stopped. Those are the Fabric test
  library's settings. A flat creative world on 1.21.1 with
  `/gamerule doDaylightCycle false`, `/gamerule doWeatherCycle false` and
  `/gamerule doMobSpawning false` is the nearest thing.
- **One world per scenario.** The scenarios reuse coordinates. The `art`
  aging row and the `fire-particles` wall both sit around x 0, and the
  `fire-particles` smoke scene sits on the `placement` floor. Use a new world
  for each scenario, or clear one before building the next.
- **Coordinates are the tests' own.** Every scene stands on a stone floor at
  y 100. Built at the same coordinates, a scene can be viewed from where the
  Fabric screenshot was taken, with the camera line given. Anywhere else
  works too; then find the view by eye.
- **Commands only reach loaded chunks.** Teleport to a scene before building
  it.
- **Cameras.** A camera line such as `/tp @a 0.5 101 6 180 28` is the test's
  own: the position, then the way you face, then how far you look down (a
  minus looks up). The `art` and `wall-corners` cameras hang in the air, so
  use
  `/gamemode spectator` first, as those tests do. Hide the HUD with F1, as
  the tests do, except in the two items entries.
- **Joined braziers.** The tests set each block's state and then ask the game
  to join each brazier to its neighbours. `/setblock` and `/fill` are
  expected to do the same, but that has not been tried (Open points). If a
  piece does not join, break it and place it by hand.
- **States.** Where an entry names a state such as `east_connected`, F3 shows
  it for the block under the crosshair.
- **Grates and fire.** A brazier's item places it with that item's fire. A
  floor brazier is placed open and lit. An empty-hand click opens or closes a
  floor grate. A sneak-click with an empty hand puts a lit brazier out.
  `/brazier extinguish` turns the brazier you look at off or on.
- **Food.** "Beef and salmon" means raw beef first, then raw salmon, each
  right-clicked onto a closed grate. Food cooks and drops off when it is
  done, so look soon after placing it.

## In Every Scene

The `art` test checks two things across block states, not in one scene: the
first for every state of every brazier, the bars and the two campfires, the
second for every brazier state. Tick an entry only if they hold in it too.

- Nothing is drawn as the purple-and-black missing texture, and no part is
  missing.
- A brazier's cage and its bed of embers reach the edge of its block only on
  a side where it joins a neighbour. So two joined braziers meet with no gap
  and no bars between them, and a free side stops short of the block's edge.
  A hanging brazier reaches no edge. A wall brazier's bracket also touches
  the wall behind it.

## Scenario: `placement`

Placing braziers with a real right-click, through the crosshair. The
headless placement tests click a block directly and cannot see which face
the crosshair lands on. World: noon.

Set-up for all three entries: a stone floor, three oak log pillars two
blocks high, each with a lit copper wall brazier on its west face, a fourth
bare pillar, and a copper brazier in hand.

```
/time set noon
/fill 195 100 -5 225 100 7 minecraft:stone
/fill 200 101 0 200 102 0 minecraft:oak_log
/fill 210 101 0 210 102 0 minecraft:oak_log
/fill 220 101 0 220 102 0 minecraft:oak_log
/fill 220 101 4 220 102 4 minecraft:oak_log
/setblock 199 101 0 mcbraziers:copper_brazier[placement=wall,facing=west]
/setblock 209 101 0 mcbraziers:copper_brazier[placement=wall,facing=west]
/setblock 219 101 0 mcbraziers:copper_brazier[placement=wall,facing=west]
/item replace entity @a weapon.mainhand with mcbraziers:copper_brazier
/gamemode creative @a
```

### P1 — Wrap round a pillar's edge, from the brazier's south end

**Build**

- Use the pillar at `200 101 0` and its brazier at `199 101 0`.
- Stand south of the brazier, looking down at its south end:
  `/tp @a 199.5 101 2.5 180 34`. Right-click once.
- Stand south of the pillar, looking at its south face:
  `/tp @a 200.5 101 3.5 180 24`. Right-click once.

**Look at**

- [ ] Before the first click, the crosshair is on the south end of the
  brazier at `199 101 0`.
- [ ] The first click puts a brazier at `199 101 1`, straight on from the
  first: it faces west and is joined to the first on its north side.
- [ ] It has not turned. Its east side is closed (`east_connected=false`),
  and the pillar's south face at `200 101 1` is still empty.
- [ ] Before the second click, the crosshair is on the south face of the log
  at `200 101 0`.
- [ ] The second click puts a brazier at `200 101 1`. It faces south and is
  joined on its west side.
- [ ] The brazier at `199 101 1` is now the outside corner piece: still
  joined on its north side, and now on its east side too
  (`east_connected=true`). The trough runs round the pillar's edge.

**Reference**

- [ ] `art-wall-outside-corner-placed` (full run:
  `0000_art-wall-outside-corner-placed.png`). From straight above:
  `/gamemode spectator @a`, then `/tp @a 199.8 101.8 0.8 0 90`.

**Runs in:** slice 7 (real-click placement) and slice 10.

### P2 — Wrap round a pillar's edge, from the brazier's front

**Build**

- Use the pillar at `210 101 0` and its brazier at `209 101 0`.
- `/gamemode creative @a`. Stand west of the brazier, looking down at the
  south half of its front: `/tp @a 207.5 101 0.75 -90 32.6`. Right-click
  once.
- Stand south of the pillar, looking at its south face:
  `/tp @a 210.5 101 3.5 180 24`. Right-click once.

**Look at**

- [ ] Before the first click, the crosshair is on the front (west face) of
  the brazier at `209 101 0`, on its south half.
- [ ] The first click puts a brazier at `209 101 1`, south of the first, not
  in front of it. It faces west and is joined to the first on its north
  side.
- [ ] It has not turned (`east_connected=false`), and the pillar's south
  face at `210 101 1` is still empty.
- [ ] Before the second click, the crosshair is on the south face of the log
  at `210 101 0`.
- [ ] The second click puts a brazier at `210 101 1`, facing south, joined
  on its west side.
- [ ] The brazier at `209 101 1` is now the outside corner piece, joined on
  its north and east sides.

**Reference**

- [ ] `art-wall-outside-corner-placed-from-front` (full run:
  `0001_art-wall-outside-corner-placed-from-front.png`). From straight
  above: `/gamemode spectator @a`, then `/tp @a 209.8 101.8 0.8 0 90`.

**Runs in:** slice 7 (real-click placement) and slice 10.

### P3 — String a run across a gap

**Build**

- Use the pillar at `220 101 0`, its brazier at `219 101 0`, and the bare
  pillar four blocks south at `220 101 4`.
- `/gamemode creative @a`. Click four times. Each click is on the south half
  of the front of the newest brazier, from the west:
  1. `/tp @a 217.5 101 0.75 -90 32.6`, right-click.
  2. `/tp @a 217.5 101 1.75 -90 32.6`, right-click.
  3. `/tp @a 217.5 101 2.75 -90 32.6`, right-click.
  4. `/tp @a 217.5 101 3.75 -90 32.6`, right-click.

**Look at**

- [ ] Before each click, the crosshair is on the front (west face) of the
  newest brazier: `219 101 0`, then `219 101 1`, `219 101 2`, `219 101 3`.
- [ ] Each click adds one brazier south of the last, ending with braziers at
  `219 101 1`, `219 101 2`, `219 101 3` and `219 101 4`.
- [ ] Each of the four faces west and is joined to the one north of it.
- [ ] None has turned (`east_connected=false` on each). The run goes
  straight across the gap to the far pillar.
- [ ] The three over open space, with no wall behind them, stay where they
  are.

**Reference**

- [ ] `art-wall-string-front` (full run: `0002_art-wall-string-front.png`).
  `/gamemode spectator @a`, then `/tp @a 215.5 101.2 6.5 -138.4 12.4`.
- [ ] `art-wall-string-behind` (full run:
  `0003_art-wall-string-behind.png`). `/tp @a 223.5 101 2.5 90 18.7`. It
  shows the run from behind, between the two pillars.

**Runs in:** slice 7 (real-click placement) and slice 10.

## Scenario: `fire-particles`

What each brazier gives off: flames, smoke, lava sparks and tears. World:
midnight, clear weather. The test sets no game mode and stands the player on
the floor. HUD hidden.

```
/time set midnight
/weather clear
```

### F1 — Wall and hanging braziers of each fire, beside vanilla torches

**Build**

A stone wall facing south. Per fire type: an iron wall brazier with a wall
torch on its right, and above them an iron brazier hanging under a stone
ledge. All eight braziers are lit and carry one raw beef.

```
/fill -7 100 -2 11 100 9 minecraft:stone
/fill -7 101 -2 11 107 -2 minecraft:stone
```

| Column, left to right | Fire | Wall brazier | Torch | Ledge | Hanging brazier |
|---|---|---|---|---|---|
| 1 | `normal` | `-4 103 -1` | `-3 103 -1`, `minecraft:wall_torch[facing=south]` | `-4 106 -1` | `-4 105 -1` |
| 2 | `soul` | `0 103 -1` | `1 103 -1`, `minecraft:soul_wall_torch[facing=south]` | `0 106 -1` | `0 105 -1` |
| 3 | `copper` | `4 103 -1` | `5 103 -1`, a copper wall torch | `4 106 -1` | `4 105 -1` |
| 4 | `amethyst` | `8 103 -1` | none: vanilla has no amethyst torch | `8 106 -1` | `8 105 -1` |

The first column, as commands. For the others, change the x and the fire:

```
/setblock -4 103 -1 mcbraziers:iron_brazier[placement=wall,facing=south,fire=normal,lit=true]
/setblock -3 103 -1 minecraft:wall_torch[facing=south]
/setblock -4 106 -1 minecraft:stone
/setblock -4 105 -1 mcbraziers:iron_hanging_brazier[facing=south,fire=normal,lit=true]
```

Then put one raw beef on each of the eight braziers.

**Look at**

- [ ] Each wall brazier and each hanging brazier gives off small flames of
  one kind only, its own fire's: the ordinary flame in column 1, the soul
  flame in column 2, the green copper flame in column 3, the mod's purple
  flame in column 4.
- [ ] In columns 1 to 3, a brazier's flames look like the flame of the torch
  beside it.
- [ ] The purple flame has the soul flame's shape and flicker, and is purple
  all over.
- [ ] No tall campfire smoke column rises anywhere along this wall.
- [ ] Thin smoke rises over each of the eight braziers. (The test told the
  smoke over the food from the fire's own smoke by its speed; see Checked by
  code, item 5.)

**Reference**

Camera for all four: `/tp @a 2.5 101 8.5 180 0`. The test takes them two
seconds apart (40 ticks).

- [ ] `slice6-wall-and-hanging-1` (full run:
  `0004_slice6-wall-and-hanging-1.png`)
- [ ] `slice6-wall-and-hanging-2` (full run:
  `0005_slice6-wall-and-hanging-2.png`)
- [ ] `slice6-wall-and-hanging-3` (full run:
  `0006_slice6-wall-and-hanging-3.png`)
- [ ] `slice6-wall-and-hanging-4` (full run:
  `0007_slice6-wall-and-hanging-4.png`)

**Runs in:** slice 7 (particles), slice 8 (the copper flame, column 3) and
slice 10.

### F2 — Floor braziers of each fire, beside their campfires

**Build**

Per fire type, an open lit iron floor brazier with its campfire on its
right.

```
/fill 33 100 -4 51 100 9 minecraft:stone
/setblock 36 101 0 mcbraziers:iron_brazier[fire=normal,lit=true,facing=south]
/setblock 37 101 0 minecraft:campfire[lit=true,facing=south]
/setblock 40 101 0 mcbraziers:iron_brazier[fire=soul,lit=true,facing=south]
/setblock 41 101 0 minecraft:soul_campfire[lit=true,facing=south]
/setblock 44 101 0 mcbraziers:iron_brazier[fire=copper,lit=true,facing=south]
/setblock 45 101 0 mcbraziers:copper_campfire[lit=true,facing=south]
/setblock 48 101 0 mcbraziers:iron_brazier[fire=amethyst,lit=true,facing=south]
/setblock 49 101 0 mcbraziers:amethyst_campfire[lit=true,facing=south]
```

**Look at**

- [ ] The normal-fire brazier at `36 101 0` pops lava sparks now and then,
  like the campfire beside it.
- [ ] The vanilla campfire at `37 101 0` pops lava sparks. If it does not,
  the scene is wrong, not the mod.
- [ ] The soul, copper and amethyst fire braziers never pop lava sparks.
  Watch each for a while: a campfire pops on about one in five of its
  animation ticks, and the test ran 200 per block.
- [ ] The Copper Campfire at `45 101 0` never pops lava sparks.
- [ ] The Amethyst Campfire at `49 101 0` never pops lava sparks.

**Reference**

Camera for all four: `/tp @a 42.5 101 6.5 180 10`. Two seconds apart.

- [ ] `slice6-floor-1` (full run: `0008_slice6-floor-1.png`)
- [ ] `slice6-floor-2` (full run: `0009_slice6-floor-2.png`)
- [ ] `slice6-floor-3` (full run: `0010_slice6-floor-3.png`)
- [ ] `slice6-floor-4` (full run: `0011_slice6-floor-4.png`)

**Runs in:** slice 7 (particles) and slice 10.

### F3 — Fire pit smoke

**Build**

Four set-ups in a row, all lit iron floor braziers with normal fire: a lone
open brazier, an open 3 × 2 pit, a lone closed brazier, and a signal fire
(an open brazier on a hay bale).

```
/fill 196 100 -4 224 100 12 minecraft:stone
/setblock 200 101 0 mcbraziers:iron_brazier[lit=true]
/fill 206 101 0 208 101 1 mcbraziers:iron_brazier[lit=true]
/setblock 214 101 0 mcbraziers:iron_brazier[placement=floor_closed,lit=true]
/setblock 220 100 0 minecraft:hay_block
/setblock 220 101 0 mcbraziers:iron_brazier[lit=true,signal_fire=true]
```

Camera: `/tp @a 210.5 101 9 180 0`. Watch for 40 seconds: the test counts
smoke over 800 ticks.

**Look at**

- [ ] The lone open brazier at `200 101 0` sends up smoke columns like a
  campfire's.
- [ ] The six braziers of the pit are joined into one pit.
- [ ] The pit sends up far less than six lone braziers would: about twice
  what the lone one does. The design figure is 1.8 times; the test accepts 1
  to 3 times.
- [ ] The closed brazier at `214 101 0` sends up no tall columns, only light
  wisps just above its grate.
- [ ] The signal fire at `220 101 0` sends up vanilla's tall signal smoke,
  about as often as the lone brazier smokes.

**Reference:** none. The Fabric test counts the smoke and saves no
screenshot of this scene.

**Runs in:** slice 7 (particles) and slice 10.

### F4 — Crying obsidian tears

**Build**

Left to right: crying obsidian bars, an unlit crying obsidian brazier,
obsidian bars, an unlit obsidian brazier. Above them, a lit crying obsidian
brazier with amethyst fire hangs under a stone ledge.

```
/fill 116 100 -4 133 100 8 minecraft:stone
/setblock 120 101 0 mcbraziers:crying_obsidian_bars
/setblock 123 101 0 mcbraziers:crying_obsidian_brazier[lit=false]
/setblock 126 101 0 mcbraziers:obsidian_bars
/setblock 129 101 0 mcbraziers:obsidian_brazier[lit=false]
/setblock 124 105 0 minecraft:stone
/setblock 124 104 0 mcbraziers:crying_obsidian_hanging_brazier[fire=amethyst,lit=true]
```

**Look at**

- [ ] The crying obsidian bars drip vanilla's crying obsidian tears.
- [ ] The unlit crying obsidian brazier drips tears. Being unlit does not
  stop them.
- [ ] The hanging crying obsidian brazier drips tears.
- [ ] The plain obsidian bars never drip.
- [ ] The plain obsidian brazier never drips.
- [ ] Tears form on the crying block itself, never in the stone floor under
  it or in the ledge above it.

**Reference**

Camera for both: `/tp @a 124.5 101 6.5 180 0`. Two seconds apart.

- [ ] `crying-tears-1` (full run: `0012_crying-tears-1.png`)
- [ ] `crying-tears-2` (full run: `0013_crying-tears-2.png`)

**Runs in:** slice 7 (particles) and slice 10.

## Scenario: `art`

How every brazier, the bars, the campfires and the items are drawn. World:
clear weather; the time of day changes from shot to shot. The player is a
spectator with the HUD hidden, except in A7 and A8.

```
/weather clear
/gamemode spectator @a
```

An `art` run also builds and photographs the three `wall-corners` entries,
W1 to W3.

### A1 — Copper aging stages and the fires, on the floor

**Build**

Back row: the four aging stages, open and lit, with normal fire. Front row:
three closed copper braziers with soul, copper and normal fire, a vanilla
campfire, and an open unlit oxidized brazier.

```
/fill -8 100 -3 8 100 9 minecraft:stone
/setblock -6 101 -1 mcbraziers:copper_brazier[lit=true]
/setblock -2 101 -1 mcbraziers:exposed_copper_brazier[lit=true]
/setblock 2 101 -1 mcbraziers:weathered_copper_brazier[lit=true]
/setblock 6 101 -1 mcbraziers:oxidized_copper_brazier[lit=true]
/setblock -6 101 2 mcbraziers:copper_brazier[placement=floor_closed,fire=soul,lit=true]
/setblock -3 101 2 mcbraziers:weathered_copper_brazier[placement=floor_closed,fire=copper,lit=true]
/setblock 0 101 2 mcbraziers:copper_brazier[placement=floor_closed,fire=normal,lit=true]
/setblock 3 101 2 minecraft:campfire
/setblock 6 101 2 mcbraziers:oxidized_copper_brazier[lit=false]
```

Then put beef and salmon on the three closed braziers and on the campfire.

**Look at**

- [ ] On the closed brazier at `0 101 2`, the beef and the salmon lie flat
  on the grate: two items, no more.
- [ ] They rest just above the grate, not sunk into it and not floating
  high.
- [ ] Beside the campfire at `3 101 2`: the food is the same size and turned
  the same way, but sits up on the grate and closer to the middle.
- [ ] Back row, left to right: copper, exposed, weathered, oxidized. All
  four are open and burn the ordinary flame.
- [ ] Front row, left to right: the soul flame under a closed grate, the
  green copper flame in a weathered brazier under a closed grate, the
  ordinary flame under a closed grate, the campfire, and an oxidized brazier
  with no flame.

**Reference**

- [ ] `art-copper-day` (full run: `0014_art-copper-day.png`).
  `/time set noon`, `/tp @a 0.5 101 6 180 28`.
- [ ] `art-copper-night` (full run: `0015_art-copper-night.png`).
  `/time set midnight`, same place.
- [ ] `art-copper-grate-close-up` (full run:
  `0016_art-copper-grate-close-up.png`). Still midnight.
  `/tp @a 0.5 101.4 4.4 180 33`.

**Runs in:** slice 7 (models, tints, food on the floor grate) and slice 10.

### A2 — Fire pit

**Build**

A closed 3 × 2 pit of copper braziers with normal fire, and beside it an
open L of four exposed copper braziers with soul fire.

```
/fill 22 100 -3 38 100 9 minecraft:stone
/fill 26 101 0 28 101 1 mcbraziers:copper_brazier[placement=floor_closed,fire=normal,lit=true]
/fill 32 101 0 33 101 0 mcbraziers:exposed_copper_brazier[fire=soul,lit=true]
/fill 33 101 1 33 101 2 mcbraziers:exposed_copper_brazier[fire=soul,lit=true]
```

**Look at**

- [ ] The six braziers at x 26 to 28 are one pit: bars round the outside
  only, closed grates over all of it, and the bed of embers running through.
- [ ] The four exposed braziers are one L-shaped pit: joined along the L,
  with bars on every outer side, open on top, burning the soul flame.
- [ ] Where two braziers meet there is no gap and no bar between them.

**Reference**

- [ ] `art-copper-fire-pit` (full run: `0017_art-copper-fire-pit.png`).
  `/time set noon`, `/tp @a 30 103 5.5 180 32`.

**Runs in:** slice 7 (models) and slice 10.

### A3 — Copper wall and hanging braziers, and the wall mount

**Build**

A stone wall facing south, with a beam above and in front of it. On the
wall: a single copper brazier with food, a joined pair with copper fire, and
a joined run of three weathered ones with soul fire. Under the beam: two
copper braziers hanging from copper chains, the second with copper fire and
food, and an oxidized one with soul fire hanging straight from the beam.

```
/fill -40 100 -3 -20 100 9 minecraft:stone
/fill -40 101 -2 -20 108 -2 minecraft:stone
/fill -40 107 1 -20 107 1 minecraft:stone
/setblock -36 103 -1 mcbraziers:copper_brazier[placement=wall,facing=south,fire=normal,lit=true]
/fill -33 103 -1 -32 103 -1 mcbraziers:copper_brazier[placement=wall,facing=south,fire=copper,lit=true]
/fill -28 103 -1 -26 103 -1 mcbraziers:weathered_copper_brazier[placement=wall,facing=south,fire=soul,lit=true]
/setblock -36 106 1 minecraft:chain
/setblock -36 105 1 mcbraziers:copper_hanging_brazier[fire=normal,lit=true]
/setblock -31 106 1 minecraft:chain
/setblock -31 105 1 mcbraziers:copper_hanging_brazier[fire=copper,lit=true]
/setblock -26 106 1 mcbraziers:oxidized_copper_hanging_brazier[fire=soul,lit=true]
```

On Fabric the two chains are plain copper chains. `minecraft:chain` stands
in for them here, because 1.21.1 has no copper chain (Differences to expect;
Open points, 2).

Then put beef and salmon on the single wall brazier at `-36 103 -1` and on
the hanging brazier at `-31 105 1`.

**Look at**

- [ ] On the wall brazier at `-36 103 -1`, the beef and the salmon lie flat
  on the grate, in the middle of the basket and not pushed toward the wall.
- [ ] On the hanging brazier at `-31 105 1`, the beef and the salmon lie
  flat on the grate, in the middle of the basket.
- [ ] On both, the food is drawn smaller than on a campfire: two thirds of
  the size.
- [ ] The two copper-fire braziers at x -33 and -32 are one trough. The
  three weathered ones at x -28 to -26 are one trough. The single one at
  x -36 is closed at both ends.
- [ ] The two braziers under chains hang one block lower than the oxidized
  one, which hangs straight from the beam with no chain block above it.
- [ ] Flames: ordinary on the single wall brazier and the first hanging one,
  green on the pair and the second hanging one, soul on the run of three and
  the oxidized one.
- [ ] The wall mount: a bracket of a plate on the wall, an arm and a brace
  holds the basket in the middle of the block, off the wall.

**Reference**

- [ ] `art-copper-wall-and-hanging` (full run:
  `0018_art-copper-wall-and-hanging.png`). `/time set noon`,
  `/tp @a -30 101.5 7 180 -8`.
- [ ] `art-copper-wall-and-hanging-night` (full run:
  `0019_art-copper-wall-and-hanging-night.png`). `/time set midnight`, same
  place.
- [ ] `art-copper-wall-close-up` (full run:
  `0020_art-copper-wall-close-up.png`). Still midnight.
  `/tp @a -35.5 102.4 2.2 180 12`.
- [ ] `art-wall-mount-side` (full run: `0025_art-wall-mount-side.png`). The
  single wall brazier, along the wall from the side. `/time set noon`,
  `/tp @a -37.8 101.78 -0.5 -90 0`.
- [ ] `art-wall-mount-side-low` (full run:
  `0026_art-wall-mount-side-low.png`). `/tp @a -37.6 101.55 0.6 -122 -10`.
- [ ] `art-wall-mount-below` (full run: `0027_art-wall-mount-below.png`).
  `/tp @a -35.5 100.6 1.4 180 -30`.

**Runs in:** slice 7 (models, tints, food on the wall and hanging grates),
slice 8 (the copper flame on the pair and on the second hanging brazier; the
chain's colour on the three hanging copper braziers) and slice 10.

### A4 — Every tier in every placement

**Build**

A stone wall facing south with a beam, as in A3. Seven columns, four blocks
apart: a floor brazier in front, a wall brazier on the wall, and a brazier
hanging from a chain under the beam. All lit.

```
/fill 48 100 -3 79 100 12 minecraft:stone
/fill 48 101 -2 79 108 -2 minecraft:stone
/fill 48 107 1 79 107 1 minecraft:stone
```

| x | Brazier | Fire | Floor grate | Chain on Fabric |
|---|---|---|---|---|
| 52 | `copper` | `normal` | open | plain copper chain |
| 56 | `iron` | `soul` | closed | iron chain |
| 60 | `diamond` | `copper` | open | iron chain |
| 64 | `obsidian` | `normal` | closed | iron chain |
| 68 | `crying_obsidian` | `amethyst` | open | iron chain |
| 72 | `prismarine` | `soul` | closed | iron chain |
| 76 | `netherite` | `copper` | open | iron chain |

The first column, as commands. For the others, change the x, the name and
the fire, and use `placement=floor_closed` where the grate is closed:

```
/setblock 52 101 3 mcbraziers:copper_brazier[placement=floor,fire=normal,lit=true]
/setblock 52 103 -1 mcbraziers:copper_brazier[placement=wall,facing=south,fire=normal,lit=true]
/setblock 52 106 1 minecraft:chain
/setblock 52 105 1 mcbraziers:copper_hanging_brazier[fire=normal,lit=true]
```

On Fabric the copper column hangs from a plain copper chain and the other
six from the iron chain. `minecraft:chain` is 1.21.1's name for the iron
chain, and stands in for the copper one here (Differences to expect; Open
points, 2).

**Look at**

- [ ] Seven columns, left to right: copper, iron, diamond, obsidian, crying
  obsidian, prismarine, netherite. Each has its floor, wall and hanging
  brazier, drawn whole in its own tier's look.
- [ ] Flames by column: ordinary, soul, green copper, ordinary, purple
  amethyst, soul, green copper.
- [ ] Floor grates by column: open, closed, open, closed, open, closed,
  open.
- [ ] The crying obsidian braziers (x 68) show purple stains in all three
  placements. The plain obsidian ones beside them (x 64) show none.
- [ ] On the crying obsidian floor brazier, the four slats of each side show
  four different stains.
- [ ] The stains do not move.
- [ ] The netherite wall brazier at `76 103 -1` shows its bracket from the
  side, as in the reference.

**Reference**

- [ ] `art-tiers` (full run: `0021_art-tiers.png`). `/time set noon`,
  `/tp @a 64.5 100.9 13 180 0`.
- [ ] `art-tiers-night` (full run: `0022_art-tiers-night.png`).
  `/time set midnight`, same place.
- [ ] `art-crying-close-up` (full run: `0023_art-crying-close-up.png`). The
  crying obsidian floor brazier, with its wall and hanging ones behind.
  `/time set noon`, `/tp @a 68.5 101.9 6.2 180 22`.
- [ ] `art-wall-mount-netherite` (full run:
  `0028_art-wall-mount-netherite.png`). The netherite wall brazier from the
  side. Noon. `/tp @a 78.6 101.55 0.6 122 -10`.

**Runs in:** slice 7 (models, tints), slice 8 (the copper flame on the
diamond and netherite wall and hanging braziers; the chain's colour on the
hanging copper brazier) and slice 10.

### A5 — Bars

**Build**

Seven panes, each three wide and three high, four blocks apart. On Fabric,
left to right: vanilla's iron bars, vanilla's plain copper bars, then the
mod's diamond, obsidian, crying obsidian, prismarine and netherite bars.

```
/fill 78 100 -3 110 100 12 minecraft:stone
/fill 81 101 0 83 103 0 minecraft:iron_bars
/fill 89 101 0 91 103 0 mcbraziers:diamond_bars
/fill 93 101 0 95 103 0 mcbraziers:obsidian_bars
/fill 97 101 0 99 103 0 mcbraziers:crying_obsidian_bars
/fill 101 101 0 103 103 0 mcbraziers:prismarine_bars
/fill 105 101 0 107 103 0 mcbraziers:netherite_bars
```

The copper bars pane stands at x 85 to 87 on Fabric. 1.21.1 has no copper
bars of its own (Differences to expect).

**Look at**

- [ ] Each of the mod's five panes is one flat pane, its nine blocks joined,
  drawn whole in its own look.
- [ ] The crying obsidian bars show purple stains. The plain obsidian bars
  show none.
- [ ] One crying bars block shows one version of the stains all over.
  Different blocks of the pane show different versions.
- [ ] The stains do not move.

**Reference**

- [ ] `art-bars` (full run: `0040_art-bars.png`). `/time set noon`,
  `/tp @a 94.5 100.6 12 180 -4`.
- [ ] `art-crying-bars-close-up` (full run:
  `0024_art-crying-bars-close-up.png`). Noon.
  `/tp @a 98.5 101.6 3.6 180 -8`.

**Runs in:** slice 7 (bars models) and slice 10.

### A6 — Copper and amethyst fire beside soul fire

**Build**

Left to right: a soul campfire, the Copper Campfire, an open copper brazier
with copper fire, the Amethyst Campfire, an open copper brazier with
amethyst fire.

```
/fill 9 100 -3 20 100 9 minecraft:stone
/setblock 10 101 2 minecraft:soul_campfire
/setblock 12 101 2 mcbraziers:copper_campfire
/setblock 14 101 2 mcbraziers:copper_brazier[fire=copper,lit=true]
/setblock 16 101 2 mcbraziers:amethyst_campfire
/setblock 18 101 2 mcbraziers:copper_brazier[fire=amethyst,lit=true]
```

**Look at**

- [ ] The Copper Campfire's flame is the soul campfire's flame in green: the
  same shape and the same movement.
- [ ] The copper-fire brazier beside it burns the same green flame.
- [ ] The Amethyst Campfire's flame has the soul flame's shape and movement
  and is purple all over.
- [ ] The amethyst-fire brazier beside it burns the same purple flame.

The soul campfire at the left is vanilla's, there to compare with.

**Reference**

- [ ] `art-copper-and-amethyst-fire` (full run:
  `0038_art-copper-and-amethyst-fire.png`). `/time set midnight`,
  `/tp @a 14.5 100.6 6.5 180 12`.

**Runs in:** slice 7 (tints, the flame recoloured at load) and slice 10.

### A7 — Brazier items in the hotbar and in hand

**Build**

Creative mode, HUD shown, by day, standing at A6's camera spot. Fill the
hotbar and select the first slot:

```
/time set noon
/gamemode creative @a
/item replace entity @a hotbar.0 with mcbraziers:copper_brazier
/item replace entity @a hotbar.1 with mcbraziers:soul_copper_brazier
/item replace entity @a hotbar.2 with mcbraziers:copper_fire_copper_brazier
/item replace entity @a hotbar.3 with mcbraziers:exposed_copper_brazier
/item replace entity @a hotbar.4 with mcbraziers:weathered_soul_copper_brazier
/item replace entity @a hotbar.5 with mcbraziers:oxidized_copper_fire_copper_brazier
/item replace entity @a hotbar.6 with mcbraziers:waxed_weathered_copper_brazier
/item replace entity @a hotbar.7 with mcbraziers:crying_amethyst_fire_obsidian_brazier
/item replace entity @a hotbar.8 with mcbraziers:amethyst_campfire
```

**Look at**

- [ ] Each of the nine slots shows its item drawn whole: eight braziers and
  a campfire.
- [ ] The icons differ as the items do, in aging stage and in fire, as in
  the reference.
- [ ] The first item, the copper brazier, is drawn in the hand.

**Reference**

- [ ] `art-copper-items` (full run: `0039_art-copper-items.png`). The
  reference also shows a recipe toast and a chat line from the test run;
  ignore them.

**Runs in:** slice 7 (item models, item tints) and slice 10.

### A8 — Bars items in the hotbar and in hand

**Build**

Creative mode, HUD shown, by day, standing at A5's `art-bars` camera spot.
Fill the first seven hotbar slots and select the first:

```
/gamemode creative @a
/item replace entity @a hotbar.0 with mcbraziers:diamond_bars
/item replace entity @a hotbar.1 with mcbraziers:obsidian_bars
/item replace entity @a hotbar.2 with mcbraziers:crying_obsidian_bars
/item replace entity @a hotbar.3 with mcbraziers:prismarine_bars
/item replace entity @a hotbar.4 with mcbraziers:netherite_bars
/item replace entity @a hotbar.5 with minecraft:iron_bars
/item replace entity @a hotbar.6 with minecraft:copper_bars
```

The last command fails on 1.21.1 unless another mod adds copper bars
(Differences to expect). Slots 7 and 8 keep A7's last two items, as they do
in the reference.

**Look at**

- [ ] Each of the mod's five bars items is drawn whole in its own look, as
  in the reference.
- [ ] The first item, the diamond bars, is drawn in the hand.

**Reference**

- [ ] `art-bars-items` (full run: `0041_art-bars-items.png`). The reference
  also shows a recipe toast and chat lines from the test run; ignore them.

**Runs in:** slice 7 (item models) and slice 10.

## Scenario: `wall-corners`

Wall runs turning corners: inside a room, and round a pillar. It is the one
scenario that is a part of another: an `art` run saves these nine
screenshots too. World: clear weather, spectator, HUD hidden; noon, and
midnight for the last shot.

Set-up for all three entries: two rooms, each with a north wall and one side
wall, and a pillar in the first room.

```
/weather clear
/gamemode spectator @a
/fill -63 100 -3 -42 100 9 minecraft:stone
/fill -63 101 -2 -52 106 -2 minecraft:stone
/fill -52 101 -2 -52 106 4 minecraft:stone
/fill -49 101 -2 -42 106 -2 minecraft:stone
/fill -49 101 -2 -49 106 4 minecraft:stone
/fill -58 101 5 -58 106 5 minecraft:stone
```

Run on its own, the test also puts a vanilla campfire with beef and salmon
at `3 101 2`. The code compares food positions with it. It is in none of
these screenshots.

### W1 — Iron inside corner

**Build**

Lit iron wall braziers with normal fire: a run of four along the north wall,
the corner piece, and a run of three down the east wall.

```
/fill -57 103 -1 -54 103 -1 mcbraziers:iron_brazier[placement=wall,facing=south,lit=true]
/setblock -53 103 -1 mcbraziers:iron_brazier[placement=wall,facing=south,lit=true]
/fill -53 103 0 -53 103 2 mcbraziers:iron_brazier[placement=wall,facing=west,lit=true]
```

Then put beef and salmon on the corner piece at `-53 103 -1`.

**Look at**

- [ ] The two runs and the corner piece are one trough turning the corner.
- [ ] The corner piece is joined to the brazier west of it and to the one
  south of it, and is closed toward the east wall (`west_connected=true`,
  `south_connected=true`, `east_connected=false`).
- [ ] The corner piece's bracket is on the north wall.
- [ ] The beef and the salmon lie flat on the corner piece's grate, placed
  as on a straight wall brazier (A3).

**Reference**

- [ ] `art-wall-corner` (full run: `0029_art-wall-corner.png`). From the
  room. `/time set noon`, `/tp @a -55.5 104.2 3.5 -143 13`.
- [ ] `art-wall-corner-close-up` (full run:
  `0030_art-wall-corner-close-up.png`). `/tp @a -54.5 102.9 1 -127 16`.
- [ ] `art-wall-corner-above` (full run: `0031_art-wall-corner-above.png`).
  `/tp @a -52.5 105.6 1.3 180 50`.
- [ ] `art-wall-corner-night` (full run: `0037_art-wall-corner-night.png`).
  The last shot of the scenario. `/time set midnight`,
  `/tp @a -55.5 104.2 3.5 -143 13`.

**Runs in:** slice 7 (models, food on the corner's grate) and slice 10.

### W2 — Copper inside corner, bracketed to the other wall

**Build**

Lit copper wall braziers with soul fire: a run of four along the north wall,
the corner piece facing east, and a run of three down the west wall.

```
/fill -47 103 -1 -44 103 -1 mcbraziers:copper_brazier[placement=wall,facing=south,fire=soul,lit=true]
/setblock -48 103 -1 mcbraziers:copper_brazier[placement=wall,facing=east,fire=soul,lit=true]
/fill -48 103 0 -48 103 2 mcbraziers:copper_brazier[placement=wall,facing=east,fire=soul,lit=true]
```

**Look at**

- [ ] The two runs and the corner piece are one trough turning the corner.
- [ ] The corner piece's bracket is on the west wall, not the north wall as
  in W1.
- [ ] The room side of the turn matches the reference, close and from above.

**Reference**

- [ ] `art-wall-corner-copper` (full run: `0032_art-wall-corner-copper.png`).
  Noon. `/tp @a -44.5 104.2 3.5 143 13`.
- [ ] `art-wall-corner-copper-turn` (full run:
  `0033_art-wall-corner-copper-turn.png`). The room side of the turn.
  `/tp @a -46.2 103.54 0.8 135 45`.

**Runs in:** slice 7 (models) and slice 10.

### W3 — The trough round a pillar's outside corners

**Build**

Lit iron wall braziers with normal fire on three faces of the pillar (x -58,
z 5), and an outside corner piece beside each of its two southern edges.
Place them in this order, which is the test's:

```
/setblock -58 103 6 mcbraziers:iron_brazier[placement=wall,facing=south,lit=true]
/setblock -57 103 5 mcbraziers:iron_brazier[placement=wall,facing=east,lit=true]
/setblock -59 103 5 mcbraziers:iron_brazier[placement=wall,facing=west,lit=true]
/setblock -57 103 6 mcbraziers:iron_brazier[placement=wall,facing=south,lit=true]
/setblock -59 103 6 mcbraziers:iron_brazier[placement=wall,facing=south,lit=true]
```

**Look at**

- [ ] The trough runs round three faces of the pillar in one piece: the west
  face, the south face and the east face.
- [ ] The brazier on the south face at `-58 103 6` is joined on both sides
  (`east_connected=true`, `west_connected=true`).
- [ ] Each outside corner piece, at `-57 103 6` and at `-59 103 6`, is
  joined to the south-face brazier beside it and to the brazier north of it
  (`north_connected=true`).
- [ ] The braziers on the east and west faces, at `-57 103 5` and
  `-59 103 5`, are joined back to their corner pieces
  (`south_connected=true`).
- [ ] The outside corner pieces have no bracket.

**Reference**

- [ ] `art-wall-outside-corner` (full run:
  `0034_art-wall-outside-corner.png`). Noon. `/tp @a -54.5 104 8.5 135 6`.
- [ ] `art-wall-outside-corner-above` (full run:
  `0035_art-wall-outside-corner-above.png`). From straight above.
  `/tp @a -57.5 103.8 6 0 90`.
- [ ] `art-wall-outside-corner-front` (full run:
  `0036_art-wall-outside-corner-front.png`). The south-east corner at basket
  height. `/tp @a -55.3 101.95 7.7 135 3`.

**Runs in:** slice 7 (models) and slice 10.

## Checked by code on Fabric, not visible by eye

These are the tests' assertions that a person cannot settle by looking. Each
says what was measured and the value expected. How the port covers them is
not decided here.

Particle checks read a log of every particle the client is asked to spawn:
its type, the block it spawns in, and its upward speed. Type names are the
game's, as the test writes them.

**From `placement`**

1. **Block states after each click.** Read from the server, not from the
   picture. P1 and P2: the new brazier is a wall brazier with `facing=west`
   and `north_connected=true`; its `east_connected` is `false` after the
   first click and `true` after the second; the pillar's south face is air
   after the first click; the brazier placed there has `facing=south` and
   `west_connected=true`. P3: each of the four new braziers is a wall
   brazier with `facing=west`, `north_connected=true` and
   `east_connected=false`. Before each click, the block and face the game
   reports under the crosshair.

**From `fire-particles`**

2. **Flame types on wall and hanging braziers (F1).** The block's own
   animation tick is run 200 times with a fixed random seed, 42. Of the five
   flame types (`FLAME`, `SMALL_FLAME`, `SOUL_FIRE_FLAME`,
   `COPPER_FIRE_FLAME`, and the mod's `amethyst_fire_flame`) each brazier
   must spawn exactly one: `FLAME` for normal fire, `SOUL_FIRE_FLAME` for
   soul, `COPPER_FIRE_FLAME` for copper, `amethyst_fire_flame` for amethyst.
   Checked on all eight braziers.
3. **The amethyst flame particle's picture (F1).** Compared with vanilla's
   soul flame particle: the same number of frames, the same width and
   height, both animated or both still, the same transparency in every
   pixel, at least one visible pixel, and every visible pixel's hue between
   250 and 300 degrees. The particle's own tint must be exactly 1, 1, 1,
   which is no tint.
4. **No campfire smoke at the wall (F1).** Over 100 ticks, not one
   `CAMPFIRE_COSY_SMOKE` or `CAMPFIRE_SIGNAL_SMOKE` particle spawns at any
   x from -19 to 19.
5. **Smoke over the food (F1).** In the same 100 ticks, each of the eight
   braziers spawns at least one `SMOKE` particle inside its own block with
   an upward speed of exactly 0.0005, the speed vanilla gives the smoke over
   cooking food.
6. **Lava pops (F2).** 200 animation ticks per block, seed 42, looking for
   `LAVA` particles. The normal-fire floor brazier: at least one. The soul,
   copper and amethyst floor braziers: none. The Copper Campfire: none. The
   Amethyst Campfire: none. The vanilla campfire: at least one, which shows
   the check itself works.
7. **Fire pit smoke counts (F3).** Over 800 ticks, counting particles by the
   block column they spawn in:
   - the lone open brazier: between 100 and 400 `CAMPFIRE_COSY_SMOKE`. About
     220 is expected, from the test's note that a campfire has a 0.11 chance
     each tick of 2 or 3 columns;
   - the 3 × 2 pit: between 1.0 and 3.0 times the lone brazier's count.
     About 1.8 is expected, against 6 if the pit did not share its smoke;
   - the closed brazier: no `CAMPFIRE_COSY_SMOKE`, and at least one `SMOKE`;
   - the signal fire: at least half as many `CAMPFIRE_SIGNAL_SMOKE` as the
     lone brazier's count.
8. **Tears (F4).** 200 animation ticks per block, seed 42. The crying bars,
   the unlit crying brazier and the hanging crying brazier each spawn at
   least one `DRIPPING_OBSIDIAN_TEAR`. No tear spawns inside another block
   that is not air. The plain obsidian bars and brazier spawn none.

**From `art`**

9. **Every state has its art.** For every block state of the 28 brazier
   blocks, the 5 bars and the 2 campfires: the model is not the game's
   missing model, and no face uses the missing texture. Of the brazier
   states, waterlogged and signal-fire ones are skipped, and off the wall
   only `facing=north` is checked.
10. **Edges, to a ten-thousandth of a block.** For the same brazier states.
    A model face reaches a side when one of its corners is within 0.0001 of
    that edge of the block. The cage's faces and the ember bed's faces are
    taken separately; flame faces are left out. Each set must reach exactly
    the joined sides: any of the four on the floor; on a wall the two sides
    along the wall, the front (an inside corner) and the back (an outside
    corner); none on a hanging brazier. Two allowances on a wall: the cage
    touching the back edge counts only on an outside corner piece, joined on
    its back and not on its front; and a piece joined on both front and back
    is an inside corner, with nothing expected behind it.
11. **Flame textures and tints (seen in A1, A3, A4 and A6).** Read from the
    model's flame faces and the tint the game works out for the block:
    - the lit Copper Campfire: `minecraft:block/soul_campfire_fire`, tinted
      `0xFFBFFF73`, copper fire's green;
    - the lit Amethyst Campfire:
      `mcbraziers:block/amethyst_campfire_fire`, no tint;
    - a lit iron brazier on the floor, on a wall and hanging, with each
      fire. Copper: the soul campfire texture tinted `0xFFBFFF73`. Amethyst:
      the amethyst texture, no tint. Soul: the soul campfire texture, no
      tint. Normal: `minecraft:block/campfire_fire`, no tint;
    - each of those states draws at least one flame face, and every flame
      face carries tint index 0.
12. **The amethyst campfire flame is a recolour (A6).** The Amethyst
    Campfire's flame texture is `mcbraziers:block/amethyst_campfire_fire`,
    and it passes the pixel check of item 3 against the soul campfire's
    flame texture.
13. **Crying stains (A4, A5).** Over 32 seeds, which stand for 32 block
    positions:
    - in each placement the crying brazier draws both
      `mcbraziers:block/crying_obsidian_brazier` and
      `mcbraziers:block/crying_obsidian_brazier_tears`, and the plain
      obsidian brazier draws no texture with `crying` in its name;
    - on the floor crying brazier, for every seed, the 4 slats of each of
      the four sides show 4 different strips of the tears texture, each
      strip 2 pixels wide;
    - the 32 seeds give at least 2 different arrangements of slats;
    - a crying bars block joined east and west draws exactly one texture for
      a seed, and the seeds give at least 2 different textures;
    - no crying texture is animated.
14. **Food positions (A1, A3, W1).** Measured on the pose each food item is
    drawn with, to 0.0001. Exactly 2 items are drawn on the brazier and 2 on
    the campfire at `3 101 2`. Each item must sit where its layout puts it.
    The layouts, in blocks, as centre x, height, centre z, spacing, scale:

    | Where | Centre x | Height | Centre z | Spacing | Scale |
    |---|---|---|---|---|---|
    | Vanilla campfire | 0.5 | 7.1875/16 = 0.44921875 | 0.5 | 5/16 = 0.3125 | 0.375 |
    | Floor grate | 0.5 | 13.1875/16 = 0.82421875 | 0.5 | 3/16 = 0.1875 | 0.375 |
    | Wall grate | 0.5 | 13.1875/16 = 0.82421875 | 0.5 | 2/16 = 0.125 | 0.25 |
    | Hanging grate | 0.5 | 12.1875/16 = 0.76171875 | 0.5 | 2/16 = 0.125 | 0.25 |

    Checked on four grates: the floor brazier at `0 101 2` (layout turned to
    face north), the wall brazier at `-36 103 -1` (south), the hanging
    brazier at `-31 105 1` (north), and the iron inside corner at
    `-53 103 -1` (the wall layout, south).
15. **Corner states (W1, W3).** Read from the block states: the iron corner
    piece at `-53 103 -1` has `south_connected=true`, `west_connected=true`
    and `east_connected=false`. The brazier at `-58 103 6` has
    `east_connected=true` and `west_connected=true`. The outside corner
    piece at `-57 103 6` has `north_connected=true` and
    `west_connected=true`; the one at `-59 103 6` has `north_connected=true`
    and `east_connected=true`. The braziers at `-57 103 5` and `-59 103 5`
    have `south_connected=true`.

## Differences to expect on 1.21.1

The differences belong to the PRD's table,
[Differences forced by 1.21.1](../../prds/mcbraziers-neoforge-1.21.1.md#differences-forced-by-1211),
and [ADR-008](../../adrs/008-neoforge-1211-copper-content.md) decides each
row. This section only says which entries they touch. The PRD expects no
other difference.

- **F1** — The copper flame particle (column 3). Until slice 8 a copper-fire
  wall or hanging brazier gives off the soul flame. From slice 8 it gives
  off the mod's own green flame. The reference shows vanilla's copper flame.
  1.21.1 also has no copper wall torch, so column 3 has no torch to compare
  with unless another mod adds one.
- **A3** — The same copper flame particle, on the copper-fire pair on the
  wall and on the second hanging brazier. The Fabric scene's copper chains
  do not exist on 1.21.1: hang the braziers from vanilla's chain. Until
  slice 8 a chain holds a hanging brazier only if it is in the `c:chains`
  tag; from slice 8 one in `minecraft:chains` holds it too. The chain drawn
  on a hanging copper brazier is vanilla's chain texture recoloured, from
  slice 8.
- **A4** — As A3 for the copper column's chain and hanging brazier. The
  copper flame particle shows on the diamond and netherite wall and hanging
  braziers, which burn copper fire.
- **A5** — The copper bars pane exists only where another mod adds copper
  bars under vanilla's ids.
- **A8** — The same for the `minecraft:copper_bars` item in hotbar slot 6.
- **Checked by code, item 2** — `COPPER_FIRE_FLAME` is not in 1.21.1, so the
  expected flame for copper fire cannot be the one the Fabric test names.

The references were taken on Minecraft 26.3. Compare the mod's blocks, items
and particles, not vanilla's own look.

## Open points

1. **The commands have not been tried.** Whether `/setblock` and `/fill`
   leave runs, pits and corners joined as the tests' own set-up did is
   expected, not shown. The same goes for every camera line on 1.21.1.
2. **Scenery 1.21.1 lacks.** The Fabric scenes use a copper wall torch (F1),
   copper chains (A3, A4), a copper bars pane (A5) and the copper bars item
   (A8). This draft says to leave them out or use vanilla's chain. That is a
   reading, not a decision.
3. **Items on the ground and in the inventory.** Slice 7 asks for items "in
   the inventory, in hand and on the ground". The Fabric tests show items
   only in the hotbar, with the first in hand: nine of the mod's items in A7
   and five in A8, of its 63. There is no Fabric scene or reference for an
   item on the ground, for the inventory screen, or for the other items.
4. **The chain's colour at each aging stage.** Slice 8 asks for it. The
   Fabric scenes hang copper braziers at two stages only: plain (A3 twice,
   A4 once) and oxidized (A3 once). There is no scene or reference for the
   exposed, weathered or waxed ones.
5. **The chain on a hanging copper brazier between slices 7 and 8.** The
   plan does not say what it shows before slice 8 recolours it, so A3 and A4
   cannot be judged for the chain's colour in slice 7.
6. **Which entries slice 8 re-runs.** The Runs in lines for slice 8 are this
   draft's reading of the slice's one checklist line: the entries with a
   copper-fire wall or hanging brazier, or a hanging copper brazier.
7. **F3 has no reference.** The Fabric test only counts. By eye the smoke
   can be judged roughly at best.
8. **Smoke over food (F1).** By eye it cannot be told from the fire's own
   smoke.
9. **Where the references are kept.** They sit under `build/` in the Fabric
   build's folder, outside the repository, and a clean build removes them.
   Whether to keep a copy, and where, is not decided.
10. **File numbers.** A full run's numbers follow the order the three tests
    run in: placement, fire particles, art. That order was seen in one run
    and matches the order the Fabric build lists them in. A change there
    would renumber the files; the names would stay.
11. **Copper aging while a scene stands.** The scenes use unwaxed copper
    braziers. A full Fabric run is over in about three minutes (verification
    rules, Rule 5). Whether one could age during a slower hand run was not
    looked into.

## First pass, 2026-11-28

Added 2026-11-28, in slice 10, on the owner's decision. A first pass made
by machine, so that the owner's own pass can be a review of pictures. It is
not the acceptance: that stays the owner's.

### How it was made

- Two empty worlds on the development server, one for `fire-particles` and
  one for `art` with `wall-corners`, each built from this list's own
  commands. Where an entry gives one column of a table as commands, the
  others were written out from its table. Food was put on with
  `/data merge block`, with a long cooking time so that it stays raw.
- A row of command blocks moved a spectator through the camera lines, set
  the time of day each asks for, and for A7 and A8 switched to creative and
  filled the hotbar. A picture of the game window was taken a few seconds
  into each view. Each picture carries its entry and screenshot name on
  screen, and a chat line, which the references do not have.
- The game was the development client with only the mod, on the port
  branch at the commit that prepared the release.
- Each picture was put under its Fabric reference, from the 42 files of the
  full run of release 1.2.0. All 28 pairs of `art` and `wall-corners` were
  looked at, and for A7 and A8 the two hotbars were also compared enlarged.
  Of the `fire-particles` pictures, which are taken two seconds apart from
  one camera per entry, one of each entry was looked at; the four of F1
  were also counted for flame colours.
- The pairs are on the owner's machine, not in the repository:
  `temp/checklist-first-pass/`, one file per screenshot, named by entry and
  screenshot name, reference on top.

### What it found

No defect. 38 of the 42 references have a pair, and F3, which has no
reference, has two pictures. The other four references are the three
`placement` entries', which need real clicks.

| Entry | Pictures | Result |
|---|---|---|
| F1 | 4, one looked at | Matches. The copper flame's colours are only at column 3, the soul flame's only at column 2 (counted in all four pictures). Column 3 has no torch. |
| F2 | 4, one looked at | Matches: each brazier burns its campfire's flame. |
| F3 | 2, one looked at; no reference | The lone brazier smokes; the pit is one pit and smokes; the closed brazier sends up no column; the signal fire sends up tall smoke. Seen once, not counted. |
| F4 | 2, one looked at | Matches. Tears on the crying bars, the crying brazier and the hanging one; none seen on the plain ones. |
| A1 | 3 | Matches, food on the closed grate included. |
| A2 | 1 | Matches: one closed pit, one open L. |
| A3 | 6 | Matches, the bracket from three sides included. The chain blocks are vanilla's. |
| A4 | 4 | Matches, all seven tiers in three placements, by day and by night. The copper column's chain block is vanilla's. |
| A5 | 2 | Matches. No copper bars pane. |
| A6 | 1 | Matches. |
| A7 | 1 | Matches. The nine icons are the reference's, one for one. |
| A8 | 1 | Matches for the five bars and the item in hand. Slot 6 has no copper bars. |
| W1 | 4 | Matches, by day and by night. |
| W2 | 2 | Matches. |
| W3 | 3 | Matches. |

In the 32 pictures looked at nothing is drawn as the missing texture and no
part is missing, and neither game's log names a missing model or texture.

**Differences seen, all of them expected** (Differences to expect on
1.21.1): no copper wall torch in F1; vanilla's chain block above the
hanging copper braziers in A3 and A4; no copper bars pane in A5 and no
copper bars item in A8.

**Differences in the surroundings, not in the mod:** this game draws
clouds; the `fire-particles` pictures are about a tenth wider than their
references, because a spectator's view is wider than a standing player's
and those references were taken standing.

### What it cannot judge

- Anything that moves or takes time: flicker, how often lava sparks pop
  (F2), how much smoke a pit sends up against a lone brazier (F3), that
  stains stay still (A4, A5).
- Anything that needs a click: the three `placement` entries, grates
  opened and closed by hand, food put on by hand.
- The owner's eye. A pair that matches at a glance can still differ in a
  way a picture this size does not show.

### What it settles in this list

- **Open point 1, the commands.** Every command in the 15 entries ran
  without an error on 1.21.1, and `/setblock` and `/fill` do leave pieces
  joined: the server was asked for the states this list names (the pits of
  A2 and F3, the troughs of A3, the corner piece of W1 and of W2, the five
  pieces round W3's pillar, a bars pane of A5) and all 13 answers agreed.
  The camera lines give the references' framing in spectator mode.
- **Open points 4 and 5, the chain's colour.** Slice 8 recoloured the
  chain on hanging copper braziers, one ramp for each aging stage. It was
  looked at then for all four stages, enlarged, outside this list's scenes
  (build plan, slice 8 addendum). A3 and A4 show the plain and the oxidized
  stage.
- **Differences to expect, F1, A3 and A4.** The "until slice 8" halves of
  those lines are past: a copper-fire wall or hanging brazier gives off the
  mod's own green flame, and a block in either chains tag holds a hanging
  brazier.
- **Checked by code, item 2.** The flame copper fire is expected to give
  off on this build is `mcbraziers:copper_fire_flame`. A game test now
  names each fire's flame, and the pictures of F1 hold its colours.

## The `placement` Entries, Checked by the Owner, 2026-11-29

The owner placed copper wall braziers by hand in the requesting player's
pack (build plan, slice 10 addenda), on builds of the owner's own rather
than this list's set-up:

- **P1 and P2, the outside corner.** A long run along a terrace joins
  round outside and inside corners. A close look at the screenshot found
  the grate and the rails unbroken round both.
- **P3, a run across a gap.** A run strung between two tree trunks goes
  straight across, and the pieces with nothing behind them stay up. Over a
  gap the only thing to click is the newest brazier, so the run also shows
  what P1 and P2 check before the corner: a click on a brazier carries the
  run straight on instead of turning it.

Not done this way: the block states each entry names, and pictures beside
the Fabric references. The owner judged the runs in the game.
