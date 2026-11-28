# ADR-008: Copper Content on a Game Without Copper Bars

## Status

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

The mod once had copper bars of its own. The 1.0 PRD removed them in favour
of vanilla's.

Governs slice 8 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. Copper braziers are crafted from copper ingots (proposed)

The plain copper brazier keeps its recipe shape with copper ingots in place
of copper bars, one recipe per fire type. Exposed, weathered and oxidized
copper braziers come from aging in the world. Waxed ones come from the
existing honeycomb recipes. The 28 recipes that started from aged or waxed
bars are dropped on this branch, and the recipe contract is amended there.

### 2. The Copper Campfire takes a copper ingot (proposed)

In place of the copper nugget.

### 3. Hanging braziers hang from the `c:chains` tag

NeoForge's common tag, which holds vanilla's chain. A pack that adds other
chains to the tag gets them as supports.

### 4. The copper chain look is recoloured at load

The chain on hanging copper braziers is vanilla's chain texture, recoloured
while textures load, with one colour ramp per aging stage. This is the
mechanism and the license position the flames already use. **Fallback:** the
iron chain texture as it is.

### 5. Copper fire gets a flame particle of the mod's own

Vanilla's soul flame recoloured green at load, made the same way as the
amethyst flame.

### 6. The PRD's differences table follows this ADR

When this is accepted, or changed, the port PRD's table is brought in line.

## Consequences

**Positive**

- No new blocks and no new art files.
- Every copper brazier and every fire type still exists, ages and waxes.

**Costs**

- A plain copper brazier costs 8 ingots here, against 3 on 26.3, where 8
  copper bars come from 3 ingots. The copper tier is the cheap starting tier,
  so this is a balance change.
- Aged copper braziers can no longer be crafted directly; they have to age.
- Recipes differ between the two builds, so the recipe contract differs
  between the branches.

## Alternatives Considered

For decision 1:

- **Cut copper slabs.** Each copper brazier is crafted from 8 cut copper
  slabs of the same aging and wax state. Cut copper slabs exist in 1.21.1 in
  all 8 states, so all 32 recipes survive, and it costs no new blocks. A
  stonecutter turns one copper block into 8 slabs, so a brazier costs 9
  ingots; without a stonecutter the same slabs take 4 copper blocks. The
  other drawback is thematic: the tier is "set by the bars", and slabs are
  not bars.
- **The mod's own copper bars.** Eight bars blocks that age and wax, crafted
  like vanilla's later ones, restoring the recipes and the cost exactly. The
  textures can be recoloured from vanilla's iron bars at load. It is the
  truest to the design and the largest: blocks, models, loot, recipes, tags,
  names and tests, a sub-slice the size of slice 7. A pack that also carries
  a copper bars mod would then have two kinds.
- **Copper grates**, which 1.21.1 has in all 8 states. Rejected: 8 grates
  cost 2 copper blocks with a stonecutter and 8 without.
- **A cheaper ingot recipe** with a different shape, to hold the 3-ingot
  cost. Possible with decision 1; it would be the first brazier recipe that
  is not a ring of 8.

For decision 2:

- **A copper nugget from another mod**, by tag. Rejected: the recipe would
  not work without that mod.

## Scope Notes

- The recolouring code is ADR-006. Regenerating the recipes is ADR-009.
- If the owner chooses the mod's own copper bars, the build plan's slice 8
  grows by the sub-slice it describes, and this ADR is amended.
