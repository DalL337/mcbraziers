# ADR-007: Models and Item Models on 1.21.1

## Status

- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision. Decision 3 has a fallback because it has not been seen in game.

## Date

2026-11-27

## Context

The mod's look is 783 block model files, 35 blockstate files, and 63 item
definitions. The blockstates and block models are plain JSON that 1.21.1 can
read. Three things around them are not
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), Missing
Content and Mechanisms, Models):

- On 26.3 the game picks each face's render layer from its texture. On 1.21.1
  a block draws solid unless told otherwise, and these models are full of
  holes.
- The bars models take vanilla's `template_bars_*` models as parents, which
  1.21.1 does not have.
- The brazier items are item definitions that combine several block part
  models. 1.21.1 has neither item definitions nor a way to combine models in
  an item.

Governs slice 7 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. Render types are stated in the models

NeoForge reads a `render_type` from model JSON. The mod's shared parent
models state `cutout`, so their children inherit it. Bars models, whose
parents are vanilla's, state it themselves. Nothing is registered in code.

### 2. Bars take 1.21.1's iron bars models as parents

Each of the 48 bars models changes its parent from `template_bars_*` to the
matching `iron_bars_*` model, which has the same texture slots.

### 3. Brazier items use NeoForge's composite model loader

Each of the 58 brazier items gets a `models/item/<id>.json` that uses the
`neoforge:composite` loader, with the same part models the 26.3 item
definition lists. The `assets/mcbraziers/items` folder is removed.

**Fallback:** if a composite item draws wrong in the inventory, in hand or on
the ground, or under the pack's renderer mod, the items get merged models
instead: one generated model per item holding every part's elements.

### 4. Blockstates and block models are carried, not regenerated

They move to the branch as files. The edits above are made by a script kept
in `tools/`, so they can be repeated. The model generator is not ported
(ADR-009).

### 5. The chain texture uses its 1.21.1 name

`block/iron_chain` becomes `block/chain`.

## Consequences

**Positive**

- The shapes the owner approved on Fabric are the files that ship here.
- Item models stay built from the block's own parts, so an item cannot drift
  from its block.

**Costs**

- Item models depend on a NeoForge-only loader. That is acceptable on a
  NeoForge-only branch, and is the reason for the fallback.
- On the branch, models are maintained by script and by hand, with no
  generator behind them.

## Alternatives Considered

- **Merged models from the start.** Kept as the fallback. Not first, because
  it needs a generator that reads and combines every part, where the
  composite loader needs only a list.
- **Set render layers in code.** Not chosen: NeoForge marks the game's
  per-block table deprecated in favour of render types carried by models.
- **Flat inventory icons.** Rejected: an art change, and the port is at
  parity.

## Scope Notes

- Item tints are ADR-006. Copper chain colours are ADR-008.

## Implementation Follow-ups

- Brief, Not Verified 4: slice 7 looks at composite items in the inventory,
  in hand and on the ground, and slice 10 under the pack's renderer mod.
