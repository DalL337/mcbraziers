# ADR-012: Cut the Brazier Blocks' State Count

## Status

- 2026-11-27 — Accepted — owner decision: both cuts, A and B. Decision 2
  below was proposed as "not now" and is changed to "do it, after A".
  The work is two slices
  ([build plan](../plans/blockstates/block-state-diet-build-plan.md)).
- 2026-11-27 — Proposed — drafted at the owner's request to cut the count
  "where we can". Awaiting the owner's choice of how far to go.

## Date

2026-11-27

## Context

The mod's 14 brazier blocks have 12,288 block states each, 172,032 in all,
against 35,723 for the whole of vanilla Minecraft 26.3. Measured on the
headless test server, those states hold about 69 MB, a fifth of the server's
live memory. A client holds them again. About half of the states can never
occur: wall and hanging braziers are always closed, and hanging braziers
never connect
([block-state brief](../plans/blockstates/brief-block-state-diet.md)).

The cut has to respect three things: worlds saved by the released Fabric
builds, the shader pack contract, and the planned NeoForge 1.21.1 port,
which carries its blockstate files from `main`.

## Decision

### 1. Merge `placement` and `closed` into one property

`placement` gets four values: `floor`, `floor_closed`, `wall`, `ceiling`.
`closed` is removed. Each brazier block drops from 12,288 states to 8,192,
and the mod from 172,032 to 114,688. No block id, item, recipe, loot table
or model changes.

### 2. The hanging brazier becomes its own block

After decision 1, each brazier gets a second block for hanging, with the
campfire's properties and `fire` and nothing else: 128 states. The first
block loses the `ceiling` value and keeps 6,144. Together that is 6,272 per
brazier, every state that can occur, and 87,808 for the mod. The 14 new
blocks have no items of their own: the same brazier item places either
block. Their ids are settled when that slice starts.

### 3. A test pins the count

A test asserts each brazier block's state count, with the expected number
written from this ADR: 8,192 after decision 1; 6,144 and 128 after
decision 2. Adding a property then fails the build until this ADR is
amended, which turns "ask before adding a property" into a check.

### 4. It lands on `main`, before the port branch is cut

The cut is made in the Fabric build, where the model generator and the
client game tests can show that nothing looks different. It ships as the
next Fabric release. The NeoForge 1.21.1 port starts from that release
(ADR-001).

### 5. Saved worlds are named in the release notes

In existing worlds, closed floor braziers load open, with their food still
on them, and hanging braziers load as floor braziers where they hang, to be
placed again. The release notes say both.

## Consequences

**Positive**

- Half of the mod's block states go, about 36 MB on a server by the brief's
  estimate, with no change a player can see in a new world.
- No state is left that the mod cannot produce.
- Wall braziers in existing worlds are untouched.
- The count can no longer grow unnoticed.

**Costs**

- Two visible changes in existing worlds: closed floor braziers open once,
  and hanging braziers have to be placed again.
- 14 new block ids, with their loot tables, aging and wax pairs, tags and
  blockstate files.
- Every place that reads `placement` or `closed` changes: the block, the
  model generator, 14 blockstate files, and the test files that mention
  them.
- The port's documents speak of 1.1.0; they move to the release that carries
  this.

## Alternatives Considered

- **Stop after decision 1** (the brief's cut A alone). 114,688 states and
  about 42 MB, with no new ids and hanging braziers in existing worlds left
  alone. This was the proposal; the owner chose to go further.
- **Three blocks per brazier** (cut C). The same count as B for twice the
  new ids, and wall braziers in existing worlds break as well.
- **One 49-value property** (cut D). The same count with no new ids, but
  every placement, grate and join would be one value of one long list, in
  the code and in the blockstate files.
- **Cut only on the port branch.** Rejected: the port carries `main`'s
  blockstate files and has no model generator.
- **Leave it.** A pack that carries a state-compacting mod already pays less
  than the measured cost. Rejected because the owner asked for the cut and
  the first third costs little.

## Scope Notes

- The campfire's own four properties and `fire` are out of reach
  (brief, Where the Count Comes From).
- A floor brazier holding food does not close itself (owner decision,
  2026-11-27). The changes in decision 5 happen once and are left as they
  are.

## Implementation Follow-ups

- Try a world saved by 1.1.0 on the changed build before release: the
  loading behaviour in decision 5 is from the game's source, not from a
  test.
- The client's share of the cost has not been measured.

> **Addendum (2026-11-28, delivery):** Both decisions were delivered by
> PR #9 and ship as release 1.2.0. The first follow-up above is still open
> at release: the saved-form test covers the game's loader, and no world
> saved by 1.1.0 was available to load. The release notes state the two
> changes of decision 5 and tell players to back up first.
