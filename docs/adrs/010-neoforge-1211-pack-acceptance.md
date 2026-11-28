# ADR-010: Acceptance Is Measured in a Real Pack

## Status

- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision and the requesting player's mod list (PRD Open Question 5).

## Date

2026-11-27

## Context

The port exists so that one player's NeoForge 1.21.1 pack can include the
mod. The Fabric build has only ever run beside a handful of other mods.

Two things are unknown until tried
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md),
Mechanisms, Acceptance in a pack):

- **Cost.** In 1.1.0 the 14 brazier blocks have about 172,000 block states,
  which measured about 69 MB on a bare Fabric 26.3 test server
  ([block-state brief](../plans/blockstates/brief-block-state-diet.md)).
  ADR-012 halves the count before the port starts. The client holds the
  states too and bakes a model for each. In a large pack that adds to an
  already long start, by an amount not yet measured.
- **Company.** Renderer mods draw blocks and items their own way. Recipe
  viewers list every recipe. Other mods use campfires.

The project's practice is to measure an unknown cost before deciding on it.

Governs slice 10 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md), and one
task in slice 7.

## Decision

### 1. Two passes before release

The build is not released until it has passed in a clean NeoForge 1.21.1
game and in the requesting player's pack.

### 2. Cost is measured twice

Game start time and memory, with and without the mod, three runs each,
recorded in the build plan with their spread:

- first in a clean game, in slice 7, as soon as the models load, so a problem
  shows before the remaining slices are built;
- then in the pack, in slice 10.

### 3. The owner judges the numbers

No limit is set in advance. If the owner judges the cost too high, the remedy
is fewer block states, which changes the design and is decided outside
this plan. [ADR-012](012-block-state-diet.md), accepted on 2026-11-27,
already removes every state the mod cannot produce, on `main`, before the
port branch is cut. Going further would need a new decision.

### 4. What the pack pass checks

- The PRD's parity list.
- Recipes appear in the pack's recipe viewer, without clashes.
- The log has no error or warning from the mod.
- Blocks and items draw correctly under the pack's renderer mod.
- A dedicated server, if the pack is played on one.

### 5. The declared NeoForge version comes from this pass

The lowest NeoForge build the mod declares is the pack's build, if the pass
succeeds on it; otherwise the build the mod was compiled against.

### 6. Fixes, not integrations

Breakage found in the pack is fixed in the slice that owns the code. New
integrations with other mods are out of scope (PRD).

## Consequences

**Positive**

- The player who asked gets a build that has run in their game.
- A cost problem shows at slice 7, not after release.

**Costs**

- Slice 10 cannot start without the pack's mod list, and needs the pack
  installed on the owner's machine.
- Measuring start time in a large pack is slow: six starts per pass.

## Alternatives Considered

- **A clean game only.** Rejected: it does not show the two unknowns.
- **Release as a beta and wait for reports.** Rejected while there is one
  known user who can be asked directly.
- **Set a limit now.** Rejected: there is no number yet to base one on.

## Scope Notes

- Shader packs are not part of this pass; a look under one is optional.
- The release steps themselves are ADR-011.

## Implementation Follow-ups

- Brief, Not Verified 8: the cost of the block states, answered by the two
  measurements.
