# Fire Alarms 1.4.0

A Minecraft Java 1.21.1 Fabric mod with eight System Sensor LED models in red and white, two automatic Notifier detectors and a Notifier NBG-12LX pull station.

## Install or upgrade

1. Use Java 21 and [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or later for **Minecraft 1.21.1**.
2. Place the mod JAR and [Fabric API for 1.21.1](https://modrinth.com/mod/fabric-api/version/Lwt6YYHL) in the game's `mods` folder. Remove the previous mod JAR before installing a new version. Install both mods on the server and each client for multiplayer.
3. In Creative, select the **Fire Alarms** tab with the red P2RLED icon. Use the arrows at the upper right of the inventory to change pages. You can also search for any model number. All existing device IDs are unchanged.

## Devices

The first column contains the two ceiling detectors and the red wall pull station. The first row holds the ceiling signals and the second holds the wall signals. Each System Sensor finish is a separate block with its own inventory item and drop.

| Device | Signal | Red | White |
| --- | --- | --- | --- |
| Ceiling horn strobe | Standard Code 3 | [PC2RLED](https://firealarm.com/product/system-sensor-pc2rled/) | [PC2WLED](https://firealarm.com/product/system-sensor-pc2wled/) |
| Outdoor ceiling horn strobe | Standard Code 3 | [PC2RKLED](https://www.adiglobaldistribution.us/product/BK-PC2RKLED) | [PC2WKLED](https://firealarm.com/product/system-sensor-pc2wkled/) |
| Ceiling sounder strobe | 520 Hz Code 3 | [PC2RLED-LF](https://www.adiglobaldistribution.us/product/BK-PC2RLEDLF) | [PC2WLED-LF](https://www.adiglobaldistribution.us/product/BK-PC2WLEDLF) |
| Ceiling strobe | Flash only | [SCRLED](https://firealarm.com/product/system-sensor-scrled/) | [SCWLED](https://firealarm.com/product/system-sensor-scwled/) |
| Wall horn strobe | Standard Code 3 | [P2RLED](https://firealarm.com/product/system-sensor-p2rled/) | [P2WLED](https://firealarm.com/product/system-sensor-p2wled/) |
| Wall sounder strobe | 520 Hz Code 3 | [P2RLED-LF](https://www.adiglobaldistribution.us/product/BK-P2RLEDLF) | [P2WLED-LF](https://www.adiglobaldistribution.us/product/BK-P2WLEDLF) |
| Outdoor wall horn strobe | Standard Code 3 | [P2GRKLED](https://firealarm.com/product/system-sensor-p2grkled/) | [P2GWKLED](https://www.adiglobaldistribution.us/product/BK-P2GWKLED) |
| Wall strobe | Flash only | [SRLED](https://firealarm.com/product/system-sensor-srled/) | [SWLED](https://firealarm.com/product/system-sensor-swled/) |

### Automatic detection

Place either white detector on the underside of a solid block. Its System Sensor B300-6 base comes attached. No separate base, wiring or activation click is needed.

| Notifier detector | Fire and soul fire | Source and flowing lava | Lit campfires, including soul campfires | Command |
| --- | --- | --- | --- | --- |
| FST-951 heat | Yes | Yes | No | `/give @s systemsensor:fst_951` |
| FSP-951 photoelectric smoke | Yes | Yes | Yes | `/give @s systemsensor:fsp_951` |

The detector scans on its first server tick and every 10 game ticks thereafter (about half a second). Its two lights blink green every five seconds while idle and glow red when that detector senses a hazard. Both models use the following rules.

- **Range.** A source must be level with or below the detector block and within five blocks of its center. This includes all horizontal directions. A fire three blocks east and four below is exactly in range. Four east and four below is too far. Blocks above the detector are excluded.
- **Smoke.** The FSP-951 checks for a lit campfire block as the smoke source. Extinguished campfires and lingering particles have no effect. Walls do not block the radius check.
- **Alarm.** A detection activates every signal in the save. All strobes flash, and each audible device plays its own Code 3 tone. The detectors and the pull station have no horn.
- **Reset.** When the last detected source clears or its detector is removed, the system stops unless a station is still pulled. Resetting the station cannot silence a continuing detection. Adding a source during an alarm preserves the current Code 3 timing.
- **Chunks.** A detector scans loaded blocks only. Its last reported state persists while the detector is unloaded and is checked again when it starts ticking. Detectors do not force chunks to load.

For commands, use the lowercase model number after `/give @s systemsensor:` and replace any hyphen with an underscore. For example, `/give @s systemsensor:pc2wkled` gives the outdoor white ceiling model, `/give @s systemsensor:pc2wled_lf` gives the white ceiling 520 Hz model, and `/give @s systemsensor:nbg_12lx` gives the station.

## Manual controls

Place wall devices against a solid vertical face. For ceiling devices, click the underside of a solid block. The direction you face determines the rotation. Removing the supporting block detaches the device.

- **Pull** the station by right-clicking. The handle moves in and down, a yellow ACTIVATED legend appears, and the indicator turns red. All strobes flash in sync. Horn strobes and low-frequency sounder strobes play Code 3. The four strobe-only blocks stay silent.
- **Reset** by right-clicking the pulled station. The flag retracts and the green indicator resumes blinking. The signals stop when no detector is active. This one-click interaction replaces the physical key reset.
- **Test a strobe** by right-clicking it while the system is idle. Click again to stop. An automatic or manual alarm takes priority over individual tests.

The system includes every dimension of the save. No wires or pairing are needed. Devices in unloaded chunks pick up the current activation or reset when they load. Newly placed devices join the existing cycle. With multiple stations, resetting any pulled handle releases every pulled handle. Removing the last pulled station clears the manual alarm as well.

The sounds use the **Music & Sounds → Blocks** volume and support subtitles. Each four-second Code 3 cycle contains three half-second bursts at seconds 0, 1 and 2. The LED flashes for two game ticks every second, including the silent fourth beat. The horn and low-frequency sounder are synthesized. The sounder uses a band-limited 520 Hz square wave. The horn uses a swept piezo tone.

## Scale and reference material

All installed devices use 5 pixels per 144 mm, with 16 pixels in one block. Item and hand views are enlarged separately. Wall sizes are height × width × depth. Ceiling sizes are diameter × depth.

| Model | Reference dimensions in mm | Minecraft pixels |
| --- | --- | --- |
| PC2RLED, PC2WLED, SCRLED, SCWLED | 173.5 × 52.6 | 6.02 × 1.83 |
| PC2RKLED, PC2WKLED | 177.3 × 118.4 | 6.16 × 4.11 |
| PC2RLED-LF, PC2WLED-LF | 172.7 × 55.8 | 6.00 × 1.94 |
| P2GRKLED, P2GWKLED | 148 × 95.5 × 94.5 | 5.14 × 3.32 × 3.28 |
| SRLED, SWLED, P2RLED, P2WLED | 144 × 119.4 × 52.6 | 5.00 × 4.15 × 1.83 |
| P2RLED-LF, P2WLED-LF | 144 × 119.4 × 55.8 | 5.00 × 4.15 × 1.94 |
| FST-951, FSP-951 with B300-6 | 156 × 51 | 5.42 × 1.77 |
| NBG-12LX | 139.7 × 104.67 × 35.31 | 4.85 × 3.63 × 1.23 |

Strobe depths include the lens. Outdoor models also include their surface box and gasket. For the outdoor ceiling pair, the installation manual gives 118.4 mm installed depth and the data sheet lists 120 mm. The model follows the manual. The low-frequency ceiling pair uses the 172.7 mm drawing dimension, rounded to 173 mm in the specifications table.

Both detectors follow the installed metric dimensions in their installation manuals. The base overlaps the detector housing. The ceiling outlines use a stepped circle for selection. Face contours, grille slots, indicator timing, handle travel and sound timbres approximate the hardware. The candela numbers are decorative. The NBG-12LX uses a semi-flush mount and enclosure measurements estimated from the related NBG-12 family.

### System Sensor sources

- [Indoor installation manual I56-0022-000](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horn-Strobes-and-Strobes-Instillation-Manual.pdf), pages 1–4, lists models, dimensions and timing. [AVDS916-01](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horns-Strobes-and-Horn-Strobes-Data-Sheet.pdf), pages 3–4, supplies drawings A0613-00 and A0608-00. The table above links each device to its product page. Product images for [SCRLED](https://firealarm.com/product/system-sensor-scrled/), [SRLED](https://firealarm.com/product/system-sensor-srled/) and [P2RLED](https://firealarm.com/product/system-sensor-p2rled/) guided the grille, label and lens details.
- [Low-frequency data sheet AVDS-62202](https://cdn.adiglobaldistribution.us/pim/Original/June-2026/BK_PC2RLEDLF_Product_Data_Sheet.pdf), pages 1–4, specifies the square wave, Temporal 3 mode and dimensions. [PC2RLED-LF photos](https://www.adiglobaldistribution.us/product/BK-PC2RLEDLF) show the raised central sounder and 520 Hz marking.
- [Outdoor manual I56-0040-000](https://firealarm.com/wp-content/uploads/2024/11/ba-fire-I56-0040-000-Out-HornStrobes-Install-Manual.pdf), pages 1–2 and 7–8, and [AVDS-62173](https://firealarm.com/wp-content/uploads/2024/11/BA-Fire-AVDS-62173-A-1.pdf), pages 1–4, document the installed dimensions, surface box and tone options. [P2GRKLED photos](https://firealarm.com/product/system-sensor-p2grkled/) show both sides, the seal and the recessed fasteners. The [PC2RKLED](https://www.adiglobaldistribution.us/product/BK-PC2RKLED) and [PC2WKLED](https://firealarm.com/product/system-sensor-pc2wkled/) photos show the ceiling housing, screw locations, conduit knockouts and FIRE lettering.

- [P2RLED-LF and P2WLED-LF data sheet](https://cdn.adiglobaldistribution.us/pim/Original/June-2026/BK_P2RLEDLF_Product_Data_Sheet.pdf) gives the 41.3 mm depth of the wall sounder and 55.8 mm depth including the lens. The two product pages in the table show the raised broad grille and lettering.
- [B300-6 instructions I56-6566-001](https://firealarm.com/wp-content/uploads/2020/04/I56-6566-001.pdf) and [base photos](https://firealarm.com/product/system-sensor-b300-6/) show the flanged mounting ring.

### Notifier sources

- [FST-951 instructions I56-6522-000](https://firealarm.com/wp-content/uploads/2024/08/I56-6522-000.pdf), pages 1–2, and [heat detector photos](https://firealarm.com/product/notifier-fst-951/) show the installed dimensions, thermistor, status lights and face marking.
- [FSP-951 instructions I56-6519-000](https://firealarm.com/wp-content/uploads/2021/06/I56-6519-000.pdf), pages 1–2, and [photoelectric detector photos](https://firealarm.com/product/notifier-fsp-951/) show the optical chamber, low-profile cover and LED layout. The five-block radius and reset behavior are game mechanics.

- [Notifier NBG-12LX DN-6726:D](https://firealarm.com/wp-content/uploads/2020/04/DN-6726-D.pdf), page 1, describes the latch, yellow legend, projecting flag and dual-color LED. [Notifier instructions I56-3511-002](https://firealarm.com/wp-content/uploads/2020/04/I56-3511.pdf) describe the action.
- [Notifier NBG-12 family DN-6643:A1](https://firealarm.com/wp-content/uploads/2023/01/DN_6643_pdf.pdf), pages 1–2, gives the dimensions and side profile. [NBG-12LX product images](https://firealarm.com/product/notifier-nbg-12lx/) show the face, raised grip, lettering, key lock and side seam.

## Development

Use JDK 21 and the included Gradle wrapper. Run `./gradlew build` for the mod in `build/libs`, `./gradlew runGameTest` for the server tests and `./gradlew runClient` for development. On Windows use `gradlew.bat`.

Generated assets are included. To regenerate them, run `node tools/textures.cjs` and `node tools/station.cjs` with the Node package `sharp` and Liberation Sans installed. The horn generator is `python3 tools/horn.py` and requires FFmpeg with libvorbis.

This is an unofficial game mod.
