# Skybox Menu

<img src="modrinth-icon.png" width="96" align="right" alt="Skybox Menu icon">

A client-side Fabric mod for **Minecraft 1.21.11** that turns every `/customskyboxes` command of
[Custom Skyboxes](https://modrinth.com/mod/customskyboxes) into a point-and-click menu.
It works with any Custom Skyboxes resource pack, for example
[GalaxyPack](https://modrinth.com/resourcepack/customgalaxypack-customskyboxes).

Skybox Menu does not touch the Custom Skyboxes internals. It builds the same commands you would type
and sends them, so anything the commands can do, the menu can do.

**Download:** [Modrinth](https://modrinth.com/mod/skyboxmenu) | [GitHub Releases](https://github.com/NotJoja/skyboxmenu/releases)

## Requirements

- Minecraft 1.21.11, Fabric Loader 0.16+, Java 21
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Custom Skyboxes](https://modrinth.com/mod/customskyboxes)
- At least one Custom Skyboxes resource pack, enabled in the resource pack screen

## Install

1. Put `skyboxmenu-1.0.0.jar`, Fabric API and Custom Skyboxes in your `mods` folder.
2. Enable your skybox resource pack(s).
3. Join a world and press **K**.

The key can be changed in Options > Controls > Skybox Menu.

## Using the menu

The menu is docked on the left so you can watch the sky change on the right. The game does not pause.

- Pick a tab, set the fields, then press **Apply** (or Enter). The exact command is shown in the preview
  line at the bottom, and **Copy** puts it on your clipboard.
- The `x` next to a field puts it back to its default. Fields left on *Default* are left out of the command.
- Lists (textures, models, biomes, presets) open a searchable picker. In pickers that allow it, you can type
  your own value, such as `#ff8800` or `namespace:file.png`.
- Mouse wheel scrolls the form. Escape closes the menu, or leaves a text box you are typing in.
- Your settings and the selected tab are saved to `config/skyboxmenu.json` and restored on the next start.

### Tabs

| Tab | Commands | What it does |
| --- | --- | --- |
| **Sky** | `set` | Sky, day sky, night sky, stars, sun, moon, custom layers, clouds, rain, snow and rifts. Only the options that apply to the chosen type are shown. |
| **Effects** | `animate` | Live effects (pulse, rotation, shockwave, rift explosions...) with time, colour, strength, size and loop. Includes stop buttons. |
| **Models** | `model set`, `model animate` | GeckoLib models for the sun, moon, custom layer and rifts, and their animations. |
| **Biomes** | `biome set/animate/clear/list` | The same options as Sky and Effects, limited to one biome. |
| **Manage** | `clear`, `reload`, `animate stop` | Remove skyboxes and quick actions. |

### Common recipes

**Change the sky**
Sky tab, Type `night_sky`, Texture `nebula_violet.png`, Apply.

**Make the sky spin** (the same as `/customskyboxes animate sky rotation 2000 loop=true`)
Sky tab with a dome type selected, open *Spin the sky*, enter *Ticks per full turn* (bigger is slower), press
**Start spinning**. **Stop spinning** ends it. The Effects tab does the same with Effect `rotation`,
*Time / speed* and Loop `true`.

**Entrance animation**
Sky tab, choose a texture, then under *Entrance / exit animation* pick `Entrance` (for example `vortex_in`)
and a time in ticks.

**Shooting stars and comets**
Sky tab with a dome type, *Dome extras*, *Sky modifiers*.

**Open a rift**
Sky tab, Type `rift`, choose a shape, colour and radius, optionally a sky to show inside it and an entrance
animation. Use the Effects tab with target `rift` for live rift effects.

**Several suns or moons**
Use the *Layer* slider (1 to 8). Each layer keeps its own settings.

## Notes

- **Fixed angle (rotation)** is a static angle, not a speed. Use the spin controls for a spinning sky.
- **GIF speed** only affects animated `.gif` textures, so it does nothing for PNG skies.
- 20 ticks are one second.
- **Target** (bottom of the menu) is optional. Put `@a` or a player name there only if Custom Skyboxes is also
  installed on the server. Leave it empty for single player and normal use.
- Colour names in the dropdowns are common presets. You can always type any `#rrggbb`.
- The menu shows the values you last set through it. It cannot read what Custom Skyboxes has active, so
  skies changed with typed commands are not reflected in the fields.
- If a list is empty, the resource pack is not enabled, or you need to press F3+T (or **Manage > Reload**)
  after adding files.

## Building

```
./gradlew build
```

The jar is written to `build/libs/`. The build needs JDK 25 to run Gradle (Fabric Loom requirement);
the mod itself targets Java 21.

## License

MIT
