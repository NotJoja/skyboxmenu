This mod turns every command of [Custom Skyboxes](https://modrinth.com/mod/customskyboxes) into a smooth menu. Press a key, pick a texture, drag a slider and watch your sky change live. No more typing long commands.

It works with every Custom Skyboxes resource pack, for example [GalaxyPack](https://modrinth.com/resourcepack/customgalaxypack-customskyboxes).

You can control all of this from the menu:
- **Sky** domes, stars, sun, moon, custom layers, clouds, rain and snow
- **Entrance and exit animations** with their duration
- **Live effects** like rotation, pulse, shockwave and black hole (with loop and stop buttons)
- **Rifts** with every shape, colour, radius and rift effect
- **GeckoLib models** and their animations
- **Biome skies** for one biome only
- **Sky modifiers** like meteors, comets and shooting stars

<details>
<summary>Mod Description</summary>

### What makes this mod special
- Every `/customskyboxes` command is covered: `set`, `animate`, `model`, `biome`, `clear` and `reload`
- Textures, models, biomes and animation names are found automatically in your enabled resource packs, with a search field
- Only the options that make sense for the selected type are shown
- Shows the exact command before you run it, and you can copy it
- Does not modify Custom Skyboxes, it only sends the same commands you would type, so it keeps working when Custom Skyboxes updates
- Your menu settings are saved and restored when you restart the game
- Client side only

### How to use
- Press **K** to open the menu (can be changed in the controls)
- The menu is docked to the left so you can see the sky while you edit it
- The game does not pause while the menu is open
- Choose a tab, set the fields and press **Apply**
- The `x` next to a field resets it to its default

### Tabs
| Tab | What it does |
| --- | --- |
| Sky | Set domes, stars, sun, moon, custom layers, clouds, weather and rifts |
| Effects | Play and stop live effects |
| Models | Set GeckoLib models and play their animations |
| Biomes | Set, animate, clear and list skies per biome |
| Manage | Clear skyboxes, reload packs, stop all effects |

### Spin the sky
Select a dome type on the Sky tab, enter how many ticks one full turn should take and press **Start spinning**. This is the same as `/customskyboxes animate sky rotation 2000 loop=true`.

### Dependencies Fabric
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Custom Skyboxes](https://modrinth.com/mod/customskyboxes)

Although it is not required, [Mod Menu](https://modrinth.com/mod/modmenu) will show the mod icon.

</details>

### Source and issues
The source code is on [GitHub](https://github.com/NotJoja/skyboxmenu). Please report bugs there.

This mod is not affiliated with Custom Skyboxes.
