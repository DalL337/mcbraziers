# Build Plan: Block-State Diet

## Status

- 2026-11-28 — Done — both slices were merged with PR #9 and ship as
  release 1.2.0. The client game tests then ran on the merged code and
  passed (addendum under After Both Slices). One check stays open: no world
  saved by 1.1.0 has been loaded on this build.
- 2026-11-27 — Both slices built — slice 1 passed its headless checks and
  the client run the owner asked for. Slice 2 was built by a sub-agent while
  that ran, at the owner's direction, and its headless checks were rerun
  independently. Waiting on the owner's review and on a client run for
  slice 2.
- 2026-11-27 — Accepted — the owner chose both cuts (ADR-012). Slice 1 is
  being built; slice 2 waits for the owner's review of slice 1.

## Scope

The two cuts of [ADR-012](../../adrs/012-block-state-diet.md), on `main`, in
the Fabric build. The reasons and the numbers are in
[the block-state brief](brief-block-state-diet.md). Each slice ends with the
standard check suite and stops for owner review. Neither slice changes what
a player can do or see in a new world.

## Slice 1 — One Property for Placement and Grate

**Goal:** each brazier block has 8,192 block states instead of 12,288.

**Tasks**
- Replace the `placement` and `closed` properties with one, saved as
  `placement`, with four values: `floor`, `floor_closed`, `wall`, `ceiling`.
- The block answers "where is it mounted" and "is the grate closed" through
  two helpers, so the rest of the code and the tests ask the question
  instead of reading a property.
- The model generator writes its conditions against the new property.
  Regenerate the blockstate files.
- Tests build and read states through the new property and the helpers.
  Their expected values do not change.

**Tests**
- Every existing game test and unit test passes.
- New: each of the 14 brazier blocks has exactly 8,192 states (the number
  is ADR-012's).
- New: a state saved in the old form reads back as ADR-012 says. A wall
  brazier saved with `closed` stays a wall brazier; a closed floor brazier
  loads open.
- Mutation checks: an added property fails the count test; a wall brazier
  made "open" fails the wall cooking test; a renamed value fails the saved
  form test.
- The rules "only a closed grate takes food" and "wall and hanging braziers
  are always closed" are traced through the changed code.

**Acceptance:** all of the above; the generated blockstate files differ only
in how they name the placement and the grate; the owner has looked at the
braziers in game, or at the client tests' screenshots.

> **Addendum (2026-11-27, slice 1 built):** Each of the 14 brazier blocks
> has 8,192 states. `./gradlew build` is green with no warnings: 8 unit tests
> and 51 game tests pass, the 49 from before and 2 new ones in
> `BlockStateBudgetGameTests`.
>
> The generator changed exactly the 14 brazier blockstate files. Compared
> part by part with the old files, with the old conditions rewritten into
> the new property, all 14 are equal: every state picks the models its old
> counterpart did.
>
> Mutation checks, each failing exactly one test: an added property (the
> count test: "has 16384"), a wall brazier made open (`wall_brazier_cooks`),
> and `wall` renamed in the saved form (the saved-form test).
>
> The two grate rules were traced through the changed code. An open wall or
> hanging brazier used to be a state the game built; it no longer exists.
>
> Not done: the client game tests compile but were not run, since they open
> a game window; and no world saved by 1.1.0 has been loaded on this build.
>
> Built as planned, with one note: a placement test that asserted
> `placement=floor` now asserts the `floor` value, which also means "open".
> The PRD says floor braziers are placed open.
>
> Owner decisions, 2026-11-27: a floor brazier holding food does not close
> itself; the one-time changes in existing worlds are accepted.

> **Addendum (2026-11-27, slice 1 visual check):** The owner asked for the
> client game tests. One full run, one game window, 2 minutes 54 seconds:
> every check in the placement, fire-particle and art tests passed, and the
> log named no model, texture or blockstate problem.
>
> The run's 42 screenshots were compared, pixel by pixel, with the 42 from
> the last run of the unchanged code (2026-10-25). 17 differ by 0.3% or
> less, 18 by 0.4% to 5%, and 7 by 6% to 14%. On the six before-and-after
> pairs looked at, including the most different ones, the differing pixels
> are smoke, flames and sparks; cages, grates, brackets, chains and items
> are in the same pixels. With one reference run, how much an unchanged
> build differs from itself was not measured.

## Slice 2 — The Hanging Brazier as Its Own Block

**Goal:** 6,272 block states per brazier: 6,144 in the floor-and-wall block
and 128 in the hanging one.

**Tasks**
- Settle the 14 new block ids with the owner.
- A hanging brazier block for each of the 14 braziers, with the campfire's
  properties and `fire` only. The first block loses the `ceiling` value.
- The brazier item places the hanging block when it is placed under a
  ceiling or a chain. Pick-block and drops still give the same item.
- Register the new blocks everywhere the old ones are: the campfire block
  entity, copper aging and wax pairs, the `braziers` and mining tags, loot
  tables, names.
- Blockstate files for the new blocks from the existing hanging models.
- Food on a hanging copper brazier survives its aging, as on the others.

**Tests**
- The count test's expected numbers move to 6,144 and 128 (ADR-012).
- Existing hanging tests pass against the new block: it cooks, it falls
  without support, it has its shape and its food layout.
- New: aging, waxing and scraping a hanging copper brazier keep its fire,
  its lit state and its food.
- New: the shader pack contract test sees every hanging block in the
  `braziers` tag.
- The saved form test records that a brazier saved as `ceiling` loads as a
  floor brazier.

**Acceptance:** all of the above; the owner has checked hanging braziers in
game.

> **Addendum (2026-11-27, slice 2 built):** Each brazier is now two blocks:
> the floor-and-wall block with 6,144 states and a hanging block with 128,
> 87,808 across the 14 braziers. The 14 new ids follow vanilla's hanging
> signs, `<aging><tier>_hanging_brazier`, for example
> `waxed_exposed_copper_hanging_brazier` (owner decision, 2026-11-27).
> `./gradlew build` is green with no warnings: 8 unit tests and 58 game
> tests pass, the 51 from slice 1 and 7 new ones in
> `HangingBrazierGameTests`.
>
> The generator changed the 14 brazier blockstate files and 4 tag files, and
> wrote 14 hanging blockstate files and 14 hanging loot tables. No model,
> item, language or recipe file changed. Compared with slice 1's files: each
> brazier's blockstate is slice 1's minus its hanging parts, each hanging
> blockstate is exactly those parts, each hanging loot table is the
> brazier's own with the block swapped, and every value added to a tag is
> the hanging counterpart of one already there.
>
> Mutation checks, each failing the tests expected: an added property on
> either block (the count test); a hanging brazier made open (the hanging
> cooking test); the block entity not kept when a hanging brazier changes
> (both hanging copper tests); the underside of a block placing a floor
> brazier; hanging support always granted; a hanging brazier left out of the
> `braziers` tag (the shader pack contract test); a wrong drop; the hanging
> block not mapped to its item; and a closed default state (the saved-form
> test's `ceiling` case among others).
>
> Traced through the changed code: food survives a hanging brazier's aging,
> waxing and scraping; a hanging brazier is always closed and cooks; the
> item picks the hanging block and the support check holds.
>
> Built differently from the plan:
> - The hanging block takes its brazier's name through the game's
>   description override, so no language entry was added.
> - The hanging blocks have loot tables of their own. Vanilla points a wall
>   block at its standing block's table, but the brazier tables match their
>   own block.
> - The sneak-click test and the client "every state has its art" check now
>   cover both blocks of every brazier.
>
> Not done: the client game tests compile but were not run, since they open
> a game window; no world saved by 1.1.0 has been loaded; that a broken
> hanging brazier drops its food rests on reading the code, not on a test.
>
> One incident: the first mutation script restored files by reversing its
> own edit, which failed where the edited text was no longer unique, and
> left three files broken. Its own report showed it. The files were
> repaired and re-verified and the affected checks rerun with a restore by
> file copy. Regenerating does not repair a hand-edited generated file: the
> generator skips files its cache believes are current.

> **Addendum (2026-11-27, slice 2 checked independently):** After the
> sub-agent reported, the checks were run again from the same tree:
> `./gradlew build runGameTest` green with no warnings, 8 unit tests and 58
> game tests. With the generator's cache removed, a full regeneration
> reproduced all 46 files the two slices changed or added, byte for byte,
> and changed no other file's content. The main-code changes were read
> through. Still open: the client run for slice 2.

## After Both Slices

The cut ships as the next Fabric release, with the release notes ADR-012
asks for. The NeoForge 1.21.1 port then starts from that release.

> **Addendum (2026-11-28, before release 1.2.0):** The client game tests ran
> on `main` with both slices merged: one full run, one game window, every
> check passed, and the log named no model, texture or blockstate problem.
> This was their first run since the hanging brazier became its own block,
> and the first run of the art test's "every state has its art" check over
> all 28 brazier blocks.
>
> The 42 screenshots were compared with slice 1's run. The scenes with
> hanging braziers differ by 0.2% to 0.3% of their pixels, the same as the
> wall scenes that slice 2 did not touch; on the pairs looked at, the
> differing pixels are flames, sparks and tears. The floor scenes differ by
> 12% to 15% between the two runs, as they did between slice 1's run and the
> run before it, which puts a number on how much smoke alone moves a
> screenshot.
>
> Still open: loading a world saved by 1.1.0. The one older world in the
> development folder turned out to hold no braziers. The owner's own worlds
> show it when they try the release jar; the release notes tell players to
> back up first.
