# Bosses of Mass Destruction Reborn (26.4 port)

Four big bosses with their own structures, attack patterns, segmented boss bars and loot: the **Night Lich**, the **Obsidilith**, the **Nether Gauntlet** and the **Void Blossom**. For Minecraft 26.4 on **Fabric** and **NeoForge**.

This is a port by **MohgWorks** of Barribob's [Bosses of Mass Destruction](https://github.com/Barribob/BossesOfMassDestruction), which stopped at Minecraft 1.21.1 (Fabric). The bosses, models, textures, sounds and structures are Barribob's work, released under the GNU LGPL v3. This port is released under the same license, and its full source is in this repository. It is not affiliated with or endorsed by Barribob.

The multipart hitbox code comes from Barribob's MultipartEntities library (MIT, see `LICENSE-MultipartEntities`), bundled into the mod.

## The bosses

| Boss | Where | How to start the fight | Drops |
|---|---|---|---|
| Night Lich | Lich Tower in cold biomes | Climb the tower. Killing 50 mobs also drops a Soul Star that leads to one | Ancient Anima |
| Obsidilith | Obsidian arena in the End | Put an Eye of Ender in the Obsidian Altar | Obsidian Heart |
| Nether Gauntlet | Underground arena in the Nether | Break the Ancient Carved Blackstone | Blazing Eye |
| Void Blossom | Cave under the Overworld | Follow the pollen of a Void Lily | Void Thorn, Crystal Fruit |

Boss drops craft into the **Staff of Suppression** (no mob spawns within 64 blocks), **Blast Amplifier** (explosions 30% stronger within 64 blocks), **Table of Elevation** (creative flight in a 7x7 column), **Earthdive Spear** (short teleport through solid blocks), **Charged Ender Pearl** (reusable, brief resistance after teleporting), **Void Lily** and **Brimstone Nectar** (resets nearby boss structures so you can fight again).

Each boss has its own config section (health, damage, armor, attack settings). Edit `config/bosses_of_mass_destruction.json5`, or use the in-game screen through Mod Menu on Fabric or the Mods list on NeoForge.

## Changes from the original

- Rewritten for the 26.4 rendering system (GeckoLib 5, render states, the new GUI and particle code), the 26.4 data formats (loot tables, recipes, advancements, item models) and Mojang mappings.
- Now a MultiLoader mod: one codebase builds a Fabric jar and a NeoForge jar.
- Cardinal Components is no longer needed.
- Boss bars use the 26.4 sprite system, with the original divider marks.

Worlds from the 1.21.1 mod use the same mod id (`bosses_of_mass_destruction`), so blocks and items carry over, but back up first: updating a world across that many Minecraft versions is never guaranteed.

## Requirements

- Minecraft 26.4 or 26.4.1, Java 25
- **Fabric:** Fabric Loader 0.20.1+, Fabric API, Fabric Language Kotlin, GeckoLib 5, Cloth Config. Mod Menu is optional.
- **NeoForge:** NeoForge 26.4.1.0-beta+, Kotlin for Forge, GeckoLib 5, Cloth Config.
- Needed on both the server and the client.

## Building

```
./gradlew build
```

Jars land in `fabric/build/libs` and `neoforge/build/libs`.

## License

GNU Lesser General Public License v3.0 only, the same as the original mod. See `LICENSE`. The bundled multipart library is MIT, see `LICENSE-MultipartEntities`.

Original mod by Barribob. 26.4 port by MohgWorks.
