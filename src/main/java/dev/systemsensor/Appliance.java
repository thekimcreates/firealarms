package dev.systemsensor;

import java.util.Locale;

/** Installed dimensions in mm, including lenses and the outdoor models' surface boxes. */
public enum Appliance {
    PC2RLED(173.5, 173.5, 52.6, true, Tone.HORN),
    PC2WLED(PC2RLED),
    PC2RKLED(177.3, 177.3, 118.4, true, Tone.HORN),
    PC2WKLED(PC2RKLED),
    PC2RLED_LF(172.7, 172.7, 55.8, true, Tone.LOW_FREQUENCY),
    PC2WLED_LF(PC2RLED_LF),
    SCRLED(173.5, 173.5, 52.6, true, Tone.SILENT),
    SCWLED(SCRLED),
    P2RLED(119.4, 144, 52.6, false, Tone.HORN),
    P2WLED(P2RLED),
    P2RLED_LF(119.4, 144, 55.8, false, Tone.LOW_FREQUENCY),
    P2WLED_LF(P2RLED_LF),
    P2GRKLED(95.5, 148, 94.5, false, Tone.HORN),
    P2GWKLED(P2GRKLED),
    SRLED(119.4, 144, 52.6, false, Tone.SILENT),
    SWLED(SRLED);

    public enum Tone { SILENT, HORN, LOW_FREQUENCY }

    public final double width, height, depth;
    public final boolean ceiling;
    public final Tone tone;
    public final String id = name().toLowerCase(Locale.ROOT);
    public final Appliance base;

    Appliance(double width, double height, double depth, boolean ceiling, Tone tone) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.ceiling = ceiling;
        this.tone = tone;
        this.base = this;
    }

    // A white device has its own registry ID, housing and lettering, but shares
    // the matching red model's geometry, mounting rules and signal.
    Appliance(Appliance red) {
        width = red.width;
        height = red.height;
        depth = red.depth;
        ceiling = red.ceiling;
        tone = red.tone;
        base = red;
    }

    public boolean white() {
        return base != this;
    }
}
