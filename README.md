<p align="center"><img width="86" alt="Red P2RLED with white FIRE lettering" src="src/main/resources/assets/systemsensor/icon.png"></p>

<h1 align="center">Fire Alarms</h1>

<p align="center"><strong>Minecraft Java 1.21.1 &nbsp; · &nbsp; Fabric &nbsp; · &nbsp; 19 placeable devices</strong></p>

<p align="center"><a href="https://github.com/thekimcreates/firealarms/releases/latest"><strong>Download the latest release</strong></a> &nbsp; · &nbsp; <a href="https://github.com/thekimcreates/firealarms/wiki">Player wiki</a> &nbsp; · &nbsp; <a href="CHANGELOG.md">Changelog</a> &nbsp; · &nbsp; <a href="https://github.com/thekimcreates/firealarms/issues">Issues</a></p>

Mount a horn strobe above an exit, add a pull station below it and right-click the handle. Every strobe in the save flashes in sync. Add ceiling detectors for automatic activation, or test one device at a time.

![An illuminated P2RLED above a pulled NBG-12LX at a Minecraft library entrance](wiki/images/01-fire-alarms-activated.png)

> [!CAUTION]
> **Flashing lights and alarm sounds.** Active strobes flash once per second. Start with the **Blocks** volume low in Music & Sounds. Subtitles are available.

## Play

1. Use Java 21 with **Minecraft 1.21.1**, [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or newer, and [Fabric API for 1.21.1](https://modrinth.com/mod/fabric-api/version/Lwt6YYHL).
2. Download one `fire-alarms-…jar` from [Releases](https://github.com/thekimcreates/firealarms/releases). Put it and Fabric API in `mods`. Use the same versions on the server and every client.
3. Open the **Fire Alarms** tab in Creative. Click a solid wall or the underside of a solid ceiling to mount the corresponding device.

| I want to… | Read |
| --- | --- |
| Build and reset a working circuit in a minute | [First installation](wiki/Getting-started.md) |
| Pick a horn, 520 Hz sounder or silent strobe | [Illustrated device catalog](wiki/Device-catalog.md) |
| Find out why a campfire activated the alarm | [Detectors and range](wiki/Detectors.md) |
| Understand the three horn bursts and four flashes | [Timing and controls](wiki/Controls.md) |
| Fix a stuck alarm or report a bug | [Troubleshooting](wiki/Troubleshooting.md) |

## Build from source

The default branch contains the **1.4.0** source. Select a release tag to inspect an earlier version. Use a JDK 21 installation and the included Gradle wrapper.

```sh
./gradlew build
./gradlew runGameTest
./gradlew runClient
```

On Windows, use `gradlew.bat`. The remapped JAR appears in `build/libs`. Generated textures and sound files are included. See [Development and device references](wiki/Development.md) for the source layout and asset tools.

**Upgrading** · Replace the previous mod JAR, including older files named `system-sensor`. The internal namespace remains `systemsensor` to preserve existing blocks.

This is an unofficial game mod. Device shapes and sounds approximate System Sensor and Notifier hardware. It is unaffiliated with those manufacturers, Mojang or Microsoft. Generative AI was used extensively for the code, models, textures and documentation.
