// Makes the model files that came with the Fabric build (release 1.2.0, Minecraft 26.3) readable by Minecraft
// 1.21.1 on NeoForge (ADR-007). The block models and blockstates are carried as files, not generated again;
// this script makes the few edits they need, so the edits can be repeated and read in one place.
//
// Run from the repository root:  node tools/models/models-to-1.21.1.mjs
// It imports nothing outside Node's standard library. It edits files in place and can be run again: a file
// that already has an edit is left alone. It stops at anything it does not know how to convert.
//
// What it does:
//   1. Render types. On 26.3 the game picks how a face is drawn from its texture's transparency. On 1.21.1 a
//      model says so. Every model with geometry of its own (parent minecraft:block/block), the two campfire
//      models and the bars models get  "render_type": "minecraft:cutout".  A model without one takes its
//      parent's, so the 600-odd models that only set textures need nothing.
//   2. Bars. Their parents, minecraft:block/template_bars_*, are not in 1.21.1. The matching
//      minecraft:block/iron_bars_* models have the same shapes and texture slots, plus "particle".
//   3. Chain. 1.21.1 calls the chain texture block/chain, not block/iron_chain. It has no copper chains at
//      all. A hanging copper brazier names mcbraziers:block/<stage>copper_chain instead: vanilla's chain,
//      recoloured while the game loads, one ramp for each aging stage (assets/minecraft/atlases/blocks.json;
//      ADR-008, decision 6).
//   4. Items. 26.3 describes an item in assets/<id>/items/<item>.json; a brazier's is a list of block part
//      models, the fire part tinted for copper fire. 1.21.1 reads models/item/<item>.json instead. NeoForge's
//      composite loader takes the same list of parts. The copper tint comes from the item colour handler
//      (McBraziersClient), which tints the faces the fire models mark with tint index 0.
//      The item definitions are read from the items folders while those still exist. Once they are removed
//      from the branch, restore them from the tag v1.2.0 to make the item models again.
//   5. One model for all of a brazier's states. 1.21.1 gives every block state its own copy of a blockstate
//      file's "multipart" list. A floor-and-wall brazier has 6,144 states and a list of 387 parts; the 14 of
//      them cost about 11.5 GiB of memory and 110 seconds at every start. So each of those lists moves,
//      unchanged, into a model file read by the mod's own loader (SharedMultipartLoader), and the blockstate
//      file names that one model for every state. The hanging braziers, the campfires and the bars keep their
//      blockstate files: their lists and state counts are small.
import { existsSync, mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname } from 'node:path';

const ASSETS = ['src/main/resources/assets/mcbraziers', 'src/main/generated/assets/mcbraziers'];
const RENDER_TYPE = 'minecraft:cutout';
// FireTint.COPPER as the 26.3 item definitions write it; the only tint they carry
const COPPER_TINT = -4194445;
// SharedMultipartLoader.ID, and the folder under models/block that holds the models it reads
const SHARED_LOADER = 'mcbraziers:shared_multipart';
const SHARED_FOLDER = 'shared_multipart';

function fail(file, message) {
  throw new Error(`${file}: ${message}`);
}

function walk(dir, files = []) {
  if (!existsSync(dir)) return files;
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    const path = `${dir}/${entry.name}`;
    if (entry.isDirectory()) walk(path, files); else if (entry.name.endsWith('.json')) files.push(path);
  }
  return files;
}

// Adds a line after the line that holds `after`, with that line's indent and line ending.
function addLineAfter(text, after, line) {
  const at = text.indexOf(after);
  const lineStart = text.lastIndexOf('\n', at) + 1;
  const lineEnd = text.indexOf('\n', at);
  const indent = text.slice(lineStart, at).match(/^\s*/)[0];
  const ending = text[lineEnd - 1] === '\r' ? '\r\n' : '\n';
  return text.slice(0, lineEnd + 1) + indent + line + ending + text.slice(lineEnd + 1);
}

const counts = { renderTypes: 0, bars: 0, chains: 0, itemModels: 0, sharedModels: 0, sharedParts: 0, untouched: 0 };

// --- 1 to 3: block models ---
for (const assets of ASSETS) {
  // models/block only: the item models are written further down, and take their render types from their parts
  for (const file of walk(`${assets}/models/block`)) {
    const original = readFileSync(file, 'utf8');
    let text = original;
    const model = JSON.parse(text);

    const bars = /^minecraft:block\/template_bars_(.+)$/.exec(model.parent ?? '');
    if (bars) {
      if (typeof model.textures?.bars !== 'string') fail(file, 'a bars model without a "bars" texture');
      text = text.replace(`"minecraft:block/template_bars_${bars[1]}"`, `"minecraft:block/iron_bars_${bars[1]}"`);
      if (model.textures.particle === undefined) {
        // insert before the "bars" line, so the last texture line keeps its missing comma
        const barsLine = `"bars": ${JSON.stringify(model.textures.bars)}`;
        const at = text.indexOf(barsLine);
        const indent = text.slice(text.lastIndexOf('\n', at) + 1, at);
        const ending = text.includes('\r\n') ? '\r\n' : '\n';
        text = text.slice(0, at) + `"particle": ${JSON.stringify(model.textures.bars)},` + ending + indent + text.slice(at);
      }
      counts.bars++;
    }

    const wantsRenderType = bars || model.parent === 'minecraft:block/block' || model.parent === 'minecraft:block/template_campfire'
        || /^minecraft:block\/iron_bars_/.test(model.parent ?? '');
    if (wantsRenderType && model.render_type === undefined) {
      const parentLine = `"parent": ${JSON.stringify(bars ? `minecraft:block/iron_bars_${bars[1]}` : model.parent)},`;
      if (!text.includes(parentLine)) fail(file, 'could not find the parent line to put the render type after');
      text = addLineAfter(text, parentLine, `"render_type": "${RENDER_TYPE}",`);
      counts.renderTypes++;
    }

    // vanilla's chain under its 1.21.1 name; a copper chain as the mod's own recoloured sprite
    let chained = text.replace(/"minecraft:block\/iron_chain"/g, '"minecraft:block/chain"')
        .replace(/"minecraft:block\/((?:exposed_|weathered_|oxidized_)?copper_chain)"/g, '"mcbraziers:block/$1"');
    // Between slices 7 and 8 the branch's hanging copper models named vanilla's chain as a stand-in, so the
    // stage is read from the model's folder: <stage>copper_brazier/ceiling_cage.json
    const copperCage = /\/((?:exposed_|weathered_|oxidized_)?copper)_brazier\/ceiling_cage\.json$/.exec(file);
    if (copperCage) chained = chained.replace('"chain": "minecraft:block/chain"', `"chain": "mcbraziers:block/${copperCage[1]}_chain"`);
    if (chained !== text) {
      text = chained;
      counts.chains++;
    }

    if (text === original) {
      counts.untouched++;
    } else {
      JSON.parse(text); // still valid JSON
      writeFileSync(file, text);
    }
  }
}

// --- 4: item models from the 26.3 item definitions ---
function firstTextureOf(modelId) {
  const path = modelId.replace(/^mcbraziers:/, '');
  for (const assets of ASSETS) {
    const file = `${assets}/models/${path}.json`;
    if (existsSync(file)) {
      const textures = JSON.parse(readFileSync(file, 'utf8')).textures ?? {};
      return textures.body ?? textures.lit_log ?? Object.values(textures).find((value) => !value.startsWith('#'));
    }
  }
  return undefined;
}

for (const assets of ASSETS) {
  const itemsDir = `${assets}/items`;
  if (!existsSync(itemsDir)) continue;
  for (const name of readdirSync(itemsDir).filter((entry) => entry.endsWith('.json')).sort()) {
    const file = `${itemsDir}/${name}`;
    const definition = JSON.parse(readFileSync(file, 'utf8'));
    const id = name.replace(/\.json$/, '');
    const target = `${assets}/models/item/${name}`;

    if (definition.model?.type === 'minecraft:model') {
      // a plain item model, which 1.21.1 finds by the item's id: it only has to exist under that id
      if (definition.model.model !== `mcbraziers:item/${id}`) fail(file, `points at ${definition.model.model}, not at its own item model`);
      if (!ASSETS.some((root) => existsSync(`${root}/models/item/${name}`))) fail(file, 'its item model does not exist');
      continue;
    }
    if (definition.model?.type !== 'minecraft:composite') fail(file, `unknown item model type ${JSON.stringify(definition.model?.type)}`);

    const children = {};
    for (const part of definition.model.models) {
      for (const key of Object.keys(part)) {
        if (!['type', 'model', 'tints'].includes(key)) fail(file, `a part has a key this script does not know: "${key}"`);
      }
      if (part.type !== 'minecraft:model') fail(file, `unknown part type ${JSON.stringify(part.type)}`);
      if (part.tints !== undefined) {
        const constant = part.tints.length === 1 && part.tints[0].type === 'minecraft:constant' && part.tints[0].value === COPPER_TINT;
        if (!constant) fail(file, `a tint other than the copper fire's: ${JSON.stringify(part.tints)}`);
      }
      // a part is named after its model file: floor_base, floor_side_north, floor_fire, ...
      let childName = part.model.split('/').pop();
      for (let n = 2; children[childName]; n++) childName = `${part.model.split('/').pop()}_${n}`;
      children[childName] = { parent: part.model };
    }
    const particle = firstTextureOf(definition.model.models[0].model);
    if (!particle) fail(file, 'could not find a texture for the item model\'s "particle" slot');

    // minecraft:block/block gives the item the same display positions a block's item has
    const itemModel = { parent: 'minecraft:block/block', loader: 'neoforge:composite', textures: { particle }, children };
    const text = JSON.stringify(itemModel, null, 2);
    if (existsSync(target) && readFileSync(target, 'utf8') === text) continue;
    mkdirSync(dirname(target), { recursive: true });
    writeFileSync(target, text);
    counts.itemModels++;
  }
}

// --- 5: one model for all of a floor-and-wall brazier's states ---
for (const assets of ASSETS) {
  const dir = `${assets}/blockstates`;
  if (!existsSync(dir)) continue;
  const braziers = readdirSync(dir).filter((entry) => entry.endsWith('_brazier.json') && !entry.endsWith('_hanging_brazier.json'));
  for (const name of braziers.sort()) {
    const file = `${dir}/${name}`;
    const id = name.replace(/\.json$/, '');
    const blockstate = JSON.parse(readFileSync(file, 'utf8'));
    const target = `${assets}/models/block/${SHARED_FOLDER}/${name}`;
    const moved = { variants: { '': { model: `mcbraziers:block/${SHARED_FOLDER}/${id}` } } };

    if (blockstate.variants !== undefined) {
      // already moved: the blockstate file must be exactly what this script writes, and its model must be there
      if (JSON.stringify(blockstate) !== JSON.stringify(moved)) fail(file, 'has variants this script did not write');
      if (!existsSync(target)) fail(file, `names ${target}, which does not exist`);
      continue;
    }
    if (!Array.isArray(blockstate.multipart) || Object.keys(blockstate).length !== 1) fail(file, 'is not a plain multipart blockstate');

    const model = { loader: SHARED_LOADER, block: `mcbraziers:${id}`, multipart: blockstate.multipart };
    mkdirSync(dirname(target), { recursive: true });
    writeFileSync(target, JSON.stringify(model, null, 2));
    writeFileSync(file, JSON.stringify(moved, null, 2));
    counts.sharedModels++;
    counts.sharedParts += blockstate.multipart.length;
  }
}

console.log(`render types added: ${counts.renderTypes}; bars models moved to iron_bars parents: ${counts.bars}; `
    + `models whose chain texture was renamed: ${counts.chains}; item models written: ${counts.itemModels}; `
    + `blockstates moved to one shared model: ${counts.sharedModels} (${counts.sharedParts} parts); `
    + `model files left as they were: ${counts.untouched}`);
