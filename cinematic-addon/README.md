# Workshop Cinematics

Standalone NeoForge addon targeting **Minecraft 1.21.1 / NeoForge 21.1.266**.

## Non-negotiable behavior

- One addon; optional integrations are loaded only when their target mods are present.
- Workstations and suitable processing machines may receive distinct cinematic interaction profiles.
- Existing useful machine GUIs remain available.
- **All storage blocks are excluded**: chests, barrels, drawers, backpacks, shulker boxes, and other storage/container blocks retain vanilla or original-mod behavior.
- No dependency on, or copied implementation from, Cinematic Interactions. Reference mods are behavior/design references only.

## Project structure

This repository's `modlist.txt` is the compatibility inventory. The addon project is isolated under this directory so it does not overwrite the inventory or README at the repository root.

## Current status

This is the initial build scaffold, not a finished cinematic addon. It contains the NeoForge entrypoint and build metadata. The actual client-side camera/pose/hand animation pipeline, per-block profiles, compatibility adapters, and in-game tests still need implementation. Do not treat this revision as a release-ready mod.

## Build

Requires JDK 21 and Gradle 8. Use:

```sh
gradle build
```

The resulting jar is under `build/libs/`.
