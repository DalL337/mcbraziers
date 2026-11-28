# Brief: NeoForge 1.21.1 Port

## Status

- 2026-11-27 — Draft — written from the port research of 2026-11-27 (local
  research journals `.research/2026-11-27-neoforge-1.21.1-port.md` and
  `.research/2026-11-27-neoforge-1.21.1-prd-plan-adrs.md`). Nothing here has
  been built or run yet.

## Purpose

The detailed design behind
[the port PRD](../../prds/mcbraziers-neoforge-1.21.1.md): what the evidence
is, what each part of the mod becomes on NeoForge 1.21.1, and what is still
unproven. ADR-001 to ADR-011 record the decisions and cite this brief for the
detail. [The build plan](neoforge-1211-build-plan.md) owns the order of work.

## Starting Point

- The port starts from MC Braziers 1.2.0 for Fabric on Minecraft 26.3, Java
  25 (`docs/TOOLING.md`): the commit tagged `v1.2.0`, from which
  `mc/1.21.1-neoforge` was cut on 2026-11-28. This brief was first written
  against 1.1.0; the figures here were recounted from the 1.2.0 tree.
- Size: 7,099 lines of Java. Main code 1,947 (`BrazierBlock` is 909 of
  them), client code 1,059 (data generators 763 of that), game tests 3,593,
  unit tests 500.
- Content: 14 braziers, each a floor-and-wall block and a hanging block
  (ADR-012), 5 bars blocks and 2 campfires, so 35 blocks; 63 items; 79
  recipes; 35 loot tables.

## Evidence

Everything below was checked on 2026-11-27 against a source outside this
repository, unless it is listed under [Not Verified](#not-verified).

| Source | Used for |
|---|---|
| NeoForge's Maven metadata and each build's `Last-Modified` date (`maven.neoforged.net`) | Which builds exist and how old they are |
| NeoForge's source, branch `1.21.1` (`github.com/neoforged/NeoForge`) | Whether each hook exists, and its exact name |
| Mojang's public name map for 1.21.1 (`client_mappings`, from `piston-meta.mojang.com`) | Which game classes and methods exist in 1.21.1, with their signatures |
| NeoForge's starter project for 1.21.1 (`github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle`) | The build file, run types and metadata file |
| ModDevGradle's README and license (`github.com/neoforged/ModDevGradle`) | Plugin features and license |
| A public mirror of 1.21.1's assets (`github.com/InventivetalentDev/minecraft-assets`, branch `1.21.1`), by HTTP status | Which vanilla models and textures exist in 1.21.1 |
| Modrinth's API | Sinytra Connector and renderer mods on NeoForge 1.21.1 |
| Vanilla's recipe files for 1.21.1 and 26.3 (`github.com/misode/mcmeta`, `data` tags) | What copper bars, cut copper slabs and copper grates cost |

## Two Ports at Once

The request is NeoForge on 1.21.1; the repository is Fabric on 26.3. Between
those two game versions lie the changes the code currently relies on:

| Arrived in | What the 26.3 code relies on |
|---|---|
| 1.21.2 | Render states for block entity renderers; new shapes for block methods (`updateShape`, `entityInside`); one `InteractionResult` for item clicks; recipe ingredients written as plain strings; `Properties.setId` |
| 1.21.4 | Item definitions in `assets/<id>/items/`, with composite models and tints |
| 1.21.5 | `AbstractThrownPotion`; the newer game-test setup |
| 1.21.9 | Copper bars, copper chains, the copper nugget, the copper torch and its flame, the `chains` block tag, `template_bars_*` models, the `iron_chain` texture name |
| 26.1 | `Identifier` in place of `ResourceLocation`; the game ships with readable names |

The loader swap is the smaller half. The down-port is the larger.

## Loader Mapping

Every Fabric hook the mod uses, and its NeoForge 21.1 counterpart. All of the
counterparts exist on NeoForge's `1.21.1` branch.

| Fabric (26.3) | NeoForge 21.1 |
|---|---|
| `ModInitializer`, `ClientModInitializer` in `fabric.mod.json` | A `@Mod` class, and a second one limited to the client; `META-INF/neoforge.mods.toml` |
| `Registry.register` while classes load | `DeferredRegister` (`.Blocks`, `.Items`, and plain ones for the particle type and creative tab) |
| `BlockEntityType.addValidBlock` (added to the game's class by Fabric API) | `BlockEntityTypeAddBlocksEvent` |
| `OxidizableBlocksRegistry` | Data maps: `data/neoforge/data_maps/block/oxidizables.json` and `waxables.json` |
| `CommandRegistrationCallback` | `RegisterCommandsEvent` |
| `FabricParticleTypes.simple()` | `new SimpleParticleType(false)` (NeoForge makes the constructor public) |
| `FabricCreativeModeTab.builder()` | `CreativeModeTab.builder()` |
| `BlockColorRegistry` | `RegisterColorHandlersEvent.Block`, plus `.Item` for item tints |
| `ParticleProviderRegistry` | `RegisterParticleProvidersEvent.registerSpriteSet` |
| `SpriteSourceRegistry` | `RegisterSpriteSourceTypesEvent` |
| Fabric data generation | `GatherDataEvent` with the game's and NeoForge's providers |
| Fabric game tests | The game's `@GameTest` under NeoForge's `@GameTestHolder`; run type `gameTestServer` |
| Fabric client game tests | No counterpart found |

The first search for Fabric use counted import lines and missed
`addValidBlock`, which needs no import. A NeoForge compile is the complete
check; it may show one or two more calls of that kind.

Mixins need no change of library. NeoForge ships Mixin and MixinExtras, and
the mod's mixin files are declared in `neoforge.mods.toml`.

## Game Mapping

What the code uses on 26.3, and what 1.21.1 has, from Mojang's name map.

| 26.3 | 1.21.1 |
|---|---|
| `Identifier` (45 lines in 9 files) | `ResourceLocation`, with the same `fromNamespaceAndPath` |
| `useItemOn` returns `InteractionResult`; `TRY_WITH_EMPTY_HAND` | `useItemOn` returns `ItemInteractionResult`; `PASS_TO_DEFAULT_BLOCK_INTERACTION` |
| `updateShape(state, level, ticks, pos, direction, …)` | `updateShape(state, direction, neighborState, level, pos, neighborPos)` |
| `entityInside(…, InsideBlockEffectApplier, …)` | `entityInside(state, level, pos, entity)` |
| `getCloneItemStack(level, pos, state, includeData)` | `getCloneItemStack(level, pos, state)` |
| `shouldChangedStateKeepBlockEntity` | Not there. `onRemove` decides (see Block Entity Across a Block Change) |
| `level.recipeAccess().propertySet(CAMPFIRE_INPUT)` | `RecipeManager.createCheck`, `CampfireBlockEntity.getCookableRecipe` |
| `cookTick(ServerLevel, pos, state, campfire, recipes)` | `cookTick(Level, pos, state, campfire)` |
| `AbstractThrownPotion.douseFire` | `ThrownPotion.dowseFire` |
| `CampfireRenderState`; the renderer's `extractRenderState` and `submit` | No render states; `CampfireRenderer.render(campfire, partialTick, poseStack, buffers, light, overlay)` |
| `BlockTintSource` | `BlockColor`, and `ItemColor` for items |
| `SpriteSource.codec()`; a six-argument `SpriteContents`; `NativeImage.getPixel` | `SpriteSource.type()`; `SpriteContents(name, frameSize, image, metadata)`; `NativeImage.getPixelRGBA`, whose bytes run alpha, blue, green, red |
| `Properties.setId`, `useBlockDescriptionPrefix` | Not there, and not needed |
| `Properties.overrideDescription`, which gives a hanging block its brazier's name | Not there. The hanging block overrides `getDescriptionId()` |
| `player.sendOverlayMessage`, `hand.asEquipmentSlot()`, `Shapes.rotateHorizontal` | Not there. `displayClientMessage(message, true)` and `LivingEntity.getSlotForHand` exist; the shapes are rotated by the mod's own code |
| `projectile.mayInteract(ServerLevel, pos)` | `mayInteract(Level, pos)` |
| `org.jspecify` nullness annotations | Not shipped with the game; use the JetBrains ones NeoForge's setup provides |
| Render layer from each texture's transparency | A block draws solid unless told otherwise |

Unchanged between the two: `CampfireBlock` and its constructor, block codecs,
`useWithoutItem`, `placeLiquid`, `onProjectileHit`, `getTicker`, `canSurvive`,
`getShape`, `animateTick`, `tick`, `randomTick`, `WeatheringCopper`,
`BlockItem.updatePlacementContext` and `getPlacementState`, data components,
and the game-test helper calls the tests lean on (`placeAt`, `makeMockPlayer`,
`useBlock`).

## Missing Content

Checked against the 1.21.1 asset mirror and Mojang's name map.

| Missing in 1.21.1 | Where the mod uses it |
|---|---|
| Copper bars, 8 aging and wax states | 32 of the 79 recipes: every copper brazier, in each fire type (recipe contract, R5) |
| Copper nugget | The Copper Campfire recipe (R7) |
| `ParticleTypes.COPPER_FIRE_FLAME` | Copper fire on wall and hanging braziers |
| Copper chains; the `minecraft:chains` block tag | What a hanging brazier may hang from |
| Copper chain textures (4) | The chain on hanging copper braziers |
| `block/iron_chain` texture | Renamed: 1.21.1 calls it `block/chain` |
| `template_bars_*` models | Parent of all 48 of the mod's bars models |

Present in 1.21.1 and useful as stand-ins: copper ingots; cut copper slabs
and copper grates, each in all 8 aging and wax states; `iron_bars_post`,
`_post_ends`, `_side`, `_side_alt`, `_cap`, `_cap_alt` models with the same
texture slots as the templates (`bars`, `edge`), plus `particle`; the
`c:chains` tag, which NeoForge fills with `minecraft:chain`; the soul flame
particle texture.

Cost of the copper options, for ADR-008, from vanilla's own recipe files:

| For one brazier | Copper ingots |
|---|---|
| 8 copper bars on 26.3 (6 ingots make 16 bars) | 3 |
| 8 copper ingots | 8 |
| 8 cut copper slabs, with a stonecutter (1 copper block makes 8) | 9 |
| 8 cut copper slabs, by crafting only (4 copper blocks) | 36 |
| 8 copper grates, with a stonecutter (1 copper block makes 4) | 18 |

> **Addendum (2026-11-28, owner decision on copper):** 1.21.1 lacks this
> content, but the pack this port is for does not: another mod adds copper
> bars, chains, a nugget and the copper flame under vanilla's own ids (The
> Requesting Player's Pack, below). The copper recipes therefore use that
> content wherever it exists and fall back to copper ingots where it does
> not, and the mod recreates none of it (ADR-008).
>
> One fact found on the way, for whoever adds copper bars to 1.21.1: vanilla
> 26.3 crafts them from six copper ingots in two rows of three, and in
> 1.21.1 that grid already makes copper trapdoors (vanilla's recipe files
> for both versions, `github.com/misode/mcmeta`, read 2026-11-28).

## Mechanisms

### Build and layout

NeoForge's starter project for 1.21.1 uses the ModDevGradle plugin, Java 21,
official Mojang names, and these run types: `client`, `server`,
`gameTestServer`, `data`. It has one source set.

The Fabric build splits the code into `src/main` and `src/client`, with
`src/gametest` as a separate mod and `src/test` for unit tests. Keeping those
folders keeps the diff against `main` small and lets fixes be cherry-picked
between the branches. ModDevGradle lists a mod's source sets in its `mods`
block and lets each run choose which mods load. Whether one mod may be made
of two source sets is for the build to show (Not Verified, 2).

The split is weaker than Fabric's: on NeoForge the main code can still see
the game's client classes at compile time. The `gameTestServer` run is a
dedicated server, where a client class reference fails, so the game tests
double as that check.

### Registration

NeoForge only accepts registrations during its registry events, so the eager
`Registry.register` calls in `ModBlocks`, `ModItems`, `ModParticles` and
`ModItemGroups` become `DeferredRegister` entries. The static maps keep their
keys (`BrazierVariant`, `BrazierFire`) and hold deferred holders. Code that
reads a block or item calls `.get()` at the time it needs it.

Anything that needs a registered object earlier than that must become lazy:
the creative tab's icon, the tab's item list, and the campfire block entity's
extra blocks, which move into `BlockEntityTypeAddBlocksEvent`. That event
refuses a block that isn't of the type's common class. All 30 blocks are
`CampfireBlock`s, so they pass.

### Copper aging

NeoForge patches `WeatheringCopper.getNext`, `getPrevious` and `getFirst` to
read its `oxidizables` data map. Honeycomb reads `waxables`; an axe scrapes
through `getPrevious` and removes wax through the same map read backwards.
`WeatheringCopperBrazierBlock` already implements `WeatheringCopper`, so
listing the brazier blocks in two JSON files gives aging, waxing and scraping
through vanilla's own code: four stages, eight entries.

### Block entity across a block change

On 26.3 the brazier overrides `shouldChangedStateKeepBlockEntity`, so food
cooking on a copper brazier survives when the block ages into the next one.
1.21.1 has no such method. There, `CampfireBlock.onRemove` and
`BlockBehaviour.onRemove` act when the block at a position changes to a
different block: the campfire's version drops the food, and the base version
removes the block entity.

The design: `BrazierBlock` overrides `onRemove`. When the new block is also a
brazier, it does neither. The block entity stays, and the game hands it the
new state. In every other case it defers to vanilla.

The client is expected to replace its copy of the block entity when the
block changes, so the food must reach the client again. The server is
expected to send a block entity's data along with a block change whenever the
new state has a block entity, which would cover it. Both expectations come
from memory of the game's code, not from a source read for this brief (Not
Verified, 3).

This is a guarantee about what survives a change, so the slice traces it end
to end before it is called done: aging, waxing, scraping, and a brazier
replaced by something that is not a brazier, where the food must still drop.

### Interaction flow

The two results map by meaning:

| 26.3 `InteractionResult` | 1.21.1, in `useItemOn` |
|---|---|
| `SUCCESS` | `ItemInteractionResult.sidedSuccess(level.isClientSide)` |
| `CONSUME` | `ItemInteractionResult.CONSUME` |
| `TRY_WITH_EMPTY_HAND` | `ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION` |

`useWithoutItem` keeps `InteractionResult`. The order the game tries things
in is the same: the block's item click, then the block's empty-hand click,
then the item's own use. The existing rules ride on that order: a refused
flint and steel, netherite ignoring shovels, food eaten instead of placed on
an open brazier.

The "can this be cooked" check uses the campfire recipe lookup. In 1.21.1
recipes are sent to the client in full, so the lookup works on both sides.

### Water and cooking

`updateShape` receives a `LevelAccessor` in 1.21.1 and schedules the
one-tick water check through it. Cooking speed still wraps vanilla's
`cookTick`, which is simpler in 1.21.1: the block entity brings its own
recipe lookup. The splash-water mixin moves to `ThrownPotion.dowseFire`.

### Client

- **Fire tint.** One block colour handler returns `FireTint.of(fire)` for
  tint index 0. One item colour handler does the same for the 15 items whose
  26.3 definitions carry a constant tint. `FireTint.COPPER` keeps its full
  alpha, which item tints on this version are expected to need.
- **Recolour at load.** `RecoloredSprite` is rewritten on 1.21.1's sprite
  API: it returns its type from `type()`, builds `SpriteContents` from the
  source texture's metadata, which keeps the animation, and maps pixels with
  `mappedCopy`. The pixel bytes are in a different order, so the brightness
  and ramp arithmetic swaps red and blue. The mapping is a pure function and
  gets a unit test.
- **Food on the grate.** The two mixins on the 26.3 renderer become one on
  `CampfireRenderer.render`. It wraps the same three calls (the two
  translates and the scale) and reads the layout from the block entity's
  block state, which `render` receives directly. No added field is needed.
- **Render types.** A model JSON on NeoForge may carry `"render_type"`. The
  mod's shared parent models get `cutout`, and child models inherit it. Bars
  models, whose parents are vanilla's, state it themselves.

### Models

- **Blockstates and block models** are plain JSON in a form 1.21.1 reads: no
  newer model features are used, and element rotations are only ±22.5 and 45
  degrees. They are carried over as files.
- **Bars.** The 48 models change parent from `template_bars_*` to the
  matching `iron_bars_*` and add a `particle` texture.
- **Chain.** `block/iron_chain` becomes `block/chain`.
- **Brazier items.** On 26.3 each of the 58 generated item definitions is a
  composite of block part models. 1.21.1 has neither the `items` folder nor
  composite item definitions. NeoForge has a `neoforge:composite` model
  loader with named children. Each item becomes
  `models/item/<id>.json` using that loader, with the same parts as children.
  The 5 hand-written bars item definitions are dropped: the `models/item`
  files they point at are already what 1.21.1 reads.

### Data

- **Recipes.** The generated recipes write ingredients as plain strings,
  which 1.21.1 does not read. They are generated again on the branch, where
  the provider writes 1.21.1's form. Until then they stay out of the jar.
- **Loot tables, tags, language.** Same folders and form in 1.21.1.

  > **Erratum (2026-11-28, slice 3):** Wrong for loot tables. Tags and the
  > language file have the same form; the loot tables are written in
  > 26.3's form, which 1.21.1 cannot read
  > ([build plan](neoforge-1211-build-plan.md), slice 3 addendum).

  > **Erratum (2026-11-28, slice 5):** "Cannot read" was wrong too. 1.21.1
  > loads them and silently ignores their conditions. They were rewritten
  > into 1.21.1's form by a script
  > ([build plan](neoforge-1211-build-plan.md), slice 5 addendum).
- **Generators.** Four providers are short and close to one-to-one: recipes
  (147 lines), loot (60), tags (65), language (48). The model provider (422
  lines) is written against generator classes 1.21.1 does not have, and on a
  frozen branch its output will not change, so it is not ported.
- **Recipe contract.** `RecipeContractTest` compares the generated recipes
  with the contract. It keeps doing so, reading 1.21.1's ingredient form,
  against a contract amended for the copper changes.

### Tests

- 57 headless game tests in 11 classes. They move to the game's own
  `@GameTest` with a shared empty structure, under `@GameTestHolder`. Fabric's
  `maxTicks` becomes `timeoutTicks`. The tests use some 26.3-only calls of
  their own (for example `Blocks.COPPER_BLOCK.weathering()`), so they need
  the same down-port as the code.
- 3 client game-test classes, 1,566 lines, covering four scenarios:
  `placement`, `fire-particles`, `art`, `wall-corners`. They are not ported.
  Their checks become a written list, with the Fabric build's screenshots as
  the reference.
- 2 unit-test classes carry over.

### Acceptance in a pack

Since release 1.2.0 each brazier has 6,272 block states: 6,144 in its
floor-and-wall block (the campfire's 32, times fire 4, placement 3 and the
four connection flags, 16) and 128 in its hanging block. Across the 14
braziers that is 87,808, every one a state the mod can produce
([block-state brief](../blockstates/brief-block-state-diet.md)). The whole of
vanilla 1.21.1 has 26,684 block states in 1,060 blocks, and its largest
block, redstone wire, has 1,296 (counted from `github.com/misode/mcmeta`,
tag `1.21.1-summary`, 2026-11-27). So the mod still adds more than three
times the game's own count.

On the Fabric 26.3 test server the braziers' states measured about 33 MB
after the cut, by the block-state brief's method.

The cost in a large pack has two parts: memory for the states, on server and
client, and time to bake their models, on the client, where each brazier's
blockstate file has about 400 parts to match against every state. Both are
measured, not estimated: first when the models load on the branch, then in
the requesting player's pack.

## The Requesting Player's Pack

Added 2026-11-28, from the pack's mod list. Checked on that day against each
mod's source repository or listing. The pack runs NeoForge 21.1.268.

| In the pack | What it means for the port |
|---|---|
| Vanilla Backport 1.2.2 | Registers in the `minecraft` namespace (`NAMESPACE = "minecraft"` in its source, branch `1.21.1`). Has `minecraft:copper_bars` in 8 states, 8 copper chains, `minecraft:copper_nugget`, the `minecraft:copper_fire_flame` particle, and the tags `minecraft:bars`, `minecraft:chains`, `c:nuggets/copper`. Its copper bars recipe is vanilla's later one, six ingots in two rows; no change to the copper trapdoor recipe was found in its files. |
| Create 6.0.10 | `create:copper_nugget` in `c:nuggets/copper`; `create:copper_bars`, one block, from a stonecutter. Fan processing names `minecraft:campfire` and `minecraft:soul_campfire`, not the campfires tag. |
| Farmer's Delight 1.3.4 | Its `tray_heat_sources` tag includes `#minecraft:campfires`, so a lit brazier heats a cooking pot. |
| Let's Do Farm & Charm 1.1.30 | Its `allows_cooking` tag includes `#minecraft:campfires`. |
| Quark 4.1 | Its elytra boost tests for a lit, signal-fire `CampfireBlock` in the campfires tag (read on its main branch, not the pack's exact version). |
| FerriteCore 7.0.3, ModernFix 5.28.0, spark | The state-compacting mods and a profiler are present. |
| Sodium 0.8.13, Iris 1.8.14-beta.1 | The renderer the item models and tints have to work under. |
| EMI, Jade | Recipe viewer and block tooltip. |
| Create Aeronautics on Sable | Blocks on moving structures. Not read from source. |

NeoForge 1.21.1 has recipe conditions for "this item exists", "this tag is
empty" and "this mod is loaded" (`item_exists`, `tag_empty`, `mod_loaded`),
which is what lets a recipe use another mod's copper bars where they exist
and fall back where they do not (ADR-008, addendum).

## Not Verified

No build has been run. These rest on reading sources or on memory of the
game's code, and each has a slice that proves or replaces it:

1. ModDevGradle sets up on the owner's machine, with the repository's Gradle
   9.7.1 wrapper. The starter project uses 9.2.1 (slice 2).
2. A mod made of two source sets (`main` and `client`), with game tests as a
   second mod, works under ModDevGradle (slice 2, slice 4).
3. How 1.21.1's chunk code treats a block entity when the block changes, and
   that the server re-sends its data. NeoForge's patch file does not show
   that code. The `onRemove` signatures are verified; the flow is not
   (slice 5, with a game test and an in-game check).
4. `neoforge:composite` item models look right in the inventory, in hand and
   on the ground, also under the pack's renderer mod (slice 7).
5. The 26.3 loot tables and tags load unchanged on 1.21.1 (slice 5, where the
   mining tests need them).
6. No other Fabric method is used without an import (slice 3: the compiler).
7. NeoForge 1.21.1 has no client game-test support. None was found in the
   files read; the search was not exhaustive (slice 4).
8. The cost of 87,808 block states in the target pack (slices 7 and 10).

> **Addendum (2026-11-28, slice 2 built):** Item 1 is answered: the build
> runs on the repository's Gradle 9.7.1 wrapper. Item 2 is answered for
> `main` plus `client`; the game tests as a second mod remain for slice 4.
> How each was shown is in
> [the build plan](neoforge-1211-build-plan.md), slice 2 addendum.

> **Addendum (2026-11-28, slice 3 built):** Item 6 is answered: the
> compiler found no Fabric call this brief missed, and seven game names the
> Game Mapping table lacks. Item 5 is answered early: the tags load
> unchanged, the loot tables do not. Both are in
> [the build plan](neoforge-1211-build-plan.md), slice 3 addendum.

> **Addendum (2026-11-28, slice 4 built):** Item 2 is now answered in full:
> the game tests run as a second mod, loaded only by the game-test run.
> Item 7 was looked for again in NeoForge 21.1.266 and stands: it has no
> client game tests. Both are in
> [the build plan](neoforge-1211-build-plan.md), slice 4 addendum.

> **Addendum (2026-11-28, slice 5 built):** Item 3 is answered from the
> sources: a block entity that is valid for the new block is kept when the
> block changes, and the server sends its data with the block change. The
> server side is shown by game tests; the client side was read, not run.
> Item 5 is closed: the tags load unchanged and the loot tables were
> rewritten for 1.21.1. Both are in
> [the build plan](neoforge-1211-build-plan.md), slice 5 addendum.

> **Addendum (2026-11-28, slice 7 built):** Item 4 is answered for the
> plain game: composite item models draw correctly in the hotbar, in hand
> and on the ground. Under the pack's renderer mod remains for slice 10.
> Item 8 is answered for a clean game, and the answer changed the models:
> the cost was not the 87,808 states by themselves but each state's own
> copy of about 400 part tests, about 11.5 GiB and 110 seconds at every
> start. One shared model for each floor-and-wall brazier block removes
> it. The measurement and the remedy are in
> [the build plan](neoforge-1211-build-plan.md), slice 7 addendum; the
> pack's own numbers remain for slice 10.

## Open Questions

They are the owner's, and are listed in
[the PRD](../../prds/mcbraziers-neoforge-1.21.1.md#open-questions).
