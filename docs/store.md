[![Source on GitHub](https://img.shields.io/badge/source-GitHub-181717?logo=github)](https://github.com/cjber/before-day-one) [![Discord](https://img.shields.io/badge/chat-Discord-5865F2?logo=discord&logoColor=white)](https://discord.gg/FpHugGxRJY)

Before Day One freezes a new single-player Survival world at spawn while you choose its rules, start time, weather and starter kit, then starts day one when you are ready. Turn on a starting camp and you wake beside a campfire, a Supply Crate holding your kit and a Bedroll.

![The player at a camp on a cherry grove ridge at sunrise, with a lit campfire, a Supply Crate and a red Bedroll on the grass.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/lead.png)

## A starting camp

Turn on **Starting camp** under Starting conditions and day one begins at a small camp instead of an inventory full of items. When you choose **Start Survival**, the mod builds a lit campfire, a Supply Crate holding your starter kit and a Bedroll within a few blocks of you, on the flattest ground it can find. If you spawn on a tree or an exposed branch, the camp is built on the ground below and you start beside it. If the ground around you is too steep or too wet, you get a chat message and the kit goes into your inventory as usual.

The camp at the first sunrise: a campfire, a Supply Crate and a Bedroll.

## Supply Crate

The Supply Crate is a wooden storage block with 27 slots. The camp's crate starts out holding your starter kit, and you can craft more crates from planks and sticks. Mine one with an axe and its contents drop where it stood.

![The Supply Crate screen with the Builder kit in the first six slots: planks, cobblestone, a stone pickaxe, a stone axe, a crafting table and torches.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/camp-crate.png)

The Supply Crate holding the Builder kit.

## Bedroll

Right-click the Bedroll to set your respawn point to it. It works at any time of day and does not skip the night. Break it and your respawn point returns to the world spawn. Craft one from three wool and three string.

## Preparation

Create a single-player Survival world. Before Day One opens as you join and holds the world before it ticks: time, weather, crops, mobs, block updates and player timers stay where they are while you use the screens. Chunks and terrain still load around you, so you can see the world you will start in. Nothing changes until you choose **Start Survival**.

![The preparation screen over a frozen cherry grove, showing Day one: Noon, Clear, Traveller kit above the preparation buttons.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/preparation.png)

The preparation screen over the frozen world.

If you choose **Save and Quit to Title** before starting, your choices stay with the save and the preparation screen returns when you reopen it. Opening the world to LAN is blocked while the world is frozen, then works again after you start. Existing worlds are left alone, and dedicated servers do not run the preparation.

## Starting conditions

Choose **Starting conditions** to set when day one begins, its weather and whether you start at a camp. Pick Morning, Noon, Sunset or Midnight and Clear, Rain or Thunder. The frozen world shows the chosen time of day behind the screen, and both are applied when you choose **Start Survival**.

![The starting conditions screen with Day starts: Sunset, Weather: Clear and Starting camp: On, and a sunset sky behind it.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/starting-conditions.png)

Choosing Sunset changes the sky behind the screen straight away.

## Starter kits

Choose **Starter kit** to start Survival with a small set of vanilla items. The screen shows the items and their counts before you choose, with each name on hover. The kit goes into your inventory when you choose **Start Survival**, or into the Supply Crate if you have a starting camp. Items that do not fit in your inventory are dropped at your feet.

| Kit | Items |
|---|---|
| No starter kit | Nothing |
| Traveller kit | Bread x4, torches x8, oak planks x16, compass x1 |
| Builder kit | Oak planks x32, cobblestone x32, stone pickaxe x1, stone axe x1, crafting table x1, torches x8 |
| Farmer kit | Wheat seeds x12, bone meal x8, wooden hoe x1, bread x2, water bucket x1 |

![The starter kit screen with Traveller kit selected and its bread, torches, oak planks and compass shown in a hotbar.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/starter-kit.png)

The Starter kit screen with the Traveller kit selected.

## Rule presets

Choose **Rule presets** to set a group of rules in one click:

- **Default rules** resets every game rule to its vanilla value.
- **Builder rules** starts from the vanilla rules, then turns keep inventory on and turns mob griefing, fire spread and raids off.
- **Challenging rules** starts from the vanilla rules, then turns keep inventory, natural regeneration and immediate respawn off, and turns mob griefing, fire spread, raids, damage rules, insomnia, patrols and traders on.

![The rule presets screen with Builder rules applied and a description beside each preset.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/rule-presets.png)

The Rule presets screen with Builder rules applied.

## World rules

Choose **World rules** to open the game's rule editor and change any rule by hand. Every rule stays editable after you apply a preset.

![The game's rule editor, opened from World rules after applying Builder rules, with a list of rules and their values.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/world-rules.png)

Builder rules have turned Keep inventory after death on.

## Settings

The mod writes `config/before-dayone.json` the first time a new single-player Survival world opens. It works without editing the file. Change the file, choose **Mod settings** on the preparation screen, or open **Before Day One settings** from Mod Menu, and the values apply to the next new world you create. Existing saves keep their own choices.

| Field | Default | Meaning |
|---|---|---|
| `prepareNewWorlds` | `true` | Whether a new single-player Survival world opens the preparation screen. Turn this off to start new worlds without stopping at spawn. |
| `startTime` | `"morning"` | Default starting condition: `morning`, `noon`, `sunset` or `midnight`. |
| `weather` | `"clear"` | Default starting weather: `clear`, `rain` or `thunder`. |
| `starterKit` | `"none"` | Default starter kit: `none`, `traveller`, `builder` or `farmer`. |
| `startingCamp` | `false` | Whether a new world starts at a camp with the kit in a Supply Crate. |

Unknown values fall back to the default for that field, and choice names ignore case and surrounding spaces.

![The Before Day One settings screen with default start time Noon, default starter kit Traveller kit and default starting camp Off.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/settings.png)

The Before Day One settings screen with defaults for new worlds.

## Mod settings

Choose **Mod settings** on the preparation screen to open the Before Day One settings screen and change the defaults above before the world starts. Mod Menu is optional; with it installed, the same screen is also available from Mod Menu's mod list.

## Compatibility

| Minecraft | Loader | Loader version | Java |
| --- | --- | --- | --- |
| 1.20.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 17 |
| 1.20.1 | Forge | Forge 47.4.29 or newer | 17 |
| 1.21.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 21 |
| 1.21.1 | NeoForge | NeoForge 21.1.268 or newer | 21 |
| 1.21.11 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 21 |
| 1.21.11 | NeoForge | NeoForge 21.11.48 or newer | 21 |
| 26.4.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 25 |
| 26.4.1 | NeoForge | NeoForge 26.4.1.1-beta or newer | 25 |

Fabric versions need Fabric API; Forge and NeoForge need only their loader.

- Preparation starts only in new single-player Survival worlds. A server or LAN world that runs the mod needs it on every player's client too, since the mod adds the Supply Crate and Bedroll blocks. Existing worlds are left alone.
- Opening the world to LAN is blocked while frozen and works after **Start Survival**.
- Preparation state and choices are stored in the save with defaults if missing. Removing the mod leaves worlds loadable, though Supply Crates and Bedrolls already placed disappear from the world.
- Mod Menu is optional. It adds the **Before Day One settings** entry to Mod Menu's mod list; the same screen is available from **Mod settings** on the preparation screen.

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/before-day-one/issues).

[![Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![GitHub Sponsors](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)
