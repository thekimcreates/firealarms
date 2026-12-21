package dev.systemsensor.client;

import dev.systemsensor.PullStationEntity;
import dev.systemsensor.SystemSensor;
import dev.systemsensor.MountedDeviceBlock;
import dev.systemsensor.client.DeviceMesh.Point;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.Map;
import java.util.WeakHashMap;

/** Notifier NBG-12LX, semi-flush mounting. The rear terminals sit inside the wall. */
final class PullStationModel {
    private static final Identifier TEXTURE = SystemSensor.id("textures/entity/nbg_12lx.png");
    private final DeviceMesh shell = new DeviceMesh();
    private final DeviceMesh slider = new DeviceMesh();
    private final DeviceMesh flag = new DeviceMesh();
    private final DeviceMesh green = indicator(0x39ff71);
    private final DeviceMesh red = indicator(0xff2215);
    private final Map<PullStationEntity, Motion> motions = new WeakHashMap<>();

    PullStationModel() {
        // Tapered backplate, door seam, rolled front edge and printed surround.
        var base = rounded(0,0,52.335f,69.85f,8,0,60,75);
        var rear = rounded(0,0,52,69.3f,8,15.2f,60,75);
        var seam = rounded(0,0,51.5f,68.95f,8,16.2f,60,75);
        var door = rounded(0,0,52,69.25f,8,17.1f,60,75);
        var edge = rounded(0,0,51.75f,68.75f,7.6f,32.2f,60,75);
        var face = rounded(0,0,50.8f,68.05f,6.5f,33.45f,60,75);
        shell.cap(base, new Point(0,0,0), 0xa2161b, true);
        shell.band(base, rear, 0xc2161c);
        shell.band(rear, seam, 0x690a10);
        shell.band(seam, door, 0x850f11);
        shell.band(door, edge, 0xed2420);
        shell.band(edge, face, 0xf74b43);
        shell.cap(face, new Point(0,0,33.45f,60,75), 0xffffff, false);

        // A cutout in the door reveals a real recessed well. The yellow legend
        // occupies the top of the well, hidden by the handle until it slides down.
        var recess = rounded(0,0,38.7f,34,5,26,165,99);
        var opening = rounded(0,0,36.1f,31.5f,5,33.4f,165,99);
        shell.cap(recess, new Point(0,0,26,165,99), 0xffffff, false);
        shell.band(recess, opening, 0x1e171a);
        var lockBase = rounded(31.3f,-53.2f,11.7f,11.7f,11.6f,33.48f,230,25);
        var lockFace = rounded(31.3f,-53.2f,10.75f,10.75f,10.7f,35.31f,230,25);
        shell.band(lockBase, lockFace, 0x2c272c);
        shell.cap(lockFace, new Point(31.3f,-53.2f,35.31f,230,25), 0xffffff, false);

        var track = rounded(0,7.9f,35.2f,23.5f,4.8f,26.1f,165,28);
        var handle = rounded(0,7.9f,34.7f,23.2f,5,32.4f,165,28);
        slider.band(track, handle, 0x322b2f);
        slider.cap(handle, new Point(0,7.9f,32.4f,165,28), 0xffffff, false);
        // Finger ledge above the recessed grip.
        var rail = rounded(0,2.3f,31.1f,1.6f,1.2f,32.42f,165,143);
        var lip = rounded(0,2.3f,30.3f,1.15f,1,35.31f,165,143);
        slider.band(rail, lip, 0x241d24);
        slider.cap(lip, new Point(0,2.3f,35.31f,165,143), 0xffffff, false);
        var tabBack = rounded(0,-62.7f,15,7,1.5f,11,165,147);
        var tabFront = rounded(0,-62.7f,15,7,1.5f,21,165,147);
        flag.band(tabBack, tabFront, 0x171215);
        flag.cap(tabBack, new Point(0,-62.7f,11), 0x171215, true);
        flag.cap(tabFront, new Point(0,-62.7f,21,165,147), 0xffffff, false);
    }

    private static DeviceMesh indicator(int color) {
        var mesh = new DeviceMesh();
        mesh.quad(new Point(-7,-16.5f,32.6f,210,94), new Point(7,-16.5f,32.6f,250,94),
                new Point(7,-2.5f,32.6f,250,54), new Point(-7,-2.5f,32.6f,210,54), color);
        return mesh;
    }

    private static Point[] rounded(float cx, float cy, float w, float h, float radius, float z, float u, float v) {
        Point[] points = new Point[28];
        for (int i=0; i<points.length; i++) {
            int corner = i / 7;
            double angle = (corner + (i % 7) / 6.0) * Math.PI / 2;
            float x = (corner==0 || corner==3 ? 1 : -1) * (w-radius) + radius*(float)Math.cos(angle);
            float y = (corner<2 ? 1 : -1) * (h-radius) + radius*(float)Math.sin(angle);
            points[i] = new Point(cx+x, cy+y, z, u+x, v-y);
        }
        return points;
    }

    void draw(PullStationEntity station, float delta, MatrixStack matrices,
              VertexConsumerProvider buffers, int light, int overlay) {
        boolean down = station != null && station.getCachedState().get(MountedDeviceBlock.ACTIVE);
        long time = station == null ? 0 : station.getWorld().getTime();
        float travel = station == null ? 0 : motions.computeIfAbsent(station, s -> new Motion(down))
                .sample(down, time + (double) delta);
        var solid = buffers.getBuffer(RenderLayer.getEntityCutout(TEXTURE));
        shell.draw(matrices.peek(), solid, light, overlay);
        matrices.push();
        // Push into the housing, then lower the handle and the flag together.
        float slide = MathHelper.clamp((travel - 0.25f) / 0.75f, 0, 1);
        matrices.translate(0, -12.6f * slide, -3.3f * Math.min(1, 4*travel) + 2.6f * slide);
        slider.draw(matrices.peek(), solid, light, overlay);
        if (slide > 0) flag.draw(matrices.peek(), solid, light, overlay);
        if (station != null && (down || time % 40 < 4)) {
            var emissive = buffers.getBuffer(RenderLayer.getEyes(TEXTURE));
            (down ? red : green).draw(matrices.peek(), emissive, LightmapTextureManager.MAX_LIGHT_COORDINATE, overlay);
        }
        matrices.pop();
    }

    private static final class Motion {
        private float position;
        private double lastTime;

        Motion(boolean down) {
            position = down ? 1 : 0;
        }

        float sample(boolean down, double time) {
            float dt = (float) Math.max(0, time - lastTime);
            lastTime = time;
            position = MathHelper.clamp(position + dt * (down ? 0.2f : -0.25f), 0, 1);
            return position;
        }
    }
}
