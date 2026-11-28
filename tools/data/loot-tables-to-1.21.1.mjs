// Rewrites the mod's block loot tables from the form Minecraft 26.3 wrote them in to the form Minecraft 1.21.1
// reads. The files came with the Fabric build (release 1.2.0); 1.21.1 loads them as they are but ignores every
// condition and item count in them, without an error, so a brazier would drop the item of a random fire type.
//
// Run from the repository root:  node tools/data/loot-tables-to-1.21.1.mjs
// It imports nothing outside Node's standard library. It rewrites the files in place and can be run again:
// a file already in 1.21.1's form is left alone. It stops at anything it does not know how to convert.
//
// What changes, with vanilla 1.21.1's own tables (blocks/campfire, blocks/iron_bars, blocks/oak_slab) as the model:
//   "condition": {...}                         ->  "conditions": [{...}]
//   {"type": "minecraft:survives_explosion"}   ->  {"condition": "minecraft:survives_explosion"}
//   {"type": "minecraft:match_block", "blocks": id, "state": {...}}
//                                              ->  {"block": id, "condition": "minecraft:block_state_property",
//                                                   "properties": {...}}
//   "minecraft:tool/can_silk_touch"            ->  the match_tool condition vanilla's campfire table uses
//   "modifier": {"type": "minecraft:set_count", "count": n}
//                                              ->  "functions": [{"add": false, "count": n, "function": ...}]
//   and each pool gains "bonus_rolls", each table "random_sequence", as 1.21.1's own generator writes them.
import { readdirSync, readFileSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

const DIR = 'src/main/generated/data/mcbraziers/loot_table/blocks';
const NAMESPACE = 'mcbraziers';

// A number that 1.21.1's generator writes with a decimal point (1.0, not 1)
class Decimal {
  constructor(value) { this.value = value; }
}

function fail(file, message) {
  throw new Error(`${file}: ${message}`);
}

function onlyKeys(file, object, allowed, what) {
  for (const key of Object.keys(object)) {
    if (!allowed.includes(key)) fail(file, `${what} has a key this script does not know: "${key}"`);
  }
}

function convertCondition(file, condition) {
  if (condition === 'minecraft:tool/can_silk_touch') {
    return {
      condition: 'minecraft:match_tool',
      predicate: {
        predicates: {
          'minecraft:enchantments': [{ enchantments: 'minecraft:silk_touch', levels: { min: 1 } }],
        },
      },
    };
  }
  if (typeof condition !== 'object' || condition === null) fail(file, `unknown condition ${JSON.stringify(condition)}`);
  if (condition.type === 'minecraft:survives_explosion') {
    onlyKeys(file, condition, ['type'], 'a survives_explosion condition');
    return { condition: 'minecraft:survives_explosion' };
  }
  if (condition.type === 'minecraft:match_block') {
    onlyKeys(file, condition, ['type', 'blocks', 'state'], 'a match_block condition');
    if (typeof condition.blocks !== 'string') fail(file, 'a match_block condition should name one block');
    return { block: condition.blocks, condition: 'minecraft:block_state_property', properties: condition.state };
  }
  return fail(file, `unknown condition type ${JSON.stringify(condition.type)}`);
}

function convertFunction(file, modifier) {
  if (modifier.type !== 'minecraft:set_count') fail(file, `unknown modifier type ${JSON.stringify(modifier.type)}`);
  onlyKeys(file, modifier, ['type', 'count'], 'a set_count modifier');
  return { add: false, count: new Decimal(modifier.count), function: 'minecraft:set_count' };
}

function convertEntry(file, entry) {
  onlyKeys(file, entry, ['type', 'children', 'condition', 'modifier', 'name'], 'an entry');
  if (!['minecraft:item', 'minecraft:alternatives'].includes(entry.type)) fail(file, `unknown entry type ${JSON.stringify(entry.type)}`);
  // key order as 1.21.1's generator writes it: type first, the rest by name
  const converted = { type: entry.type };
  if (entry.children) converted.children = entry.children.map((child) => convertEntry(file, child));
  if (entry.condition !== undefined) converted.conditions = [convertCondition(file, entry.condition)];
  if (entry.modifier !== undefined) converted.functions = [convertFunction(file, entry.modifier)];
  if (entry.name !== undefined) converted.name = entry.name;
  return converted;
}

function convertPool(file, pool) {
  onlyKeys(file, pool, ['condition', 'entries', 'rolls'], 'a pool');
  if (pool.rolls !== 1) fail(file, `a pool rolls ${JSON.stringify(pool.rolls)} times; only 1 is known here`);
  const converted = { bonus_rolls: new Decimal(0) };
  if (pool.condition !== undefined) converted.conditions = [convertCondition(file, pool.condition)];
  converted.entries = pool.entries.map((entry) => convertEntry(file, entry));
  converted.rolls = new Decimal(pool.rolls);
  return converted;
}

function isAlreadyConverted(table) {
  return table.random_sequence !== undefined && table.pools.every((pool) => pool.bonus_rolls !== undefined && pool.condition === undefined);
}

function convertTable(file, table) {
  onlyKeys(file, table, ['type', 'pools'], 'the table');
  if (table.type !== 'minecraft:block') fail(file, `unknown table type ${JSON.stringify(table.type)}`);
  return {
    type: table.type,
    pools: table.pools.map((pool) => convertPool(file, pool)),
    random_sequence: `${NAMESPACE}:blocks/${file.replace(/\.json$/, '')}`,
  };
}

// JSON as 1.21.1's generator lays it out: two-space indent, decimals kept as decimals
function write(value, indent = '') {
  const inner = indent + '  ';
  if (value instanceof Decimal) return Number.isInteger(value.value) ? `${value.value}.0` : String(value.value);
  if (Array.isArray(value)) {
    return value.length ? `[\n${value.map((item) => inner + write(item, inner)).join(',\n')}\n${indent}]` : '[]';
  }
  if (typeof value === 'object' && value !== null) {
    const entries = Object.entries(value);
    return entries.length
      ? `{\n${entries.map(([key, item]) => `${inner}${JSON.stringify(key)}: ${write(item, inner)}`).join(',\n')}\n${indent}}`
      : '{}';
  }
  return JSON.stringify(value);
}

let converted = 0;
let untouched = 0;
for (const file of readdirSync(DIR).filter((name) => name.endsWith('.json')).sort()) {
  const path = join(DIR, file);
  const table = JSON.parse(readFileSync(path, 'utf8'));
  if (isAlreadyConverted(table)) {
    untouched++;
    continue;
  }
  writeFileSync(path, write(convertTable(file, table)));
  converted++;
}
console.log(`${DIR}: ${converted} converted, ${untouched} already in 1.21.1's form`);
