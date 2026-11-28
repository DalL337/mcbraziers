// Writes the empty structure every game test of the NeoForge 1.21.1 port starts from: an 8 x 8 x 8 box of air,
// the same size and content as the one Fabric's game-test API gave the Fabric build's tests.
//
// Run from the repository root:  node tools/gametest/empty-structure.mjs
// It imports nothing outside Node's standard library. The output is a gzipped NBT file, the form Minecraft
// 1.21.1 reads structures in (data/<namespace>/structure/<name>.nbt). One byte of the gzip header names the
// operating system, so a copy written on another system can differ in that byte and nothing else.
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname } from 'node:path';
import { gzipSync } from 'node:zlib';

const OUTPUT = 'src/gametest/resources/data/mcbraziers_gametest/structure/empty.nbt';
const SIZE = 8;
// Minecraft 1.21.1's data version (SharedConstants.WORLD_VERSION), so the game applies no data fixers on load
const DATA_VERSION = 3955;

const TAG = { end: 0, int: 3, string: 8, list: 9, compound: 10 };

const int = (value) => { const bytes = Buffer.alloc(4); bytes.writeInt32BE(value); return bytes; };
const string = (text) => { const bytes = Buffer.from(text, 'utf8'); const length = Buffer.alloc(2); length.writeUInt16BE(bytes.length); return Buffer.concat([length, bytes]); };
const named = (type, name, payload) => Buffer.concat([Buffer.from([type]), string(name), payload]);
const list = (type, payloads) => Buffer.concat([Buffer.from([payloads.length ? type : TAG.end]), int(payloads.length), ...payloads]);
const compound = (entries) => Buffer.concat([...entries, Buffer.from([TAG.end])]);
const ints = (values) => list(TAG.int, values.map(int));

const blocks = [];
for (let x = 0; x < SIZE; x++) {
  for (let y = 0; y < SIZE; y++) {
    for (let z = 0; z < SIZE; z++) {
      blocks.push(compound([named(TAG.list, 'pos', ints([x, y, z])), named(TAG.int, 'state', int(0))]));
    }
  }
}

const root = named(TAG.compound, '', compound([
  named(TAG.int, 'DataVersion', int(DATA_VERSION)),
  named(TAG.list, 'size', ints([SIZE, SIZE, SIZE])),
  named(TAG.list, 'palette', list(TAG.compound, [compound([named(TAG.string, 'Name', string('minecraft:air'))])])),
  named(TAG.list, 'blocks', list(TAG.compound, blocks)),
  named(TAG.list, 'entities', list(TAG.compound, [])),
]));

mkdirSync(dirname(OUTPUT), { recursive: true });
writeFileSync(OUTPUT, gzipSync(root, { level: 9 }));
console.log(`${OUTPUT}: ${SIZE} x ${SIZE} x ${SIZE} of air, ${blocks.length} blocks`);
