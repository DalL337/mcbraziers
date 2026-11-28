# ADR-008: Copper Content on a Game Without Copper Bars

## Status

- 2026-11-28 — Accepted — owner decision, after the requesting player's mod
  list showed that their pack already has copper bars, chains, a copper
  nugget and the copper flame under vanilla's own ids: use that content
  where a mod adds it, and fall back to copper ingots where none does. This
  replaces the direction of earlier the same day.
- 2026-11-28 — Direction — owner: build the copper recipe as close to the
  Fabric recipe as it can be, and recreate for 1.21.1 whatever that needs.
  Drafted as the mod's own copper bars and copper nugget; superseded before
  it was merged.
- 2026-11-27 — Proposed — drafted with the port plan. Decisions 1 and 2 are
  design calls for the owner; the proposals are the smallest options.

## Date

2026-11-27

## Context

The 26.3 build leans on copper content that arrived in Minecraft 1.21.9:
copper bars, copper chains, the copper nugget, and the copper torch's green
flame. Minecraft 1.21.1 has none of them
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), Missing
Content). The mod uses them in five places:

- **Copper brazier recipes.** The recipe contract (R5) crafts each copper
  brazier from 8 vanilla copper bars of the same aging and wax state: 32 of
  the 79 recipes.
- **The Copper Campfire recipe** (R7) uses a copper nugget.
- **Hanging support.** A hanging brazier may hang from any block in vanilla's
  `chains` tag.
- **The chain on hanging copper braziers** is drawn with vanilla's copper
  chain textures.
- **Copper fire's flame particle** on wall and hanging braziers is vanilla's.

1.21.1 itself has none of this, but a 1.21.1 game often does. The pack this
port was asked for carries two mods that add it (brief, The Requesting
Player's Pack; each checked against the mod's source on 2026-11-28):

- **Vanilla Backport** registers its content in the `minecraft` namespace.
  It brings `minecraft:copper_bars` in all 8 aging and wax states, the 8
  copper chains, `minecraft:copper_nugget`, the `minecraft:copper_fire_flame`
  particle, and the tags `minecraft:bars`, `minecraft:chains` and
  `c:nuggets/copper`.
- **Create** has `create:copper_nugget`, also in `c:nuggets/copper`, and one
  `create:copper_bars` block that does not age.

So in that pack the Fabric build's copper recipes could load as they are,
and copper bars or a nugget of the mod's own would be a third kind of each.

NeoForge 1.21.1 lets a recipe carry a condition: load only if an item
exists, or only if a tag is not empty.

Governs slice 8 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. Copper braziers are crafted from copper bars wherever a mod adds them

The 32 copper brazier recipes are the Fabric build's, unchanged: 8
`minecraft:…copper_bars` of the matching aging and wax state around the
campfire. Each loads only when its bars exist in the game.

### 2. Without copper bars, the plain copper brazier is crafted from ingots

One fallback recipe per fire type crafts the plain copper brazier from 8
copper ingots in the same ring. It loads only when `minecraft:copper_bars`
does not exist. Exposed, weathered and oxidized copper braziers then come
from aging in the world, and waxed ones from the existing honeycomb recipes.

### 3. The Copper Campfire takes any copper nugget, or an ingot without one

The recipe reads the `c:nuggets/copper` tag, so Vanilla Backport's, Create's
or any other mod's copper nugget works. When no mod fills that tag, a
fallback recipe takes a copper ingot in its place.

### 4. The mod adds no copper bars and no nugget, and depends on no mod

It names items and tags, not mods. Whichever mod supplies them, the recipes
follow; if none does, or one stops, the fallbacks apply.

### 5. Hanging braziers hang from `c:chains` or `minecraft:chains`

NeoForge's common tag holds vanilla's chain. `minecraft:chains` exists where
a mod defines it, and then holds copper chains too.

### 6. The copper chain look is recoloured at load

The chain on hanging copper braziers is vanilla's chain texture, recoloured
while textures load, with one colour ramp per aging stage. This is the
mechanism and the license position the flames already use, and it does not
depend on another mod's textures. **Fallback:** the iron chain texture as it
is.

### 7. Copper fire gets a flame particle of the mod's own

Vanilla's soul flame recoloured green at load, made the same way as the
amethyst flame. It works with or without another mod's copper flame.

### 8. The PRD's differences table follows this ADR

## Consequences

**Positive**

- In a pack that has copper bars and a copper nugget, the copper recipes are
  the Fabric build's exactly, and nothing is duplicated.
- No new blocks, items or art on this branch.
- If another mod changes its ids, the recipes fall back instead of breaking.

**Costs**

- Two sets of copper recipes to generate and to test: with the bars and
  nugget, and without.
- In a game with no such mod, a plain copper brazier costs 8 ingots, against
  3 where bars exist, and aged copper braziers cannot be crafted directly.
- What a player can craft depends on which other mods they run. The recipe
  viewer shows whichever set is loaded.
- The recipe contract on this branch gains the conditions and the fallback
  recipes.

## Alternatives Considered

- **The mod's own copper bars and nugget, always.** The owner's first
  direction on 2026-11-28, before the mod list. Eight bars blocks and one
  item, with art, models, loot, recipes, tags and tests. It gives the same
  recipes everywhere, and a third kind of copper bars and of copper nugget
  in the pack this port is for. The bars could not have used vanilla's later
  recipe either: in 1.21.1, six copper ingots in two rows of three already
  make copper trapdoors.
- **The mod's own bars only when no other mod has them.** Full recipes
  everywhere and no duplicates, but the most work: blocks that register or
  not depending on the other mods present.
- **Require Vanilla Backport.** No fallback to build, but every player on
  this build would have to install a large mod, under its own all-rights-
  reserved license, whose ids the port would depend on.
- **Cut copper slabs** in place of bars, which 1.21.1 has in all 8 states.
  All 32 recipes without another mod, at about 9 ingots each with a
  stonecutter. Not chosen: slabs are not bars, and the pack has real bars.
- **Copper grates.** Rejected: 8 cost 2 copper blocks with a stonecutter and
  8 without.

## Scope Notes

- The recolouring code is ADR-006. Regenerating the recipes is ADR-009.
- Create's `create:copper_bars` is not accepted in the brazier recipes. It
  is one block that does not age; the recipes match bars by aging state.

> **Addendum (2026-11-28, slice 8 built):** All eight decisions are built
> (pull request #20). What the build fixed that the decisions left open:
>
> - **Decision 2, the fallback recipes.** Four, named
>   `<result>_from_copper_ingots`, in the recipe-book group of the bars
>   recipe they stand in for, unlocked by a copper ingot.
>   **Decision 3:** the ingot recipe is `copper_campfire_from_copper_ingot`.
>   These names are in the recipe contract's amendment of the same day and
>   are the owner's to ratify.
> - **Decisions 1 to 4, how the conditions are written.** NeoForge's
>   `item_exists`, `tag_empty` and `not`. Each copper brazier recipe asks
>   for its own bars item; each fallback asks that
>   `minecraft:copper_bars`, or any item in `c:nuggets/copper`, is absent.
>   So a mod that supplied only some of the eight bars would get those
>   recipes and no ingot recipe.
> - **Decisions 6 and 7, the colours.** Read from the two games' files:
>   the copper flame of Minecraft 26.3 is the 1.21.1 soul flame's shape in
>   four other colours, and each copper chain is the 1.21.1 chain's shape
>   in three. The ramps land every colour of the 1.21.1 textures exactly
>   on the later game's. Two of the later chains also carry single pixels
>   of a fourth colour, one on the exposed chain and two on the weathered
>   one; a recolour cannot place those. Decision 6's fallback was not
>   needed.
> - **Decision 7** adds one id the Fabric build does not have, the
>   particle `mcbraziers:copper_fire_flame`.
> - **The stand-ins** are a mod of their own, not part of the test mod,
>   because the data run needs them too (ADR-009, addendum).

> **Addendum (2026-11-28, owner decision):** The fallback recipes keep the
> names, groups and unlocks proposed above. Pull request #20 was merged on
> the owner's word.

## Implementation Follow-ups

- Both recipe sets are tested headlessly: one run with stand-in items
  registered by the test mod under the ids another mod would supply, one
  run without. The real thing is tried in the pack in slice 10.
- Vanilla Backport's copper bars recipe uses the grid that makes copper
  trapdoors in 1.21.1, and no change to the trapdoor recipe was found in its
  files. Whether both are craftable in the pack is looked at in slice 10. It
  is not this mod's recipe.
