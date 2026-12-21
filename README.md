# Fire Alarms 1.2.0

A Minecraft Java 1.21.1 Fabric mod with five System Sensor LED devices and the Notifier NBG-12LX dual-action addressable pull station.

## Install or upgrade

1. Use Java 21 and [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or later for **Minecraft 1.21.1**.
2. Place the mod JAR and [Fabric API for 1.21.1](https://modrinth.com/mod/fabric-api/version/Lwt6YYHL) in the game's `mods` folder. Remove the previous mod JAR before installing a new version. Install both mods on the server and each client for multiplayer.
3. Open Creative → Fire Alarms or Redstone Blocks. Search for a model number, or use a command from the table. Existing P2RLED and NBG-12LX installations keep their IDs.

| Model | Placement | Function | Command |
| --- | --- | --- | --- |
| SCRLED | Ceiling | Flash only | `/give @s systemsensor:scrled` |
| PC2RLED-LF | Ceiling | 520 Hz Code 3 sounder and flash | `/give @s systemsensor:pc2rled_lf` |
| P2GRKLED | Wall | Outdoor compact Code 3 horn and flash | `/give @s systemsensor:p2grkled` |
| SRLED | Wall | Flash only | `/give @s systemsensor:srled` |
| P2RLED | Wall | Indoor Code 3 horn and flash | `/give @s systemsensor:p2rled` |
| NBG-12LX | Wall | Activate and reset the whole system | `/give @s systemsensor:nbg_12lx` |

## Use the system

Place wall devices against a solid vertical face. For ceiling devices, click the underside of a solid block. The direction you face determines the rotation. Removing the supporting block detaches the device.

- **Pull** the station by right-clicking. The handle moves in and down, a yellow ACTIVATED legend appears, and the indicator turns red. All five types of strobe flash in sync. Only the three audible models sound.
- **Reset** by right-clicking the pulled station. All sounds and flashes stop, the flag retracts and the green indicator resumes blinking. This one-click interaction replaces the physical key reset.
- **Test a device** by right-clicking it while the system is idle. Click again to stop. A station alarm takes priority over individual tests.

The system includes every dimension of the save. No wires or pairing are needed. Devices in unloaded chunks pick up the current activation or reset when they load. Newly placed devices join the existing cycle. With multiple stations, resetting any pulled handle resets the entire system. Removing the last pulled station also stops it.

The sounds use the **Music & Sounds → Blocks** volume and support subtitles. Each four-second Code 3 cycle contains three half-second bursts at seconds 0, 1 and 2. The LED flashes for two game ticks every second, including the silent fourth beat. The horn and low-frequency sounder are synthesized. The sounder uses a band-limited 520 Hz square wave. The horn uses a swept piezo tone.

## Scale and reference material

All installed devices use 5 pixels per 144 mm, with 16 pixels in one block. Item and hand views are enlarged separately. Wall sizes are height × width × depth. Ceiling sizes are diameter × depth.

| Model | Reference dimensions in mm | Minecraft pixels |
| --- | --- | --- |
| SCRLED | 173.5 × 52.6 | 6.02 × 1.83 |
| PC2RLED-LF | 172.7 × 55.8 | 6.00 × 1.94 |
| P2GRKLED | 148 × 95.5 × 94.5 | 5.14 × 3.32 × 3.28 |
| SRLED and P2RLED | 144 × 119.4 × 52.6 | 5.00 × 4.15 × 1.83 |
| NBG-12LX | 139.7 × 104.67 × 35.31 | 4.85 × 3.63 × 1.23 |

Strobe depths include the lens. Only the outdoor P2GRKLED includes the supplied SBBGRL surface box and gasket. The PC2RLED-LF uses the 172.7 mm drawing dimension, rounded to 173 mm in the specifications table. The ceiling outlines use a stepped circle for selection. Face contours, grille slots, indicator timing, handle travel and sound timbres approximate the hardware. The candela numbers are decorative. The NBG-12LX uses a semi-flush mount and enclosure measurements estimated from the related NBG-12 family.

### System Sensor sources

- [Indoor installation manual I56-0022-000](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horn-Strobes-and-Strobes-Instillation-Manual.pdf), pages 1–4, lists models, dimensions and timing. [AVDS916-01](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horns-Strobes-and-Horn-Strobes-Data-Sheet.pdf), pages 3–4, supplies drawings A0613-00 and A0608-00. Product images for [SCRLED](https://firealarm.com/product/system-sensor-scrled/), [SRLED](https://firealarm.com/product/system-sensor-srled/) and [P2RLED](https://firealarm.com/product/system-sensor-p2rled/) guided the grille, label and lens details.
- [Low-frequency data sheet AVDS-62202](https://cdn.adiglobaldistribution.us/pim/Original/June-2026/BK_PC2RLEDLF_Product_Data_Sheet.pdf), pages 1–4, specifies the square wave, Temporal 3 mode and dimensions. [PC2RLED-LF photos](https://www.adiglobaldistribution.us/product/BK-PC2RLEDLF) show the raised central sounder and 520 Hz marking.
- [Outdoor manual I56-0040-000](https://firealarm.com/wp-content/uploads/2024/11/ba-fire-I56-0040-000-Out-HornStrobes-Install-Manual.pdf), pages 1–2 and 7–8, and [AVDS-62173](https://firealarm.com/wp-content/uploads/2024/11/BA-Fire-AVDS-62173-A-1.pdf), pages 1–4, document the installed dimensions, surface box and tone options. [P2GRKLED photos](https://firealarm.com/product/system-sensor-p2grkled/) show both sides, the seal and the recessed fasteners.

### Notifier sources

- [Notifier NBG-12LX DN-6726:D](https://firealarm.com/wp-content/uploads/2020/04/DN-6726-D.pdf), page 1, describes the latch, yellow legend, projecting flag and dual-color LED. [Notifier instructions I56-3511-002](https://firealarm.com/wp-content/uploads/2020/04/I56-3511.pdf) describe the action.
- [Notifier NBG-12 family DN-6643:A1](https://firealarm.com/wp-content/uploads/2023/01/DN_6643_pdf.pdf), pages 1–2, gives the dimensions and side profile. [NBG-12LX product images](https://firealarm.com/product/notifier-nbg-12lx/) show the face, raised grip, lettering, key lock and side seam.

## Development

Use JDK 21 and the included Gradle wrapper. Run `./gradlew build` for the mod in `build/libs`, `./gradlew runGameTest` for the server tests and `./gradlew runClient` for development. On Windows use `gradlew.bat`.

Generated assets are included. To regenerate them, run `node tools/textures.cjs` and `node tools/station.cjs` with the Node package `sharp` and Liberation Sans installed. The horn generator is `python3 tools/horn.py` and requires FFmpeg with libvorbis.

This is an unofficial game mod.
