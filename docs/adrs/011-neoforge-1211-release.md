# ADR-011: Releasing the NeoForge 1.21.1 Files

## Status

- 2026-11-28 — Accepted — owner decision: the naming as proposed, on the
  release the port now starts from. The numbers below changed from 1.1.0 to
  1.2.0 for that reason and no other.
- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision on version numbers and file names (PRD Open Question 6).

## Date

2026-11-27

## Context

The mod has one released line, for Fabric on 26.3: `mcbraziers-1.2.0.jar`,
tagged `v1.2.0`, on GitHub and on the mod's listings, after 1.1.0 and 1.0.0.
With a second build there are two jars for the same release, and a reader of
a listing or the README must be able to tell which is theirs.

The port starts from release 1.2.0, which carries the block-state cut
(ADR-012).

The project's release practice stands: the jar is built from a fresh clone,
run outside the development setup before it ships, and the steps that cannot
be undone are the owner's.

Governs slice 11 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. The version says which features; the file name says which game

The port's first release is version `1.2.0`, because it is the 1.2.0 feature
set. Its file is `mcbraziers-1.2.0-neoforge-1.21.1.jar`.

### 2. A fix only on the port branch adds a fourth number

`1.2.0.1`, then `1.2.0.2`. The first three numbers always name the feature
release the two builds share.

### 3. Tags carry the same suffix

`v1.2.0-neoforge-1.21.1` on the port branch.

### 4. Same listings

The jar is uploaded to the mod's existing listings, marked NeoForge and
1.21.1, and to a GitHub release of its own tag. No second listing is opened.

### 5. Existing Fabric files keep their names

`mcbraziers-1.2.0.jar` and the earlier Fabric files are not renamed. Whether
later Fabric files add the loader and game to their names is left for the
next Fabric release.

### 6. The READMEs say which file is for which game

`main`'s README gains a table of builds. The port branch's README describes
the NeoForge build and its install steps. The release notes list the
differences from the Fabric build (PRD, Differences forced by 1.21.1).

### 7. The version's locations are listed before the bump

Slice 11 lists every file on the branch that carries the version, and the
bump changes them in one commit, last.

### 8. Built clean, run clean, shipped by the owner

The jar is built from a fresh clone of the port branch and started in a game
outside the development setup. The owner pushes the tag and makes the
uploads.

## Consequences

**Positive**

- One version number means one feature set on every loader.
- A file name alone tells a player whether the jar is theirs.

**Costs**

- Two naming styles sit side by side until the Fabric files change theirs.
- A four-part version is unusual.
- The port branch's version reads 1.2.0 from its first commit, long before
  its first release. Until then it names what the branch is at parity with.

## Alternatives Considered

- **A separate listing for the NeoForge build.** Rejected by ADR-001: it is
  the same mod.
- **Put the game in the version**, such as `1.2.0+1.21.1`. Not chosen: a `+`
  is awkward in tags and URLs, and the listings have their own fields for
  loader and game.
- **Number the port separately**, starting at `1.0.0`. Rejected: the same
  features would carry two numbers.

## Scope Notes

- What must be true before release is ADR-010.

> **Addendum (2026-11-28, release prepared ahead of slice 10, on the
> owner's decision):** Built on pull request #22, with nothing published:
>
> - **Decision 1.** The jar is named `mcbraziers-1.2.0-neoforge-1.21.1.jar`
>   by the build. The version stays `1.2.0`, so there is no number to bump
>   for this release.
> - **Decision 6.** The port branch's README describes the NeoForge build,
>   and the release notes are `docs/releases/v1.2.0-neoforge-1.21.1.md`.
>   `main`'s table of builds is still to do, on that branch.
> - **Decision 7.** The version's locations are listed in
>   [the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md),
>   slice 11 addendum: one place sets the number, and two documents name
>   the file.
>
> Decisions 3, 4 and 8 wait for slice 10 and for the owner.
