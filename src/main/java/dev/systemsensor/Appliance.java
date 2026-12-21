package dev.systemsensor;

import java.util.Locale;

/** Installed dimensions in mm, including the lens and the P2GRKLED's supplied surface box. */
public enum Appliance {
    P2RLED(119.4, 144, 52.6, false, Tone.HORN),
    SRLED(119.4, 144, 52.6, false, Tone.SILENT),
    SCRLED(173.5, 173.5, 52.6, true, Tone.SILENT),
    PC2RLED_LF(172.7, 172.7, 55.8, true, Tone.LOW_FREQUENCY),
    P2GRKLED(95.5, 148, 94.5, false, Tone.HORN);

    public enum Tone { SILENT, HORN, LOW_FREQUENCY }

    public final double width, height, depth;
    public final boolean ceiling;
    public final Tone tone;
    public final String id;

    Appliance(double width, double height, double depth, boolean ceiling, Tone tone) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.ceiling = ceiling;
        this.tone = tone;
        this.id = name().toLowerCase(Locale.ROOT);
    }
}
