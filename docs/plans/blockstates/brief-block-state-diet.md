# Brief: Block-State Diet

## Status

- 2026-11-27 — Draft — written at the owner's request to cut the brazier
  blocks' state count "where we can" (local research journal
  `.research/2026-11-27-block-state-diet.md`). Nothing has been changed in
  the code.

## Purpose

MC Braziers has 172,256 block states. All of vanilla Minecraft 26.3 has
35,723. This brief says where the count comes from, what it costs, which
cuts are possible, and what each does to worlds saved by the released builds.
[ADR-012](../../adrs/012-block-state-diet.md) records the decision.

## Where the Count Comes From

The game creates one state for every combination of a block's properties.
A brazier block has eleven:

| Property | Values | From |
|---|---|---|
| `facing` | 4 | vanilla campfire |
| `lit` | 2 | vanilla campfire |
| `signal_fire` | 2 | vanilla campfire |
| `waterlogged` | 2 | vanilla campfire |
| `placement` (floor, wall, ceiling) | 3 | brazier |
| `fire` | 4 | brazier |
| `closed` | 2 | brazier |
| `north_connected`, `south_connected`, `east_connected`, `west_connected` | 16 | brazier |

That is 32 × 384 = 12,288 states per block, and 172,032 across the 14
brazier blocks. The two campfires and five bars add 32 each.

The campfire's four properties are inherited and read by vanilla's own code,
so they stay. `fire` stays: the light level, the models, the loot tables and
the [shader pack contract](../shaders/brief-shader-pack-contract.md) all read
it. The cuts are in `placement`, `closed` and the four flags.

## What Can Occur

Read from `BrazierBlock`:

| Placement | `closed` | Connection flags | Combinations that occur |
|---|---|---|---|
| Floor | open or closed | all 16, each with its own shape | 32 |
| Wall | always closed | all 16 (they draw as 12 shapes) | 16 |
| Hanging | always closed | never set | 1 |

So 49 of the 96 combinations of placement, `closed` and the flags can occur.
The other 47 are states the game builds and the mod never uses: open wall
braziers, open hanging braziers, and hanging braziers with connections.

## What It Costs Today

Measured on 2026-11-27 on the headless game-test server of the Fabric 26.3
build (`./gradlew runGameTest`; the run reported all 49 tests passed, 48 of
them the mod's), with a class histogram of live objects
(`jcmd <pid> GC.class_histogram`) taken 24 seconds after the server process
appeared.

| | States | Memory |
|---|---|---|
| Vanilla 26.3 | 35,723 | 9.7 MB |
| The mod's braziers | 172,032 | 68.7 MB |
| All block states | 207,979 | 78.5 MB |
| Everything alive on the server | | 314 MB |

The histogram counted exactly 207,979 `BlockState` objects, which is
vanilla's count plus the mod's. A brazier state costs about 400 bytes: the
state object, its table of property values, its table of neighbouring
states, and a cache of shapes. The split between vanilla and the mod comes
from a model of those four parts, which reproduces every measured class
total to within 0.1 MB and the number of neighbour arrays to within 22 of
893,000.

So the braziers' states are about a fifth of what a bare server holds in
memory.

**Limits of this number**

- It is the server only. A client holds the same states again, and a model
  entry for each. The client was not measured: that needs a game window.
- It counts the six classes that grow with the number of states. Smaller
  things kept per state elsewhere are not included.
- It is a bare development server. Large packs usually carry a mod that
  compacts exactly these tables (FerriteCore), which would lower the cost by
  an amount not measured here.
- Time to start was not measured.

> **Addendum (2026-11-27, measured after both cuts):** The same measurement
> on the build with both cuts counted 123,755 `BlockState` objects:
> vanilla's 35,723, the braziers' 87,808 and the 224 of the campfires and
> bars. The classes that grow with the state count hold 42.3 MB, down from
> 78.5 MB. The 36.1 MB saved is what the model below predicted for cut B.

## The Cuts

Memory is the server-side estimate from the same model.

| Cut | States per brazier | All braziers | Memory | New block ids |
|---|---|---|---|---|
| Today | 12,288 | 172,032 | 68.7 MB | — |
| **A.** Merge `placement` and `closed` into one property with four values: floor, floor closed, wall, ceiling | 8,192 | 114,688 | 42.4 MB | 0 |
| **B.** A, then make the hanging brazier its own block with no connection flags | 6,272 | 87,808 | 32.6 MB | 14 |
| **C.** Three blocks per brazier: floor, wall, hanging | 6,272 | 87,808 | about 33 MB | 28 |
| **D.** One property with 49 values in place of `placement`, `closed` and the flags | 6,272 | 87,808 | about 33 MB | 0 |

A removes a third. B, C and D all reach 6,272, which is every state that can
occur: after A, the only unused states left are the hanging brazier's flag
combinations, because floor and wall both use all 16. B gets there with half
the new ids C needs. D gets there with none, at the price of a property whose
49 values would have names like `floor_closed_north_east`, and blockstate
files and code built around it.

Folding the wall's 16 flag combinations into the 12 shapes it draws would
take a further 8% off, and needs D's single property. It is not worth that.

## What Happens to Saved Worlds

The Fabric build is public, so worlds with braziers exist. The game reads
each saved property with a fallback (`StateDefinition.appendPropertyCodec`,
26.3 source, read 2026-11-27): a saved property the block no longer has is
ignored, and a saved value the property no longer has becomes the block's
default. Nothing crashes and no block disappears. This is from the source;
it has not been tried on a saved world.

| Cut | Floor braziers | Wall braziers | Hanging braziers |
|---|---|---|---|
| A | Closed ones load open; the food stays on them. One click closes them. | Unchanged | Unchanged |
| B | As A | Unchanged | Become open floor braziers where they hang; the player places them again |
| C, D | Lose their joins until a block beside them changes | Become floor braziers | Become floor braziers |

Under A the property keeps the name `placement` and the values `floor`,
`wall` and `ceiling`, which is why saved wall and hanging braziers read
back correctly.

The shader pack contract is untouched by every cut: packs match the
`mcbraziers:braziers` tag, `fire` and `lit`. A new block joins by joining
the tag.

## What Each Cut Changes in the Repository

- **A.** `BrazierBlock` (about 25 lines read `placement` or `closed`), the
  model generator, the 14 generated blockstate files, and the 7 test files
  that mention either property. No new models, no new ids, no change to loot,
  recipes or items.
- **B.** A, plus a hanging brazier block class; 14 blocks registered with
  their loot tables, copper aging and wax pairs, tags and campfire block
  entity entries; the item choosing its block by the clicked face;
  blockstate files for the new blocks; tests.

## The NeoForge 1.21.1 Port

[The port plan](../neoforge-1211/neoforge-1211-build-plan.md) carries the
blockstate files from `main` and does not port the model generator. A cut
has to be made on `main`, where the generator and the client game tests are,
before the port branch is cut. The port then starts from the release that
has it.

## Open Questions

1. ~~How far to go: A, or A and B.~~ Answered 2026-11-27, owner decision:
   A and B (ADR-012).
2. ~~Should a floor brazier that holds food close itself?~~ Answered
   2026-11-27, owner decision: no. The one-time changes in existing worlds
   are accepted; the mod had about 25 downloads at the time.
3. The client's cost has still not been measured. It opens one game
   window.
