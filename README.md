# HM Inventory Key

[![GitHub](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/github_vector.svg)](https://github.com/HMLabs-Gaming/hm-inventory-key)

HM Inventory Key is a client-side Fabric mod for Minecraft Java 26.4.1.
It restores mouse-hover hotbar swaps when a hotbar slot is bound to a key
that vanilla also uses for inventory navigation or selection.

## Install

1. Create a Minecraft Java 26.4.1 profile with Fabric Loader 0.20.1 or later
   and Java 25.
2. Put the HM Inventory Key JAR in that profile's `mods` folder.
3. If you want an in-game switch, install [Mod Menu](https://modrinth.com/mod/modmenu)
   for Minecraft 26.4.1 in the same profile.

Fabric API is optional. Only the client needs the mod.

## Settings

The feature is on by default for new installations and keeps your saved
preference when you upgrade. To change it, open **Mods → HM Inventory Key**,
click the configure button, and toggle **Prioritize hotbar swaps**. Changes
apply immediately and are saved automatically.

## Use

In **Options → Controls → Key Binds**, assign **Tab** to a hotbar slot.
Open your inventory or a chest, move the mouse pointer over a slot, and tap
Tab. The game performs its usual hotbar swap. Holding the key performs one
swap while the mod handles that press.

## Scope

- Supports Tab, the arrow keys, Space, Enter, and keypad Enter when they are
  bound to a hotbar slot and the mouse is over a slot that accepts the swap.
- Focused text fields and menu activation retain their vanilla input handling.
  With the pointer away from slots, keyboard navigation works as usual.
- The creative inventory tab supports regular player slots. The creative item
  catalog and item deletion keep their vanilla behavior.
- Standard number keys keep their vanilla behavior. All inventory navigation
  bindings remain managed by Minecraft.

## Build

Run `sh ./gradlew build` on macOS or Linux, or `.\gradlew.bat build` on
Windows, with JDK 25. The mod JAR is in `build/libs/`.

The build uses Fabric Loader 0.20.1 and the Loom 1.20.2 / Gradle 9.9.0
pair used by HM Scoreboard Toggle for 26.4.1. The original 26.4
recommendations are in the [Fabric 26.4 update notes](https://fabricmc.net/2026/12/08/264.html).

## Related Minecraft issues

- [MC-313634](https://mojira.dev/MC-313634) tracks inconsistent hotbar swaps when bound to Tab.
- [MC-313100](https://mojira.dev/MC-313100) tracks configurable inventory navigation.
