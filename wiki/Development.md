[Fire Alarms wiki](README.md) &nbsp; / &nbsp; [Browse devices](Device-catalog.md) &nbsp; / &nbsp; [Troubleshooting](Troubleshooting.md)

# Development and references

## Run a development build

Install JDK 21. The repository includes a Gradle wrapper, remapping configuration and generated resources. The first run downloads the Minecraft, Fabric and build dependencies.

```sh
git clone https://github.com/thekimcreates/Fire-Alarms.git
cd Fire-Alarms
./gradlew build runGameTest
./gradlew runClient
```

Use `gradlew.bat` on Windows. Look in `build/libs` for the remapped JAR and in `build/gametest/reports/results.xml` for test results. The 1.4.0 suite includes ten server tests for mounting, mixed signals, Creative registration, local activation, station resets, a remote chunk, detector range and automatic activation.

## Find the implementation

| Source | Responsibility |
| --- | --- |
| [SystemSensor](https://github.com/thekimcreates/Fire-Alarms/blob/main/src/main/java/dev/systemsensor/SystemSensor.java) | Registers blocks, items and the Fire Alarms tab. |
| [Appliance](https://github.com/thekimcreates/Fire-Alarms/blob/main/src/main/java/dev/systemsensor/Appliance.java) | Describes signal models, mounting and sound choices. |
| [AlarmNetwork](https://github.com/thekimcreates/Fire-Alarms/blob/main/src/main/java/dev/systemsensor/AlarmNetwork.java) | Stores active stations and detectors across dimensions. |
| [DetectorEntity](https://github.com/thekimcreates/Fire-Alarms/blob/main/src/main/java/dev/systemsensor/DetectorEntity.java) | Tests loaded blocks against the five-block radius. |
| [Client models and audio](https://github.com/thekimcreates/Fire-Alarms/tree/main/src/main/java/dev/systemsensor/client) | Builds meshes, renders device states and plays horn bursts. |
| [HornStrobeTests](https://github.com/thekimcreates/Fire-Alarms/blob/main/src/test/java/dev/systemsensor/HornStrobeTests.java) | Exercises block behavior in Minecraft with Fabric GameTest. |

To regenerate textures, install Node.js, `sharp` and the Liberation Sans font. Run `node tools/textures.cjs` and `node tools/station.cjs`. To regenerate the sounds, use `python3 tools/horn.py` with FFmpeg and its libvorbis encoder installed.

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

### Model photographs and listings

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

### System Sensor sources
- [Indoor installation manual I56-0022-000](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horn-Strobes-and-Strobes-Instillation-Manual.pdf), pages 1–4, lists models, dimensions and timing. [AVDS916-01](https://firealarm.com/wp-content/uploads/2024/01/L-Series-LED-Indoor-Horns-Strobes-and-Horn-Strobes-Data-Sheet.pdf), pages 3–4, supplies drawings A0613-00 and A0608-00. Product images for [SCRLED](https://firealarm.com/product/system-sensor-scrled/), [SRLED](https://firealarm.com/product/system-sensor-srled/) and [P2RLED](https://firealarm.com/product/system-sensor-p2rled/) guided the grille, label and lens details.
- [Low-frequency data sheet AVDS-62202](https://cdn.adiglobaldistribution.us/pim/Original/June-2026/BK_PC2RLEDLF_Product_Data_Sheet.pdf), pages 1–4, specifies the square wave, Temporal 3 mode and dimensions. [PC2RLED-LF photos](https://www.adiglobaldistribution.us/product/BK-PC2RLEDLF) show the raised central sounder and 520 Hz marking.
- [Outdoor manual I56-0040-000](https://firealarm.com/wp-content/uploads/2024/11/ba-fire-I56-0040-000-Out-HornStrobes-Install-Manual.pdf), pages 1–2 and 7–8, and [AVDS-62173](https://firealarm.com/wp-content/uploads/2024/11/BA-Fire-AVDS-62173-A-1.pdf), pages 1–4, document the installed dimensions, surface box and tone options. [P2GRKLED photos](https://firealarm.com/product/system-sensor-p2grkled/) show both sides, the seal and the recessed fasteners. The [PC2RKLED](https://www.adiglobaldistribution.us/product/BK-PC2RKLED) and [PC2WKLED](https://firealarm.com/product/system-sensor-pc2wkled/) photos show the ceiling housing, screw locations, conduit knockouts and FIRE lettering.
- [P2RLED-LF and P2WLED-LF data sheet](https://cdn.adiglobaldistribution.us/pim/Original/June-2026/BK_P2RLEDLF_Product_Data_Sheet.pdf) gives the 41.3 mm depth of the wall sounder and 55.8 mm depth including the lens. The two product pages in the table show the raised broad grille and lettering.
- [B300-6 instructions I56-6566-001](https://firealarm.com/wp-content/uploads/2020/04/I56-6566-001.pdf) and [base photos](https://firealarm.com/product/system-sensor-b300-6/) show the flanged mounting ring.

### Notifier sources
- [FST-951 instructions I56-6522-000](https://firealarm.com/wp-content/uploads/2024/08/I56-6522-000.pdf), pages 1–2, and [heat detector photos](https://firealarm.com/product/notifier-fst-951/) show the installed dimensions, thermistor, status lights and face marking.
- [FSP-951 instructions I56-6519-000](https://firealarm.com/wp-content/uploads/2021/06/I56-6519-000.pdf), pages 1–2, and [photoelectric detector photos](https://firealarm.com/product/notifier-fsp-951/) show the optical chamber, low-profile cover and LED layout. The five-block radius and reset behavior are game mechanics.
- [Notifier NBG-12LX DN-6726:D](https://firealarm.com/wp-content/uploads/2020/04/DN-6726-D.pdf), page 1, describes the latch, yellow legend, projecting flag and dual-color LED. [Notifier instructions I56-3511-002](https://firealarm.com/wp-content/uploads/2020/04/I56-3511.pdf) describe the action.
- [Notifier NBG-12 family DN-6643:A1](https://firealarm.com/wp-content/uploads/2023/01/DN_6643_pdf.pdf), pages 1–2, gives the dimensions and side profile. [NBG-12LX product images](https://firealarm.com/product/notifier-nbg-12lx/) show the face, raised grip, lettering, key lock and side seam.
