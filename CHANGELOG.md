# Fire Alarms 1.4.0 · Automatic detection and wall sounders

Install a detector under a solid ceiling to trigger every signal in the save. Both detector heads come with a System Sensor B300-6 base attached.

## Added

- Notifier FST-951 heat detector for fire and lava. Campfires alone leave it idle.
- Notifier FSP-951 photoelectric smoke detector for fire, lava and lit campfires, including soul campfires.
- Red P2RLED-LF and white P2WLED-LF wall sounder strobes with a 520 Hz Code 3 tone.

## Changed

- Detectors scan twice a second within five blocks horizontally and downward. They check the lit campfire block for smoke. Walls do not block detection.
- Manual and automatic alarms share one cycle. Clear the last hazard and reset any pulled station to stop the system.
- The Creative tab now holds 19 devices, with the two detectors and pull station in the first column.

## Removed

- Nothing. Existing installations still work without detectors.
