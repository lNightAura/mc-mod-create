# Flower poter

A client-side Fabric utility mod for **Minecraft Java 1.21.11**.

## What it does

1. Watches for a newly placed rail near the player.
2. If a TNT Minecart exists anywhere in the inventory, automatically uses one on that new rail.
3. After placement, automatically selects the remaining TNT Minecart stack (the practical equivalent of middle-click Pick Block on the placed minecart), ready for the next placement.
4. Stops automatically when no TNT Minecarts remain.

## Settings

Open **Mods → Flower poter → Configure** with Mod Menu installed.

- **Auto-place delay:** 0–20 ticks.
- **Auto reselect delay:** 0–20 ticks.

Settings are saved to `.minecraft/config/flower-poter.json`.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API for 1.21.11
- Mod Menu 17.x (optional, for settings)
- Java 21 to build

## Build on Windows

Run `powershell -ExecutionPolicy Bypass -File .\build.ps1` in this folder. The first build downloads Gradle and Fabric/Minecraft dependencies.

The resulting jar is in `build\libs`. Install it in `.minecraft\mods` together with Fabric API and (optionally) Mod Menu.

## Notes

- This is client-side automation. Multiplayer servers may reject or restrict automated interactions.
- Rail detection scans a 13×7×13 area around the player. Keep newly placed rails within that area.
- The auto-reselect step selects the remaining inventory stack; it does not create or duplicate minecarts.
