# Build Plan: NeoForge 1.21.1 Port

## Status

- 2026-11-29 — Slice 10 merged — pull request #23, on the owner's word.
  The owner checked the three `placement` entries by hand in the pack and
  took the dedicated server off the slice's list. Left: the owner's
  review of the clean-game checklist's pairs, then the release.
- 2026-11-29 — Slice 10, pack pass accepted — the owner accepted the
  numbers and the pack pass. The elytra boost, a moving Create structure,
  the skillet and Jade's tooltip are recorded as not checked. Still open
  in the slice: whether
  the requesting player plays on a dedicated server, and the owner's
  review of the clean-game checklist.
- 2026-11-29 — Slice 10, the pack pass seen through — the owner watched
  the requesting player's session: the copper recipes craft and show in
  JEI and EMI, food cooks, a Farmer's Delight pot heats, doused fires
  relight in their colours, and Photon draws the coloured light. Not
  tried: the elytra boost. Awaiting the owner's acceptance.
- 2026-11-29 — Slice 10, the pack's pictures — two screenshots from the
  requesting player's game: every brazier placement, both campfires and
  the brazier item draw correctly, braziers hang on copper-coloured
  chain, and a Farmer's Delight cooking pot heats over a brazier. Still
  from her: the recipes crafted and in the recipe viewer, food cooking,
  and whether she plays on a server.
- 2026-11-28 — Slice 10, the pack's logs read — the requesting player
  sent two logs, one start with the mod and one without. The current jar
  loaded in her pack on NeoForge 21.1.268, no warning or error names the
  mod, the copper recipes loaded against her pack's bars and nugget, and
  the start was no slower with the mod. Her notes and pictures are still
  to come, and the owner's judgement of the numbers.
- 2026-11-28 — Slice 10 started — the owner accepted ADR-010. The
  clean-game half comes first: a first, machine-made pass of the visual
  checklist, each picture beside its Fabric reference, for the owner to
  review. The pack half waits for the owner to install the requesting
  player's pack.
- 2026-11-28 — Release preparation merged — pull request #22, on the
  owner's word.
- 2026-11-28 — Release prepared — ahead of slice 10, on the owner's
  decision: the jar's file name, the branch's README for the NeoForge
  build and the release notes (pull request #22). Nothing is tagged or
  uploaded. Slice 10, the pack, is still to do and comes before the
  release.
- 2026-11-28 — Slice 9 merged — pull request #21, on the owner's word.
- 2026-11-28 — Slice 9 built — the loot tables, tags and names are
  generated too, by the same data run as the recipes, and are text for
  text the files that were carried (pull request #21). Next is slice 10,
  the pack: it needs ADR-010 accepted and the requesting player's pack on
  the owner's machine.
- 2026-11-28 — Slice 8 merged — pull request #20, on the owner's word, who
  kept the fallback recipes' ids as proposed.
- 2026-11-28 — Slice 8 built — the copper tier is whole: braziers hang
  from either chains tag, copper fire has its own flame, hanging copper
  braziers have copper-coloured chains, and the copper recipes load where
  another mod supplies copper bars and a nugget, with ingot fallbacks
  where none does (pull request #20). The owner accepted ADR-009 and
  chose to port the recipe generator in this slice, so the recipes, the
  recipe contract test and the recipe game tests are back; slice 9 keeps
  the loot, tag and language generators.
- 2026-11-28 — Slice 7 merged — pull request #19, on the owner's word, who
  accepted the shared model with it (ADR-007, decision 6).
- 2026-11-28 — Slice 7 built — the models draw on 1.21.1, and the client
  log has no missing model or texture from the mod (pull request #19).
  The first measurement found the cost ADR-010 was looking for: loaded
  the game's way, the braziers took about 11.5 GiB of memory and 110
  seconds at every start. One shared model for each brazier block brings
  that to about 230 MiB and 3 seconds. Acceptance is the owner's: the
  look, by the visual checklist, and the numbers.
- 2026-11-28 — Slice 6 built — the client code compiles and runs: the
  copper tint, the purple recolour at load, the amethyst flame particle
  and the food mixin (pull request #18). What the client still draws
  wrong is model work for slice 7. In the one development run, loading
  the models took about two minutes; slice 7 measures it.
- 2026-11-28 — Slice 5 built — the 51 game tests for the braziers'
  behaviour pass on 1.21.1 with their expected values unchanged; food
  stays on a brazier whose block changes into another brazier; the loot
  tables are rewritten for 1.21.1 and back in the jar (pull request #17).
  Slice 4's acceptance still waits on the owner reading the visual
  checklist.
- 2026-11-28 — Slice 4 built — `./gradlew build` runs the unit tests and
  the headless game tests, locally and in CI, and the visual checklist is
  written (pull request #16). The owner chose a conversion script for the
  loot tables, at the start of slice 5.
- 2026-11-28 — Slice 3 built — the common code compiles against 1.21.1 and
  the mod loads on a dedicated server with every id unchanged (pull request
  #15). The carried loot tables turned out to be unreadable on 1.21.1; how
  they are written again is a decision for the owner before slice 5.
- 2026-11-28 — Slice 2 built — the branch builds an empty NeoForge 1.21.1
  mod that loads on a client and on a dedicated server (pull request #14).
  The repository's Gradle version and the two-folder mod both work.
- 2026-11-28 — Slice 1 built — `mc/1.21.1-neoforge` was cut from release
  1.2.0. The owner accepted the stack (ADR-002) and the version naming
  (ADR-011). The slices' counts now describe 1.2.0.
- 2026-11-28 — Amended — owner decisions recorded: 1.21.1 is required and
  the owner maintains the port (ADR-001 accepted); the copper recipes use
  the copper bars and nugget other mods add, with ingot fallbacks (ADR-008
  accepted). Slice 8 is rewritten for that. The requesting player's mod
  list and NeoForge build arrived (ADR-010, addendum).
- 2026-11-27 — Draft — derived from the draft PRD
  (`docs/prds/mcbraziers-neoforge-1.21.1.md`) and the port brief. Awaiting the
  owner's review, and the PRD's open questions.

## Scope

Everything between today's repository (Fabric, Minecraft 26.3) and a released
NeoForge 1.21.1 jar, in eleven slices, foundations first. The design is in
[the port brief](brief-neoforge-1211-port.md). Each slice rests on one ADR,
with the same number, and does not start until that ADR is accepted.

How the slices fit together:

- **Slices 1–2** give the port a home and a working build with nothing in it.
- **Slices 3–5** bring the mod up on a dedicated server: it loads, the tests
  can run, and the braziers behave.
- **Slices 6–7** bring up the client: the code that draws, then the models it
  draws.
- **Slices 8–9** settle what 1.21.1 lacks and regenerate the data.
- **Slices 10–11** are the final touches: acceptance in a real pack, and the
  release.

Code and resources come back in stages. From slice 2 the build compiles only
what has been ported, and each slice re-admits the folder it ports, so the
build and CI are green at the end of every slice.

**Before slice 1:** the brazier blocks' state count was cut on `main` and
released there as 1.2.0 ([ADR-012](../../adrs/012-block-state-diet.md)). The
port branch is cut from that release, and these documents describe 1.2.0.

Each slice ends with the branch's check suite (set up in slice 4) and stops
for owner review. A slice's findings are added to this plan as a dated
addendum under that slice, as in the earlier build plans.

| Slice | Rests on |
|---|---|
| 1 — The branch | [ADR-001](../../adrs/001-neoforge-1211-branch-of-this-repository.md) |
| 2 — Build foundation | [ADR-002](../../adrs/002-neoforge-1211-build-stack.md) |
| 3 — Common code loads | [ADR-003](../../adrs/003-neoforge-1211-registration-and-events.md) |
| 4 — Test harness | [ADR-004](../../adrs/004-neoforge-1211-tests.md) |
| 5 — Brazier behaviour | [ADR-005](../../adrs/005-neoforge-1211-brazier-behaviour.md) |
| 6 — Client rendering | [ADR-006](../../adrs/006-neoforge-1211-client-rendering.md) |
| 7 — Models and item models | [ADR-007](../../adrs/007-neoforge-1211-models.md) |
| 8 — Copper content | [ADR-008](../../adrs/008-neoforge-1211-copper-content.md) |
| 9 — Data and generators | [ADR-009](../../adrs/009-neoforge-1211-data-and-generators.md) |
| 10 — Pack acceptance | [ADR-010](../../adrs/010-neoforge-1211-pack-acceptance.md) |
| 11 — Release | [ADR-011](../../adrs/011-neoforge-1211-release.md) |

## Slice 1 — The Branch

**Goal:** the port has a home, and the planning documents are in it.

**Tasks**
- ~~The owner answers PRD Open Questions 1 and 2.~~ Answered 2026-11-28:
  1.21.1 is required, and the owner maintains the port.
- Merge these planning documents to `main`.
- Cut `mc/1.21.1-neoforge` from release 1.2.0 and push it.
- Bring the port's documents up to 1.2.0: its blocks, tests and counts.
- Record, in the project's git rules, that port work branches from the port
  branch and merges back to it by pull request (ADR-001, decision 4).
- ~~Choose how to work on two branches with different Java versions.~~
  Decided 2026-11-28, owner: a second working folder for the port.

**Tests:** none; no code changes.

**Acceptance:** the branch is on the remote at `main`'s commit, with the PRD,
brief, plan and ADRs in it. ADR-001 is accepted.

> **Addendum (2026-11-28, slice 1 built):** `mc/1.21.1-neoforge` is on the
> remote at `2587754`, the commit tagged `v1.2.0`. ADR-001, ADR-002, ADR-008
> and ADR-011 are accepted; the rest stay proposed until their slices.
>
> The port's documents were brought up to 1.2.0 on a slice branch cut from
> the port branch, each number counted from the tree: 35 blocks (14
> braziers in two blocks each, 5 bars, 2 campfires), 57 headless game tests
> in 11 classes, 35 blockstate files and 35 loot tables.
>
> The project's git rules now say that port work branches from the port
> branch. The owner chose a second working folder for the port, on the same
> repository, so the Fabric folder keeps Java 25 and the port's folder moves
> to Java 21 in slice 2.
>
> Not done here, by ADR-001 and ADR-011: `main`'s pointer to the branch. Its
> tooling register gets one when the branch has a stack (slice 2), and its
> README gets the table of builds at the port's release (slice 11).

## Slice 2 — Build Foundation

**Goal:** an empty NeoForge 1.21.1 mod with the id `mcbraziers` builds, starts
a client and a dedicated server, and passes CI on the branch.

**Tasks**
- The owner accepts or changes the stack in ADR-002. The branch's
  `docs/TOOLING.md` records it, with licenses.
- Security review of the new toolchain before its first run: what it
  downloads, what it runs during a build, what is pinned. Recorded in
  `docs/TOOLING.md` beside the CI review.
- Replace the build files. Pin NeoForge and the Gradle plugin to exact
  versions that pass the two-week age rule on the day.
- Java 21: toolchain, bytecode level, and the Gradle daemon's Java version.
- Try the repository's Gradle wrapper version first; fall back to the starter
  project's (brief, Not Verified 1).
- `META-INF/neoforge.mods.toml` replaces both `fabric.mod.json` files.
- Declare the source sets (`main`, `client`, `gametest`, `test`) and try a mod
  made of `main` and `client` (brief, Not Verified 2). The build compiles one
  new mod class and nothing else yet.
- Leave these resources out of the jar until their slice: the atlas files
  (slice 6), `assets/mcbraziers/items` (slice 7), generated recipes and their
  advancements (slice 9).
- CI on the branch: Java 21, runs on pushes to the port branch and on pull
  requests into it, with the same pinned actions and wrapper check as `main`.

**Tests**
- `./gradlew build` succeeds with no warnings.
- `./gradlew runClient` reaches the title screen with MC Braziers in the mod
  list. `./gradlew runServer` starts and stops cleanly.

**Acceptance:** all of the above, CI green on the branch, the register
updated, and Not Verified items 1 and 2 answered in an addendum here.

> **Addendum (2026-11-28, slice 2 built):** The branch builds an empty
> NeoForge 1.21.1 mod with the id `mcbraziers`, and it loads on a client
> and on a dedicated server. Pull request #14. The pins are NeoForge
> 21.1.266 and ModDevGradle 2.0.148, the same builds as the day before; the
> newer ones were under two weeks old. The stack, its licenses and the
> review of the toolchain, written before its first run, are in
> `docs/TOOLING.md`.
>
> **Not Verified 1: answered, yes.** The repository's Gradle 9.7.1 wrapper
> works with ModDevGradle 2.0.148, so the starter project's 9.2.1 was not
> needed. The folder's path has spaces, and that caused no problem.
>
> **Not Verified 2: half answered, yes for `main` plus `client`.** A
> throwaway class in `src/client`, marked as a client-only entry point of
> the same mod, compiled against the game's client code, went into the jar,
> loaded in the development client and stayed out of the dedicated server.
> It was then removed. So the layout stays, and `client` does not fold into
> `main` (ADR-002, decision 6). The game tests as a second mod are slice 4's
> half.
>
> **Tests, run on 2026-11-28:**
>
> - `./gradlew clean build`: passed with no warnings. The jar holds one
>   class, the metadata, the license and 854 asset files.
> - `./gradlew runServer`: "MC Braziers 1.2.0 (mcbraziers)" in the mod
>   list, "Done", and a clean stop after `stop`.
> - `./gradlew runClient`: the title screen, showing "NeoForge 21.1.266
>   (3 mods)"; the log's mod list names MC Braziers; no warning or error
>   from the mod.
> - CI on pull request #14: passed, with the build taking 49 seconds (run
>   46154470492). When the plugin sees it is in CI it applies NeoForge's
>   ready-made patches to the game instead of decompiling it, so CI is
>   quicker than a first local build.
>
> **Where the build differs from the tasks as written:**
>
> - Loot tables and tags also stay out of the jar, until slice 3 admits
>   them. Tags that name blocks nobody has registered fail to load.
> - The mixin files are not declared in the metadata yet. Their classes
>   are not compiled until slices 3 and 6, and each file is declared when
>   its slice ports it.
> - JUnit is out of the build until slice 4 brings the unit tests back.
>   Until then `./gradlew build` compiles and packages only.
> - `gametest` is declared and nothing more. Its classpath, its mod and its
>   run belong to slice 4.
> - The Fabric build file's unused `maven-publish` plugin was not carried
>   over.
>
> **For later slices:**
>
> - Slice 3: the metadata file is filled in by the build, so a dollar sign
>   followed by a brace anywhere in it, even in a comment, breaks the build.
> - Slice 4: a development server needs no `eula.txt`. The server only
>   reads the terminal because `build.gradle` connects it; the game-test
>   run does not need that.
> - Slice 6: a second mod class limited to the client is accepted for the
>   same mod id, which is ADR-006's design.
> - Slice 11: the jar is still named `mcbraziers-1.2.0.jar`, like the
>   Fabric file, and the README still describes the Fabric build.
> - Any fresh machine or CI cache: the first build prepares the game in
>   about four minutes, and the first run downloads 790 MiB of assets once.
> - Until every folder is ported: VS Code's default Gradle importer ignores
>   the build's leave-out rules and compiles the Fabric files anyway, which
>   showed as 571 errors in the editor. With `java.gradle.buildServer.enabled`
>   set to `off` for the folder, the editor follows the build and shows
>   none (checked on 2026-11-28 after a clean of the Java workspace). The
>   setting is local: `.vscode/` is not in the repository.

## Slice 3 — Common Code Loads

**Goal:** `src/main` compiles against 1.21.1, and the mod loads on a dedicated
server with every block, item, the particle type, the creative tab and the
command registered under their existing ids.

**Tasks**
- Re-admit `src/main/java`.
- Renames: `Identifier` to `ResourceLocation`, the nullness annotations, and
  the other names in the brief's Game Mapping table.
- Change method shapes as far as the compiler requires. Behaviour is proven
  in slice 5, not here.
- Registration through `DeferredRegister`; the campfire block entity's extra
  blocks and the command through NeoForge's events (ADR-003).
- Point the splash-water mixin at `ThrownPotion.dowseFire`.
- Two stand-ins until slice 8: hanging support reads the `c:chains` tag, and
  copper fire's flame particle is the soul flame.
- Add the two aging data map files. Admit the generated loot tables and tags.
- Note every Fabric call the compiler finds that the brief's Loader Mapping
  table missed (brief, Not Verified 6).

**Tests**
- `./gradlew build` with no warnings.
- `./gradlew runServer` starts with no error from the mod, and the log's list
  of `mcbraziers` ids matches the mod's id list: 35 blocks and 63 items.
  Slice 4 turns this into a game test.

**Acceptance:** the server check passes; the ids are unchanged.

> **Addendum (2026-11-28, slice 3 built):** `src/main` compiles against
> Minecraft 1.21.1, and the mod loads on a dedicated server with every
> block, item, the particle type, the creative tab and the command under
> its Fabric id. Pull request #15. The owner accepted ADR-003 the same day.
>
> **Tests, run on 2026-11-28:**
>
> - `./gradlew clean build`: passed with no warnings; 26 classes.
> - `./gradlew runServer`: the mod loads with no error or warning of its
>   own.
> - Ids: the server's registries, written out with
>   `/neoforge dump registry`, were compared with the Fabric build's files
>   (its blockstate, item-definition and particle files). Blocks 35 of 35,
>   items 63 of 63, the particle type and the creative tab; none missing,
>   none extra. `help brazier` shows the command.
> - Tags: `mcbraziers:braziers` holds its 28 blocks, and a hanging iron
>   brazier is also in `minecraft:campfires`, `mineable/pickaxe` and
>   `needs_stone_tool`.
> - The data maps and the mixin were each checked by breaking them on
>   purpose. With a wrong block id in `oxidizables.json` the server logs
>   that it could not read the data map. With the mixin aimed at 26.3's
>   method name the game stops at launch. Both were restored.
> - CI on pull request #15: passed, with the build taking 48 seconds (run
>   46158211498).
>
> **Not Verified 6: answered.** The compiler found no Fabric call the brief
> missed. It did find game names the brief's Game Mapping lacks:
>
> | 26.3 | 1.21.1 |
> |---|---|
> | `PushReaction.IMMOVEABLE` | `PushReaction.BLOCK` |
> | `SoundType.IRON` | `SoundType.METAL`, which 1.21.1's iron bars use |
> | `ItemTags.DOUSES_CAMPFIRES` | Not there. A shovel puts a campfire out through NeoForge's `ItemAbilities.SHOVEL_DOUSE`, so the netherite rule asks the item for that ability |
> | `CampfireBlock.douse` | `CampfireBlock.dowse` |
> | `BlockEntityTypes.CAMPFIRE` | `BlockEntityType.CAMPFIRE` |
> | A brazier item's own name, from `Properties.setId` | A block item takes its block's name. `BrazierItem` returns its own name key, as vanilla's `ItemNameBlockItem` does |
> | `InteractionResult.SUCCESS` from an empty-hand click | `InteractionResult.sidedSuccess(…)`, 1.21.1's form of the same result |
>
> The compiler would not have caught the last two. Without the item's own
> name key, all four items of one brazier would show the block's name.
>
> **Not Verified 5: answered early. Tags yes, loot tables no.** The carried
> loot tables are written in 26.3's form: one `condition` object where
> 1.21.1 reads a `conditions` list, a `match_block` condition 1.21.1 does
> not have, and pools without the `rolls` 1.21.1 requires. 1.21.1 cannot
> read them. They stay out of the jar, so **a mined brazier drops nothing
> yet**. The tags are in a form 1.21.1 reads and are in the jar. The
> brief's line that loot tables have the same form in 1.21.1 was wrong.
>
> **Erratum (2026-11-28, slice 5, on the paragraph above):** Two things in
> it are wrong. The pools do have `rolls`; only the head of one file had
> been read. And 1.21.1 does load these files. Tried in slice 5, it gave no
> error and ignored the parts it does not know: every condition, and the
> count of charcoal a campfire drops. A brazier would then have dropped the
> item of one of its four fire types at random, also when blown up. Leaving
> the tables out was right, but not for the reason given.
>
> The 35 loot tables have to be written again before slice 5, whose mining
> tests need them. Two ways, for the owner to choose (Decisions Needed):
>
> - **A script converts the carried files** (recommended). A small script
>   in `tools/` rewrites the 35 files into 1.21.1's form at the start of
>   slice 5, the way slice 7 handles the models. Slice 9's loot provider
>   then has to produce the same files, and its review of the generated
>   diff checks that.
> - **The loot provider moves from slice 9 to slice 5**, together with the
>   data run it needs. This puts part of ADR-009's generator work two
>   slices early.
>
> **Where the build differs from the tasks as written:**
>
> - The loot tables are not admitted (above).
> - `shouldChangedStateKeepBlockEntity` is removed and not yet replaced.
>   1.21.1 has no such method, and its replacement, the `onRemove` rule, is
>   slice 5's task. Until then food drops when a copper brazier ages, is
>   waxed or is scraped.
> - `getCloneItemStack` carries one `@SuppressWarnings("deprecation")`.
>   NeoForge marks vanilla's pick-block method deprecated in favour of a
>   longer form that calls it by default; overriding vanilla's covers every
>   caller.
> - The nullness annotations are JetBrains', which NeoForge's setup already
>   provides. No dependency was added.
>
> **For later slices:**
>
> - Slice 4: the id check here was a registry dump compared by a script;
>   it becomes a game test. `/neoforge dump registry <registry>` and
>   `/neoforge tags` are useful from the server console.
> - Slice 5: the food rule comes back; the loot tables come first.
> - Slice 6: the client has not been started with this code. Until slices
>   6 and 7 it is expected to report missing item models and to draw the
>   blocks solid; that is not checked here.

## Slice 4 — Test Harness

**Goal:** `./gradlew build` on the branch runs the unit tests and the headless
game tests, and the checks that used to be photographs exist as a written
list.

**Tasks**
- Re-admit `src/gametest` as its own mod, loaded in the game-test run and
  left out of the release jar. Add the shared empty structure.
- Make `check` run the game-test server, so one command and CI cover it.
- Port `BrazierCookingStepsTest`.
- First game tests: the registered ids against the mod's id list, the two
  shader pack contract tests, and the two block-state count tests, with
  the numbers ADR-012 gives.
- Write `docs/plans/neoforge-1211/visual-checklist.md`: one entry per scene of
  the four client scenarios (`placement`, `fire-particles`, `art`,
  `wall-corners`), each saying what to build, what to look at, and which
  screenshot of the Fabric build is the reference.
- Look once more for client game-test support on NeoForge 1.21.1 (brief, Not
  Verified 7). If it exists, ADR-004 is amended before slice 5.
- Record the branch's check suite in the project's verification rules.

**Tests**
- The suite runs in CI.
- Mutation check: rename one registered id and watch the id test fail.
- A deliberately failing game test fails `./gradlew build`.

**Acceptance:** all of the above; the owner has read the checklist.

> **Addendum (2026-11-28, slice 4 built):** `./gradlew build` on the branch
> runs the unit tests and the headless game tests, and fails when one of
> them fails. CI runs the same command. Pull request #16. The owner accepted
> ADR-004 the same day.
>
> **What the harness is:**
>
> - `src/gametest` is a mod of its own, `mcbraziers_gametest`. Only the
>   game-test run loads it, and nothing of it is in the release jar.
>   (Fabric's id for it had a hyphen, which NeoForge does not allow.)
> - Every test starts from one shared structure, an empty 8 x 8 x 8 box of
>   air, the same as Fabric's game-test API gave the Fabric build's tests.
>   `tools/gametest/empty-structure.mjs` writes it.
> - `./gradlew runGameTestServer` runs the game tests alone. `check`
>   depends on it, so `build` runs it.
> - 6 game tests so far: the two new id tests, the two shader pack contract
>   tests and the two block-state count tests. 3 unit tests, in
>   `BrazierCookingStepsTest`.
>
> **Tests, run on 2026-11-28:**
>
> - `./gradlew clean build`: passed with no warnings; "All 6 required tests
>   passed"; 3 unit tests passed.
> - Mutation checks, one per test class, each with the file restored from a
>   copy and its hash compared afterwards:
>   - one registered id renamed (`diamond_bars`): the id test fails with
>     "missing [diamond_bars], not expected [diamond_barz]", and
>     `./gradlew build` fails. This is also the failing game test that
>     fails the build.
>   - the `fire` block-state property renamed: the shader pack contract
>     test fails with "has no 'fire' property".
>   - one more property on the hanging block: the block-state count test
>     fails, 256 states where ADR-012 allows 128.
>   - iron's cooking speed set to copper's: 2 of the 3 unit tests fail.
> - CI on pull request #16: passed, with the build taking 1 minute 34
>   seconds (run 46160383302). That run's cache was cold, so it first
>   fetched the game's assets, 790 MiB.
>
> **Not Verified 2: answered in full.** The game tests run as a second mod.
> It needs no mod class of its own.
>
> **Not Verified 7: looked for again, and it stands.** NeoForge 21.1.266
> has no client game tests: its development setup defines five kinds of run
> (client, server, data, game-test server, and unit tests with the game
> loaded), and its game-test code is server-side only. ADR-004 is not
> amended.
>
> **The visual checklist** is [visual-checklist.md](visual-checklist.md). It
> has 18 entries, one per scene (`placement` 3, `fire-particles` 4, `art` 8,
> `wall-corners` 3), and names the 42 screenshots a full run of the Fabric
> build saves as the references. It is a draft: none of its commands has
> been tried in game. Its last section lists eleven open points, among them
> the scenery 1.21.1 lacks and two things slices 7 and 8 ask for that no
> Fabric scene shows: items on the ground, and the chain's colour at each
> aging stage. Acceptance of this slice still needs the owner to have read
> it.
>
> **The check suite** of the branch is recorded in the project's
> verification rules, beside `main`'s.
>
> **Where the build differs from the tasks as written:**
>
> - The id test also covers the particle type, the creative tab and the
>   `/brazier extinguish` command.
> - The Fabric build's three client game-test classes, their helpers and
>   their mixin file are still in `src/gametest`, left out of the build.
>   ADR-004 says they are not ported. They can be deleted from this branch
>   once the checklist is accepted; they stay on `main`.
> - JUnit is back at the version `main` pins, and Maven Central serves only
>   JUnit's own groups.
>
> **For later slices:**
>
> - Slice 5: a test class comes back by adding its file to the list in
>   `build.gradle` and giving it the two NeoForge annotations and
>   `template = ModGameTests.EMPTY`. Fabric's `maxTicks` is
>   `timeoutTicks` here. The loot tables come first (Decisions Needed).
> - Every kind of run needs the game's assets, the server ones included. A
>   CI run with a cold cache spends about a minute fetching them.
> - Each fresh game-test run logs one error line of the game's own,
>   "Failed to load properties from file: server.properties", while it
>   creates that file. It is not the mod's.

> **Addendum (2026-11-28, owner decision on the merge):** Pull request #16
> was merged on the owner's word with the visual checklist still to be
> read. The slice's acceptance waits on that reading.

## Slice 5 — Brazier Behaviour

**Goal:** every behaviour in the 1.0 PRD and the 1.1.0 placement rules works
on 1.21.1, shown by the ported game tests.

**Tasks**
- Interaction results, the "can this be cooked" check, cooking speed, the
  water rules, and the splash-water hook, as the brief maps them (ADR-005).
- Food survives a brazier turning into another brazier: the `onRemove`
  override. Trace it end to end before calling the slice done: aging, waxing,
  scraping, breaking, and replacement by a block that is not a brazier.
- Port the game tests for all of it: controls (8), placement (17), water (8),
  hanging braziers (7), specials and mining (4), cage (3), copper aging (3),
  cooking speed (1). Expected values stay as written, from the PRD.
- Confirm the carried loot tables and tags load (brief, Not Verified 5).

**Tests**
- The 51 ported tests pass.
- One mutation check per ported class: break the behaviour, watch its test
  fail.
- Food on an aging copper brazier is still there after the block changes, and
  drops when the brazier is broken.

**Acceptance:** all pass. Any behaviour that cannot match is written into the
PRD's differences table before acceptance; none is expected.

**Caveat:** placement that depends on where the player aims is only
half-covered by headless tests. The real-click checks are on the visual
checklist and run in slice 7.

> **Addendum (2026-11-28, slice 5 built):** The 51 game tests for the
> braziers' behaviour run on Minecraft 1.21.1 and pass, with no expected
> value changed. Pull request #17. The owner accepted ADR-005 the same day.
> No behaviour was found that cannot match, so the PRD's differences table
> is unchanged.
>
> **The loot tables came first** (owner decision of 2026-11-28).
> `tools/data/loot-tables-to-1.21.1.mjs` rewrites the 35 carried files
> into 1.21.1's form, in place. It stops at anything it does not know and
> leaves a file it has already converted alone. With the ids swapped, the
> converted copper campfire table is byte for byte vanilla 1.21.1's
> campfire table, and the diamond bars table is vanilla's iron bars table.
> The tables are in the jar again. Slice 9's loot provider has to produce
> the same files.
>
> **Food across a block change** (ADR-005, decision 2; brief, Not Verified
> 3). `BrazierBlock` overrides `onRemove`: when the new block is a
> brazier too, vanilla's rule does not run, and the game keeps the block
> entity and gives it the new state. In every other case vanilla's rule
> runs and the food drops. The game's code was read for each way a
> brazier's block changes:
>
> | Way the block changes | Result | How it is known |
> |---|---|---|
> | Copper aging | Food stays | Game tests, on a floor brazier and a hanging one |
> | Honeycomb; an axe taking wax off or scraping | Food stays | Game test with real clicks, on hanging braziers. Floor braziers take the same path; not run separately |
> | Lightning cleaning copper near a rod | Food stays | By reading the code; not run |
> | Broken, or replaced by a block that is not a brazier | Food drops | New game test |
> | `/setblock` or `/fill` over a brazier | Food is cleared by the command itself, as for any campfire | By reading the code; vanilla's rule, not the mod's |
>
> The three tests of the rule failed before it was added and pass with it.
> **Not shown by a test:** that a client draws the food again after the
> change. The client throws its copy of the block entity away when the
> block changes, and the server sends the kept one's data with the block
> change; that was read in the game's code, and nothing on this branch can
> run a client test. It is a hand check for slice 7.
>
> **Tests, run on 2026-11-28:**
>
> - `./gradlew clean build`: passed with no warnings. "All 58 required
>   tests passed": the 51 ported, slice 4's 6, and one new test for the
>   food dropping. 3 unit tests passed.
> - One mutation check per ported class, each caught by the test meant to
>   catch it, each file restored from a copy with its hash compared:
>   - controls: food allowed onto an open top;
>   - placement: the side of a floor brazier no longer grows its fire pit;
>   - water: netherite no longer ignores shovels;
>   - hanging braziers and copper aging: the food rule switched off;
>   - specials and mining: one loot table naming the wrong fire's item;
>   - cage: the port's own shape-turning helper turning the wrong way;
>   - cooking speed: every tier at a campfire's speed;
>   - and for the new test: food never dropped.
> - On a development server, mined from the console: a soul iron brazier
>   drops a Soul Iron Brazier, a copper campfire 2 charcoal, diamond bars
>   themselves, and a hanging weathered copper brazier with amethyst fire
>   its own item.
> - CI on pull request #17: passed, with all 58 game tests, the build taking
>   1 minute 15 seconds (run 46168680767).
>
> **What the tests needed that the mod did not:**
>
> - On NeoForge the game places the item in the player's hand, whichever
>   stack a click names. The ported tests named a stack without giving it
>   to the test player, so nothing was placed in 21 of them. The tests now
>   put the stack in the hand first. In play the two are always the same.
> - 1.21.1 takes the cooking time when food is put on a campfire. The
>   tests read it from the game's own campfire recipe, as a click does.
> - Two calls NeoForge marks deprecated (the mining check and the blast
>   resistance) use NeoForge's own forms.
>
> **Brief, Not Verified 5: answered.** The tags load unchanged. The loot
> tables needed rewriting (slice 3 addendum and its erratum).
>
> **For later slices:**
>
> - Slice 7: check by hand that food on a copper brazier is still drawn
>   after it ages or is waxed.
> - Slice 8: the hanging tests use vanilla's chain, which is in
>   `c:chains`. When the support check reads both chain tags, add the
>   cases the plan lists.
> - Slice 9: the two recipe tests are the only game tests still out. The
>   loot provider's output is compared with the converted files.

## Slice 6 — Client Rendering

**Goal:** the client code compiles and runs: fire tints, the flame recoloured
at load, the amethyst flame particle, and food drawn on the grate.

**Tasks**
- Re-admit `src/client/java`, except the data generators (slice 9).
- A client-only mod class does all client registration (ADR-006).
- Block and item colour handlers. The amethyst flame's particle provider.
- Rewrite `RecoloredSprite` on 1.21.1's sprite API and register its type.
  Admit the atlas files.
- One mixin on `CampfireRenderer.render` for the food layout.
- Unit test for the recolour mapping, with expected colours written from the
  ramp, not computed by the code under test.

**Tests**
- Unit tests pass. The game-test server still starts, which shows no client
  class leaked into common code.
- `./gradlew runClient`: a world loads with braziers placed, and the log has
  no error or warning from the mod's client code.

**Acceptance:** all of the above. How it looks is judged in slice 7, once the
models are right.

> **Addendum (2026-11-28, slice 6 built):** The client code compiles and
> runs on NeoForge 1.21.1. Pull request #18. The owner accepted ADR-006 the
> same day.
>
> **What was built:**
>
> - `McBraziersClient` is a second mod class for the same mod id, built
>   only on a client. It registers the block and item colour handlers, the
>   amethyst flame's particle provider and the sprite source type. Common
>   code names none of it.
> - The item colour handler covers the 15 items that carry a tint on the
>   Fabric build: each brazier's copper-fire item and the Copper Campfire.
> - `RecoloredSprite` is on 1.21.1's sprite API. Its arithmetic moved into
>   `RecolourRamp`, which uses none of the game's classes. 1.21.1 keeps a
>   pixel as alpha, blue, green, red; the arithmetic follows that order.
> - One mixin on `CampfireRenderer.render` wraps the same three calls as
>   the Fabric build's. The render-state mixin and its interface are
>   removed.
> - The build admits `src/client/java` except the data generators, the
>   client mixin file and the two atlas files.
> - `./gradlew runClient -Pworld=<save folder>` starts the game straight
>   in a saved world.
>
> **Tests, run on 2026-11-28:**
>
> - `./gradlew clean build`: passed with no warnings. 7 unit tests: the 3
>   of slice 4 and 4 new ones for the recolour mapping, with expected
>   colours written out by hand from the ramp. "All 58 required tests
>   passed" on the game-test server, a dedicated server, so no client class
>   leaked into the common code.
> - Mutation checks on the mapping, the file restored from a copy with its
>   hash compared: brightness read in 26.3's byte order fails the test
>   written for that; ramp colours written without swapping red and blue
>   fail all four.
> - `./gradlew runClient`, in a world built for it with floor, wall and
>   hanging braziers of each fire, food on two grates, both campfires and
>   bars: the world loads and is drawn, and the game closes cleanly. The
>   log has no error, and no warning from the mod's client code. In the
>   window, copper fire is green and amethyst fire purple, and smoke and
>   flame particles appear.
> - CI on pull request #18: passed, with the 58 game tests and the unit
>   tests, the build taking 1 minute 52 seconds (run 46170614627).
>
> **What the client still draws wrong.** The same run's warnings, and the
> owner's own look at the window, name four things. All are in the models,
> which slice 7 changes:
>
> - flames with black squares behind them, and dark gaps in the cages: no
>   model says `cutout` yet;
> - the five bars blocks as the missing model: their parents,
>   `template_bars_*`, are not in 1.21.1;
> - missing textures on the 14 hanging blocks: `block/iron_chain`, and
>   the four copper chain textures;
> - no item model for the 58 brazier items.
>
> **Not checked in this slice:**
>
> - Where food sits on a grate. The mixin applies, or the game would not
>   start, and the renderer drew the braziers that hold food without an
>   error. Neither picture of the run shows a grate from above. It is on
>   the visual checklist for slice 7.
>
> **Load time, an early sign.** In that one run the game took about two
> minutes to load its models (12:19:40 to 12:21:39), where the empty mod of
> slice 2 took two seconds for the same stretch. It is one run in the
> development setup, with nothing that speeds a pack up, so it is not a
> measurement. Slice 7 takes the measurement ADR-010 asks for.
>
> **For later slices:**
>
> - Slice 7: the model work above, and the measurement. The test world is
>   `run/saves/slice6-braziers` on the owner's machine; it is not in the
>   repository.
> - Slice 9: the data generators are the only client code still out.

## Slice 7 — Models and Item Models

**Goal:** the mod looks like the Fabric build.

**Tasks**
- Render types in the shared parent models, and in the bars models (ADR-007).
- Bars models take 1.21.1's `iron_bars_*` models as parents.
- `block/iron_chain` becomes `block/chain`.
- The 58 brazier item models, through NeoForge's composite loader. Remove
  `assets/mcbraziers/items`.
- Keep the edits repeatable: a script in `tools/` makes them from the carried
  files.
- Run the visual checklist, with the Fabric build's screenshots beside it.
- First measurement (ADR-010): game start time and memory in a clean NeoForge
  1.21.1 game, with and without the mod, three runs each.

**Tests**
- The `runClient` log has no missing-model or missing-texture line from the
  mod.
- The owner runs the checklist: blocks, items in the inventory, in hand and on
  the ground, food on each grate, tints, particles, real-click placement.
- The measurement is recorded here with its spread.

**Acceptance:** the owner accepts the look and the numbers. If composite item
models draw wrong, ADR-007's fallback is taken and recorded.

> **Addendum (2026-11-28, slice 7 built):** The models draw on NeoForge
> 1.21.1. Pull request #19. The owner accepted ADR-007 the same day, before
> the slice began. One thing in this slice goes beyond what ADR-007 decided,
> the shared model below; it is the owner's to accept with the merge.
>
> **What was built:**
>
> - `tools/models/models-to-1.21.1.mjs` makes every model edit from the
>   carried files and can be run again; a second run changes nothing. It
>   added `"render_type": "minecraft:cutout"` to 170 models (the 120 with
>   geometry of their own, the 2 campfire models, the 48 bars models),
>   moved the 48 bars models to the `iron_bars_*` parents, renamed the
>   chain texture in 12 files, and wrote the 58 item models for the
>   composite loader.
> - Both `assets/mcbraziers/items` folders are removed, 63 files.
> - **A stand-in, the third of the port:** 1.21.1 has no copper chains, so
>   a hanging copper brazier shows vanilla's chain until slice 8 recolours
>   it. The plan had not said what it shows meanwhile.
> - The shared model, below.
> - `./gradlew runClient -PwithoutMod` starts the same game without the
>   mod, for the measurement.
>
> **The measurement (ADR-010's first).** Six starts of the development
> client on Java 21, alternating without and with the mod, on a machine
> with 64 GB of memory, so the game's default limit was 16 GiB. Time is
> from the launcher's first log line to the line that says the block atlas
> is made, which is the last large step before the title screen; the log
> has one-second resolution. Memory is the heap in use after a full
> collection asked for ten seconds later, and the process's working set
> at that moment. Three values in each cell, in the order they were run.
>
> | | To the title screen | Of which resource load | Heap after a full collection | Working set |
> |---|---|---|---|---|
> | Without the mod | 23, 14, 14 s | 3, 2, 3 s | 259, 260, 260 MiB | 921, 1,007, 1,010 MiB |
> | With the mod, as the game loads it | 127, 128, 126 s | 113, 112, 110 s | 11,765, 11,765, 11,761 MiB | 15,847, 15,997, 15,634 MiB |
> | With the mod, one shared model per brazier block | 19, 17, 17 s | 3, 3, 3 s | 488, 488, 486 MiB | 1,859, 1,718, 1,808 MiB |
>
> The first run without the mod was the first start after a build, which
> is why it is slower than the other two.
>
> **Why the second row is what it is.** On 1.21.1 the game makes a
> multipart model for every block state, and each holds its own copy of
> the test for every part in the blockstate file. A floor-and-wall brazier
> has 6,144 states and 387 parts, and there are 14 of them: 33.3 million
> tests. The memory was counted, not inferred: a class histogram of a run
> showed 33.4 million of the pairs that hold a test and its part, and 175
> million objects inside the tests. The time is the same product: thread
> dumps taken every 15 seconds showed one thread going over every part
> for every state, in four passes. It comes to about 130 kB for each
> state. With the 2 to 4 GiB a launcher usually gives the game, the mod
> loaded this way would stop the game from starting.
>
> The Fabric 26.3 build loads the same content in 4 to 5 seconds, by its
> own logs on the same machine.
>
> **The shared model.** ADR-010 names one remedy, fewer block states. At
> 130 kB a state it would not be enough: a tenth of the states still costs
> over 1 GiB. So the slice keeps the states and removes the product:
>
> - Each floor-and-wall brazier's blockstate file now names one model for
>   all the block's states. The multipart list moved, unchanged, into that
>   model's file (`models/block/shared_multipart/<id>.json`). The script
>   moves it; all 14 lists were compared with the carried files and are
>   identical.
> - The model is read by a loader of the mod's own,
>   `mcbraziers:shared_multipart` (`SharedMultipartLoader`). It reads the
>   list with the game's blockstate parser and draws it with the game's
>   multipart model, so a part means what it means in a blockstate file.
>   The one difference is that the model is made once for a block, and its
>   record of which parts a state shows is safe to use from several
>   threads, which the game's is not.
> - The game skips a redraw between two states that use the same models.
>   With one model for all of a brazier's states it would skip them all.
>   The mod now tells the game that no two states of a brazier look alike,
>   through an accessor mixin on `BlockColors`, the second client mixin.
> - The 14 hanging braziers, the 2 campfires and the 5 bars keep their
>   blockstate files. Their lists have 10 to 12 parts and their blocks at
>   most 128 states.
>
> What is left, the third row against the first, is about 3 seconds and
> 230 MiB. The two histograms put it in the game's own tables for the
> mod's 88,032 block states, about 2.6 kB a state, on a client and on a
> server alike. That part does follow the number of states.
>
> **Tests, run on 2026-11-28:**
>
> - `./gradlew build`: passed with no warnings, the 7 unit tests, and "All
>   58 required tests passed" on the game-test server.
> - `./gradlew runClient` in a world built for it, before and after the
>   shared model: floor, wall and hanging braziers of each fire, the two
>   campfires, the five bars in a connected row, nine items in the hotbar,
>   one in hand, three on the ground. Flames are cut out with no black
>   squares, bars connect, food lies on the grates, copper fire is green
>   and amethyst fire purple. The two sets of pictures show the same. The
>   log has no warning or error that names the mod, a model or a texture.
> - The redraw rule, with a temporary probe that asked the game whether it
>   would redraw between pairs of a brazier's states, removed afterwards:
>   yes for lit, fire, a connection, placement, facing and signal fire.
>   With the line that tells the game taken out, the file restored from a
>   copy and its hash compared: no for all six.
> - CI on pull request #19: passed, with the 58 game tests and the unit
>   tests, the job taking 1 minute 42 seconds (run 46182763310).
>
> **Not checked in this slice:**
>
> - No automated test covers the loader. The game-test server has no
>   client, and the client game tests are not ported (ADR-004). It is
>   checked by the client run above and by the visual checklist.
> - Under the pack's renderer and performance mods. That is slice 10, with
>   the second measurement.
> - The visual checklist itself. It is the owner's, and is this slice's
>   acceptance, with the numbers above.
>
> **For later slices:**
>
> - Slice 8: the copper chain's colours, in place of the stand-in.
> - Slice 10: the measurement again in the pack; the shared model and the
>   composite item models under the pack's renderer mod.

> **Addendum (2026-11-28, owner decision on the merge):** Pull request #19
> was merged on the owner's word, and with it the owner accepted the
> shared model (ADR-007, decision 6). The visual checklist is still to be
> run; the slice's acceptance of the look waits on that, as slice 4's
> does. What the checklist finds is fixed in the slice that owns it.

## Slice 8 — Copper Content

**Goal:** the copper tier is whole on 1.21.1, with the Fabric build's recipes
wherever another mod supplies copper bars and a copper nugget, and working
fallbacks where none does (ADR-008).

**Tasks**
- The 32 copper brazier recipes as the Fabric build has them, each loading
  only when its `minecraft:…copper_bars` item exists.
- The fallback: one recipe per fire type crafting the plain copper brazier
  from 8 copper ingots, loading only when `minecraft:copper_bars` does not
  exist.
- The Copper Campfire recipe reading the `c:nuggets/copper` tag, and its
  fallback with a copper ingot when the tag is empty.
- Hanging support: a block in `c:chains` or in `minecraft:chains`.
- Amend the recipe contract on the branch for the conditions and the
  fallback recipes.
- Copper fire's flame particle: the mod's own, the soul flame recoloured
  green at load.
- The chain on hanging copper braziers: the vanilla chain texture recoloured
  at load, one colour ramp per aging stage.
- Confirm the PRD's differences table against what was built.

The mod adds no copper bars and no nugget of its own.

**Tests**
- Two headless runs. In one, the test mod registers stand-in items under the
  ids another mod would supply: every copper brazier crafts from 8 bars of
  its own state, the Copper Campfire crafts with a copper nugget, and the
  fallback recipes are absent. In the other there are no stand-ins: the
  fallbacks craft, and the bar recipes are absent.
- Game tests: a hanging brazier holds under a block in either chains tag and
  falls without one.
- The contract test covers both recipe sets.
- Checklist: copper flame on wall and hanging copper-fire braziers; the
  chain's colour at each aging stage.

**Acceptance:** all of the above; ADR-008 and the PRD agree with the build.

> **Addendum (2026-11-28, slice 8 built):** The copper tier is whole on
> 1.21.1. Pull request #20. Part of slice 9 was built with it, on the
> owner's decision: the recipe generator, the recipe contract test and the
> recipe game tests.
>
> **Why slice 9's work is here.** This slice asks for copper recipes that
> load and craft, tested in two games and guarded by the contract test.
> Slice 9 is where recipes were to return to the jar, with the generator
> and those tests. The owner was asked how the recipes should be written
> for 1.21.1: a conversion script, the generator now, or leaving them to
> slice 9. The owner chose the generator now, which accepts ADR-009.
>
> **What was built:**
>
> - **Hanging.** A brazier hangs from a block in `c:chains` or in
>   `minecraft:chains`.
> - **The copper flame.** `mcbraziers:copper_fire_flame`, vanilla's soul
>   flame recoloured while the game loads. The stand-in of slice 3 is gone.
> - **The copper chains.** Vanilla's chain recoloured the same way, one
>   ramp for each aging stage; the model script points the four hanging
>   copper models at them. The stand-in of slice 7 is gone.
> - **The colours** were read from the two games' files. Minecraft 26.3's
>   copper flame is the 1.21.1 soul flame's shape in four other colours,
>   and each of its copper chains is the 1.21.1 chain's shape in three. So
>   the ramps land every colour of the 1.21.1 textures exactly on the later
>   game's. One pixel of the exposed chain and two of the weathered one
>   have a fourth colour there that a recolour cannot place.
> - **The recipe generator** on NeoForge's data generation.
>   `./gradlew runData` writes 84 recipes and their 84 unlock files into
>   `src/generated/resources`. It cannot write into `src/main/generated`: a
>   data run deletes every file in its output folder that it did not write,
>   and the carried models, loot tables and tags are there. The 158 carried
>   recipe and unlock files are removed.
> - **The copper recipes** (ADR-008): 32 that load only where their bars
>   exist, 4 that make the plain copper brazier from 8 copper ingots where
>   `minecraft:copper_bars` does not exist, the Copper Campfire from any
>   item in `c:nuggets/copper`, and from a copper ingot where that tag is
>   empty.
> - **A stand-in mod**, `mcbraziers_standins`, never shipped: the eight
>   copper bars and the copper nugget as bare items under vanilla's ids. The
>   data run needs it, because a recipe can only be written with an item
>   that exists, and the second test game is made of it.
> - **The recipe contract** is amended for the branch: the conditions, the
>   five fallback recipes with their ids, groups and unlocks, and the
>   counts, 84 files of which 79 load in a game with all the copper content
>   and 51 in a game with none.
> - **The PRD's table of differences** is confirmed, with three small
>   additions.
>
> **Tests, run on 2026-11-28:**
>
> - `./gradlew build`: passed with no warnings. 16 unit tests: the 7 of
>   before, 2 for the copper colours, 7 of the recipe contract. "All 65
>   required tests passed" twice, once in each game: the 58 of before, 2
>   for hanging, 1 for each fire's flame, 4 for recipes.
> - Each new test was seen to fail first, or was broken on purpose
>   afterwards, the file restored from a copy with its hash compared:
>   - hanging: the `minecraft:chains` test failed before the code changed;
>     `c:chains` not read, and every block holding a brazier, each fail two
>     tests;
>   - colours: the unit test failed before the ramps existed; a changed
>     colour in the flame ramp and in a chain ramp each fail it; copper fire
>     back on the soul flame fails the flame test. A first try at the flame
>     ramp changed one colour by a single unit on a step that carries 14% of
>     a blend, and rounding hid it: the test sees a change that alters a
>     drawn colour, not one that small;
>   - recipes, five changes to the generator, the recipes generated again
>     each time: an ingot brazier made from iron ingots; the copper braziers
>     without their condition; the ingot campfire's condition turned round;
>     the ingot campfire taking coal, which the vanilla-conflict rule
>     catches only because it reads the campfire recipe as NeoForge replaces
>     it; the ingot braziers with no condition. Each failed the contract
>     test, and each but the coal one, which was run against the contract
>     test alone, failed game tests in the game where it shows.
> - In game, in a world built for it, one window: the chain enlarged five
>   times is copper-brown, brown-grey, grey-green and teal on the four
>   stages, and vanilla's dark grey-blue on an iron brazier beside them.
>   The flame particle's three colours are in the pictures of the
>   copper-fire braziers by the hundred, at 98.5% of the ramp's brightness,
>   and in none of the iron one's; no picture has a soul flame colour. The
>   log has no warning or error naming the mod.
> - CI on pull request #20: passed, with the unit tests and the 65 game
>   tests in each of the two games, the job taking 2 minutes 5 seconds
>   (run 46195791879). Slice 7's job, with one game, took 1 minute 42.
>
> **Not checked in this slice:**
>
> - With a real mod's copper bars, chains and nugget in place of the
>   stand-ins. That is slice 10, in the pack.
> - What a client draws for the flame is checked by the pictures above and
>   is on the visual checklist; no automated test has a client.
> - The checklist's entries for this slice, which are the owner's.
>
> **For later slices:**
>
> - Slice 9 is smaller: see its addendum.
> - Slice 10: the copper recipes with the pack's own copper bars and
>   nugget; whether the pack's copper bars recipe and vanilla's copper
>   trapdoor recipe are both craftable (ADR-008, follow-ups).

> **Addendum (2026-11-28, owner decisions on the merge):** Pull request #20
> was merged on the owner's word, and the owner kept the five fallback
> recipes' ids, groups and unlocks as proposed. The visual checklist's
> entries for this slice are still to be run; the acceptance of the look
> waits on that, as for slices 4 and 7.

## Slice 9 — Data and Generators

**Goal:** all data in the jar is generated for 1.21.1 and guarded by the
recipe contract.

**Tasks**
- Port the recipe, loot, tag and language providers (ADR-009). The data run
  writes to the folder the generated files already live in.
- Generate, and admit recipes and their advancements to the jar.
- Re-admit `RecipeContractTest`, reading 1.21.1's ingredient form, with
  expectations from the amended contract.
- Port the two recipe game tests.
- Review the diff of generated loot tables and tags against the carried
  files: only intended changes.

**Tests**
- The contract test and the recipe game tests pass.
- Mutation check: change one ingredient in the provider and watch the
  contract test fail. Don't delete a recipe file for this; its leftover
  advancement stops the registry from loading.

**Acceptance:** the full suite passes: all 57 ported game tests, the id test
and the unit tests. The owner has reviewed the generated diff.

> **Addendum (2026-11-28, what slice 8 took from this slice):** The owner
> accepted ADR-009 when slice 8 reached the copper recipes, and chose to
> port the recipe generator there. Built in slice 8, and no longer tasks
> here:
>
> - the recipe provider, and the data run;
> - recipes and their unlock files generated and back in the jar;
> - `RecipeContractTest`, with expectations from the amended contract;
> - the recipe game tests, now four, run in two games;
> - the mutation checks on the provider.
>
> One task changed: the data run writes to `src/generated/resources`, not
> to the folder the carried files live in (ADR-009, addendum).
>
> Left for this slice:
>
> - Port the loot, tag and language providers into the same data run.
>   Their output moves to `src/generated/resources`; the carried files they
>   replace are removed from `src/main/generated`.
> - Review the diff of the generated loot tables, tags and language file
>   against the carried ones: only intended changes. The loot tables were
>   rewritten for 1.21.1 by a script in slice 5, so the generated ones are
>   compared with that script's output.
> - Whether `tools/data/loot-tables-to-1.21.1.mjs` is kept once the loot
>   provider writes the tables.

> **Addendum (2026-11-28, slice 9 built):** All of the mod's data is
> generated on the branch. Pull request #21.
>
> **What was built:**
>
> - The loot, tag and language generators are ported to NeoForge's
>   provider classes and run in the same data run as the recipes.
>   `./gradlew runData` now writes 209 files into
>   `src/generated/resources`: 84 recipes, 84 unlock files, 35 loot
>   tables, 5 tag files and the language file.
> - **The generated diff, for the owner's review, is empty.** The 41 new
>   files are, as text, the 41 carried ones; the commit shows them as
>   moves with no change. For the loot tables that also says the
>   generator writes exactly what slice 5's script made of the Fabric
>   build's tables.
> - The carried copies are removed. `src/main/generated` now holds only
>   the blockstates and models, which stay carried (ADR-009, decision 3).
> - `tools/data/loot-tables-to-1.21.1.mjs` is removed: what it rewrote no
>   longer exists, and the generator writes the tables.
> - The build leaves out one generator only, the model generator.
>
> **Tests, run on 2026-11-28:**
>
> - `./gradlew build`: passed with no warnings, the 16 unit tests, and
>   "All 65 required tests passed" in each of the two games. That is the
>   acceptance's full suite: the plan's count of 57 ported game tests is
>   the Fabric build's; the branch has 65, of which 58 were ported in
>   slices 4 and 5 and 7 added since.
> - What guards the two data generators was tried by breaking each, the
>   data generated again and compared afterwards: braziers that all drop
>   their ordinary-fire item fail two game tests; braziers left out of the
>   campfires tag fail two.
> - Nothing guards the names: no test reads the language file. It is
>   identical to the carried one.
> - CI on pull request #21: passed, with the unit tests and the 65 game
>   tests in each of the two games, the job taking 2 minutes 7 seconds
>   (run 46197801020).
>
> **A mistake of the session, recorded:** the first of those two checks
> stopped with "generated files not restored", and the second was run
> after it regardless. Everything was then compared before going on: all
> 209 generated files matched the last commit or the carried files, and
> no generator held a leftover change. The alarm was line endings alone,
> which a checkout on Windows changes and a regeneration writes back. The
> check now ignores line endings.

> **Addendum (2026-11-28, owner decisions on the merge and on what comes
> next):** Pull request #21 was merged on the owner's word. Slice 10 needs
> the requesting player's pack on the owner's machine and ADR-010
> accepted, so the owner chose what to build meanwhile: the part of slice
> 11 that publishes nothing, ahead of slice 10. That is the version and
> file name, the branch's README and the release notes, on a pull request
> for review. Tagging, the GitHub release and the uploads stay the last
> step, after slice 10.


## Slice 10 — Pack Acceptance

**Goal:** the build works in a clean NeoForge 1.21.1 game and in the
requesting player's pack.

**Tasks**
- ~~Get the pack's mod list and NeoForge build.~~ Both arrived 2026-11-28:
  the list, and NeoForge 21.1.268.
- ~~Build the jar from a fresh clone of the branch.~~ Done 2026-11-28.
- Clean game: the PRD's parity list and the visual checklist.
- ~~In the pack (ADR-010): start time and memory with and without the mod,
  three runs each; the parity list; recipes in the pack's recipe viewer; the
  log; drawing under the pack's renderer mod; a dedicated server if the pack
  is played on one.~~ Done by the requesting player, 2026-11-28, one start
  each way by the owner's decision; accepted 2026-11-29. Whether she plays
  on a dedicated server is still to be asked.
- ~~The pack's own mods, as ADR-010's addendum lists them: a cooking pot and
  a skillet over a brazier; an elytra over a signal-fire brazier; a brazier
  on a moving Create structure; the brazier in the recipe viewer and the
  block tooltip; the copper recipes with the pack's copper bars and nuggets.~~
  Done 2026-11-28 for the cooking pot, the recipe viewer and the copper
  recipes. Not checked: the skillet, the elytra, the moving Create
  structure and the block tooltip, none of them on her list.
- ~~Set the lowest NeoForge build the mod declares, from what was tested.~~
  21.1.266 stands, 2026-11-29.
- Anything found goes back through the slice that owns it.

**Tests:** the passes above, recorded here with the numbers.

**Acceptance:** the owner accepts the numbers and both passes.

> **Addendum (2026-11-28, slice 10 started: the clean-game half):** The
> owner accepted ADR-010 and chose to install the requesting player's pack
> personally. Until it is there, the clean-game half was done as far as a
> session can take it. Pull request #23.
>
> **The jar, from a fresh clone.** A clone of the branch built with the
> full suite passing and nothing taken from the working folder. Its jar
> holds 1,186 files: what the mod needs, nothing of the test mod or the
> stand-in mod. Put by itself into the development game, with none of the
> source folders loaded, it loaded, opened a world and drew the test scene,
> with no error and no warning naming the mod, and the game loaded 1,341
> recipes: vanilla's 1,290 and the mod's 51 for a game without copper bars.
> A jar built on Windows and one built by CI differ in the line endings of
> the 168 recipe and unlock files, which the game does not mind. This was a
> rehearsal: the released jar is built again at release and run in a real
> install.
>
> **The visual checklist, a first pass by machine.** 15 of the 18 entries
> were built from the checklist's own commands in two empty worlds, and
> photographed from its camera lines: 40 pictures, 38 of them beside their
> Fabric references. All 28 pairs of the art and wall-corner entries were
> looked at, and one of each fire-particle entry's, which repeat one camera
> two seconds apart. **No defect was found.**
> The differences seen are the ones the PRD's table expects (no copper
> torch, vanilla's chain block above hanging copper braziers, no copper
> bars pane or item) and the surroundings. All 13 joins the checklist
> names were confirmed by asking the server for the block states. The
> results are in
> [the checklist](visual-checklist.md#first-pass-2026-11-28), entry by
> entry.
>
> **Still the owner's, in a clean game:** the review of the pairs
> (`temp/checklist-first-pass/` on the owner's machine), the three
> `placement` entries, which need real clicks, what moves, and the PRD's
> parity list by hand.
>
> **Not started:** the pack half. Neither the pack nor any NeoForge 1.21.1
> game outside the development setup is on the machine yet.

> **Addendum (2026-11-28, the requesting player's first report, and how the
> pack half is done):** The owner relayed that the requesting player has
> loaded the mod into her pack, "working with no issues so far". That is
> the first time the mod has run in the pack it is for. It is recorded as
> her word, passed on, and not as the pack pass:
>
> - The file she loaded was an earlier build of the port, under the name
>   the jar had before the release preparation renamed it. Which build is
>   not known. One from before slice 7 would carry the memory cost, and
>   one from before slice 8 would have no recipes.
> - No log, picture or number from her game has been seen.
>
> **Owner decision, the same day:** the pack half is done by her, in her
> own pack, from a short list, and not on the owner's machine. She gets
> the jar built from a fresh clone of the branch
> (`mcbraziers-1.2.0-neoforge-1.21.1.jar`) and a list of things to craft,
> place and look at, and sends back her notes, a few screenshots and two
> log files: one start with the mod and one without. The logs are read
> for errors and warnings naming the mod and for the start times.
>
> What this changes in the tasks above: the start time in the pack is
> taken from one start each way, not three, and memory is not measured in
> the pack (ADR-010, addendum). The pictures under the pack's renderer are
> hers. A brazier on a moving Create structure and the elytra over a
> signal fire are not on her list; they stay open unless she plays that
> way and reports on it.

> **Erratum (2026-11-28, the owner's correction, on the addendum above):**
> The file she loaded is `mcbraziers-1.2.0-neoforge-1.21.1.jar`, not an
> earlier build. The addendum's first bullet came from a wrong answer in
> the dialog and does not hold, and she is not sent another jar. A jar of
> that name was built after the release preparation renamed it, and no
> code has changed since, so she is running the current code: the shared
> model, the recipes with their conditions, the generated data. Her report
> is therefore a first sign for the build as it stands. It is still her
> word, passed on, with no log, picture or number seen, and the short list
> is still what makes it the pack pass.

> **Addendum (2026-11-28, the requesting player's two logs):** Her two
> `latest.log` files arrived through the owner and were read on the
> owner's machine. Nothing from them is copied here but the mod's own
> lines and the times. No notes or screenshots came with them, so the
> pack half is **read from the logs, and not yet complete.**
>
> **What the logs show.**
>
> - **The file.** `mcbraziers-1.2.0-neoforge-1.21.1.jar` loaded from her
>   mods folder as MC Braziers 1.2.0, on NeoForge 21.1.268.
> - **No warning and no error names the mod.** The log with the mod is a
>   37-minute session in a world. Four of its 20,035 lines name the mod:
>   the file found, the mod list, "MC Braziers loaded!" and the resource
>   pack list. No exception has a frame in the mod's code. The warnings
>   and errors before the world opens were compared with the other log's,
>   shape by shape, and the play session's were grouped and read: they
>   belong to other mods.
> - **Start time, one start each way.**
>
>   | From the launcher's first line to | With the mod | Without |
>   |---|---|---|
>   | the first resource reload | 59 s | 66 s |
>   | the block atlas being made | 88 s | 95 s |
>
>   The start with the mod was the shorter one. The mod's cost in the pack
>   is therefore below what one start each way can show, and the
>   clean-game measurement of slice 7 (about 3 seconds, about 230 MiB)
>   stays the measured cost. The launcher's line is in whole seconds, the
>   start with the mod was the first of the two, and a different shader
>   pack was on at each start. Memory was not measured (ADR-010,
>   addendum).
> - **The copper recipes loaded as ADR-008 expects.** With the mod the
>   game counted 79 more recipe advancements, and her world's recipe book
>   held 79 of the mod's recipes: all 84 but the five fallbacks. So her
>   pack has all eight copper bars and a copper nugget, every recipe that
>   asks for them loaded, and no fallback did.
> - **She built with it.** The world held copper braziers on a wall and on
>   the floor, one joined to a neighbour, a hanging copper brazier, a
>   brazier with soul fire, a Copper Campfire and an Amethyst Campfire,
>   and she switched through five shader packs.
>
> **What they do not show**, and her notes or pictures still have to:
> whether the copper recipes craft from her bars and nugget, what the
> recipe viewer shows, whether a brazier hangs from her copper chain, the
> colours of copper and amethyst fire, cooking, a cooking pot over a
> brazier, the look under her renderer, and whether she plays on a server.
>
> **Two things to know.**
>
> - The start without the mod went into the test world, where the list
>   said to stop at the title screen. The game removed that world's
>   braziers and the brazier items she carried, which is what it does to
>   any removed mod's blocks. The world was made for the test.
> - The game counted 80 more recipes with the mod, one more than the mod's
>   79. Neither log explains it or reports a problem with a recipe that
>   the other does not. Her pack has mods that change recipes as they
>   load.
>
> **The three statements the README and release notes rest on** (slice 11
> addendum):
>
> - "NeoForge 21.1.266 or newer": the mod declares 21.1.266, the build it
>   is compiled against, and ran on her 21.1.268. It stands (ADR-010,
>   addendum on decision 5).
> - "as Vanilla Backport does": the recipes loaded against her pack's
>   bars and nugget. That they craft is hers to confirm.
> - The start time and memory: the notes keep the clean-game figures. The
>   pack adds nothing measurable to them.
>
> **Not checked**, as the addendum above said: a brazier on a moving
> Create structure, the elytra over a signal fire, a dedicated server.

> **Addendum (2026-11-29, the requesting player's two screenshots):** Two
> pictures from her game came through the owner the next day. They are
> kept on the owner's machine, not in the repository. Their minimap places
> them in the logged world, in one of the chunk sections the start without
> the mod later emptied, so they show the braziers before that start.
>
> **What they settle**, from the list the addendum above left open:
>
> - **The look under her renderer.** Floor, wall and hanging copper
>   braziers, the Copper Campfire, the Amethyst Campfire and the copper
>   brazier's item in the hotbar all draw as they should. The dark specks
>   over the wall brazier are its smoke: the checklist's picture of a
>   copper wall brazier (`A3-art-copper-wall-close-up`) shows the same
>   specks in the Fabric build and the development game.
> - **Hanging.** Two hanging copper braziers hang under a beam on
>   copper-coloured chain.
> - **Colours.** Normal fire in the braziers, green on the Copper Campfire,
>   purple on the Amethyst Campfire.
> - **Farmer's Delight.** A cooking pot on a floor brazier stands on its
>   stand. That mod draws the stand only over a block in its tray heat
>   sources, which take in `#minecraft:campfires`. The pot also steams,
>   which it does while heated. So the pot heats over a brazier.
>
> **Still open, from her:** whether the copper recipes craft from her bars
> and nugget, what the recipe viewer shows, food cooking on a brazier, and
> whether she plays on a server. Soul fire, and copper or amethyst fire in
> a brazier, are not in the pictures; the log shows a brazier with soul
> fire in that world.

> **Addendum (2026-11-29, the owner's account of her session):** The owner
> watched her play and reported what the logs and pictures could not
> show:
>
> - **Recipes.** The copper recipes craft from her pack's bars and nugget.
>   They show in her recipe viewers, JEI with EMI over it, and moving the
>   items from the viewer into the crafting table works. No clash was seen.
> - **Cooking.** Food cooks on a brazier.
> - **Farmer's Delight.** When she put the cooking pot down over a brazier
>   it steamed, and she reached a goal: her log has "Dinner's Served!" at
>   that time, the only goal of the session.
> - **Putting out and relighting.** She put out the braziers and campfires
>   and lit them again. Each came back with its own colour of flame.
> - **Shaders.** Photon, which her log shows was on for part of the
>   session, draws the coloured light correctly.
>
> **Not tried:** the elytra boost over a signal fire. A brazier on a moving
> Create structure was not on her list and is not reported. Whether she
> plays on a dedicated server is still to be asked.
>
> **The three statements the README and release notes rest on** now all
> hold: the NeoForge build, the copper recipes with her pack's bars and
> nugget (Vanilla Backport is in her pack), and the start time and memory
> of the clean game.
>
> **What this leaves for slice 10's acceptance:**
>
> - The owner's judgement of the numbers and of the pack pass (ADR-010,
>   decisions 3 and 4).
> - From the clean-game half, still the owner's: the review of the
>   checklist's pairs, and the three `placement` entries, which are
>   particular wall runs placed by click and are not covered by her
>   session.

> **Addendum (2026-11-29, owner decision: the elytra boost stays
> untested):** The owner installed her pack to try the elytra boost and
> set the test aside: the pack runs too slowly on the owner's current
> machine to be played. It is recorded as not checked, as ADR-010's
> addendum provides for. From the code, it is expected to work: Quark's
> boost asks for a lit signal fire in `minecraft:campfires` built on
> vanilla's campfire block, and a floor brazier on a hay bale is all
> three. Expected, not seen.

> **Addendum (2026-11-29, owner decision: the numbers and the pack pass
> accepted):** The owner accepted both, on the record above.
>
> - **The numbers (ADR-010, decision 3).** The measured cost is the clean
>   game's of slice 7: about 3 seconds and about 230 MiB added to a start.
>   In the pack, one start each way showed no cost above the difference
>   between two starts. No block-state change follows.
> - **The pack pass (decision 4).** As recorded in the addenda above. Not
>   checked: the elytra boost, a brazier on a moving Create structure, a
>   Farmer's Delight skillet over a brazier, and Jade's tooltip for a
>   brazier.
> - **The lowest NeoForge build the mod declares (decision 5)** stays
>   21.1.266, the build it is compiled against; it ran on the pack's
>   21.1.268. The README and the release notes already say so.
>
> **Still open in this slice:**
>
> - Whether the requesting player plays on a dedicated server. If she
>   does, the release jar is run on one before it is published.
> - From the clean-game half, the owner's: the review of the checklist's
>   pairs, and the three `placement` entries.

> **Addendum (2026-11-29, the owner's corners, in the pack):** In the
> owner's own copy of the pack, a long run of copper wall braziers placed
> by hand along a terrace joins round inside and outside corners ("inside
> and outside corners are working"; the screenshot is kept on the owner's
> machine). A close look at the picture found the grate and the rails
> unbroken round both. That is the end state of the `placement` entries
> P1 and P2, made with real clicks.
>
> The owner then strung a run across a gap between two tree trunks ("run
> across a gap works"; a screenshot seen in the session, not kept). It
> goes straight across with nothing behind the middle pieces, and they
> stay up. That is P3. Over a gap the only thing to click is the newest
> brazier, so it also shows what P1 and P2 check before the corner: a
> click on a brazier carries the run straight on instead of turning it.
>
> **The three `placement` entries are checked by the owner,** in the pack,
> by real clicks, on the owner's own build rather than the checklist's
> set-up, so without pictures beside the Fabric references. What remains
> of the clean-game half is the owner's review of the checklist's pairs.

> **Addendum (2026-11-29, owner decisions: no server check in this slice,
> and the merge):**
>
> - **The dedicated server is off this slice's list.** The pack is
>   expected to be played on a hosted server later, once it runs well
>   enough on the owner's machine to be played at all. A hosted server is
>   a dedicated server, so the check is left for then, not dropped from
>   the mod's life. What runs on a server already: the build starts the
>   mod on two headless game-test servers, with and without copper bars,
>   and its game tests pass on both.
> - **Pull request #23 is merged** on the owner's word.
> - **Left in slice 10:** the owner's review of the checklist's pairs.
>   Then the release (slice 11).

## Slice 11 — Release

**Goal:** the NeoForge 1.21.1 jar is on the mod's listings.

**Tasks**
- List every place the version appears on the branch, and set the version and
  file name (ADR-011).
- The branch's README describes the NeoForge build. `main`'s README gains a
  table of which file is for which game.
- Release notes, including the differences from the Fabric build.
- Run the release jar in a game outside the development setup.
- The owner tags, publishes the GitHub release, and uploads to the mod's
  listings.

**Tests:** the release jar starts and places a brazier in a clean game.

**Acceptance:** the files are live, and this plan's status is Done.

> **Addendum (2026-11-28, prepared ahead of slice 10, on the owner's
> decision):** The part of this slice that publishes nothing is built.
> Pull request #22. Slice 10 is not done; nothing is tagged, released or
> uploaded.
>
> **What was prepared:**
>
> - **The version's locations on the branch** (ADR-011, decision 7):
>   1. `gradle.properties`, `mod_version`: the one place the number is
>      set. The build's version, the version in the mod's descriptor and
>      the jar's name are made from it.
>   2. `README.md`: the jar's file name, in Install and in Build from
>      source.
>   3. `docs/releases/v<version>-neoforge-1.21.1.md`: the release notes of
>      that version, in their title and file names.
>
>   Tests and tools that say "1.2.0 for Fabric" name the release the ids
>   were taken from, and dated documents name the version of their day.
>   Neither changes with a later version.
> - **The version** stays `1.2.0`: it is the 1.2.0 feature set (ADR-011,
>   decision 1). There is no number to bump for this release.
> - **The file name** is now `mcbraziers-1.2.0-neoforge-1.21.1.jar`, made
>   in `build.gradle` from `mod_version` and `minecraft_version`. The
>   sources jar takes the same name with `-sources`.
> - **The branch's README** describes the NeoForge build: what it needs,
>   how to install it, what copper does on 1.21.1, and how to build it.
> - **Release notes**, `docs/releases/v1.2.0-neoforge-1.21.1.md`, written
>   for players and pack makers, with the differences from the Fabric
>   build.
>
> **Checked:** `./gradlew build` passes and writes the jar under its new
> name; the mod's descriptor inside it still says version 1.2.0.
>
> **To check against slice 10 before anything is published.** The README
> and the release notes were written before the pack pass. Three things
> in them rest on it:
>
> - "NeoForge 21.1.266 or newer": the lowest build the mod declares is
>   set in slice 10, from what was tested.
> - "as Vanilla Backport does": that mod's ids were read from its source;
>   the copper recipes have run with stand-ins, not with it.
> - The start time and memory in the release notes are the clean-game
>   measurement of slice 7. The pack's own numbers come from slice 10.
>
> **Left for this slice, after slice 10:**
>
> - `main`'s README gains its table of which file is for which game. That
>   is a change on the other branch, in the Fabric build's folder.
> - Build the jar from a fresh clone and run it in a game outside the
>   development setup.
> - The owner pushes the tag `v1.2.0-neoforge-1.21.1`, publishes the
>   GitHub release with the notes, and uploads to the mod's listings.

> **Addendum (2026-11-28, owner decision on the merge):** Pull request #22
> was merged on the owner's word. The README on the branch now reads as
> at release, ahead of the release itself; the three statements above are
> still to be checked against slice 10 before anything is published.

## Decisions Needed From the Owner

| Before | Decision |
|---|---|
| ~~Slice 5~~ | ~~How the loot tables are written again for 1.21.1: a conversion script (recommended) or the loot provider moved up from slice 9 (slice 3 addendum)~~ Decided 2026-11-28, owner: a conversion script in `tools/`, at the start of slice 5 |
| ~~Slice 7's merge~~ | ~~Whether the floor-and-wall braziers draw through one shared model per block (slice 7 addendum; ADR-007, addendum of 2026-11-28). Recommended: yes~~ Decided 2026-11-28, owner: yes, with the merge of pull request #19 |
| ~~Slice 8's recipes~~ | ~~How the recipes are written for 1.21.1: a conversion script, the generator now, or left to slice 9~~ Decided 2026-11-28, owner: the generator now, which accepts ADR-009 |
| ~~Slice 8's merge~~ | ~~The ids, groups and unlocks of the five fallback recipes (recipe contract, amendment of 2026-11-28). Proposed: `<result>_from_copper_ingots` and `copper_campfire_from_copper_ingot`, in the bars recipe's group, unlocked by a copper ingot~~ Decided 2026-11-28, owner: as proposed |
| ~~Slice 10~~ | ~~What load cost is acceptable (ADR-010, accepted 2026-11-28: the owner judges the numbers once the pack pass has them)~~ Decided 2026-11-29, owner: accepted, about 3 seconds and 230 MiB in a clean game and none measurable in the pack (slice 10 addendum) |
