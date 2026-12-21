[Fire Alarms wiki](README.md) &nbsp; / &nbsp; [Browse devices](Device-catalog.md) &nbsp; / &nbsp; [Troubleshooting](Troubleshooting.md)

# Getting started

## Install the mod

| Component | Use |
| --- | --- |
| Game | Minecraft Java Edition **1.21.1** |
| Runtime | Java 21 |
| Mod loader | [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or newer |
| Required library | [Fabric API for 1.21.1](https://modrinth.com/mod/fabric-api/version/Lwt6YYHL) |
| Mod | The JAR in [the latest release](https://github.com/thekimcreates/Fire-Alarms/releases/latest) |

1. Launch the Fabric profile once and close Minecraft.
2. Open the profile's game directory. Put Fabric API and one Fire Alarms JAR in its `mods` folder. The source archives and checksum file are for developers and verification.
3. For multiplayer, repeat on the server and each client with matching releases. Restart the server.
4. Enter a Creative world and use the arrows at the upper right of the inventory to find **Fire Alarms**. You can also search for `P2RLED`.

![Fire Alarms Creative inventory with 19 devices](images/02-fire-alarms-tab.png)

## Build a three-device system

Lower the Blocks volume before testing. Strobes flash once a second.

1. **Wall signal.** Click the vertical face of a full solid block with a P2RLED. Right-click its red housing with an empty hand to start a local test. Click again to stop.
2. **Ceiling signal.** Place a PC2WLED under a solid block. Your facing direction sets its rotation. A signal drops when its support is removed.
3. **Pull station.** Mount an NBG-12LX on the wall below the first signal. Right-click the handle. Both units should sound and flash together until you click the pulled handle again.

With commands enabled, get the three items directly.

```mcfunction
/give @s systemsensor:p2rled
/give @s systemsensor:pc2wled
/give @s systemsensor:nbg_12lx
```

## Add automatic detection

Mount an FSP-951 on the ceiling. Place a lit campfire three blocks below the detector. Watch its lights turn red, then use a shovel on the campfire. If all stations are reset and no other detector is active, the alarms will clear.

[Compare the two detector heads →](Detectors.md)

## Upgrade an existing world

Back up the save. Replace older copies of the mod, including JARs named `system-sensor`. Existing block IDs still use `systemsensor`. Opening a newer save with an older mod version can leave the newer blocks unavailable.
