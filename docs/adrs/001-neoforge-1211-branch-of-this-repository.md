# ADR-001: The NeoForge 1.21.1 Build Is a Long-Lived Branch of This Repository

## Status

- 2026-11-28 — Accepted — owner decision: Minecraft 1.21.1 is required,
  and the owner maintains the port. It therefore lives here, on its own
  branch, as decided below; the fork and NeoForge-for-26.3 alternatives do
  not apply.
- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision and the answers to PRD Open Questions 1 and 2.

## Date

2026-11-27

## Context

A player on NeoForge for Minecraft 1.21.1 asked for MC Braziers. The
repository builds one thing: the mod for Fabric on Minecraft 26.3. The
question was whether a NeoForge 1.21.1 build is a new mod with a new
repository, or stays here.

The two builds differ in loader and in game version. Between 1.21.1 and 26.3
the game changed in five ways the code relies on
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), Two Ports
at Once), so the two cannot share source files as they stand. The mod already
has its listings, and mod sites hold many files per project, each marked with
its loader and game version.

Governs slice 1 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. Same mod

The NeoForge 1.21.1 build is MC Braziers: the same mod id (`mcbraziers`),
name, license and listings. It is not a new mod.

### 2. Same repository, its own branch

It lives on a long-lived branch of this repository, `mc/1.21.1-neoforge`, cut
from `main` once the planning documents are merged.

### 3. The branches never merge

`mc/1.21.1-neoforge` is never merged into `main`, and `main` is never merged
into it. A fix that applies to both is cherry-picked across with
`git cherry-pick -x`, so each copy names its origin.

### 4. Port work branches from the port branch

Each slice of port work is its own branch, cut from `mc/1.21.1-neoforge` and
merged back into it by pull request. This is the project's one-unit-one-branch
rule with the port branch standing in for the default branch. The project's
git rules get a dated addendum saying so when this ADR is accepted.

### 5. Frozen at 1.1.0

The port branch carries the 1.1.0 feature set and takes fixes only. Bringing
a later release to it is a new decision, with its own ADR.

> **Addendum (2026-11-28, the branch is cut):** `mc/1.21.1-neoforge` was cut
> from release 1.2.0, the Fabric release that carries the block-state cut
> (ADR-012, decision 4). Read "1.1.0" in this decision as "1.2.0": that is
> the feature set the branch carries and is frozen at.

### 6. Where the documents live

The PRD, brief, build plan and ADRs for the port are merged to `main` before
the branch is cut, so the branch starts with them. After the cut, records of
port work are written on the port branch: status ledgers, plan addenda, and
the tooling register's entries for the port's stack. `main` carries a pointer
to the branch in its README and tooling register.

## Consequences

**Positive**

- One history. A fix made on either side can be cherry-picked to the other.
- One issue tracker, one license file, one set of listings.
- `main` is untouched by the port.

**Costs**

- Two build setups to keep working, and two CI configurations.
- Every later fix is considered twice.
- Documents diverge between the branches after the cut. A reader must know
  which branch they are on.
- Switching one checkout between the branches swaps Java 25 for Java 21 and
  re-imports the project in the editor. A second working tree for the port
  avoids this.

## Alternatives Considered

- **A new repository.** Rejected: no shared history, so no cherry-picks, and
  issues, releases and the README split in two for one mod.
- **A fork owned by someone else.** The right shape if someone other than the
  owner maintains the port (PRD Open Question 2). It is this same decision in
  another account; nothing else here changes.
- **One source tree for both loaders** (a shared module plus a module per
  loader). Rejected: it needs both builds on the same game version.
- **One source tree for both game versions**, with version-conditional code.
  Rejected: the gap covers render states, item definitions, game tests,
  copper content and the game's renaming, which is most of the client code
  and all of the generated assets.
- **Sinytra Connector**, which runs Fabric mods on NeoForge. Rejected: it
  loads Fabric mods built for the same game version, so it would still need a
  1.21.1 build, and its 1.21.1 line is a beta (checked on Modrinth,
  2026-11-27).
- **NeoForge for 26.3 instead.** NeoForge publishes for 26.3. If the
  requesting player could use it, only the loader half of the work would be
  needed. Open Question 1 asks; this ADR assumes the answer is no.

## Scope Notes

- The stack is ADR-002. Version numbers, file names and tags are ADR-011.
- A Fabric 1.20.1 build, an open question of its own, would follow this
  pattern if it is taken up; this ADR does not decide it.
