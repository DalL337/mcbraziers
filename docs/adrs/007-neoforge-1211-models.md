# ADR-007: Models and Item Models on 1.21.1

## Status

- 2026-11-28 — Amended — owner decision: decision 6 of the addendum, the
  shared model for a brazier's states, is accepted, with the merge of pull
  request #19.
- 2026-11-28 — Accepted — owner decision: as proposed. Slice 7 built it the
  same day (pull request #19). Decision 3's fallback was not needed in the
  plain game. The addendum's decision 6 is proposed and awaits the owner.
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

> **Addendum (2026-11-28, slice 7 built):** Decisions 1 to 5 are built as
> written, by `tools/models/models-to-1.21.1.mjs`. Three things the slice
> added:
>
> - **Decision 1, more exactly.** There are no shared parent models to
>   carry the render type: the 120 models with geometry of their own each
>   take `minecraft:block/block` as parent. Each of them states `cutout`,
>   with the 2 campfire models and the 48 bars models; the 600-odd models
>   that only set textures inherit it.
> - **Decision 5, the copper chains.** The four copper chain textures the
>   hanging copper braziers name do not exist in 1.21.1. Until slice 8
>   recolours vanilla's chain (ADR-008), those braziers show vanilla's
>   chain.
> - **Decision 3.** Composite item models draw correctly in the hotbar, in
>   hand and on the ground in the plain game. Under the pack's renderer
>   mod is slice 10's.
>
> **Decision 6, proposed: a floor-and-wall brazier draws through one
> model for all its states.** Decision 4 carried the blockstate files
> unchanged. Measured in slice 7, that costs about 11.5 GiB of memory and
> 110 seconds at every start, because 1.21.1 keeps a copy of a blockstate
> file's multipart list for every block state
> ([the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md),
> slice 7 addendum, has the measurement and the cause). So:
>
> - Each of the 14 floor-and-wall brazier blockstate files names one
>   model for every state. Its multipart list moves, unchanged, into that
>   model's file, read by a loader of the mod's own,
>   `mcbraziers:shared_multipart`, which draws it with the game's own
>   multipart model.
> - The mod tells the game that no two states of such a brazier look
>   alike, so a change of state always redraws. This takes an accessor
>   mixin on `BlockColors`.
> - The script makes the move, so decision 4's rule holds: the carried
>   files plus the script give the files that ship.
>
> Measured with it: about 3 seconds and 230 MiB over the game without the
> mod.
>
> Costs: the brazier's look now depends on code in the mod, about 170
> lines and one more client mixin, where before it was data only. A
> resource pack that replaces a brazier's blockstate file still works,
> but one that wants to change single parts has to replace the model file
> instead.
>
> Alternatives considered:
>
> - **Fewer block states** (ADR-010, decision 3). Not enough by itself:
>   the cost is about 130 kB a state, so a tenth of the states still
>   costs over 1 GiB. It would also change the design.
> - **Mixins that make the game share its multipart model.** Would cut
>   the memory but not the time, which is spent before the model is made,
>   and would patch the game's model loading where performance mods also
>   work.
> - **One merged model for each state that looks different.** Thousands
>   of generated model files for each brazier.

> **Addendum (2026-11-28, owner decision):** Decision 6 is accepted. The
> owner was shown the measurement before and after and chose to merge
> pull request #19 with it.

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
