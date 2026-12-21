# Fire Alarms 1.0.0

A wall-mounted red LED horn strobe for Minecraft Java Edition 1.21.1 with Fabric. This unofficial mod includes one device, the standard-width two-wire P2RLED with white FIRE lettering.

## Install and play

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or later for Minecraft **1.21.1**. Minecraft 1.21.1 uses Java 21.
2. Put the mod JAR and [Fabric API for 1.21.1](https://modrinth.com/mod/fabric-api/version/Lwt6YYHL) in the game's `mods` folder. For a server, install both on the server and on each client.
3. Open **Fire Alarms** or **Redstone Blocks** in Creative, or search for **P2RLED**. With commands enabled, use `/give @s systemsensor:p2rled`.
4. Place it on the vertical face of a solid block. The alarm sits at the center of that face. Aim at the small red housing and right-click once to start it, then right-click again to silence it. Removing its support dislodges the device.

The alarm uses a high-pitched Code 3 horn. The LED flashes once per second while active. Adjust **Music & Sounds → Blocks** before testing. Subtitles are supported.

## Scale, timing and references

- [System Sensor installation instructions I56-0022-000](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horn-Strobes-and-Strobes-Instillation-Manual.pdf), pages 1, 2 and 4, identify the standard wall model, dimensions, flash rate and Temporal 3 timing. The installed model measures **144 × 119.4 × 52.6 mm** (height × width × depth, lens included), using 1 metre per block. Inventory and hand views enlarge it for readability.
- [System Sensor data sheet AVDS916-01](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horns-Strobes-and-Horn-Strobes-Data-Sheet.pdf), pages 3 and 4, supplies the standard wall drawing A0613-00, the 31.8 mm face depth and the P2RLED ordering code.
- [P2RLED product photographs](https://firealarm.com/product/system-sensor-p2rled/) guided the inset sides, grille pattern, white legends, candela window set to 15, screw recess and optics. Intermediate contours and finishes are estimated. The mesh and textures were drawn for this mod.
- The horn plays at 0, 1 and 2 seconds for half a second each, then pauses until the next 4-second cycle. The LED flashes independently at 0, 1, 2 and 3 seconds. The game uses 2 ticks of light per flash. The original synthesized horn approximates the standard swept tone. Its timbre and volume are estimates. The 15 marking is decorative.

## Development

Use JDK 21. The Gradle wrapper is included. Run `./gradlew build` to produce the remapped mod in `build/libs`, `./gradlew runGameTest` for the automated in-game tests, and `./gradlew runClient` for development. On Windows use `gradlew.bat`.

The JAR contains the generated assets. To change them, run `node tools/textures.cjs` with the Node package `sharp`, or `python3 tools/horn.py` with FFmpeg and libvorbis available. Neither step is needed to build from the supplied source.
