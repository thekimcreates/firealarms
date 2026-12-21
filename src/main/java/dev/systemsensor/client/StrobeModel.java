package dev.systemsensor.client;

import dev.systemsensor.SystemSensor;
import dev.systemsensor.Appliance;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import dev.systemsensor.client.DeviceMesh.Point;

import java.util.ArrayList;
import java.util.List;

/**
 * Millimetres from the centre of the mounting surface, with +Z pointing into the room.
 * The same cached mesh is used for the item and for the installed appliance.
 */
final class StrobeModel {
    private final Identifier texture;
    private final float lensY;
    private final boolean white;
    private static final int SEGMENTS = 24;
    private final DeviceMesh housing = new DeviceMesh();
    private final DeviceMesh optic = new DeviceMesh();
    private final DeviceMesh illuminated = new DeviceMesh();
    private final DeviceMesh glow = new DeviceMesh();

    StrobeModel(Appliance type) {
        texture = SystemSensor.id("textures/entity/" + type.id + ".png");
        white = type.white();
        lensY = switch (type.base) {
            case SCRLED, PC2RLED, PC2RKLED -> 0;
            case PC2RLED_LF -> -6;
            case P2RLED_LF -> -14;
            case P2GRKLED -> -18;
            default -> -15.5f;
        };
        switch (type.base) {
            case P2RLED, SRLED -> indoorWall();
            case P2RLED_LF -> lowWall();
            case P2GRKLED -> outdoorWall();
            case SCRLED, PC2RLED, PC2RLED_LF -> ceiling(type.base);
            case PC2RKLED -> outdoorCeiling((float) type.width / 2);
            default -> throw new IllegalArgumentException("Unknown housing " + type.base);
        }
        lens((float) type.depth, switch (type.base) {
            case PC2RLED_LF, P2RLED_LF -> 41.3f;
            case P2GRKLED -> 80;
            case PC2RKLED -> 104;
            default -> 31.8f;
        });
    }

    private int plastic(int red, int whiteFinish) {
        return white ? whiteFinish : red;
    }

    private void indoorWall() {
        // Drawing A0613-00. Sections follow the back lip, the two FIRE panels,
        // the shoulder and the proud grille. Intermediate profiles follow the photos.
        Point[] back = profile(59.7f, 72, 22, 0, 0);
        Point[] lip = profile(59.3f, 71.3f, 22, 4.8f, 0);
        Point[] sides = profile(57, 68.5f, 20, 21, 10);
        Point[] rim = profile(53, 65, 18, 26.2f, 9.8f);
        Point[] recess = profile(40, 59, 17, 26.4f, 0);
        Point[] frame = profile(34, 54, 12, 27.5f, 0);
        Point[] bevel = profile(33.5f, 53.2f, 11.5f, 30.7f, 0);
        Point[] grille = profile(32.3f, 52, 10.3f, 31.8f, 0);
        housing.cap(back, new Point(0, 0, 0), plastic(0x981423,0xadafaf), true);
        housing.band(back, lip, plastic(0xbd1722,0xdcdedd));
        sidePanels(lip, sides, false);
        housing.band(sides, rim, plastic(0xf13c3c,0xfffffc));
        housing.band(rim, recess, 0xffffff, true);
        housing.band(recess, frame, 0xffffff, true);
        housing.band(frame, bevel, plastic(0xa4101a,0xb8bbbd));
        housing.band(bevel, grille, plastic(0xf64744,0xffffff));
        housing.cap(grille, new Point(0, 0, 31.8f), 0xffffff, false);
    }

    // AVDS-62202. The LF face projects 41.3 mm and sits above the lower screw.
    private void lowWall() {
        var back = profile(59.7f, 72, 21, 0, 0);
        var lip = profile(59.1f, 71.3f, 20.5f, 4, 0);
        var sides = profile(56.8f, 69, 19, 21, 9);
        var shoulder = profile(54.6f, 67.8f, 18, 24, 8.8f);
        var plate = raisedPanel(41, 64, 12, 24.5f);
        var foot = raisedPanel(40, 63.5f, 11, 25.1f);
        var rim = raisedPanel(39, 63, 10, 39.9f);
        var grille = raisedPanel(37.9f, 62, 9, 41.3f);
        housing.cap(back, new Point(0,0,0), plastic(0x981423,0xadafaf), true);
        housing.band(back, lip, plastic(0xba1520,0xd7d9da));
        sidePanels(lip, sides, false);
        housing.band(sides, shoulder, plastic(0xf13c3c,0xfffffc));
        housing.band(shoulder, plate, 0xffffff, true);
        housing.band(plate, foot, plastic(0x97151e,0xbfc1c4));
        housing.band(foot, rim, plastic(0xc91521,0xe0e1df));
        housing.band(rim, grille, plastic(0xfa4a42,0xffffff));
        housing.cap(grille, new Point(0, 5, 41.3f), 0xffffff, false);
    }

    private static Point[] raisedPanel(float w, float h, float r, float z) {
        var points = profile(w, h, r, z, 0);
        for (int i = 0; i < points.length; i++) {
            var p = points[i];
            points[i] = new Point(p.x(), p.y() + 5, z);
        }
        return points;
    }

    // Three scalloped FIRE panels wrap around the perimeter. Keeping the UVs
    // continuous within a panel makes the lettering follow the curved surface.
    private static Point[] rim(float radius, float z, float scallop, float v) {
        Point[] points = new Point[96];
        for (int i = 0; i < points.length; i++) {
            int offset = i % 32 - 16;
            double angle = (i - 16) * Math.PI / 48 + Math.PI / 2;
            float r = radius - scallop * Math.min(1, Math.max(0, (9 - Math.abs(offset)) / 3f));
            float x = r * (float) Math.cos(angle), y = r * (float) Math.sin(angle);
            points[i] = v < 0 ? ceilingPoint(x, y, z) : new Point(x, y, z, 213 - 2 * offset, v);
        }
        return points;
    }

    private static Point ceilingPoint(float x, float y, float z) {
        return new Point(x, y, z, 60 + x * .66f, 60 - y * .66f);
    }

    private void ceiling(Appliance type) {
        boolean low = type == Appliance.PC2RLED_LF;
        float radius = (float) type.width / 2;
        float z = low ? 25 : 31.8f;
        var mounting = rim(radius, 0, 0, -1);
        var shoulder = rim(radius - .55f, 3, 0, 10);
        var skirt = rim(80, 18, 3.7f, 34);
        var bevel = rim(72, z - 3, 1, -1);
        var edge = rim(69.6f, z - 1, 0, -1);
        var grille = rim(67.5f, z, 0, -1);
        housing.cap(mounting, ceilingPoint(0,0,0), plastic(0xa1181d,0xbcbfbe), true);
        housing.band(mounting, shoulder, plastic(0xb1141d,0xd0d1cf));
        firePanels(shoulder, skirt);
        housing.band(skirt, bevel, plastic(0xcd1a24,0xe8e8e6));
        housing.band(bevel, edge, plastic(0xf14642,0xffffff));
        housing.band(edge, grille, plastic(0xe32627,0xf5f6f5));
        housing.cap(grille, ceilingPoint(0,0,z), 0xffffff, false);
        if (low) {
            // AVDS-62202 shows a raised sounder running across the circular grille.
            var foot = bridge(36.7f, 73.3f, 19);
            var wall = bridge(35.8f, 71.7f, 40.25f);
            var face = bridge(34.9f, 70.8f, 41.3f);
            housing.band(foot, wall, plastic(0xb9151e,0xcececb));
            housing.band(wall, face, plastic(0xfa5044,0xffffff));
            housing.cap(face, ceilingPoint(0,0,41.3f), 0xffffff, false);
        }
    }

    // Outdoor models ship with the SBBCRL/SBBCWL surface box. The four
    // conduit panels interrupt its taper. A dark gasket separates it from the face.
    private void outdoorCeiling(float radius) {
        var rear = boxRim(79, 0);
        var body = boxRim(86, 60.5f);
        var flange = rim(radius, 63.6f, 0, -1);
        var seal = rim(radius, 69, 0, -1);
        var lip = rim(radius - .45f, 70, 0, -1);
        var shoulder = rim(radius - .9f, 72, 0, 10);
        var skirt = rim(83, 90, 3.2f, 34);
        var bevel = rim(78, 98.7f, .65f, -1);
        var edge = rim(73, 103, 0, -1);
        var face = rim(71.4f, 104, 0, -1);
        housing.cap(rear, ceilingPoint(0,0,0), plastic(0x97101f, 0xa4a7aa), true);
        for (int i = 0; i < rear.length; i++) {
            int j = (i+1) % rear.length;
            // rim() reaches the first panel centre at 16, then every quarter turn.
            int k = Math.floorMod(i - 16 + 12, 24) - 12;
            if (k >= -6 && k < 6) {
                float u = 201 - 6*k;
                housing.quad(panel(rear[i],u,49), panel(rear[j],u-6,49),
                        panel(body[j],u-6,115), panel(body[i],u,115), 0xffffff);
            } else {
                housing.quad(rear[i], rear[j], body[j], body[i], plastic(0xc51b25,0xe5e5e2));
            }
        }
        housing.band(body, flange, plastic(0xa0151b,0xb8bab8));
        housing.band(flange, seal, 0x37363a);
        housing.band(seal, lip, 0x24242a);
        housing.band(lip, shoulder, plastic(0xab1820,0xbfc2c2));
        firePanels(shoulder, skirt);
        // Continue the face artwork around the two upper screw recesses.
        housing.band(rim(83, 90, 3.2f, -1), bevel, 0xffffff, true);
        housing.band(bevel, edge, 0xffffff, true);
        housing.band(edge, face, plastic(0xf74640,0xfafbf8));
        housing.cap(face, ceilingPoint(0,0,104), 0xffffff, false);
    }

    private static Point[] boxRim(float radius, float z) {
        Point[] points = rim(radius, z, 0, -1);
        float flat = radius * .924f;
        for (int i=0; i<points.length; i++) {
            Point p = points[i];
            points[i] = ceilingPoint(Math.clamp(p.x(),-flat,flat), Math.clamp(p.y(),-flat,flat), z);
        }
        return points;
    }

    private static Point panel(Point p, float u, float v) {
        return new Point(p.x(), p.y(), p.z(), u, v);
    }

    private void firePanels(Point[] shoulder, Point[] skirt) {
        for (int i = 0; i < skirt.length; i++) {
            int j = (i+1) % skirt.length;
            boolean label = i % 32 >= 8 && i % 32 < 24;
            housing.quad(shoulder[i], shoulder[j], skirt[j], skirt[i],
                    label ? 0xffffff : plastic(0xe42c30,0xf5f5f3), label);
        }
    }

    private static Point[] bridge(float w, float h, float z) {
        List<Point> points = new ArrayList<>();
        for (int direction : new int[]{1,-1}) {
            points.add(ceilingPoint(direction*w, direction*(h-10), z));
            for (int i = 0; i <= 16; i++) {
                float t = 1 - i/8f;
                float x = (w - 2.2f) * t;
                points.add(ceilingPoint(direction*x, direction*(h - 6*t*t), z));
            }
            points.add(ceilingPoint(-direction*w, direction*(h-10), z));
        }
        return points.toArray(Point[]::new);
    }

    private void outdoorWall() {
        // The surface box tapers toward the wall. Its conduit knockouts are
        // recessed into the sides, behind the black weather seal.
        var rear = profile(40, 61, 12, 0, 0);
        var box = profile(43.5f, 66, 13, 39.6f, 0);
        var seal = profile(47.75f, 74, 19, 41, 0);
        var gasket = profile(47.75f, 74, 19, 45, 0);
        var lip = profile(47.6f, 73.8f, 19, 46.5f, 0);
        var shoulder = profile(46.7f, 72, 18, 65, 1.9f);
        var plate = profile(45.4f, 70.8f, 17, 68, 1.7f);
        housing.cap(rear, new Point(0,0,0), plastic(0xa0111b,0xb4b8bb), true);
        sidePanels(rear, box, true);
        housing.band(box, seal, plastic(0xb81e20,0xd0d2d2));
        housing.band(seal, gasket, 0x464248);
        housing.band(gasket, lip, plastic(0x871e21,0xb9bcbd));
        sidePanels(lip, shoulder, false);
        housing.band(shoulder, plate, plastic(0xe92d32,0xfafafa));
        housing.cap(plate, new Point(0,0,68,60,75), 0xffffff, false);
        var base = notched(43.2f, 69.8f, 67.8f);
        var rim = notched(42.8f, 69.25f, 78.9f);
        var grille = notched(41.8f, 68.25f, 80);
        housing.band(base, rim, plastic(0xc5121c,0xdcdedd));
        housing.band(rim, grille, plastic(0xff5048,0xffffff));
        housing.cap(grille, new Point(0,0,80,60,75), 0xffffff, false);
    }

    private void sidePanels(Point[] rear, Point[] front, boolean box) {
        for (int i = 0; i < rear.length; i++) {
            int j = (i+1) % rear.length;
            Point a = rear[i], b = rear[j], c = front[j], d = front[i];
            if (a.y() * b.y() < 0) {
                int left = box ? 186 : 126;
                int right = box ? 230 : 144;
                int u = a.x() < 0 ? left : right;
                int v = a.x() < 0 ? right : left;
                housing.quad(a.label(u), b.label(u), c.label(v), d.label(v), 0xffffff);
            } else {
                housing.quad(a, b, c, d, box ? plastic(0xc51f25,0xe8e9e8) : plastic(0xe52a2c,0xf7f7f5));
            }
        }
    }

    // Leave an actual opening around each recessed fastener.
    private static Point[] notched(float w, float h, float z) {
        List<Point> result = new ArrayList<>();
        for (var point : profile(w,h,15,z,0)) {
            result.add(new Point(point.x(), point.y(), z, 60+point.x(), 75-point.y()));
            if (Math.abs(point.y()) == h && point.x() * point.y() > 0) {
                float sign = Math.signum(point.y());
                for (int i : new int[]{12, 7, -7, -12}) {
                    float x = sign*i, y = sign*(Math.abs(i) == 12 ? h : 56.5f);
                    result.add(new Point(x, y, z, 60+x, 75-y));
                }
            }
        }
        return result.toArray(Point[]::new);
    }

    private void lens(float tipZ, float faceZ) {
        float height = tipZ - faceZ;
        // Circular socket, reflector and projecting four-lobed LED optic.
        Point[] bezel = circle(25.5f, faceZ+.05f, 0);
        Point[] seat = circle(21.2f, faceZ+.044f*height, 0);
        Point[] base = circle(20, faceZ+.11f*height, 0);
        housing.band(bezel, seat, plastic(0xb9101d,0xe4e5e4));
        housing.band(seat, base, plastic(0x751422,0x888b90));
        Point[] glass = circle(17.3f, faceZ+.365f*height, 1.9f);
        Point[] prism = circle(13.2f, faceZ+.707f*height, 1.8f);
        Point[] crown = circle(8.4f, faceZ+.913f*height, 0.55f);
        Point[] tip = circle(4.8f, tipZ, 0);
        for (DeviceMesh mesh : List.of(optic, illuminated)) {
            boolean clear = mesh == optic;
            mesh.band(base, glass, 0xffffff, clear);
            mesh.band(glass, prism, 0xffffff, clear);
            mesh.band(prism, crown, 0xffffff, clear);
            mesh.band(crown, tip, 0xffffff, clear);
            mesh.cap(tip, new Point(0, lensY, tipZ, 152, 24), 0xffffff, false, clear);
        }
        // A small local bloom, never a full-screen flash.
        glow.quad(new Point(-72, lensY-72, tipZ+.4f, 128, 256), new Point(72, lensY-72, tipZ+.4f, 256, 256),
                new Point(72, lensY+72, tipZ+.4f, 256, 128), new Point(-72, lensY+72, tipZ+.4f, 128, 128), 0xffffff);
    }

    void draw(MatrixStack.Entry pose, VertexConsumerProvider buffers, int light, int overlay, boolean flash) {
        VertexConsumer solid = buffers.getBuffer(RenderLayer.getEntityCutout(texture));
        housing.draw(pose, solid, light, overlay);
        if (!flash) {
            optic.draw(pose, solid, light, overlay);
        } else {
            var emissive = buffers.getBuffer(RenderLayer.getEyes(texture));
            illuminated.draw(pose, emissive, LightmapTextureManager.MAX_LIGHT_COORDINATE, overlay);
            glow.draw(pose, emissive, LightmapTextureManager.MAX_LIGHT_COORDINATE, overlay);
        }
    }

    private static Point[] profile(float w, float h, float r, float z, float inset) {
        List<Point> ring = new ArrayList<>();
        for (int corner = 0; corner < 4; corner++) {
            int sx = (corner == 0 || corner == 3) ? 1 : -1;
            int sy = corner < 2 ? 1 : -1;
            for (int k = 0; k <= 5; k++) {
                double a = (corner + k / 5.0) * Math.PI / 2;
                ring.add(new Point(sx*(w-r) + r*(float)Math.cos(a), sy*(h-r) + r*(float)Math.sin(a), z));
            }
            if (corner == 1 || corner == 3) {
                ring.add(new Point(sx*(w-inset), sy*35, z));
                ring.add(new Point(sx*(w-inset), -sy*35, z));
            }
        }
        return ring.toArray(Point[]::new);
    }

    private Point[] circle(float radius, float z, float lobe) {
        Point[] ring = new Point[SEGMENTS];
        for (int i = 0; i < ring.length; i++) {
            double angle = i * (2 * Math.PI / SEGMENTS);
            float r = radius + lobe * (float)Math.cos(4 * angle);
            float x = r * (float)Math.cos(angle), y = r * (float)Math.sin(angle);
            ring[i] = new Point(x, y + lensY, z, 152 + x, 24 - y);
        }
        return ring;
    }
}
