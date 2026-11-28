# ADR-002: Build Stack for the NeoForge 1.21.1 Branch

## Status

- 2026-11-28 — Accepted — owner decision: the stack as proposed. Slice 2
  pins the exact builds on the day it starts and records them in the
  branch's tooling register. Nothing has been built with it yet.
- 2026-11-27 — Proposed — drafted with the port plan. This is the tooling
  proposal for the branch; the owner decides. Nothing has been built with it
  yet.

## Date

2026-11-27

## Context

The port branch needs a different stack from `main`: another loader, another
game version, another Java version. `docs/TOOLING.md` is the record of the
stack, and its rule is that only permissively licensed code is bundled into
the mod, that dev-only tools are exempt, and that the platform the mod runs
on is outside the rule.

Versions and licenses below were checked on 2026-11-27 against NeoForge's
Maven repository and the projects' own license files
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md), Evidence).
The project's practice is to pin a build only once it is two weeks old.

Governs slice 2 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. Platform: NeoForge 21.1 for Minecraft 1.21.1

Built against one exact NeoForge build: the newest that is at least two weeks
old on the day slice 2 starts. On 2026-11-27 that is 21.1.266, published
2026-11-12. License: LGPL-2.1. It is the platform, not bundled.

### 2. Build plugin: ModDevGradle

`net.neoforged.moddev`, the plugin NeoForge's own 1.21.1 starter project
uses, pinned exactly under the same age rule. On 2026-11-27 that is 2.0.148,
published 2026-09-29. License: LGPL-2.1. Dev-only.

### 3. Java 21

Language level, bytecode target and toolchain are Java 21, which Minecraft
1.21.1 requires. The Gradle daemon's Java version is pinned by
`gradle/gradle-daemon-jvm.properties`, as on `main`, with no download URLs: a
missing JDK fails the build.

### 4. Gradle

Keep the wrapper version the repository already pins if ModDevGradle works
with it. If not, use the version the starter project pins. Either way the
distribution checksum stays pinned, and CI checks the wrapper jar.

### 5. Names

Mojang's official names, which is NeoForge's default; the game runs on them
once installed. Mojang's license allows the name map for development and
forbids redistributing it; the mod ships none of it. Parchment's parameter
names are not added.

### 6. Layout

Keep the folders: `src/main`, `src/client`, `src/gametest`, `src/test`. The
mod is `main` plus `client`. The game tests are a second mod that the
game-test run loads and the release jar leaves out. If ModDevGradle does not
accept a mod made of two source sets, `client` folds into `main` as a package
behind a client-only mod class.

### 7. Metadata

`META-INF/neoforge.mods.toml` replaces `fabric.mod.json`: id, name, MIT, the
version from `gradle.properties`, the mixin files, and dependency ranges for
Minecraft and NeoForge. The lowest NeoForge build it declares is set in
slice 10, from what was tested.

### 8. Nothing new is bundled

The mod needs no library beyond NeoForge. Mixin and MixinExtras come with
NeoForge. There is no counterpart of Fabric API to depend on.

### 9. CI

The branch carries its own copy of the workflow: Java 21, running on pushes
to the port branch and on pull requests into it, with the same pinned actions
and wrapper check as `main`.

### 10. Review before first use

ModDevGradle downloads NeoForge's tools and runs them to prepare the game for
development. That is a new place where third-party code runs, so slice 2
reviews it before the first build and records the result in the branch's
`docs/TOOLING.md`.

## Consequences

**Positive**

- The stack is the one NeoForge maintains and documents for 1.21.1.
- No new bundled dependency, so the license rule is met without an exception.
- Keeping the folders keeps the diff against `main` readable and cherry-picks
  workable.

**Costs**

- A second toolchain on the owner's machine and in CI: Java 21 beside Java
  25.
- Two LGPL-2.1 tools in the development setup. Neither ships in the mod.
- On NeoForge, common code can see the game's client classes at compile time.
  The dedicated game-test server is what catches a wrong reference (ADR-004).

## Alternatives Considered

- **NeoGradle**, NeoForge's other Gradle plugin, which has a 1.21.1 starter
  project of its own. Not chosen: this stack follows the ModDevGradle starter
  project, and no need for the other plugin was found.
- **Architectury Loom** or a multi-loader template. Not chosen: they exist to
  build one source tree for several loaders, which ADR-001 rules out.
- **The newest NeoForge build, unpinned.** Rejected by the project's pinning
  and age rules.
- **Parchment names.** Not chosen: cosmetic, and one more thing to pin.
- **A single source set**, as the starter project has. Kept as the fallback
  in decision 6.

## Scope Notes

- The tooling register on the branch is the record of versions once this is
  accepted; this ADR records why.
- Test tooling beyond what is here is ADR-004.

## Implementation Follow-ups

- Brief, Not Verified 1 and 2: whether the repository's Gradle version and
  the two-source-set mod work under ModDevGradle. Slice 2 answers both.

> **Addendum (2026-11-28, slice 2 built):** Both work. Decision 4: the
> wrapper stays at Gradle 9.7.1. Decision 6: the mod is `main` plus
> `client`, and the fallback was not needed; the game tests as a second mod
> are still to be shown in slice 4. Decisions 1 and 2: the builds pinned on
> the day are NeoForge 21.1.266 and ModDevGradle 2.0.148. Decision 7: the
> mixin files are declared in the metadata from the slices that port their
> classes, 3 and 6. Detail: the build plan's slice 2 addendum and
> `docs/TOOLING.md`.
