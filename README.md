# Bounded Worlds

> **Updated for Minecraft 1.21.1 on NeoForge 21.1.268.**
> Versions up to 0.6.1 targeted Forge 1.20.1. From 0.7.0 on, the mod targets NeoForge 1.21.1 only.

Bounded Worlds puts a world border around spawn and makes sure the biomes and structures you choose generate inside it. It was heavily inspired by Terraria's world system.

It is meant for:
- modpacks with progression,
- servers with small maps,
- players who don't want to travel thousands of blocks to find a biome.

Download: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/bounded-worlds)

## Features

- **World size picker.** The world-creation screen (World tab) gets a *World Size* row with Small, Medium and Large. You have to pick one before the world can be created. The border is set once, on the first server start, centred on spawn.
- **Guaranteed biomes.** At world creation, the mod checks the area inside the border for each required biome or biome tag. If one is missing, it plants a forced biome zone where the terrain fits that biome. Climate fades in gradually toward the zone, so its edges use vanilla-style transitions rather than a hard line.
- **Guaranteed structures.** Each listed structure gets a minimum count, plus an optional maximum. If too few would generate naturally, the missing ones are placed on the structure's own placement grid, in a valid biome. `/locate` is capped at the border, so it no longer hangs searching outside it.
- **Terrain shaping.** When the ground doesn't suit a forced biome, the terrain is reshaped: islands are raised for land biomes and sea basins are carved for ocean biomes.
- **Terraria-style layout.** This is optional. Hot biomes go in one direction and cold ones in the opposite direction; humid and dry biomes go on the perpendicular axis. Each direction is either fixed or random per seed.
- **Border biome.** This is optional. A ring of one fixed biome (ocean by default) runs along the inside of the world border.
- **Modded dimensions** can be configured per dimension. This is experimental.
- **Server-side.** Vanilla clients can join a server running the mod. The world-size picker only appears for clients that have the mod installed.
- **Compatible with TerraBlender.**

## Installation

1. Install **NeoForge 21.1.268** (or a later 21.1.x) for **Minecraft 1.21.1**.
2. Put `bounded_worlds-<version>-1.21.1.jar` in the `mods/` folder.

## Configuration

All configuration lives in `config/bounded_worlds/`. Files from older layouts are moved there automatically.

### `common.toml`

| Key | Default | Description |
|---|---|---|
| `world.smallRadius` / `mediumRadius` / `largeRadius` | 1500 / 3000 / 5000 | Border radius, in blocks, for each size tier |
| `world.defaultWorldSize` | `MEDIUM` | Size used when none was picked (for example on a dedicated server) |
| `world.forcedBiomeSize` | `MEDIUM` | Size of forced biome zones: SMALL is 100–200 blocks, MEDIUM 250–350, LARGE 400–600 |
| `world.terrainShaping` | `true` | Reshape terrain to fit forced biomes |
| `world.borderBiomeEnabled` | `false` | Turn on the border biome ring |
| `world.borderBiome` | `minecraft:ocean` | Biome used for the ring |
| `world.borderBiomeWidth` | 256 | Width of the ring, in blocks, measured inward from the border |
| `directional.enabled` | `false` | Turn on the Terraria-style hot/cold and humid/dry layout |
| `directional.hotDirection` | `SOUTH` | Direction of hot biomes. Cold biomes go the opposite way. `RANDOM` picks one from the seed |
| `directional.humidDirection` | `EAST` | Direction of humid biomes. Must be perpendicular to `hotDirection` |

### `requirements.json`

Lists the required biomes and structures for each dimension:

```json
{
  "config_version": 1,
  "dimensions": {
    "minecraft:overworld": {
      "requiredBiomes": ["minecraft:mushroom_fields", "#c:is_hot"],
      "structures": {
        "minecraft:monument": { "min": 1, "max": 1 },
        "minecraft:village": 3
      }
    }
  }
}
```

- A biome entry is either a biome ID or a biome tag starting with `#`. NeoForge 1.21 uses the common `c:` tags. Old `#forge:` tags are converted to `#c:` automatically, and a warning is logged.
- A structure entry is either a number, which is the minimum, or an object with `min` and `max`.
- Keys that start with `_` are ignored, so you can use them as comments.

The world is set up on its first start, and a `bounded_worlds_initialized.dat` marker is written to the world folder. Delete that file to run the setup again.

## Building from source

This needs Java 21. The build uses ModDevGradle.

```sh
./gradlew build        # the jar goes to build/libs/
./gradlew runClient    # start a development client
```

## License

MIT. See [LICENSE](LICENSE).

Author: Denlille. The project was built with the help of Claude Code.
