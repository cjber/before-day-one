Before Day One is a Fabric mod for Minecraft Java Edition 1.20.1. It holds a new single-player Survival world frozen at spawn while you set world rules, starting conditions, a starter kit and compatible mod settings, then starts day one when you choose Start Survival. Only new Survival worlds pause, and only while Prepare new worlds is on: Creative and debug worlds skip it.

![A player holding a stone axe at a small plank and cobblestone camp with torches, a crafting table and the rest of the Builder kit laid out on a deck, under a cherry tree as the sun rises over a cherry grove ridge.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/lead.png)

The first sunrise after a Midnight start, with the Builder kit set up as a small camp on a cherry grove ridge. The camp was built for the shot.

## What it does

Create a single-player Survival world with Fabric Loader and Fabric API. Before Day One opens as you join and holds the world before it starts running: time, weather, crops, mobs, block updates and player timers stay where they are while you use the screens. Terrain still loads around you so you can see the world you will start in, and nothing changes until you choose Start Survival.

Choose Save and Quit to Title before starting and your choices stay with the save; the preparation screen returns when you reopen the world. Opening the world to LAN is blocked while frozen and works after Start Survival. Existing worlds and dedicated servers run normally.

![The preparation screen over a frozen cherry grove, showing Day one: Noon, Clear, Traveller kit above the preparation buttons.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/preparation.png)

The preparation screen over the frozen world, with the choices for day one under the title.

## Starting conditions

Choose Starting conditions to set when day one begins and its weather. Pick Morning, Noon, Sunset or Midnight and Clear, Rain or Thunder. The frozen world shows the chosen time of day behind the screen, and both the time and weather apply when you choose Start Survival.

![The starting conditions screen with Day starts: Sunset and Weather: Clear, and a sunset sky over the frozen coast behind it.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/starting-conditions.png)

Choosing Sunset changes the sky behind the screen straight away.

## Starter kits

Choose Starter kit to start Survival with a small set of vanilla items. The screen shows the items and their counts before you choose, with each name on hover, and the kit is added to your inventory on Start Survival. Any items that do not fit are dropped at your feet.

- No starter kit: nothing.
- Traveller kit: bread x4, torches x8, oak planks x16, compass x1.
- Builder kit: oak planks x32, cobblestone x32, stone pickaxe x1, stone axe x1, crafting table x1, torches x8.
- Farmer kit: wheat seeds x12, bone meal x8, wooden hoe x1, bread x2, water bucket x1.

![The starter kit screen with Traveller kit selected and its bread, torches, oak planks and compass shown in a hotbar.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/starter-kit.png)

The Starter kit screen with the Traveller kit selected.

## World rules and presets

World rules opens the game's rule editor so you can change any rule by hand. Rule presets sets a group of rules in one click. Default rules resets every game rule to its vanilla value. Builder rules starts from the vanilla rules, then turns keep inventory on and turns mob griefing, fire spread and raids off. Challenging rules starts from the vanilla rules, then turns keep inventory, natural regeneration and immediate respawn off, and turns mob griefing, fire spread, raids, fall, fire, drowning and freeze damage, insomnia, pillager patrols and wandering traders on. You can edit individual rules after a preset.

![The rule presets screen with Builder rules applied and a description beside each preset.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/rule-presets.png)

The Rule presets screen with Builder rules applied.

![The game's rule editor, opened from World rules after applying Builder rules, with a list of rules and their values.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/world-rules.png)

World rules opens the full rule editor. Here Builder rules have turned Keep inventory after death on.

## Settings and mod settings

The mod writes `config/before-dayone.json` with defaults for new worlds when you create a new Survival world or open its settings screen. With Mod Menu installed, Before Day One settings sets whether new worlds open the preparation screen and the default start time, weather and starter kit. Changes apply to the next new world you create; existing saves keep their choices. Unknown values fall back to defaults.

With Mod Menu installed, Mod settings on the preparation screen opens Mod Menu so you can change compatible mods before starting. Each mod controls whether its settings need a restart or apply to other saves.

![The Before Day One settings screen with default start time Noon and default starter kit Traveller kit.](https://raw.githubusercontent.com/cjber/before-day-one/main/docs/screenshots/settings.png)

The Before Day One settings screen with defaults selected for new worlds.

## Start Survival

Choose Start Survival to apply the starting time and weather, grant the kit and let the world tick. Day one begins.

## Requirements and compatibility

Requires Minecraft Java Edition 1.20.1, Fabric Loader 0.20.1 or newer, Fabric API and Java 17 or newer. Mod Menu is optional. The mod works in single-player only: dedicated servers and existing worlds run normally. Opening to LAN is blocked while frozen and works after Start Survival. Preparation state and choices are saved with the world, and removing the mod leaves worlds loadable.

Source and issues: https://github.com/cjber/before-day-one
