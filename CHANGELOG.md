## 2.0.1+26.4

- Fixed the Void Blossom cavern not generating. Its blocks were placed at shifted positions outside the chunk, so the cavern, its crystal spikes and the boss summon block never appeared.
- Fixed the cavern reading terrain outside the chunk it was generating. On 26.4 this logged an "unsafe terrain read during worldgen" error for every block (hundreds of MB of log) and slowed world generation near the structure.

## 2.0.0+26.4

First release of the 26.4 port of Barribob's Bosses of Mass Destruction (last version 1.10.2 for 1.21.1).

- Runs on Minecraft 26.4 and 26.4.1, on both Fabric and NeoForge.
- All four bosses (Night Lich, Obsidilith, Nether Gauntlet, Void Blossom), their structures, blocks, items, recipes, loot and advancements are in.
- Rewritten rendering for 26.4 and GeckoLib 5: boss models, the Gauntlet laser and energy shield, Obsidilith runes, Void Blossom spikes and petals, custom particles and segmented boss bars.
- Data files converted to the 26.4 formats.
- No longer needs Cardinal Components.
- Same mod id as the original, so 1.21.1 blocks and items keep their ids.
