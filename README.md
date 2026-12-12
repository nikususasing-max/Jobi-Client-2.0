# Jobi Client

Fabric utility client for Minecraft Java 1.21.10.

Use it only where cheats are allowed (singleplayer, your own server). Most public servers ban ESP and base finders.

## Modules

- **HUD**: watermark, FPS, coordinates, finder and player results, active module list
- **Freecam** (toggle Left Alt): fly the camera around while your player stays put
- **Player ESP**: boxes around other players, nearest five listed on the HUD
- **Item ESP**: dropped items, with an option for valuables only
- **Entity ESP**: minecarts (chest, hopper, TNT, furnace), item frames, armor stands, villagers
- **Storage ESP**: chests, trapped chests, ender chests, barrels, shulkers, hoppers, furnaces, dispensers/droppers, spawners, signs/banners
- **Bed ESP**
- **Block ESP**: observers, pistons, slime/honey blocks, TNT, nether portals, end portal frames, redstone blocks, repeaters/comparators, powered/detector/activator rails, crafters, redstone lamps, daylight detectors, lightning rods, composters/cauldrons, scaffolding, farmland, crops, sugar cane/bamboo/cactus/kelp, melons/pumpkins, torches/lanterns (each group has its own toggle)
- **Chunk Finder**: outlines chunks containing the block types you pick (spawners, ender chests and shulkers by default)
- **Sus Chunk Detector**: scores chunks by man-made looking blocks (planks, glass, bricks, redstone parts), counts pistons, observers, TNT and similar extra, and reports new ones in chat
- **Base Finder**: flags chunks with enough storage/farm blocks, some storage plus a high sus score, or a crowd of mobs (mob farms, villager halls)

Every ESP and finder has a **Tracers** setting that draws a line from your crosshair to each box. The finders can send a chat alert the first time they flag a chunk.

Villages and other generated structures can show up as false positives in the finders. Raise the thresholds in the menu if they are noisy.

## Controls

- **Right Shift**: open/close the menu
- In the menu: left click toggles a module, right click shows its settings, middle click sets a keybind (Backspace clears it), scroll wheel scrolls the list
- Number settings: left click adds one step, right click subtracts one step

Settings and binds save to `config/jobi.json`.

## Icon

`src/main/resources/assets/jobi/icon.png` is a plain original "J" icon. Replace the file with your own 128x128 PNG if you want a different one.

## Build

This folder has no Gradle wrapper (it could not be downloaded when this was generated). Easiest way:

1. Download a fresh template from https://fabricmc.net/develop/template/ (Minecraft 1.21.10, Mojang mappings, any package name).
2. Copy its `gradlew`, `gradlew.bat` and `gradle/` folder into this folder.
3. Open https://fabricmc.net/develop and update `loader_version` and `fabric_version` in `gradle.properties` to the values shown for 1.21.10.
4. Run `./gradlew build`. The jar is in `build/libs/` (use the one without `-sources`).

Needs JDK 21.

## Known weak spots (written without being able to compile)

These are isolated so they are quick to fix:

- `render/EspLayers.java`: builds the no-depth-test line layer. The render pipeline API changes almost every version.
- `render/EspRenderer.java`: Fabric world render event, `Camera#position()`. Line width is not set per vertex on 1.21.10; newer versions need it.
- `gui/HudRenderer.java`: `HudRenderCallback` (deprecated in newer Fabric API) and `Minecraft#getFps()`.
- `mixin/CameraMixin.java`: assumes `Camera#setRotation(float, float)`.
- `gui/ClickGui.java`: `KeyEvent` / `MouseButtonEvent` signatures (1.21.9+).
- `modules/ItemEsp.java`, `modules/EntityEsp.java`, `scan/ChunkScanner.java`: `ClientLevel#entitiesForRendering()`.
- `scan/Alerts.java`: `Player#displayClientMessage`.

Paste any compile error back and it can be fixed in one pass.

## Supporting newer versions

Keep one branch per Minecraft version and only adapt the files above. Everything else (modules, scanning, config) is version-neutral.

## Update: categories and new ESPs
Menu is now column based (Combat, Player, Movement, Render, World, Misc). Drag a title to move a column,
right click a title to collapse it. New: Redstone ESP, Valuable ESP, Fullbright, Sprint, Auto Jump, Auto Walk,
Fly, Speed, Step, Auto Respawn, Anti AFK, Auto Totem, Kill Aura.
Also: Structure ESP, Base Blocks ESP, Light Overlay (mob spawn spots), Player Detector (players and staff),
Auto Mine, and many more Entity ESP options.
