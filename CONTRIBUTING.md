# Contributing

Use a Java 25 or newer JVM to run Gradle and JDK 17 for the game. Clone this repository and run:

```sh
./gradlew spotlessCheck build runGametest
./gradlew runClient
scripts/capture.sh
```

In the client, create a Survival world, change the start time, weather and starter kit, open World rules and Rule presets, quit and reopen the save, then choose Start Survival. Check that the selected time, weather and kit items appear and that the preparation screen stays closed when you rejoin. Open Before Day One settings from Mod Menu, change the defaults, and check that the next new world uses them.

Report problems with the Minecraft version, Fabric Loader version, mod list and steps to reproduce.
