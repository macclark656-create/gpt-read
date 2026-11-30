# Workshop Cinematics

Standalone NeoForge addon targeting **Minecraft 1.21.1 / NeoForge 21.1.266**.

## Implemented interaction systems

The current branch now includes:
- Per-family workstation motion profiles for common vanilla, Create-style, processing, cooking, and arcane workstation registry names.
- First-person arm/item transforms, including small gestures keyed to held utility items.
- Third-person torso, head, arm, and leg poses, with low seated-work poses for selected table-style stations.
- Eased camera focus toward the clicked workstation.
- Optional multiplayer cue synchronization: the server broadcasts a lightweight workstation cue to clients tracking the chunk; each client renders the matching remote player's pose locally.
- Storage exclusions are checked before workstation-name matching.

## Important limits

- Player approach and seated poses are render-only. The addon does not automatically move, teleport, mount, or change the server-authoritative position of a player.
- Multiplayer synchronization shares the animation cue, not custom skeletal data; each client calculates the pose locally. All participants need the addon installed.
- Held-item gestures animate the arm carrying the item; they do not create custom per-item meshes or bespoke hand IK.
- Registry-name profiles are compatibility heuristics, not hand-authored adapters for every mod. The 193-line mod inventory is not proof that every listed mod's machines are supported.
- GUI behavior and block interactions are intentionally not replaced. Storage blocks remain excluded.
- A successful CI build and in-game testing on NeoForge 21.1.266 / Minecraft 1.21.1 are still required before calling this stable.

## Required behavior

- One standalone addon; optional compatibility adapters can be added as target mods are verified.
- Workstations and suitable processing machines can receive distinct interaction animations.
- Existing useful GUIs are never cancelled, replaced, or hidden.
- **Storage blocks are excluded**: chests, barrels, drawers, backpacks, shulker boxes, and other blocks with storage-oriented names are denied before workstation matching.
- No dependency on, or copied implementation from, Cinematic Interactions. Reference mods are design references only.

## Version 1.0.0 release build

The client-side interaction system now includes:
- Distinct short animation profiles for vanilla workstations, Create and Create-addon processing blocks, and heuristic name families covering common modded crafting/processing machines (presses, mixers, crushers, mills, sawmills, kilns, smelters, foundries, compressors, centrifuges, extruders, washers, pumps, boilers, cooking pots, cutting boards, alchemy/ritual stations, and farming machines).
- First-person arm/hand pose transforms through NeoForge's arm-render event.
- Third-person full-body model posing for the local player: torso lean and twist, head counter-tilt, coordinated arm reach/work motion, and subtle leg/knee weight shifts.
- An eased camera focus toward the clicked workstation, followed by a release beat and subtle per-profile camera motion.
- The original block interaction is not cancelled or delayed, so the block's normal behavior and GUI remain available. Animation cues stop while a GUI is open, and only the main-hand click starts a cue.
- Storage-name deny-list checked before workstation matching.

Important limitations:
- This 1.0.0 package is the first release build, but it is not yet a fully verified final cinematic recreation. It does not yet reposition or seat the player, perform a true walk-to-station sequence, implement bespoke item/tool choreography, or synchronize animation state to other players. Current full-body posing is a render-only local-player animation and does not move the server-side player entity.
- First-person hand transforms are visible when the game is rendering the player's hand; a block GUI may cover that view. Third-person arm poses can be seen when the player model is rendered.
- Generic registry-name matching is only a first-pass heuristic. It is not verified compatibility for every mod in the 193-entry inventory; Create addon coverage is based on matching their exposed block registry names, not dedicated adapters.
- In-game testing is still required before calling this fully final/stable. A successful Gradle build only confirms compilation. The version number identifies the release package; it does not claim that all mod integrations or cinematic features have been tested.

## Build

Requires JDK 21 and Gradle 8.10.2 or compatible. From this directory:

```sh
gradle build --no-daemon
```

The jar is written to `build/libs/`. The GitHub Actions workflow uploads it as an artifact after a successful build.
