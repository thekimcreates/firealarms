# Fire Alarms · Player wiki

**1.4.0** &nbsp; / &nbsp; Java Edition 1.21.1 &nbsp; / &nbsp; Fabric

One lit campfire, two detector heads and sixteen signals. In the room below, only the **FSP-951** senses the campfire. Every strobe flashes, twelve devices sound and the red pull station stays up.

![In-game demonstration with eight wall signals, eight ceiling signals, a pull station, two detectors and a campfire](images/03-lineup-flash.png)

**[Start a build](Getting-started.md)** · [Browse all 19 devices](Device-catalog.md) · [Download](https://github.com/thekimcreates/Fire-Alarms/releases/latest) · [Report a problem](https://github.com/thekimcreates/Fire-Alarms/issues/new/choose)

> [!WARNING]
> Strobes flash once per second. Lower **Music & Sounds → Blocks** before your first test.

## Build a system

| Step | Try this | What to expect |
| --- | --- | --- |
| **01** | [Mount a P2RLED](Getting-started.md) and right-click it. | Just that unit sounds and flashes. Click again to stop. |
| **02** | [Pull the NBG-12LX](Controls.md). | The handle drops, the ACTIVATED flag appears and the entire save goes into alarm. |
| **03** | [Place an FSP-951](Detectors.md) over a lit campfire. | Its LEDs turn red. Resetting the station leaves the automatic alarm running. |
| **04** | Extinguish the campfire and reset any pulled station. | Sound and light stop once the last active trigger clears. |

## Explore the wiki

| Guide | Inside |
| --- | --- |
| [Getting started](Getting-started.md) | Installation, upgrades, placement and a three-device starter build |
| [Device catalog](Device-catalog.md) | In-game screenshots, model numbers and all 19 give commands |
| [Detectors](Detectors.md) | Illustrated five-block coverage, campfires, source types and status lights |
| [Controls and signals](Controls.md) | Code 3 timing diagram, sound previews, pull stations and reset behavior |
| [Troubleshooting](Troubleshooting.md) | Missing tabs, silent devices, multiplayer and alarms that keep sounding |
| [Development](Development.md) | Build commands, dimensions, device references and automated tests |

## Which version do I have?

| Release | Items | Introduced |
| --- | ---: | --- |
| [1.4.0](https://github.com/thekimcreates/Fire-Alarms/releases/tag/v1.4.0) | 19 | Automatic detectors and low-frequency wall units |
| [1.3.0](https://github.com/thekimcreates/Fire-Alarms/releases/tag/v1.3.0) | 15 | White finishes and two additional ceiling horns |
| [1.2.0](https://github.com/thekimcreates/Fire-Alarms/releases/tag/v1.2.0) | 6 | Silent strobes, the outdoor wall horn and a 520 Hz ceiling sounder |
| [1.1.0](https://github.com/thekimcreates/Fire-Alarms/releases/tag/v1.1.0) | 2 | Pull station, larger scale and synchronized alarms |
| [1.0.0](https://github.com/thekimcreates/Fire-Alarms/releases/tag/v1.0.0) | 1 | The original red wall horn strobe |

These guides describe a Minecraft simulation. Detection distances and controls are game mechanics.
