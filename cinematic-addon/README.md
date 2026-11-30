# Workshop Cinematics

Version **1.1.0** for **Minecraft 1.21.1 / NeoForge 21.1.266**.

This project is a small compatibility add-on for **Cinematic Interactions 0.18.2** and **Cinematic Interactions: Modded Stations 0.3.0**. It does not implement a second camera or animation system. The upstream mods provide the first-person scene, inventory drawer, menu interactions, and session handling.

## Required mods

Install all of the following on the client and server:

- Cinematic Interactions **0.18.2**
- Cinematic Interactions: Modded Stations **0.3.0**
- Workshop Cinematics **1.1.0**

The Modded Stations file is not included or bundled in this project. Your repository's mod inventory lists Cinematic Interactions 0.18.2, but does not list Modded Stations 0.3.0; add that separate dependency to the game instance before testing this add-on.

## Verified menu-scene blocks

The compatibility allowlist is deliberately small and exact:

| Registry ID | Installed/source version | Why it is included |
|---|---|---|
| `farmers_spell:alchemist_pot` | Farmer's Spell 'n Spellbooks 1.0.7.1 | Its block opens `AlchemistPotMenu`. |
| `irons_spellbooks:inscription_table` | Iron's Spells 'n Spellbooks 3.16.4 | Its block opens `InscriptionTableMenu`. |
| `irons_spellbooks:scroll_forge` | Iron's Spells 'n Spellbooks 3.16.4 | Its block opens `ScrollForgeMenu`. |

The three IDs are contributed through the `cinematic_stations:menu_scene` block tag. The data file is merged with the upstream tag rather than replacing it.

## Deliberate exclusions

- Vanilla workstations are left to Cinematic Interactions itself.
- Create-style belt/pipe processing machines are not added; Modded Stations documents those as intentionally excluded because a hand-worked scene would interfere with their machine workflow.
- Blocks without a normal menu are not tagged. For example, the Farmer's Spell cinderous stove is a stove block entity but does not open a menu, so it is not a generic menu-scene candidate.
- Unverified blocks and decorative/storage blocks are not included. A registry name that sounds like a workstation is not enough.

## What this add-on changes

- Adds a non-replacing data tag for the three verified menu-backed blocks.
- Declares exact required versions for Cinematic Interactions and Modded Stations.
- Contains no client animation hooks, camera transforms, custom packets, or replacement menu code. This avoids competing with the upstream Cinematic session system.

## Verification status

- Unit tests check the exact allowlist and packaged tag resource.
- GitHub Actions must pass the Gradle build and tests for the current commit.
- A successful build does **not** prove the scenes work in-game. This project has not been runtime-tested in a Minecraft client or dedicated server yet. Confirm each station in a copied test instance before using it in a main world.

## Build

Requires JDK 21 and Gradle 8.10.2 or compatible. From this directory:

```sh
gradle build --no-daemon
```

The JAR is written to `build/libs/`.
