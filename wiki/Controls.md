[Fire Alarms wiki](README.md) &nbsp; / &nbsp; [Browse devices](Device-catalog.md) &nbsp; / &nbsp; [Troubleshooting](Troubleshooting.md)

# Controls and signals

| Ready | Pulled |
| --- | --- |
| ![Red NBG-12LX with raised handle](images/04-fire-alarms-ready.png) | ![NBG-12LX with lowered handle, red indicator and ACTIVATED flag](images/05-fire-alarms-pulled.png) |
| The green light blinks. Right-click the handle to activate the system. | The red light stays on. Right-click the lowered handle to release all pulled stations. |

## What starts and stops an alarm?

| Action | Result |
| --- | --- |
| Right-click one strobe while the system is idle | Tests that device until you click it again. |
| Pull a station or trigger a detector | Takes over individual tests. Every signal across the save joins the same cycle. |
| Pull another station during an alarm | The second handle drops. The current cycle keeps its timing. |
| Reset a pulled handle | All handles release. An active detector keeps the signals running. |
| Remove the last hazard | Automatic activation clears on the next scan. A pulled station still needs a reset. |
| Place another signal during an alarm | It joins the existing cycle. |

The same circuit spans every dimension. Signals in unloaded chunks catch up when they load. Removing the last pulled station clears the manual alarm.

## Why is there a fourth flash?

![Four-second timing diagram showing three half-second horn pulses and four short flashes](images/code-3.svg)

The horn starts at **0, 1 and 2 seconds**. Each burst lasts half a second. After the third burst, the horn rests for 1.5 seconds. The strobe flashes for two game ticks every second, including the silent fourth beat. The four-second cycle then repeats.

| Output | Best way to recognize it | Listen |
| --- | --- | --- |
| Standard Code 3 | Swept high horn tone | [Standard horn · MP3](Standard-Code-3.mp3) |
| Low-frequency Code 3 | Lower 520 Hz square-wave tone | [Low-frequency sounder · MP3](Low-frequency-Code-3.mp3) |
| Strobe only | Flashes in time with both audible models | Silent |

The synthesized audio clips each contain two cycles. Start with low volume. Minecraft's **Music & Sounds → Blocks** slider controls alarm sounds.
