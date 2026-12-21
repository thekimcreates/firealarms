[Fire Alarms wiki](README.md) &nbsp; / &nbsp; [Browse devices](Device-catalog.md) &nbsp; / &nbsp; [Troubleshooting](Troubleshooting.md)

# Troubleshooting

## The alarms keep sounding

1. **Check the handles.** Right-click any station with a yellow ACTIVATED flag. This releases every pulled handle in the save.
2. **Check the detectors.** Two steady red lights mean the detector is still reporting a hazard. Check for fire or lava behind walls and under floors. The FSP-951 also responds to lit campfires. [Check the range diagram](Detectors.md).
3. **Revisit unloaded areas.** A detector in an unloaded chunk remembers its last reading. Return to its area so it can scan again. Check other dimensions too.
4. **Listen for one remaining horn.** If you started a local test while the system was idle, right-click that unit to end the test.

## The signal flashes silently

The SRLED, SWLED, SCRLED and SCWLED only flash. Detectors and pull stations are silent too. Mount a P2RLED nearby and right-click it while the rest of the system is idle. Turn up **Music & Sounds → Blocks** gradually. The horn pauses for 1.5 seconds after every third burst. [Compare the sound previews](Controls.md).

## The detector ignores a campfire

Use an FSP-951. The heat detector ignores campfires. Count to the lit block itself, even when smoke particles touch the ceiling. For a simple test, put the lit campfire directly below the detector with three blocks between their block coordinates.

## A device will not mount

Click a flat side of a full solid block for wall devices, or its underside for ceiling devices. Aim at the supporting block. If that block is broken later, the device drops. [Check the mount for each model](Device-catalog.md).

## The Creative tab or a device is missing

- Verify you launched the **Fabric** profile for Java 1.21.1 and installed Fabric API. Check the active profile's game directory.
- Use the Creative page arrows or search for `P2RLED`. Each release has its own Fire Alarms tab.
- Use 1.4.0 for both detectors and the low-frequency wall pair. Keep only one Fire Alarms JAR, including any earlier copy named `system-sensor`.
- On a server, check that the server and every client run matching versions. Restart them after changing the mods folder.

## Still stuck?

[Search existing issues](https://github.com/thekimcreates/Fire-Alarms/issues) first. A useful report names the model, game and mod versions, which blocks you placed, and the first step that produced a different result. Remove personal information, server addresses and access tokens from any screenshots or logs.

[Report a bug](https://github.com/thekimcreates/Fire-Alarms/issues/new?template=01-bug.yml) · [Suggest a device or feature](https://github.com/thekimcreates/Fire-Alarms/issues/new?template=02-device.yml)
