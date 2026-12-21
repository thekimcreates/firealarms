# Fire Alarms 1.1.0

A Minecraft Java 1.21.1 Fabric mod with a System Sensor P2RLED wall horn strobe and a Notifier NBG-12LX dual-action addressable pull station.

## Install or upgrade

1. Use Java 21 and [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or later for **Minecraft 1.21.1**.
2. Place the mod JAR and [Fabric API for 1.21.1](https://modrinth.com/mod/fabric-api/version/Lwt6YYHL) in the game's `mods` folder. Remove the previous mod JAR before installing a new version. Install both mods on the server and each client for multiplayer.
3. Open Creative and search for **P2RLED** and **NBG-12LX**. Both are in the **Fire Alarms** and **Redstone Blocks** tabs. The commands are `/give @s systemsensor:p2rled` and `/give @s systemsensor:nbg_12lx`.

## Use the system

Mount each device on a solid wall. Existing P2RLED blocks keep their original ID and gain the new size automatically.

- **Pull** the station by right-clicking. The handle moves in and down, a yellow ACTIVATED legend appears, and the indicator turns red. All P2RLED devices in the save start sounding and flashing together.
- **Reset** by right-clicking the pulled station. All horns and flashes stop, the flag retracts and the green indicator resumes blinking. This one-click interaction replaces the physical key reset.
- **Test one horn** by right-clicking the P2RLED while the system is idle. Click again to stop. A station alarm takes priority over individual testing.

The system includes every dimension of the save. It does not require wiring, pairing or a nearby player. Distant devices pick up the current activation or reset when their chunks load. Newly placed horns join the existing cycle. With multiple stations, resetting any pulled handle resets the entire system. Removing the last pulled station also stops it.

The high-pitched horn uses the **Music & Sounds → Blocks** volume and supports subtitles. The LED produces a bright local flash once per second. Each four-second Code 3 cycle contains three half-second horn bursts at seconds 0, 1 and 2. The LED also flashes on the silent fourth beat. The horn timbre is synthesized and the flash lasts two game ticks.

## Scale and reference material

One Minecraft pixel here means 1/16 of a block. Both models use the same scale, with 144 mm represented by 5 pixels. The item and hand views enlarge the models separately for visibility.

| Device | Reference housing in mm, H × W × D | Installed size in pixels, H × W × D |
| --- | --- | --- |
| System Sensor P2RLED | 144 × 119.4 × 52.6 | 5.00 × 4.15 × 1.83 |
| Notifier NBG-12LX | 139.7 × 104.67 × 35.31 | 4.85 × 3.63 × 1.23 |

The P2RLED depth includes its lens. The station uses a semi-flush mount with the rear terminals inside the wall. The NBG-12LX sheet omits enclosure measurements, so the table uses the related NBG-12 series enclosure as an estimate. Cosmetic contours, handle travel and indicator blink timing are approximations. The P2RLED's 15 marking is decorative.

- [Notifier NBG-12LX DN-6726:D](https://firealarm.com/wp-content/uploads/2020/04/DN-6726-D.pdf), page 1, describes the latch, yellow legend, projecting flag and dual-color LED. [Notifier instructions I56-3511-002](https://firealarm.com/wp-content/uploads/2020/04/I56-3511.pdf) describe the action.
- [Notifier NBG-12 family DN-6643:A1](https://firealarm.com/wp-content/uploads/2023/01/DN_6643_pdf.pdf), pages 1–2, gives the dimensions and side profile. [NBG-12LX product images](https://firealarm.com/product/notifier-nbg-12lx/) show the face, raised grip, lettering, key lock and side seam.
- [System Sensor I56-0022-000](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horn-Strobes-and-Strobes-Instillation-Manual.pdf), pages 1, 2 and 4, identifies the standard model, dimensions and signal timing. [AVDS916-01](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horns-Strobes-and-Horn-Strobes-Data-Sheet.pdf), pages 3–4, supplies drawing A0613-00 and the ordering code. [P2RLED product images](https://firealarm.com/product/system-sensor-p2rled/) guided the grille and lens details.

## Development

Use JDK 21 and the included Gradle wrapper. Run `./gradlew build` for the mod in `build/libs`, `./gradlew runGameTest` for the server tests and `./gradlew runClient` for development. On Windows use `gradlew.bat`.

Generated assets are included. To regenerate them, run `node tools/textures.cjs` and `node tools/station.cjs` with the Node package `sharp` and Liberation Sans installed. The horn generator is `python3 tools/horn.py` and requires FFmpeg with libvorbis.

This is an unofficial game mod.
