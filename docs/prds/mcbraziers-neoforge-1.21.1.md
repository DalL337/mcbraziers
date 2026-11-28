# PRD: MC Braziers for NeoForge 1.21.1

## Status

- 2026-11-28 — Amended — the port branch was cut from release 1.2.0, so this
  PRD now names 1.2.0 as the build to match. The owner accepted the version
  naming (ADR-011) and the stack (ADR-002); no question remains open.
- 2026-11-28 — Amended — owner answers to Open Questions 1 to 5: 1.21.1 is
  required; the owner maintains the port; the copper recipes are the Fabric
  build's wherever another mod supplies copper bars and a copper nugget, as
  the requesting player's pack does, with ingot fallbacks elsewhere
  (ADR-008); the pack runs NeoForge 21.1.268. Question 6 remains open.
- 2026-11-27 — Draft — written from the port research of 2026-11-27, when the
  owner asked for the whole arc to be planned. Awaiting the owner's answers to
  the Open Questions.

## Summary

A second build of MC Braziers 1.2.0, for NeoForge on Minecraft 1.21.1. It is
the same mod: the same id, content and behaviour as the Fabric build for
Minecraft 26.3, except where 1.21.1 has no counterpart for something the
design uses. It is built on a long-lived branch of this repository and
published as extra files on the mod's existing listings.

The work is two ports at once: from Fabric to NeoForge, and from Minecraft
26.3 back to 1.21.1. The second is the larger. The design is in
[the port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), the
order of work in
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md), and each
slice's decision in ADR-001 to ADR-011 (`docs/adrs/`).

## Audience

- **Players and pack makers on NeoForge 1.21.1.** A request from one such
  player started this.
- The audiences of [the 1.0 PRD](mcbraziers-1.0.md) are unchanged: survival
  players and builders.

## Platform and Distribution

- Minecraft 1.21.1 on NeoForge 21.1, Java 21. The stack is decided in
  [ADR-002](../adrs/002-neoforge-1211-build-stack.md) and recorded in the
  branch's `docs/TOOLING.md`.
- The mod needs nothing but NeoForge: there is no counterpart of Fabric API to
  install.
- Published on the mod's existing listings, beside the Fabric build, as files
  marked NeoForge and 1.21.1
  ([ADR-011](../adrs/011-neoforge-1211-release.md)).
- License: MIT, unchanged. Nothing new is bundled into the jar. The 1.0 PRD's
  license addenda on tinting vanilla textures and recolouring them at load
  apply here as written.

## Requirements

### Parity with 1.2.0

[The 1.0 PRD](mcbraziers-1.0.md), with its amendments, the 1.1.0 additions
(growing fire pits, wall runs and corners) and 1.2.0's block-state cut
([ADR-012](../adrs/012-block-state-diet.md)), stays the specification. This
build must do everything it says: tiers, fire types, the Copper and Amethyst
Campfires, variants (copper aging, waxing, crying obsidian), the three
placements, cooking, fire damage, lighting and putting out, the water rules,
bars, and mining.

This PRD lists only what differs. Where it is silent, the 1.0 PRD rules.

### Same names

Block ids, item ids, block-state property names, and the `mcbraziers:braziers`
tag stay exactly as they are. Recipes written by packs, and the
[shader pack contract](../plans/shaders/brief-shader-pack-contract.md), keep
working by name.

### Differences forced by 1.21.1

Minecraft 1.21.1 predates the copper bars, copper chains, copper nugget and
copper torch flame that the 26.3 build borrows from vanilla.
[ADR-008](../adrs/008-neoforge-1211-copper-content.md) decides each row.

| The 26.3 build uses | On 1.21.1, this build |
|---|---|
| Vanilla copper bars, in all 8 aging and wax states, to craft copper braziers | The same recipes, wherever another mod adds copper bars under vanilla's ids, as Vanilla Backport does. Without one, copper ingots craft the plain copper brazier; aged ones come from aging, waxed ones from honeycomb. |
| A copper nugget in the Copper Campfire recipe | Any mod's copper nugget, by the `c:nuggets/copper` tag. Without one, a copper ingot. |
| Any vanilla chain, copper chains included, holds a hanging brazier | Any block in the `c:chains` or `minecraft:chains` tag, so copper chains hold it wherever a mod adds them |
| Vanilla's copper chain textures on hanging copper braziers | The vanilla chain texture, recoloured at load |
| Vanilla's green copper flame particle | The mod's own particle, vanilla's soul flame recoloured at load |

Nothing else a player can see or do should differ. If a slice finds another
difference it cannot avoid, the difference is added here before that slice is
accepted.

> **Addendum (2026-11-28, slice 8 built; the table confirmed against the
> build):** Each row is built as written. Three small things follow from the
> rows and are added here:
>
> - **Recipe ids.** The fallbacks are five recipes the Fabric build does not
>   have: `<result>_from_copper_ingots` for the plain copper brazier of each
>   fire, and `copper_campfire_from_copper_ingot`. A pack that removes or
>   replaces recipes by id sees them only in a game without copper bars or
>   a copper nugget.
> - **A particle id.** Copper fire's flame is `mcbraziers:copper_fire_flame`
>   here, where the Fabric build uses vanilla's `minecraft:copper_fire_flame`.
>   It has that flame's colours.
> - **Three pixels.** The recoloured chain has vanilla's later copper chain
>   colours, but not the single lighter pixel the exposed chain has, nor the
>   two the weathered one has.

## Quality

- `./gradlew build` on the branch compiles with no warnings and runs the unit
  tests and the headless game tests, locally and in CI
  ([ADR-004](../adrs/004-neoforge-1211-tests.md)).
- The Fabric build's client game tests, which photograph scenes in a real game
  window, have no counterpart on NeoForge 1.21.1. Their checks become a
  written list that the owner runs in game.
- The build is accepted in a clean NeoForge 1.21.1 game and in the requesting
  player's pack, with load time and memory measured
  ([ADR-010](../adrs/010-neoforge-1211-pack-acceptance.md)).

## Out of Scope

- New features: anything not in 1.2.0.
- Keeping the branch in step with later Fabric releases. The branch is frozen
  at 1.2.0 and takes fixes only
  ([ADR-001](../adrs/001-neoforge-1211-branch-of-this-repository.md)).
- Other loaders and versions: Fabric 1.21.1, Forge, NeoForge for 26.x. A
  Fabric 1.20.1 build is a separate, still open question.
- Running the Fabric jar through Sinytra Connector.
- Copper bars or a copper nugget of the mod's own. Where another mod adds
  them, the recipes use them (ADR-008).
- Integrations with other mods (cooking or automation mods that use
  campfires). Breakage found in the pack is fixed; new integrations are not
  added.
- Coloured light under shader packs. The packs match braziers by name, and
  the names don't change; nothing more is promised for 1.21.1.

## Done

- Every slice of the build plan is accepted.
- The parity list above has been checked in game on NeoForge 1.21.1, in a
  clean game and in the requesting player's pack.
- The jar is on the mod's listings, and the README says which file is for
  which game.

## Assumptions

Both confirmed by the owner on 2026-11-28:

- Minecraft 1.21.1 is required. NeoForge also publishes for 26.3; a NeoForge
  build for 26.3 would need only the loader half of this work.
- The owner builds and maintains the port in this repository.

## Open Questions

1. ~~Is 1.21.1 required, or could the requesting player use NeoForge for
   26.3?~~ Answered 2026-11-28, owner decision: 1.21.1 is required.
2. ~~Who maintains the port: the owner here, or someone else in a fork?~~
   Answered 2026-11-28: the owner, here (ADR-001).
3. ~~How are copper braziers crafted without vanilla copper bars?~~
   Answered 2026-11-28, owner decision: from the copper bars another mod
   adds, where one does, with the Fabric build's recipes unchanged; from
   copper ingots where none does (ADR-008).
4. ~~What replaces the copper nugget in the Copper Campfire?~~ Answered
   2026-11-28, owner decision: any mod's copper nugget, by tag; a copper
   ingot where there is none (ADR-008).
5. ~~Which mods and which NeoForge build does the requesting player's pack
   use?~~ Answered 2026-11-28: the mod list arrived (ADR-010, addendum), and
   the pack runs NeoForge 21.1.268.
6. ~~Version numbers and file names for port releases.~~ Answered
   2026-11-28, owner decision: as ADR-011 proposes, on 1.2.0. The first
   file is `mcbraziers-1.2.0-neoforge-1.21.1.jar`.
7. ~~Does the block-state cut land on `main` before the port starts?~~
   Answered 2026-11-27, owner decision: yes
   ([ADR-012](../adrs/012-block-state-diet.md)). The port is at parity with
   the release that carries the cut, not with 1.1.0.

## Risks

- **Size.** The mod is about three times the size it was when it moved to
  26.3, and several parts are rebuilt rather than renamed (brief, Mechanisms).
- **Block states.** The braziers have 87,808 block states between them,
  half of what they had before release 1.2.0 (ADR-012), and still more than
  three times vanilla 1.21.1's whole count. In a large 1.21.1 pack the cost
  in load time and memory is unknown until measured.
- **Lost automation.** Visual regressions on this branch are caught by eye.
- **Unverified points.** Nothing has been built yet. The brief lists what is
  taken from reading sources and still has to be shown by a build.
