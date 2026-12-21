[Fire Alarms wiki](README.md) &nbsp; / &nbsp; [Browse devices](Device-catalog.md) &nbsp; / &nbsp; [Troubleshooting](Troubleshooting.md)

# Detectors and range

Both white detector heads mount under a solid ceiling with a System Sensor B300-6 base already fitted. They are available from **1.4.0** onward. A green blink every five seconds means the detector is idle. Two steady red lights identify a detector that has found a hazard.

| FST-951 · Heat | FSP-951 · Photoelectric smoke |
| --- | --- |
| ![FST-951 in alarm with its thermometer symbol and two red lights](images/06-fst-active.png) | ![FSP-951 in alarm with its dark optical chamber and two red lights](images/07-fsp-active.png) |
| Look for the small thermometer on the cover. | Look for the dark chamber above the recessed circular cover. |
| `/give @s systemsensor:fst_951` | `/give @s systemsensor:fsp_951` |

## What sets them off?

| Source inside the detection area | FST-951 | FSP-951 |
| --- | :---: | :---: |
| Fire or soul fire | Yes | Yes |
| Lava source or flowing lava | Yes | Yes |
| Lit campfire or lit soul campfire | No | Yes |
| Extinguished campfire or lingering particles | No | No |
| A torch or lantern | No | No |

Smoke detection uses the lit campfire block. Particle settings and the visible height of the smoke have no effect.

## Five-block coverage

Count from the **detector block**, including its own horizontal level and all positions below it within five blocks of its center. A source above it never triggers it. Walls do not block the scan.

![Side view of the five-block detection radius. Three across and four down is in range. Four across and four down is outside.](images/coverage.svg)

**Try the boundary.** Stand directly below the detector and count four blocks down from its block position. Move the campfire three blocks east. It is exactly five blocks away and the FSP-951 responds. Move it one more block east and it clears, provided nothing else is active.

For a diagonal placement, square the east–west, north–south and vertical distances. A sum of **25 or less** is inside the radius if the source is level with or below the detector.

## Timing and reset

The detector scans on its first server tick and every ten game ticks after that, about half a second at normal speed. It reads loaded blocks only. An unloaded detector keeps its last reported state until it can scan again.

The detector itself has no horn. All connected strobes activate when a detector finds a source. Removing the last hazard clears the automatic alarm. [Reset any pulled station](Controls.md) to stop the manual alarm too.
