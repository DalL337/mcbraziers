# ADR-004: Testing the Port Without Client Game Tests

## Status

- 2026-11-28 — Accepted — owner decision: as proposed. Slice 4 built the
  harness the same day (pull request #16).
- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision.

## Date

2026-11-27

## Context

The Fabric build is checked three ways: unit tests, 57 headless game tests,
and client game tests that open a real game window, build scenes and
photograph them. The client tests cover what the headless ones cannot: where
things are drawn, which particles appear, and placement by a real click
through the crosshair.

NeoForge 21.1 runs the game's own headless game tests. No counterpart of
Fabric's client game tests was found for it
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), Tests and
Not Verified 7). The project's test rules still apply: expected values come
from the specification, a new test is shown to fail once, and a check looks
at the effect where it shows.

Governs slice 4 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md), and how
slices 5 to 9 test their work.

## Decision

### 1. Headless game tests are ported

They move to the game's `@GameTest` under NeoForge's `@GameTestHolder`, in
the `gametest` source set, as a separate mod that is not shipped. They share
one empty structure.

### 2. One command runs everything

On the branch, `./gradlew build` runs the unit tests and the headless game
tests, locally and in CI. The game-test run is a dedicated server, so it also
fails when common code touches a client class.

### 3. Tests travel with the code they check

Each slice ports the tests for what it changes, in the same pull request. A
ported test keeps its expected values, because they came from the PRD and the
PRD has not changed. Each ported test class gets one mutation check, to show
the test still fails when the behaviour breaks on this version.

### 4. Client game tests are not ported

Their checks are kept in two forms:

- **Unit tests**, wherever the thing checked is plain arithmetic: the
  recolour mapping, the food layout numbers.
- **A written visual checklist**, one entry per scene of the four client
  scenarios, run by the owner in game. The Fabric build's screenshots are the
  reference. It runs in the slices that change what is drawn, and at
  acceptance.

### 5. The branch's check suite is written down

When slice 4 lands, the branch's list of check commands is recorded in the
project's verification rules, beside `main`'s.

## Consequences

**Positive**

- Behaviour stays guarded by the same 57 tests, against the same expected
  values.
- One command and one CI job, as on `main`.

**Costs**

- Visual regressions on the branch are caught by eye, not by a test run.
- Placement by a real click has no automated check here. The project's rule
  for aim-dependent behaviour is met by hand, from the checklist.
- The checklist costs the owner time at slices 7, 8 and 10.

## Alternatives Considered

- **Write a client test harness for NeoForge 1.21.1.** Rejected: a project of
  its own, for a branch that is frozen.
- **Skip visual checks.** Rejected: most of what players see of this mod is
  drawn, and the models and item models are the parts most changed by the
  port.
- **Compare screenshots with an outside tool.** Not chosen now: it still
  needs something to drive the game. Could be revisited if the checklist
  proves too slow.

## Scope Notes

- What "accepted in a pack" means is ADR-010.
- The recipe contract test's changes are ADR-009.

## Implementation Follow-ups

- Brief, Not Verified 7: slice 4 looks once more for client game-test support
  on NeoForge 1.21.1. If it exists, this ADR is amended before slice 5.

> **Addendum (2026-11-28, slice 4 built):** Looked for again in NeoForge
> 21.1.266 itself, and not found. Its development setup defines five kinds
> of run (client, server, data, game-test server, and unit tests with the
> game loaded), and its game-test code is server-side only. Decision 4
> stands, and this ADR is not amended. The branch's check suite (decision
> 5) is recorded in the project's verification rules.
