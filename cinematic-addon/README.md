# Workshop Cinematics

A data-driven compatibility add-on for **Cinematic Interactions 0.18.2** and **Cinematic Interactions: Modded Stations 0.3.0**, targeting **Minecraft 1.21.1 / NeoForge 21.1.266**.

This add-on reuses the existing Cinematic Interactions scene, camera, hand animation, inventory, and menu behavior. It does not create a competing animation system.

## How compatibility works

Modded Stations documents the `cinematic_stations:menu_scene` block tag as its extension point for adding modded blocks to the standard in-world workstation scene. This project contributes optional entries to:

`data/cinematic_stations/tags/block/menu_scene.json`

Optional tag entries are ignored when their source mod is not installed.

## Verified workstation entries

| Block ID | Installed source mod | Why it qualifies |
|---|---|---|
| `farmers_spell:alchemist_pot` | Farmer's Spell 'n Spellbooks 1.0.7.1 | Opens the mod's `AlchemistPotMenu`. |
| `irons_spellbooks:inscription_table` | Iron's Spells 'n Spellbooks 3.16.4 | Opens the `InscriptionTableMenu`. |
| `irons_spellbooks:scroll_forge` | Iron's Spells 'n Spellbooks 3.16.4 | Opens the `ScrollForgeMenu`. |

Farmer's Delight's Cooking Pot is already supported by Modded Stations 0.3.0, so this add-on does not duplicate it. The Cutting Board is not added to the generic menu-scene tag because it uses direct item-on-board interactions rather than a normal menu.

## Pack coverage rules

The repository contains many JARs, but not every mod adds a workstation. Each candidate must have a real player-facing station interaction that fits the scene type and a verified registry ID and interaction/menu implementation.

- Vanilla stations remain handled by Cinematic Interactions.
- Stations already supported by Modded Stations are not duplicated.
- Create machines that are primarily fed by belts or pipes are excluded from hand-worked menu scenes.
- Storage, decoration, libraries, and blocks without a suitable player-facing menu are excluded.
- Weapon-related content is outside this add-on's scope.
- Unknown ZIP contents and unverified blocks are not claimed as supported.

## Required game mods

Install matching versions on both client and server:

- Minecraft 1.21.1
- NeoForge 21.1.266
- Cinematic Interactions 0.18.2
- Cinematic Interactions: Modded Stations 0.3.0
- Workshop Cinematics 0.2.0

The add-on declares the two Cinematic mods as required dependencies. Source workstation mods are optional; their tag entries are marked optional and are skipped when absent.

## Build and tests

Requires JDK 21 and Gradle 8.10.2.

```sh
gradle clean build --no-daemon
```

The JAR is written to `build/libs/`. Unit tests verify the tag resource, its non-replacing behavior, and its optional block entries.

## Verification status

Source inspection confirms the listed blocks open the stated menus. A successful Gradle build will confirm compilation, resource packaging, and tests; it does not prove that each scene looks correct in-game. Client testing with the exact mod versions and a dedicated-server join are still required before calling the add-on runtime-verified.
