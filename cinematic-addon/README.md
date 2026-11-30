# Workshop Cinematics

Standalone NeoForge addon targeting **Minecraft 1.21.1 / NeoForge 21.1.266**.

## Required behavior

- One standalone addon; optional compatibility adapters can be added as target mods are verified.
- Workstations and suitable processing machines can receive distinct interaction animations.
- Existing useful GUIs are never cancelled, replaced, or hidden.
- **Storage blocks are excluded**: chests, barrels, drawers, backpacks, shulker boxes, and other blocks with storage-oriented names are denied before workstation matching.
- No dependency on, or copied implementation from, Cinematic Interactions. Reference mods are design references only.

## Current prototype

The client-side interaction system now includes:
- Distinct short animation profiles for supported vanilla workstations and selected Create-style processing blocks.
- First-person arm/hand pose transforms through NeoForge's arm-render event.
- Third-person full-body model posing for the local player: torso lean and twist, head counter-tilt, coordinated arm reach/work motion, and subtle leg/knee weight shifts.
- A subtle eased camera cue layered onto the player's current view.
- The original block interaction is not cancelled or delayed, so the block's normal behavior and GUI remain available.
- Storage-name deny-list checked before workstation matching.

Important limitations:
- This is an early animation prototype, not a finished cinematic recreation. It does not yet reposition or seat the player, animate a full-body approach/lean, or implement bespoke item/tool choreography.
- First-person hand transforms are visible when the game is rendering the player's hand; a block GUI may cover that view. Third-person arm poses can be seen when the player model is rendered.
- Generic registry-name matching is only a first-pass heuristic. It is not verified compatibility for every mod in the 193-entry inventory.
- In-game testing is still required. A successful Gradle build only confirms compilation.

## Build

Requires JDK 21 and Gradle 8.10.2 or compatible. From this directory:

```sh
gradle build --no-daemon
```

The jar is written to `build/libs/`. The GitHub Actions workflow uploads it as an artifact after a successful build.
