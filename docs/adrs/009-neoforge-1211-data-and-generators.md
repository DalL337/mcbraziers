# ADR-009: Data and Generators on the Branch

## Status

- 2026-11-27 — Proposed — drafted with the port plan; awaiting the owner's
  decision.

## Date

2026-11-27

## Context

On `main`, six generators write the mod's recipes, loot tables, tags,
language file, blockstates, models and item definitions, and
`RecipeContractTest` fails the build if the generated recipes drift from the
recipe contract. The generators are written against Fabric's and 26.3's
generator classes.

On 1.21.1
([port brief](../plans/neoforge-1211/brief-neoforge-1211-port.md),
Mechanisms, Data):

- The generated recipes do not load: they write ingredients in a form 1.21.1
  does not read.
- Loot tables, tags and the language file have the same form.
- Blockstates and block models have the same form.
- The four data generators are short. The model generator is 412 lines
  against classes 1.21.1 does not have.

The branch is frozen at 1.1.0 (ADR-001), so generated output changes only
where this port changes it.

Governs slice 9 of
[the build plan](../plans/neoforge-1211/neoforge-1211-build-plan.md).

## Decision

### 1. Data is generated on the branch

The recipe, loot, tag and language generators are ported to 1.21.1's
provider classes and run through NeoForge's data run. Their output is
committed, as on `main`, in the folder the generated files already live in.

### 2. The recipe contract keeps guarding the recipes

`RecipeContractTest` stays, reading 1.21.1's ingredient form. Its
expectations come from the contract as amended for copper (ADR-008), not
from the generator.

### 3. Models are not generated on the branch

Blockstates, block models and item models are carried and edited as files
(ADR-007). The model generator is not ported.

### 4. Aging data maps are two hand-written files

They list eight braziers and do not change.

### 5. Recipes stay out of the jar until they are regenerated

From slice 2 to slice 9 the generated recipes and their advancements are not
packaged, so the game does not log 79 recipes it cannot read.

## Consequences

**Positive**

- Recipes on the branch come from the same kind of source as on `main` and
  are guarded by the same test.
- The largest generator, whose output would not change, is not rewritten.

**Costs**

- The branch has no model generator. A model change there is a hand or
  script edit.
- For slices 3 to 8 the mod has no recipes in game. Tests and checks in
  those slices place blocks directly.

## Alternatives Considered

- **Port all six generators.** Rejected: rewriting the model generator on a
  different API, for output that stays the same.
- **Port none; convert the generated files by script.** Rejected: loot tables
  and tags are built from lists in the code, and the recipe changes for
  copper are easier to make and review in the generator.
- **Maintain the data by hand.** Rejected: 79 recipes and 63 advancements.

## Scope Notes

- What the copper recipes are is ADR-008. How models are edited is ADR-007.
