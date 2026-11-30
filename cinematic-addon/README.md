# Workshop Cinematics

A small, data-driven compatibility add-on for **Cinematic Interactions 0.18.2** and **Cinematic Interactions: Modded Stations 0.3.0**, targeting **Minecraft 1.21.1 / NeoForge 21.1.266**.

This is a clean rebuild. It does not create a second camera, hand-animation, inventory, or menu system. Cinematic Interactions and Modded Stations remain responsible for the actual first-person scene and menu behavior.

## Compatibility method

Modded Stations documents the `cinematic_stations:menu_scene` block tag as the extension point for giving an additional modded block the standard in-world station scene.

This add-on contributes a non-replacing tag at the Minecraft 1.21 resource location:

`data/cinematic_stations/tags/block/menu_scene.json`

## Included in this first rebuild

| Block ID | Source mod version | Verification |
|---|---|---|
| `farmers_spell:alchemist_pot` | Farmer's Spell 'n Spellbooks 1.0.7.1 for Minecraft 1.21.1 | Its block opens the mod's `AlchemistPotMenu`; the normal block menu remains responsible for items and recipes. |

Only this block is enabled for now. The old broad registry-name matcher and the custom camera/arm animation hooks have been removed.

## Deliberate boundaries

- Vanilla stations are left to Cinematic Interactions.
- Stations already covered by Modded Stations are not duplicated.
- Automated belt- or pipe-fed Create machines are not treated as hand-worked stations.
- Blocks without a verified normal menu are not added to the generic menu scene.
- Decorative and storage blocks are not included.
- No workstation is added based only on a guess from its registry name.

Additional non-weapon crafting, food, and factory stations can be added after their exact installed version, registry ID, and menu behavior have been checked. Blocks associated with weapon-related content are outside this add-on's scope.

## Required game mods

Install matching versions on both client and server:

- Minecraft 1.21.1
- NeoForge 21.1.266
- Cinematic Interactions 0.18.2
- Cinematic Interactions: Modded Stations 0.3.0
- Workshop Cinematics 0.1.0

The add-on declares both Cinematic mods as required dependencies. It does not bundle either dependency.

## Build and tests

Requires JDK 21 and Gradle 8.10.2.

```sh
gradle clean build --no-daemon
```

The JAR is written to `build/libs/`. Unit tests verify that the packaged tag is valid JSON, merges rather than replaces upstream entries, and contains only the verified block ID.

## Verification status

A successful Gradle build confirms compilation, resource packaging, and unit tests. It does not prove the in-game scene is visually correct. The first-person interaction still needs to be checked in a Minecraft 1.21.1 client with both required Cinematic mods installed. A dedicated-server join should also be checked before calling multiplayer behavior verified.
