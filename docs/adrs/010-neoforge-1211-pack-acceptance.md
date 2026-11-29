# ADR-010: Acceptance Is Measured in a Real Pack

## Status

- 2026-11-28 — Amended — owner decision: the pack pass is done by the
  requesting player in her own pack, from a short list, with her logs read
  afterwards (last addendum). Decision 2's measurement in the pack becomes
  one start each way.
- 2026-11-28 — Accepted — owner decision: as proposed. Slice 10 started the
  same day with its clean-game half; the owner installs the requesting
  player's pack for the other half.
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

> **Addendum (2026-11-28, the requesting player's mod list):** The list
> arrived, about 150 mods managed in the CurseForge app. What it adds to
> this pass, each read from the mod's own source or listing unless marked:
>
> - **Performance mods are there:** FerriteCore and ModernFix, which compact
>   exactly the block-state tables the mod's cost sits in, and spark, a
>   profiler the measurement can use.
> - **Renderer:** Sodium with Iris, and five shader packs. Composite item
>   models and the fire tint are checked under Sodium; ModernFix's resource
>   loading options are checked against the item models (not verified).
> - **Mods that read the `minecraft:campfires` tag, which the braziers are
>   in:** Farmer's Delight and its add-ons heat a cooking pot or skillet over
>   one; Let's Do Farm & Charm cooks over one; Quark's elytra boost answers
>   to a lit signal-fire campfire block. Each is tried over a brazier.
> - **Create** names `minecraft:campfire` and `minecraft:soul_campfire`
>   outright for fan processing, so braziers are not fan catalysts. That is
>   left alone (PRD, Out of Scope).
> - **Moving structures:** Create Aeronautics on the Sable physics engine. A
>   brazier is tried on a moving structure: cooking, particles, and whether
>   its food survives (not verified).
> - **Viewers:** EMI for recipes and loot, Jade for the block tooltip.
> - **Not verified from source:** Paragliders, Supplementaries, Amendments.
>
> The pack runs NeoForge 21.1.268, which was two days old on the day of this
> addendum. The project's two-week rule keeps the port from compiling
> against a build that new, so the lowest build the mod declares is the one
> it is compiled against, and the pack's newer build satisfies it. Decision
> 5 is read that way.
>
> The copper content the pack already has is in ADR-008.

> **Addendum (2026-11-28, the first measurement, slice 7):** Decision 2's
> first pass is done, in a clean NeoForge 1.21.1 development game, three
> runs each way. The numbers, the method and the cause are in
> [the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md),
> slice 7 addendum. In short:
>
> - Loaded the way 1.21.1 loads a blockstate file's multipart list, the
>   mod added about 110 seconds and about 11.5 GiB to every start. That is
>   the problem this decision put the measurement in slice 7 to find.
> - The cost was the number of states times the number of model parts,
>   not the number of states alone. Decision 3 names fewer block states as
>   the remedy; for this cost it would not have been enough, and a remedy
>   that keeps every state was built instead: one shared model for each
>   floor-and-wall brazier block (ADR-007, addendum of the same day,
>   decision 6, which awaits the owner).
> - With it the mod adds about 3 seconds and about 230 MiB. That
>   remainder is the game's own tables for the mod's block states, and it
>   does follow their number. It is the figure decision 3 now applies to,
>   and the one the pack pass measures again beside the pack's
>   performance mods.
>
> `./gradlew runClient -PwithoutMod` starts the development game without
> the mod, for the "without" runs.

> **Addendum (2026-11-28, owner decision: who runs the pack pass):** The
> requesting player had loaded an early build into her pack and found no
> issue. The owner then decided that she runs the pack pass herself, from
> a short list, with the jar built from a fresh clone, instead of the pack
> being installed on the owner's machine.
>
> - **Decision 2 in the pack:** start time is read from her two logs, one
>   start with the mod and one without, so it has no spread. Memory is not
>   measured in the pack. The clean-game measurement of slice 7 stands as
>   the measured cost: three runs each way, with its spread.
> - **Decision 4** is checked from her notes, her screenshots and her log.
>   What her list does not reach (a moving Create structure, the elytra
>   boost, a dedicated server unless she plays on one) is reported as not
>   checked.
> - **Decision 3** is unchanged: the owner judges, on what was measured
>   and what she reports.

> **Erratum (2026-11-28, the owner's correction):** The build she had
> loaded was not an early one. It is the current file,
> `mcbraziers-1.2.0-neoforge-1.21.1.jar`, so the list is run on the file
> she already has. The decision itself is unchanged.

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
