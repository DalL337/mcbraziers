# ADR-005: Brazier Behaviour on the 1.21.1 Block API

## Status

- 2026-11-28 — Accepted — owner decision: as proposed. Slice 5 built it the
  same day (pull request #17). The reading behind decision 2 was confirmed
  from the 1.21.1 sources first.
- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision. Decision 2 rests on a reading of the game's code that has not
  been confirmed from source.

## Date

2026-11-27

## Context

`BrazierBlock` is half the mod's main code. It builds on vanilla's campfire
block and its block entity, and overrides the methods through which the game
asks a block what to do. Between 1.21.1 and 26.3 four of those methods
changed shape, several smaller calls changed name, and one method the brazier
depends on, `shouldChangedStateKeepBlockEntity`, does not exist in 1.21.1
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), Game
Mapping and Mechanisms).

What a brazier does is specified already: the 1.0 PRD, the behaviours build
plan, and the 1.1.0 placement rules.

Governs slice 5 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. The port changes how, never what

Every behaviour in the specification holds on 1.21.1. A behaviour that cannot
be matched is written into the port PRD's differences table before the slice
is accepted. None is expected.

### 2. Food survives a brazier turning into another brazier

The brazier overrides `onRemove`. When the block that replaces it is also a
brazier (aging, waxing, scraping), the food is not dropped and the block
entity is not removed. In every other case vanilla's behaviour runs, so a
broken or replaced brazier still drops its food.

This is a guarantee about what survives a change. Before the slice is called
done it is traced through each way a brazier's block can change, on server
and client.

### 3. Click results map by meaning

The item click returns 1.21.1's `ItemInteractionResult`, mapped as the brief's
table lists. The order in which the game tries the block and then the item is
the same on both versions, and the existing rules depend on it unchanged.

### 4. Cooking uses the game's own lookup and its own cook step

Whether an item can be cooked is asked of the campfire recipe lookup, which
works on client and server in 1.21.1. Tier speed still comes from running
vanilla's cook step extra times.

### 5. Water checks are scheduled the 1.21.1 way

`updateShape` schedules the one-tick check through the level it is given.
The splash-water hook targets `ThrownPotion.dowseFire`.

## Consequences

**Positive**

- The specification and the tests' expected values carry over untouched.
- Cooking code gets shorter: 1.21.1's block entity brings its own recipe
  lookup.

**Costs**

- Decision 2 replaces a one-line override with logic that sits in the path of
  every removal of a brazier. A mistake there loses or duplicates food, which
  is why it gets a trace and its own tests.

## Alternatives Considered

For decision 2:

- **Save the food before the change and put it back after.** Rejected: more
  moving parts, and cooking progress has to be carried too.
- **A mixin where the game removes the block entity.** Rejected: it reaches
  into code shared by every block to change something one block can decide
  for itself.
- **Let the food drop when copper ages.** Rejected: the behaviours plan
  decided otherwise (its decision 5), and it would be a visible difference
  from the Fabric build.

## Scope Notes

- Hanging support and the copper flame particle are ADR-008.
- How the food is drawn is ADR-006.

## Implementation Follow-ups

- Brief, Not Verified 3: confirm from the 1.21.1 sources the build produces
  how the game treats a block entity when its block changes, and that the
  server re-sends its data to the client. If either differs, this ADR is
  amended before the slice continues.

> **Addendum (2026-11-28, slice 5 built):** Confirmed from the sources the
> build produces. On the server, the chunk calls the old block's `onRemove`
> and then keeps an existing block entity that is valid for the new block,
> giving it the new state. On the client, the block entity is thrown away
> and made again when the block changes, and the server sends the kept
> one's data with every block change whose new block has a block entity.
> Neither differs from what decision 2 assumed, so this ADR is not amended.
> The server side is shown by game tests; the client side was read, not
> run. Each way a brazier's block can change is listed in the build plan's
> slice 5 addendum.
