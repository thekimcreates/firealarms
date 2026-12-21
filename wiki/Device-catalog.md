[Fire Alarms wiki](README.md) &nbsp; / &nbsp; [Browse devices](Device-catalog.md) &nbsp; / &nbsp; [Troubleshooting](Troubleshooting.md)

# Device catalog

Open the **Fire Alarms** Creative tab. The top row has ceiling signals and the second row has wall signals. Look in the first column for the detectors and the pull station. Each of the 16 System Sensor signals has its own item, so you can mix finishes in the same build.

| P2RLED-LF · Red wall sounder | PC2WKLED · White outdoor ceiling horn |
| --- | --- |
| ![Close-up of the P2RLED-LF with a wide raised grille](images/08-p2rled_lf.png) | ![White PC2WKLED showing the deep outdoor back box](images/09-pc2wkled.png) |
| The raised grille identifies a 520 Hz wall sounder. | The deeper surface box and gasket identify an outdoor model. |

## Choose a signal

| Mount | Style | Sound | Red | White |
| --- | --- | --- | --- | --- |
| Wall | Horn strobe | Standard | P2RLED | P2WLED |
| Wall | Low-frequency sounder strobe | 520 Hz | P2RLED-LF | P2WLED-LF |
| Wall | Compact outdoor horn strobe | Standard | P2GRKLED | P2GWKLED |
| Wall | Strobe | Silent | SRLED | SWLED |
| Ceiling | Horn strobe | Standard | PC2RLED | PC2WLED |
| Ceiling | Low-frequency sounder strobe | 520 Hz | PC2RLED-LF | PC2WLED-LF |
| Ceiling | Outdoor horn strobe | Standard | PC2RKLED | PC2WKLED |
| Ceiling | Strobe | Silent | SCRLED | SCWLED |

All signals flash once per second. Both audible types use the same three-burst rhythm. [Hear the difference](Controls.md) or [see dimensions and sources](Development.md).

## Choose a trigger

| Model | Mount | How it activates |
| --- | --- | --- |
| [Notifier NBG-12LX](Controls.md) | Wall | Right-click the red handle to pull it. Right-click a pulled handle to reset. |
| [Notifier FST-951](Detectors.md) | Ceiling | Heat detector for fire and lava. Suitable for rooms with decorative campfires. |
| [Notifier FSP-951](Detectors.md) | Ceiling | Photoelectric detector for fire, lava and lit campfires. |

Both detectors include their System Sensor B300-6 bases. The detectors and station are silent. Add a horn strobe or sounder strobe to hear the alarm.

## Give commands

With commands enabled, paste one line into chat. Use the original namespace `systemsensor` for every release.

### Wall

```mcfunction
/give @s systemsensor:p2rled
/give @s systemsensor:p2wled
/give @s systemsensor:p2rled_lf
/give @s systemsensor:p2wled_lf
/give @s systemsensor:p2grkled
/give @s systemsensor:p2gwkled
/give @s systemsensor:srled
/give @s systemsensor:swled
```

### Ceiling

```mcfunction
/give @s systemsensor:pc2rled
/give @s systemsensor:pc2wled
/give @s systemsensor:pc2rled_lf
/give @s systemsensor:pc2wled_lf
/give @s systemsensor:pc2rkled
/give @s systemsensor:pc2wkled
/give @s systemsensor:scrled
/give @s systemsensor:scwled
```

### Controls and detection

```mcfunction
/give @s systemsensor:nbg_12lx
/give @s systemsensor:fst_951
/give @s systemsensor:fsp_951
```
