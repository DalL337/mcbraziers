<p align="center">
  <img src="docs/images/emblem.png" alt="MC Braziers emblem: braziers with blue, green, orange, purple and white fire on a sunset beach" width="320">
</p>

# MC Braziers for NeoForge 1.21.1

A mod for Minecraft that adds metal braziers in a vanilla+ style. A brazier is a campfire held in a cage
of bars: the bars set its **tier**, and the campfire sets its **fire type**. Braziers stand on the floor,
mount on walls, or hang from chains and ceilings. They cook food, light your builds, and join up into
fire pits.

**This branch is the NeoForge build for Minecraft 1.21.1.** It has the features of MC Braziers 1.2.0.
The Fabric build for Minecraft 26.3 is on the
[`main` branch](https://github.com/DalL337/mcbraziers/tree/main). The two are the same mod: blocks and
items have the same ids in both.

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**

## Requirements

| You need | Version |
|---|---|
| Minecraft: Java Edition | 1.21.1 |
| [NeoForge](https://neoforged.net/) | 21.1.266 or newer, for Minecraft 1.21.1 |
| Java | 21 (the official Minecraft launcher supplies it) |

No other mod is needed. On a server, install the mod on the server and on every player's game.

## Install

1. Install NeoForge for Minecraft 1.21.1 with the installer from [neoforged.net](https://neoforged.net/),
   or pick NeoForge 1.21.1 in your launcher.
2. Download `mcbraziers-1.2.0-neoforge-1.21.1.jar` from this repository's
   [Releases](https://github.com/DalL337/mcbraziers/releases) page. The file without `neoforge` in its
   name is the Fabric build and will not load here.
3. Put the jar in your `mods` folder (on Windows, `%appdata%\.minecraft\mods`).
4. Start Minecraft with the NeoForge profile. The braziers are in their own creative tab.

## Copper on Minecraft 1.21.1

Minecraft 1.21.1 has no copper bars, copper chains or copper nugget; they came in a later version. The
copper tier works either way:

- **If another mod adds them** under the game's own ids, as Vanilla Backport does, the copper recipes
  are the Fabric build's: 8 copper bars around a campfire make a copper brazier of the bars' aging and
  wax state, and the Copper Campfire takes a copper nugget. Any mod's copper nugget works.
- **If no mod does**, 8 copper ingots around a campfire make the plain copper brazier, and the Copper
  Campfire takes a copper ingot. Exposed, weathered and oxidized braziers come from letting one age,
  and waxed ones from honeycomb.

A brazier hangs from the game's chain, and from copper chains where a mod adds them and tags them as
chains.

## What's in it

**Tiers.** Each tier is made from its own bars and has its own perk.

| Tier | Bars | Perk |
|---|---|---|
| Copper | copper bars, or copper ingots (see above) | the cheap starting tier; ages like vanilla copper |
| Iron | vanilla iron bars | cooks 1.25× faster |
| Diamond | diamond bars | cooks 1.5× faster |
| Obsidian | obsidian or crying obsidian bars | cooks 1.5× faster; explosion-proof |
| Prismarine | prismarine bars | cooks 1.5× faster; stays lit in water and can be lit underwater |
| Netherite | netherite bars | cooks 2× faster; explosion-proof and water-proof; the item survives lava |

**Fire types.** The campfire you craft with sets the colour and the light level.

| Fire | Campfire | Light |
|---|---|---|
| Orange | Campfire | 15 |
| Green | Copper Campfire (new) | 14 |
| Purple | Amethyst Campfire (new) | 12 |
| Blue | Soul Campfire | 10 |

**Also:**

- Floor braziers have a grate you open and close with an empty hand. Wall and hanging braziers are
  always closed. Closed braziers cook like campfires, up to 4 items at once. Open ones burn anything
  that steps in.
- Floor braziers side by side join into one fire pit. Wall braziers in a row on the same wall join up
  too, and the row turns where two walls meet. It also wraps round a block's outside corner when both
  faces have wall braziers.
- Click a brazier with a brazier in hand to grow its fire pit. The side of a floor brazier adds one
  beside it. The end or the front of a wall brazier adds the next one along the wall, or straight on
  past where the wall ends. Sneak-click to place against the clicked face instead.
- Copper braziers age through four stages. Wax them with honeycomb, and scrape them with an axe.
- Diamond, obsidian, crying obsidian, prismarine and netherite bars are placeable blocks that connect
  like iron bars.
- Water puts out most braziers. Sneak-click with an empty hand turns any brazier off, and
  `/brazier extinguish` toggles the one you're looking at.

**Crafting:** surround any campfire with 8 bars of the tier you want. New bars are 8 iron bars around
1 diamond, obsidian, crying obsidian or prismarine crystals; netherite bars are 8 diamond bars around
1 netherite ingot. The Amethyst Campfire is crafted like a campfire, with an amethyst shard in place of
the coal. The copper recipes are described under [Copper on Minecraft 1.21.1](#copper-on-minecraft-1211).

## Screenshots

These were taken in the Fabric build.

<table>
  <tr>
    <td width="50%"><img src="docs/images/screenshots/lineup-day.jpg" alt="Braziers of every tier and fire type on a sandy beach by day"></td>
    <td width="50%"><img src="docs/images/screenshots/bars.jpg" alt="Netherite, diamond, crying obsidian, obsidian and prismarine bars standing on sand"></td>
  </tr>
  <tr>
    <td>Every tier and fire type, with the Copper and Amethyst Campfires at the back.</td>
    <td>The placeable bars: netherite, diamond, crying obsidian, obsidian and prismarine.</td>
  </tr>
  <tr>
    <td><img src="docs/images/screenshots/lineup-night-solas.jpg" alt="The braziers at night with Solas shaders, lighting the sand in orange, green, blue and purple"></td>
    <td><img src="docs/images/screenshots/lineup-night-photon.jpg" alt="The braziers at night with Photon shaders, lighting the sand in their fire colours"></td>
  </tr>
  <tr>
    <td>At night with Solas: each fire lights the sand in its own colour.*</td>
    <td>At night with Photon, with its Colored Lights setting on.*</td>
  </tr>
</table>

\*Coloured light from braziers needs MC Braziers support in the shader pack itself. A pack finds the
braziers by their block ids, which are the same in this build.

## Differences from the Fabric build

Everything a player can see or do is meant to be the same, but for what Minecraft 1.21.1 lacks:

- The copper recipes depend on which mods are installed, as described above.
- Copper fire's flame on wall and hanging braziers, and the chain on hanging copper braziers, are drawn
  by recolouring the game's soul flame and chain while it loads. They have the colours the later game
  gives them.

The full list is in [the port's requirements](docs/prds/mcbraziers-neoforge-1.21.1.md).

## Build from source

You need a JDK 21 installed (CI uses Eclipse Temurin 21). The Gradle wrapper downloads Gradle, Minecraft
and NeoForge. It won't download a JDK: if Gradle can't find Java 21, set `JAVA_HOME` to your JDK 21
folder.

```sh
git clone -b mc/1.21.1-neoforge https://github.com/DalL337/mcbraziers.git
cd mcbraziers
./gradlew build        # on Windows: gradlew build
```

The mod is `build/libs/mcbraziers-1.2.0-neoforge-1.21.1.jar` (the `-sources` jar is the source code).
The build also runs the unit tests and the headless game tests, the game tests twice: in a game without
copper bars and in one with stand-ins for them. `./gradlew runClient` starts a development game with the
mod loaded, and `./gradlew runData` writes the recipes, loot tables, tags and names again.

The design is in [docs/prds/mcbraziers-1.0.md](docs/prds/mcbraziers-1.0.md), what this build had to do
differently is in [docs/prds/mcbraziers-neoforge-1.21.1.md](docs/prds/mcbraziers-neoforge-1.21.1.md),
and the stack and its versions are in [docs/TOOLING.md](docs/TOOLING.md).

## License

MC Braziers is released under the [MIT License](LICENSE).

Minecraft and its assets belong to Mojang. The mod ships no Mojang files: its textures are original, and
the green and purple flames and the copper-coloured chains are the game's own soul flame and chain,
tinted or recoloured by the game from your copy of Minecraft.
