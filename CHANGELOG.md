# Fire Alarms release history

All five releases run on Minecraft Java 1.21.1 with Fabric API. Every version uses the Fire Alarms name and Creative tab throughout. The internal `systemsensor` identifiers are unchanged.

## Fire Alarms 1.4.0 · Automatic detection and wall sounders

Install a detector under a solid ceiling to trigger every signal in the save. Both detector heads come with a System Sensor B300-6 base attached.

### Added

- Notifier FST-951 heat detector for fire and lava. Campfires alone leave it idle.
- Notifier FSP-951 photoelectric smoke detector for fire, lava and lit campfires, including soul campfires.
- Red P2RLED-LF and white P2WLED-LF wall sounder strobes with a 520 Hz Code 3 tone.

### Changed

- Detectors scan twice a second within five blocks horizontally and downward. They check the lit campfire block for smoke. Walls do not block detection.
- Manual and automatic alarms share one cycle. Clear the last hazard and reset any pulled station to stop the system.
- The Creative tab now holds 19 devices, with the two detectors and pull station in the first column.

### Removed

- Nothing. Existing installations still work without detectors.

## Fire Alarms 1.3.0 · Red and white pairs

Choose a red or white finish for each of seven signal models. Each finish has its own Creative item and drops the matching block.

### Added

- PC2RLED and PC2WLED indoor ceiling horn strobes.
- PC2RKLED and PC2WKLED outdoor ceiling horn strobes with deep surface boxes.
- White P2WLED, P2GWKLED, PC2WLED-LF, SCWLED and SWLED versions of the five existing signals.

### Changed

- The Fire Alarms tab now groups four ceiling pairs and three wall pairs alongside the red Notifier pull station.
- All 14 signals respond to the same pull station. A white model uses the same mounting rules and sound as its red counterpart.

### Removed

- The duplicate entries in the Redstone Blocks tab. All devices remain available in Fire Alarms and Creative search.

## Fire Alarms 1.2.0 · Ceiling signals and outdoor coverage

Mix standard horns, low-frequency sounders and silent strobes on one circuit. Click the underside of a solid block to install a ceiling device.

### Added

- SCRLED ceiling strobe and SRLED wall strobe for flash-only coverage.
- PC2RLED-LF ceiling sounder strobe with a 520 Hz Code 3 tone.
- P2GRKLED outdoor wall horn strobe with a surface box and weather seal.

### Changed

- The NBG-12LX now activates all five signal models together. The two strobe-only models flash silently.
- Each device uses its own housing depth and outline at the same scale as the P2RLED.

### Removed

- Nothing. The original P2RLED and NBG-12LX retain their block IDs.

## Fire Alarms 1.1.0 · Pull stations and synchronized alarms

Mount an NBG-12LX beside an exit and right-click its handle to start every P2RLED in the save. Right-click the pulled handle again to reset the system.

### Added

- A Notifier NBG-12LX pull station with a moving handle, a yellow ACTIVATED flag and a status light.
- A shared alarm circuit across dimensions. Devices in unloaded chunks catch up when they load.

### Changed

- The red System Sensor P2RLED wall horn strobe now stands five Minecraft pixels tall. Existing units resize automatically.
- Horns follow the same Code 3 rhythm during a pull. Strobes flash together once a second, including the pause after the third horn burst.

### Removed

- Nothing. You can still right-click an individual horn strobe to test it while the system is idle.

## Fire Alarms 1.0.0 · The original wall horn strobe

Place the red System Sensor P2RLED on a solid wall. Right-click it to start a test and again to silence it.

### Added

- A P2RLED wall horn strobe with a projecting LED lens, white FIRE lettering and a red housing.
- A repeating Code 3 pattern with three half-second horn bursts and a pause. The LED flashes once per second throughout the cycle.
- A Creative inventory item, sound subtitles and volume control through the Blocks slider.

### Changed

- None. This is the first release.

### Removed

- None. This is the first release.
