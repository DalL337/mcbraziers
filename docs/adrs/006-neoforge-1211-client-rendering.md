# ADR-006: Client Rendering Without Render States

## Status

- 2026-11-28 — Accepted — owner decision: as proposed. Slice 6 built it the
  same day (pull request #18).
- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision.

## Date

2026-11-27

## Context

The mod's client code does four things: tints copper fire, recolours a
vanilla flame purple while textures load, gives the amethyst flame particle
something to draw, and moves the food vanilla's campfire renderer draws onto
the brazier's grate. On 26.3 each uses an API that 1.21.1 does not have in
that form: tint sources, the newer sprite classes, and render states
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), Game
Mapping and Mechanisms, Client).

The 1.0 PRD's license addenda bind this code: the mod may tint vanilla
textures and recolour them at load, and ships no Mojang image.

Governs slice 6 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. Tints are colour handlers

One block colour handler and one item colour handler, registered through
NeoForge's event, returning the values `FireTint` already holds.

### 2. Recolouring at load stays

`RecoloredSprite` is rewritten on 1.21.1's sprite API and registered through
NeoForge's event. The mod still ships only colour ramps. The pixel mapping is
a pure function and has a unit test, because 1.21.1 stores pixel bytes in a
different order.

### 3. Food layout is one mixin on the renderer

A single mixin on `CampfireRenderer.render` places the food, reading the
layout from the block entity's block state. The added field on the render
state, and its interface, are dropped.

### 4. The particle provider is registered through NeoForge's event

The amethyst flame keeps using vanilla's flame particle with the recoloured
sprite.

### 5. Client code stays on the client

All of this lives in the client source set and is reached only from the
client-only mod class (ADR-003).

## Consequences

**Positive**

- The food layout gets simpler: one mixin and no added state.
- The license position is unchanged.

**Costs**

- `RecoloredSprite` is a rewrite, not a rename.
- The checks that proved these on Fabric were client game tests. Here the
  recolour mapping has a unit test and the rest is on the visual checklist
  (ADR-004).

## Alternatives Considered

- **A brazier renderer of the mod's own.** Rejected: braziers use vanilla's
  campfire block entity so that cooking, smoke and food drawing come from
  vanilla; a separate renderer needs a separate block entity.
- **Ship recoloured textures.** Rejected: forbidden by the PRD's license
  rule.
- **Tint the flame purple instead of recolouring it.** Rejected for the
  reason recorded on Fabric: a tint multiplies colours and the soul flame has
  almost no red.

## Scope Notes

- Render types and item models are ADR-007.
- The copper flame particle and the chain's colours use decision 2's
  mechanism and are decided in ADR-008.

> **Addendum (2026-11-28, slice 6 built):** Built as decided. Two details
> the build settled. Decision 2: the pixel mapping is its own class,
> `RecolourRamp`, so that its unit test needs no game. Decision 1: the
> item colour handler is registered for the 15 items whose Fabric
> definitions carry the copper tint. It has nothing to tint until slice 7
> gives those items models. Where food is drawn (decision 3) was not looked
> at in this slice; it is a hand check in slice 7.
