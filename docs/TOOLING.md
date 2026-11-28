# Tooling Register

The living record of what this project builds with and why
(`lore/policies/tooling.md` §2). Read it before any stack question. It grows
by dated addenda; entries are never silently rewritten.

## License Allowlist

*(Adopt-time slot, pending the owner's declaration.)* Until an allowlist is
declared, every addition is an owner decision recorded here with its license
named. Once declared, exceptions are owner decisions only, dated and reasoned
in this file (`lore/policies/tooling.md` §4).

> **Addendum (2026-10-18, owner declaration):** Anything bundled into the
> shipped mod must use a permissive license: MIT, Apache-2.0, BSD, or CC0.
> Dev-only tools that ship in no artifact (for example, Blockbench and its MCP
> server) are exempt. The mod itself is MIT (PRD, `docs/prds/mcbraziers-1.0.md`).
> The platform it runs on (Minecraft, proprietary) is not bundled and is
> outside this rule.

## Mod Stack

> **Addendum (2026-11-28, NeoForge 1.21.1 port, slice 2):** On the
> `mc/1.21.1-neoforge` branch this section is history. It describes the
> Fabric build, which lives on `main`. The stack this branch builds with is
> in [NeoForge 1.21.1 Stack](#neoforge-1211-stack) below.

Recorded from existing state, 2026-10-18 (brownfield seed,
`lore/policies/tooling.md` §6). Versions come from `gradle.properties`,
`build.gradle`, and `gradle/wrapper/gradle-wrapper.properties`; licenses from
each project's LICENSE file, checked 2026-10-18.

Struck values were superseded by the 26.3 port on 2026-10-18 (addenda below).

| Item | Role | Version and pinning | License |
|---|---|---|---|
| Java | Language; bytecode target | ~~release 17; builds run on JDK 21 per `gradle.properties`~~ → release 25; the Gradle daemon is pinned to a local Java 25 by `gradle/gradle-daemon-jvm.properties` (no JDK path in the build) | — |
| Minecraft | Game target | ~~1.20.1~~ → 26.3 | proprietary (not checked) |
| Fabric Loader | Mod loader | ~~0.17.2~~ → 0.19.5 | Apache-2.0 |
| Fabric API | Mod API | ~~0.92.2+1.20.1~~ → 0.163.0+26.3 | Apache-2.0 |
| Yarn mappings | Deobfuscation mappings | ~~1.20.1+build.10~~ → removed; 26.x is unobfuscated and uses Mojang's names | CC0-1.0 |
| Fabric Loom | Gradle plugin | ~~1.6-SNAPSHOT~~ → 1.18.4, a release pin (plugin id now `net.fabricmc.fabric-loom`) | MIT |
| Gradle | Build tool | ~~8.6~~ → 9.7.1 via the wrapper, with `distributionSha256Sum` pinned | Apache-2.0 |

> **Addendum (2026-10-18, owner decision on the target version):** MC Braziers
> moves to Minecraft 26.3, the newest stable release, on the stack of the
> official Fabric example mod for 26.3: Loader 0.19.5, Fabric API
> 0.163.0+26.3, Gradle 9.7.1, Java 25, the `net.fabricmc.fabric-loom` plugin,
> and Mojang's names (26.x ships unobfuscated, and Yarn ends at 1.21.11). Loom
> is to be pinned to a release rather than a snapshot during the port. The
> table above describes the current build until the port lands; its rows are
> superseded in that same unit of work. Considered and not chosen: 26.2 (one
> release behind from day one), 1.21.11 (largest current Fabric audience, but
> the last obfuscated version, so a later mappings migration is unavoidable),
> and staying on 1.20.1. Evidence: local research journal
> `.research/2026-10-18-minecraft-fabric-target.md`.

> **Addendum (2026-10-18, port landed):** The build now runs on the 26.3
> stack in the table above. Loom is pinned to release 1.18.4 rather than the
> example mod's `1.18-SNAPSHOT`. The Gradle daemon's Java version moved from
> a machine path in `gradle.properties` to `gradle/gradle-daemon-jvm.properties`
> (`toolchainVersion=25`). That file has no download URLs on purpose: a
> missing JDK fails the build instead of downloading one. Evidence: local
> research journal `.research/2026-10-18-port-26-3.md`.

## NeoForge 1.21.1 Stack

Added 2026-11-28, owner decision
([ADR-002](adrs/002-neoforge-1211-build-stack.md), accepted 2026-11-28),
built in slice 2 of
[the port's build plan](plans/neoforge-1211/neoforge-1211-build-plan.md).
This is the stack of the `mc/1.21.1-neoforge` branch. Versions come from
`gradle.properties` and `gradle/wrapper/gradle-wrapper.properties`.
Publication dates are each file's `Last-Modified` on NeoForge's Maven
repository, and licenses are each project's license file on GitHub, all read
on 2026-11-28.

| Item | Role | Version and pinning | License |
|---|---|---|---|
| Java | Language; bytecode target | release 21, which Minecraft 1.21.1 runs on. The Gradle daemon is pinned to a local Java 21 by `gradle/gradle-daemon-jvm.properties`, and `gradle.properties` turns off Gradle's JDK download | — |
| Minecraft | Game target | 1.21.1 | proprietary (not checked) |
| NeoForge | Mod loader and API: the platform the mod runs on | 21.1.266, published 2026-11-12; pinned exactly (`neo_version`) | LGPL-2.1; not bundled |
| ModDevGradle | Gradle plugin `net.neoforged.moddev`: prepares the game for development and starts it | 2.0.148, published 2026-09-29; pinned exactly (`moddev_version`) | LGPL-2.1; dev-only |
| NeoForm Runtime | The tool the plugin runs to download, decompile and rebuild the game | 2.0.31, published 2026-09-11; fixed by the plugin's version | LGPL-2.1; dev-only |
| Mojang's names | Readable names for the game's code | Come with the game setup; Parchment's parameter names are not added | Mojang's terms, in the file's own header: use for development; not to be redistributed complete and unmodified. The mod ships none of it |
| Gradle | Build tool | 9.7.1 via the wrapper, the same as `main`, with `distributionSha256Sum` pinned (first-build addendum below) | Apache-2.0 |

Both pins follow the project's age rule: a build is pinned only once it is
two weeks old. On 2026-11-28 that ruled out NeoForge 21.1.267 (11 days old)
and 21.1.268 (2 days), and ModDevGradle 2.0.149 (2 days).

Not carried over from the Fabric build: Fabric Loader, Fabric API and Fabric
Loom. Mixin and MixinExtras come with NeoForge, at versions the NeoForge
build fixes (Mixin `0.16.4+mixin.0.8.7`, MixinExtras 0.5.5). Nothing is
bundled into the mod, so the license allowlist needs no exception.

### Toolchain Review Before First Use (2026-11-28)

ModDevGradle downloads tools and runs them on the machine that builds, which
is a new place where third-party code runs (`lore/policies/security.md`
Rule 1, ADR-002 decision 10). This review was written before the first build
on the branch. It rests on reading the plugin's and NeoForm Runtime's source
jars and the module files on NeoForge's Maven repository; nothing was run to
produce it. Evidence: local research journal
`.research/2026-11-28-neoforge-1211-slice2-build-foundation.md`.

- **What a build downloads:**
  - *The plugin*, from the Gradle Plugin Portal, with one library it depends
    on (`gradle-idea-ext` 1.2, JetBrains, Apache-2.0).
  - *NeoForge 21.1.266 and what it names*, from
    `maven.neoforged.net/releases`: the loader, Mixin, and the libraries the
    game setup needs.
  - *The game's own libraries*, from Mojang's `libraries.minecraft.net`.
  - *Minecraft 1.21.1 itself*, from Mojang's servers: the client and server
    jars, the name map, and the assets.
- **What a build runs:**
  - *The plugin*, inside Gradle.
  - *NeoForm Runtime*, as a separate Java 21 process. It runs the tools that
    turn Mojang's jars into a game the mod can compile against: a merger, a
    renamer, the Vineflower decompiler 1.10.1, a patcher, and the Java
    compiler.
  - *The game*, when a run task is started (`runClient`, `runServer`). That
    opens a window or a server console; it is never hidden.
- **Where it writes:** Gradle's user folder (`caches/neoformruntime`), the
  project's `build/` and `run/` folders, and `.vscode/launch.json` when
  VS Code itself runs Gradle. All but the first are ignored by git.
- **What is pinned:**
  - The two versions in `gradle.properties`. Between them they fix every
    tool: the plugin names NeoForm Runtime 2.0.31 and its tools by exact
    version, and NeoForge 21.1.266 names the game setup
    (`1.21.1-20240808.144430`), the loader (FancyModLoader 4.0.45) and its
    libraries by exact version.
  - The Gradle distribution (`distributionSha256Sum`) and, in CI, the wrapper
    jar's checksum.
- **What is verified:**
  - The plugin jar the Plugin Portal serves has the sha256 NeoForge
    publishes for it on its own repository
    (`e4cab1e28fcede52101ffc5bb5052fe8a4dd41b699992c52c8ec1c267e306017`),
    checked once on 2026-11-28.
  - NeoForm Runtime checks each file it downloads from Mojang against the
    SHA-1 in Mojang's own manifests, and fails on a mismatch.
- **No JDK is downloaded.** The starter project applies a plugin that
  downloads JDKs (`foojay-resolver-convention`); this build leaves it out
  and sets `org.gradle.java.installations.auto-download=false`. A missing
  Java 21 fails the build.
- **Not followed from the starter project:** its unpinned GitHub Actions,
  its unpinned Gradle wrapper checksum, and its newest-build NeoForge
  version.
- **Residual risk:**
  - Gradle does not check the hash of the plugin, of NeoForge, or of the
    libraries and tools they name. A compromised file on the Plugin Portal,
    on NeoForge's Maven or on Mojang's library server would run in the build
    or in the game. `main` has the same exposure with Fabric's repositories.
    Gradle's dependency verification would close it for both builds; it is
    not adopted, and adopting it is an owner decision.
  - Mojang's launcher manifest, the list NeoForm Runtime starts from, has no
    hash to check against. It is trusted over HTTPS.
  - The age rule is applied to the two pins by hand. What they name is at
    least as old, because each was published before the build that names
    it. Nothing in the build enforces the rule.
  - The game itself contacts Mojang's services when it runs, as any copy of
    Minecraft does. NeoForge's update check is on by default
    (`versionCheck = true` in `run/config/fml.toml`).
- **Upgrades:** moving either pin repeats this review for what the new
  version names.

> **Addendum (2026-11-28, first build and first runs, slice 2):** What the
> review expected held. What running it added:
>
> - **Gradle stays at 9.7.1**, the wrapper `main` pins
>   (`distributionSha256Sum`
>   `acd53f1edaf02f1a8ff99879f8a34b302661a057d9b063ae9e35b552f804d20a`,
>   wrapper jar sha256
>   `7a9ce74cff467ca1bf60a4fcd9f05185acceda4d0f382434d393e17864262c5d`).
>   ModDevGradle 2.0.148 works with it; the starter project's 9.2.1 was not
>   needed.
> - **Sizes and times on the owner's machine:** the first build prepared the
>   game in about four minutes. The first run then downloaded the game's
>   assets once, 3,890 files and 790 MiB, into Gradle's user folder; this
>   happens before a server run too.
> - **A development server listens on port 25565 without checking
>   accounts** while it runs (the game's "offline mode", its default here).
>   It runs only while `./gradlew runServer` does.
> - **A development server needs no `eula.txt`.** The game counts the EULA
>   as agreed in a development run; the build writes no such file.
> - **No update check showed in the logs** of the development runs, though
>   the setting is on.
> - `.vscode/launch.json` was not written by builds started from a terminal.
>   The plugin writes it only when VS Code itself runs Gradle.
>
> Two sentences of the review above were corrected after the runs, on these
> last two points: it had said that NeoForge checks for its own updates, and
> that the launch file is written whenever Gradle runs under VS Code.
>
> Evidence: the same journal, steps 14 to 20.

## Dev Tools

Not shipped in the mod.

| Item | Role | Version and pinning | License | Recorded |
|---|---|---|---|---|
| Blockbench (desktop) | Model and texture editor for the mod's assets | 5.0.7, updated by the owner | GPL-3.0 | from existing state, 2026-10-18 |
| Blockbench MCP headless server | Lets Claude Code read, edit, validate, convert, and render Blockbench models without the app | 1.10.1, pinned (below) | GPL-3.0 | owner decision, 2026-10-18 |
| JUnit (Jupiter + Platform launcher) | Runs the recipe contract test in `./gradlew build` | ~~6.1.3 through `junit-bom`, pinned in `gradle.properties` (`junit_version`)~~ → ~~on this branch, out of the build since 2026-11-28; it returns with the unit tests in slice 4 of the port~~ → back in this branch's build since slice 4, 2026-11-28: 6.1.3 through `junit-bom`, pinned in `gradle.properties` (`junit_version`). It runs the cooking-steps unit test; the recipe contract test returns in slice 9. Maven Central serves JUnit's own groups only | EPL-2.0 | fast path, 2026-10-18 |
| Node.js | Runs the LORE checks and the brazier art generator (`tools/art`) | 24.14 on the owner's machine; the scripts use only Node's built-in modules, no npm packages | MIT | from existing state, 2026-10-18 |
| GitHub Actions | CI: `.github/workflows/build.yml` runs `./gradlew build` ~~on pull requests and on `main`~~ → on this branch since 2026-11-28, on pull requests into `mc/1.21.1-neoforge` and on pushes to it | runner `ubuntu-24.04`; actions pinned by commit (below) | — (GitHub service) | owner decision, 2026-10-18 |
| `actions/checkout` | Checks out the repository in CI | v7.0.1, pinned to commit `3d3c42e5aac5ba805825da76410c181273ba90b1` | MIT | owner decision, 2026-10-18 |
| `actions/setup-java` | Installs Temurin Java ~~25~~ → 21 (this branch, 2026-11-28) in CI and caches Gradle's files | v6.0.1, pinned to commit `de7274f081f381c8f8158605e0321c36c376e2e6` | MIT | owner decision, 2026-10-18 |

> **Addendum (2026-10-18, art generator):** `tools/art/brazier-art.mjs` writes
> the brazier textures and floor part models (`docs/plans/art/copper-brazier-art.md`).
> It runs on the Node already used for the LORE checks and imports nothing
> outside Node's standard library. That adds no dependency and no install-time
> code, so it needs no fast-path review.

> **Addendum (2026-11-28, two scripts of the NeoForge 1.21.1 port):**
> `tools/gametest/empty-structure.mjs` writes the empty structure the game
> tests start from, and `tools/data/loot-tables-to-1.21.1.mjs` rewrites the
> loot tables into the form Minecraft 1.21.1 reads. Both run on the same Node
> and import nothing outside its standard library, so the same holds for
> them: no dependency, no install-time code, no fast-path review.

> **Addendum (2026-11-28, the models script, slice 7 of the port):**
> `tools/models/models-to-1.21.1.mjs` makes the edits the carried model
> files need on Minecraft 1.21.1 (ADR-007): render types, the bars models'
> parents, the chain texture's name, the item models, and the move of each
> floor-and-wall brazier's multipart list into one shared model file. The
> same holds for it: the same Node, nothing outside its standard library,
> no fast-path review. It reads the Fabric build's item definitions to
> write the item models; those folders are removed from this branch, so
> writing the item models again starts by restoring them from the tag
> `v1.2.0`.
>
> The build also gained a way to measure what the mod costs:
> `./gradlew runClient -PwithoutMod` starts the development game with
> nothing of the mod on its class path. It adds no dependency.

> **Addendum (2026-11-28, data generation and a second test game, slice 8
> of the port):** Three additions to the build, none a new dependency: all
> use NeoForge and the plugin already registered.
>
> - `./gradlew runData` runs NeoForge's data generation and writes the
>   recipes and their unlock files into `src/generated/resources`, which is
>   committed; its `.cache` folder is not (ADR-009). It is not part of
>   `./gradlew build`: run it after changing the recipe generator, and the
>   recipe contract test then says whether the files are what the contract
>   asks.
> - `src/standins` is a third mod of this project, `mcbraziers_standins`,
>   never shipped: bare items under the ids of the copper bars and copper
>   nugget another mod supplies on 1.21.1 (ADR-008). The data run and one
>   game-test run load it.
> - `./gradlew build` now runs the game tests twice, on two headless
>   servers one after the other: `runGameTestServer`, a game without copper
>   bars or a nugget, and `runGameTestServerWithCopper`, a game with the
>   stand-ins.

> **Addendum (2026-11-28, slice 9 of the port):** `./gradlew runData` now
> writes all of the mod's data: the loot tables, block tags and English
> names as well as the recipes.
> `tools/data/loot-tables-to-1.21.1.mjs`, registered in the addendum of
> the same day above, is removed from the branch: the loot generator
> writes what it converted. `tools/gametest/empty-structure.mjs` and
> `tools/models/models-to-1.21.1.mjs` remain.

> **Addendum (2026-10-18, JUnit fast-path check):** JUnit qualifies for the
> fast path (`lore/policies/tooling.md` §4.1). It is test-only and ships in no
> artifact, so the bundled-license rule doesn't apply. It is a Maven jar with
> no install-time scripts, so it adds no execution surface. Its version is
> pinned exactly. It was added for the recipe contract
> (`docs/plans/recipes/brief-recipe-contract.md`, Enforcement). Fabric's
> data-generation and game-test modules come with Fabric API, which is already
> registered, and add no new dependency.

### CI on GitHub Actions (added 2026-10-18, owner decision)

- **Decision:** the owner asked to check CI before merging PR #1. The repository
  had none, and the owner picked a workflow running `./gradlew build` on PR #1's
  branch: it compiles, runs the unit tests and the headless game tests. The
  client tests need a display and are not in CI yet.
- **Not the fast path:** CI runs third-party code and downloads on GitHub's
  machines, a new execution surface (`lore/policies/tooling.md` §4.1), so it takes
  the full review below.
- **Options considered:**
  - *No CI*: local checks stay the only evidence.
  - *Gradle's own actions* (`gradle/actions` setup-gradle and
    wrapper-validation, MIT): better caching, but a third-party action with
    more code and access.
  - *Chosen*: only GitHub's first-party actions, plus a shell step that checks
    the wrapper jar against Gradle's published checksum.
- **Pinning:** each action is pinned to a full commit SHA, not a tag, which can
  move. Both tags resolve to verified commits. Releases had to be at least two
  weeks old: `actions/setup-java` v6.1.0, 4 days old, was skipped for v6.0.1.
  The runner image is pinned to `ubuntu-24.04`, not `ubuntu-latest`. The
  wrapper jar's sha256
  (`7a9ce74cff467ca1bf60a4fcd9f05185acceda4d0f382434d393e17864262c5d`) is
  pinned in the workflow and must be updated with the wrapper.
- **Security review** (`lore/policies/security.md` Rule 2):
  - *Pinned and verified*: the two actions (commit SHAs); the Gradle wrapper jar
    (sha256 checked in CI); the Gradle distribution (`distributionSha256Sum`).
  - *Runtime downloads not hash-verified*: Temurin Java 25 from Adoptium (by
    `setup-java`); the Maven dependencies and Minecraft's files. This is the
    same exposure as a local build, which has no dependency verification
    either.
  - *Access*: the workflow token is read-only (`contents: read`), checkout keeps
    no credentials (`persist-credentials: false`), and the workflow uses no
    secrets.
  - *Residual risk*:
    - a compromised dependency or JDK download would run in CI, as it would
      locally;
    - GitHub's own runner and service are trusted as-is;
    - the build cache (`setup-java` `cache: gradle`) is restored from earlier
      runs of this repository.
- **Linux needed one fix:** `gradlew` had been committed without its executable
  bit, which Windows doesn't track, so Linux could not run it. The bit is now
  set.
- **Rationale:** local research journal `.research/2026-10-18-ci-github-actions.md`.

> **Addendum (2026-11-28, the port branch's workflow):** `mc/1.21.1-neoforge`
> carries its own copy of the workflow: Java 21, on pushes to the branch and
> on pull requests into it, with the same two pinned actions, runner image
> and wrapper check. The review above holds for it, with one change in what
> runs: the build now runs NeoForm Runtime
> ([toolchain review](#toolchain-review-before-first-use-2026-11-28)). In CI
> the plugin does not decompile the game. It sees the `CI` variable and
> applies NeoForge's ready-made patches to the game's jars instead, so the
> first run built in 49 seconds (run 46154470492, pull request #14). Until
> slice 4 of the port brings the tests back, CI compiles and packages only.

> **Addendum (2026-11-28, slice 4: CI runs the tests):** `./gradlew build`
> now also runs the unit tests and, on a headless game-test server, the game
> tests, so CI does too. The plugin fetches the game's assets for every kind
> of run, the server ones included, so a CI run whose cache is cold downloads
> them from Mojang (3,890 files, 790 MiB) before the tests start. The first
> such run built in 1 minute 34 seconds (run 46160383302, pull request #16).
> The files are checked against Mojang's own hashes, as the toolchain review
> describes.

### Blockbench MCP Headless Server (added 2026-10-18, owner decision)

- **Upstream:** `jasonjgardner/blockbench-mcp-plugin`, tag `v1.10.1` → commit
  `16d3631c0572e9439d2273ac2a675e10e6873b58`. The tag and commit are unsigned.
  The LICENSE file is GPL-3.0; GitHub's API reports no license.
- **Pinning:** installed from the tagged tree (`git archive` sha256
  `b2fd8b8bdce425cbe19c9c78d19c5a26009b6e78e2d9c0506f3bbdff1bf8b9cf`), not
  `npx github:…`, which re-resolves caret ranges on every run. Server
  dependencies come from the audited lockfile via `npm ci --omit=dev` (sha256
  `45401bac3ce162ce3aa4070cdf8249add04aeccde36a2b46b84cf496bfb511c3`: MCP SDK
  1.32.1, zod 3.25.76, bun 1.4.3). The render dependencies are pinned by an
  audited `headless/package-lock.json` (sha256
  `b48831c5c9a2cab6bc4d51badfe177e67878c3dd52e2853608aacd4b86ff90bf`), so the
  first render runs `npm ci` instead of an unpinned `npm install`.
- **Location:** `%LOCALAPPDATA%\Programs\blockbench-mcp-headless\1.10.1`,
  outside the repository. Registered in Claude Code at local scope as
  `blockbench-headless`, with workspace roots `src/main/resources` and `temp/`.
- **Install-time code that runs on the machine:** Bun's npm postinstall
  (oven-sh). On first render, the `sharp` install check and the `webgpu`
  postinstall.
- **Security review:** sandboxed audit, 2026-10-18. No malware indicators:
  ClamAV 0 of 15,567 files; 0 OSV malicious-package advisories; the release
  bundle reproduced from source. Known advisories: `sharp` 0.34.5 (libvips,
  libheif, librsvg CVEs) in the render path, relevant only to untrusted images.
- **Not adopted:** the desktop plugin (`mcp.js`, release sha256
  `caf94540e50257eaeb5aa51ab4b34b56aa6ac258a0f8c0bee2025c2cf18d5db9`) is vetted
  but not installed. If adopted, load it from a file and turn off `risky_eval`.
- **Upgrades:** each new version gets the same audit before the pin moves.
- **Rationale:** local research journals
  `.research/2026-10-18-blockbench-agent-control.md` (selection) and
  `.research/2026-10-18-blockbench-mcp-security-audit.md` (audit).
