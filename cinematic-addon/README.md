# Workshop Cinematics

Standalone NeoForge addon targeting **Minecraft 1.21.1 / NeoForge 21.1.266**.

## Required behavior

- One standalone addon; optional compatibility adapters can be added as target mods are verified.
- Workstations and suitable processing machines can receive distinct, short camera cues.
- Existing useful GUIs are never cancelled, replaced, or hidden.
- **Storage blocks are excluded**: chests, barrels, drawers, backpacks, shulker boxes, and other blocks with storage-oriented names are denied before workstation matching.
- No dependency on, or copied implementation from, Cinematic Interactions. Reference mods are design references only.

## Current implementation

The first prototype includes:
- A client-only right-click listener for recognized workstation and processing-block registry names.
- Separate camera-motion profiles for common vanilla stations and Create-style machines (mechanical crafter, press, mixer, deployer, millstone, saw, crushing wheel, basin/spout, and drill).
- A short eased camera sway that ends after its profile duration.
- Safety checks that stop the effect if a screen opens, the player moves away, or the target block is no longer valid.
- A storage-name deny-list that takes precedence over workstation matching.
- A GitHub Actions build workflow.

This is **not yet a finished release**. It does not yet provide full player-body repositioning, bespoke hand/arm animation, explicit adapters for all 193 listed mods, or in-game compatibility testing. Generic registry-name matching is only a first-pass heuristic; it is not proof that every matched block is appropriate.

## Build

Requires JDK 21 and Gradle 8.10.2 or compatible. From this directory:

```sh
gradle build --no-daemon
```

The jar is written to `build/libs/`. The GitHub Actions workflow uploads it as an artifact after a successful build.
