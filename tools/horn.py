"""Synthesize one half-second piezo burst. Requires Python 3 and FFmpeg with libvorbis."""
from array import array
from math import exp, sin, tanh, pi
from pathlib import Path
import subprocess
import sys

RATE = 48000
SAMPLES = RATE // 2
OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/systemsensor/sounds/horn.ogg"


def burst():
    # Original swept horn timbre. The standard position is distinct from the
    # optional, steady-pitch 3.1 kHz tone. These synthesis parameters are estimates.
    phase = 0.0
    for i in range(SAMPLES):
        t = i / RATE
        sweep = 1 - 4 * abs((t * 60) % 1 - 0.5)
        freq = 3230 + 910 * sweep + 40 * sin(2 * pi * 120 * t)
        phase += 2 * pi * freq / RATE
        response = 0.52 + 0.48 * exp(-((freq - 3130) / 560) ** 2)
        pressure = sin(phase) + 0.15 * sin(2 * phase + 0.45) + 0.105 * sin(3 * phase)
        # Smooth edges prevent clicks. Keep playback well below digital full scale.
        edge = min(1, i / (RATE * .004), (SAMPLES-1-i) / (RATE * .009))
        yield 0.22 * sin(pi/2 * edge)**2 * response * tanh(1.6 * pressure)


if __name__ == "__main__":
    samples = array("f", burst())
    if sys.byteorder != "little":
        samples.byteswap()
    subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-f", "f32le", "-ar", str(RATE),
                    "-ac", "1", "-i", "-", "-c:a", "libvorbis", "-q:a", "6", str(OUT)],
                   input=samples.tobytes(), check=True)
