# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form.

## [Unreleased]

### Fixed

- Starting on leaves or an exposed branch with a starting camp now moves you beside the bedroll even when the bedroll is within two blocks of your starting height.

## [1.2.0] - 2026-12-29

### Changed

- Runs on Minecraft 1.20.1 (Fabric and Forge), 1.21.1 (Fabric and NeoForge), 1.21.11 (Fabric and NeoForge) and 26.4.1 (Fabric and NeoForge) from one build, with a jar for each Minecraft version and loader.
- The **Mod settings** button on the preparation screen opens the Before Day One settings screen directly. Mod Menu is optional and lists the same screen from its mod list.
- The preparation summary also shows whether the starting camp is on or off.

### Fixed

- Servers on 1.21.11 no longer log an error about the mod's pack metadata at startup.
- Collecting wool teaches the Bedroll recipe and planks teach the Supply Crate recipe, so both can be made under limited crafting.
- A starting camp on a tree now builds on the ground below the leaves or an exposed branch and starts you beside the camp on that ground. A camp that cannot be built says so in chat instead of silently moving the kit to your inventory.
- Clients without the mod are told to install it when joining a server that runs Before Day One, instead of being dropped with a packet decode error.
- Opening the settings from the mod list on the title screen no longer crashes on 1.21.11 and 26.4.1, and panels stay sharp on 1.21.1.

## [1.1.0] - 2026-12-18

### Added

- Starting camp: a choice on the Starting conditions screen (and a `startingCamp` config default, off) that builds a camp beside you on Start Survival, with a Supply Crate holding the starter kit, a Bedroll set as your respawn point and a lit campfire.
- Supply Crate block: a 27-slot crate that keeps its contents when mined. Craft it from four planks and four sticks.
- Bedroll block: right-click to set your respawn point. It does not skip the night, and breaking it clears the respawn point. Craft it from three wool and three string.
- Starting conditions screen to pick when day one begins (Morning, Noon, Sunset or Midnight) and its weather (Clear, Rain or Thunder); the time of day shows in the frozen world and both apply when Survival starts.
- Starter kits (Traveller, Builder, Farmer and none) with an item preview that shows each name on hover; the chosen kit items are added to the player's inventory on Start Survival.
- Rule presets screen with Default rules, Builder rules and Challenging rules; every rule remains editable afterwards.
- Preparation summary line; start time, weather and starter kit choices are saved with the world and restored when it reloads.
- Config file `config/before-dayone.json` with defaults for new single-player Survival worlds: prepare new worlds on or off, start time, weather and starter kit. A Mod Menu settings screen edits the same values.
- Test-only capture client and `scripts/capture.sh` to rebuild the gallery from a fixed seed world on Xvfb.

### Changed

- New icon made from the Supply Crate and Bedroll textures.
- Every screen sits in a vanilla-style panel with readable, wrapped text and even spacing, and fits the smallest window at each GUI scale. The frozen world shows around the panel.

## [1.0.0]

### Added

- Prepare new single-player Survival worlds with the simulation frozen. Edit world rules and open compatible mod settings before starting Survival.
