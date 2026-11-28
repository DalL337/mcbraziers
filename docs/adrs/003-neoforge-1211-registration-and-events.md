# ADR-003: Registration and Loader Wiring on NeoForge

## Status

- 2026-11-28 — Accepted — owner decision: as proposed. Slice 3 built it
  the same day (pull request #15).
- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision.

## Date

2026-11-27

## Context

On Fabric the mod registers its blocks, items, particle type and creative tab
with `Registry.register` while its classes load, and asks Fabric API for the
rest: extra blocks for the campfire block entity, copper aging, a command,
and the client hooks. NeoForge accepts registrations only during its registry
events, and offers its own form of each hook. Every hook the mod uses has a
NeoForge 21.1 counterpart
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), Loader
Mapping).

Governs slice 3 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. Registration goes through `DeferredRegister`

Blocks, items, the particle type and the creative tab are `DeferredRegister`
entries attached in the mod's main class. The maps keyed by `BrazierVariant`
and `BrazierFire` stay, holding deferred holders. Code asks a holder for its
object when it needs it, never while classes load.

### 2. Each Fabric hook becomes its NeoForge counterpart

One to one, as the brief's Loader Mapping table lists. No wrapper layer is
written to hide the loader: this branch is NeoForge only.

### 3. Copper aging is data

The aging order and the wax pairs are NeoForge data map files, not code.
Vanilla's own aging, honeycomb and axe code then handles the braziers.

### 4. Client registration lives in a client-only mod class

Common code never calls it and never names a client class.

### 5. Mixins stay mixins

The mod's hooks into vanilla keep using Mixin and MixinExtras, declared in
`neoforge.mods.toml`. No access transformer is added unless a slice shows it
is needed; each one is then recorded in that slice's ADR.

### 6. Ids do not change

Every registered id stays exactly as it is on Fabric.

### 7. This slice ports as far as the compiler requires

Method shapes change so `src/main` compiles and loads. Whether the braziers
then behave correctly is slice 5's question (ADR-005).

## Consequences

**Positive**

- Registration follows the loader's documented path.
- Aging needs no code, and a pack can read or override it like any data.

**Costs**

- Every use of a block or item changes from a field read to a holder call.
  The diff against `main` touches most files once.
- Anything that used a registered object early becomes lazy: the creative
  tab's icon and item list, and the campfire block entity's extra blocks.

## Alternatives Considered

- **Register by hand inside `RegisterEvent`.** Works; more code for the same
  result.
- **Keep the eager `Registry.register` calls.** Not possible: NeoForge's
  registries are closed outside the event.
- **A small layer hiding the loader**, so the two branches share registration
  code. Rejected: the branches do not share source (ADR-001), so the layer
  would have one user.

## Scope Notes

- Colour handlers, the particle provider and the sprite source are named in
  the mapping here and decided in ADR-006.
- Data generation is ADR-009.

## Implementation Follow-ups

- Brief, Not Verified 6: the compiler may find Fabric calls the first search
  missed. Slice 3 lists them in its plan addendum.

> **Addendum (2026-11-28, slice 3 built):** The compiler found no further
> Fabric call. It found seven game names the brief's mapping lacked; they
> are listed in the build plan's slice 3 addendum. Decision 4, the
> client-only mod class, is built in slice 6 with the client code.
