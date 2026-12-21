package dev.systemsensor.client;

import dev.systemsensor.SystemSensor;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Millimetres from the centre of the mounting surface, with +Z pointing out of the wall.
 * The same cached mesh is used for the item and for the installed appliance.
 */
final class P2rledModel {
    private static final Identifier TEXTURE = SystemSensor.id("textures/entity/p2rled.png");
    private static final float LENS_Y = -15.5f;
    private static final int SEGMENTS = 24;
    private final Mesh housing = new Mesh();
    private final Mesh optic = new Mesh();
    private final Mesh illuminated = new Mesh();
    private final Mesh glow = new Mesh();

    P2rledModel() {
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
        housing.cap(back, new Point(0, 0, 0), 0x981423, true);
        housing.band(back, lip, 0xbd1722);
        for (int i = 0; i < lip.length; i++) {
            int j = (i+1) % lip.length;
            Point a = lip[i], b = lip[j], c = sides[j], d = sides[i];
            if (a.y * b.y < 0) {
                // Both labels read from top to bottom, including on the reverse bevel.
                int u1 = a.x < 0 ? 126 : 144;
                int u2 = a.x < 0 ? 144 : 126;
                housing.quad(a.label(u1), b.label(u1), c.label(u2), d.label(u2), 0xffffff);
            } else {
                housing.quad(a, b, c, d, 0xdf2530);
            }
        }
        housing.band(sides, rim, 0xf13c3c);
        housing.band(rim, recess, 0xffffff, true);
        housing.band(recess, frame, 0xffffff, true);
        housing.band(frame, bevel, 0xa4101a);
        housing.band(bevel, grille, 0xf64744);
        housing.cap(grille, new Point(0, 0, 31.8f), 0xffffff, false);

        // Circular socket, reflector and projecting four-lobed LED optic.
        Point[] bezel = circle(25.5f, 31.85f, 0);
        Point[] seat = circle(21.2f, 32.7f, 0);
        Point[] base = circle(20, 34.1f, 0);
        housing.band(bezel, seat, 0xb9101d);
        housing.band(seat, base, 0x751422);
        Point[] glass = circle(17.3f, 39.4f, 1.9f);
        Point[] prism = circle(13.2f, 46.5f, 1.8f);
        Point[] crown = circle(8.4f, 50.8f, 0.55f);
        Point[] tip = circle(4.8f, 52.6f, 0);
        for (Mesh mesh : List.of(optic, illuminated)) {
            boolean clear = mesh == optic;
            mesh.band(base, glass, 0xffffff, clear);
            mesh.band(glass, prism, 0xffffff, clear);
            mesh.band(prism, crown, 0xffffff, clear);
            mesh.band(crown, tip, 0xffffff, clear);
            mesh.cap(tip, new Point(0, LENS_Y, 52.6f, 152, 24), 0xffffff, false, clear);
        }
        // A small local bloom, never a full-screen flash.
        glow.quad(new Point(-72, LENS_Y-72, 53, 128, 256), new Point(72, LENS_Y-72, 53, 256, 256),
                new Point(72, LENS_Y+72, 53, 256, 128), new Point(-72, LENS_Y+72, 53, 128, 128), 0xffffff);
    }

    void draw(MatrixStack.Entry pose, VertexConsumerProvider buffers, int light, int overlay, boolean flash) {
        VertexConsumer solid = buffers.getBuffer(RenderLayer.getEntityCutout(TEXTURE));
        housing.draw(pose, solid, light, overlay);
        if (!flash) {
            optic.draw(pose, solid, light, overlay);
        } else {
            var emissive = buffers.getBuffer(RenderLayer.getEyes(TEXTURE));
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

    private static Point[] circle(float radius, float z, float lobe) {
        Point[] ring = new Point[SEGMENTS];
        for (int i = 0; i < ring.length; i++) {
            double angle = i * (2 * Math.PI / SEGMENTS);
            float r = radius + lobe * (float)Math.cos(4 * angle);
            float x = r * (float)Math.cos(angle), y = r * (float)Math.sin(angle);
            ring[i] = new Point(x, y + LENS_Y, z, 152 + x, 24 - y);
        }
        return ring;
    }

    private record Point(float x, float y, float z, float u, float v) {
        Point(float x, float y, float z) {
            this(x, y, z, 60 + x, 72 - y);
        }

        Point label(int horizontal) {
            return new Point(x, y, z, horizontal, 87.5f - y * 0.93f);
        }

        Vector3f minus(Point p) {
            return new Vector3f(x - p.x, y - p.y, z - p.z);
        }
    }

    private record Vertex(Point p, int color, Vector3f normal) {}

    private static final class Mesh {
        private final List<Vertex> vertices = new ArrayList<>();

        void band(Point[] a, Point[] b, int color) {
            band(a, b, color, false);
        }

        void band(Point[] a, Point[] b, int color, boolean textured) {
            for (int i = 0; i < a.length; i++) {
                int j = (i+1) % a.length;
                quad(a[i], a[j], b[j], b[i], color, textured);
            }
        }

        void cap(Point[] rim, Point center, int color, boolean back) {
            cap(rim, center, color, back, !back);
        }

        void cap(Point[] rim, Point center, int color, boolean back, boolean textured) {
            for (int i = 0; i < rim.length; i++) {
                Point a = rim[i], b = rim[(i+1) % rim.length];
                quad(center, back ? b : a, back ? a : b, center, color, textured);
            }
        }

        void quad(Point a, Point b, Point c, Point d, int color) {
            quad(a, b, c, d, color, true);
        }

        void quad(Point a, Point b, Point c, Point d, int color, boolean textured) {
            Vector3f normal = b.minus(a).cross(c.minus(a)).normalize();
            for (Point point : List.of(a, b, c, d)) {
                // A white swatch in the atlas supplies unprinted, vertex-coloured plastic.
                Point p = textured ? point : new Point(point.x, point.y, point.z, 250, 5);
                vertices.add(new Vertex(p, 0xff000000 | color, normal));
            }
        }

        void draw(MatrixStack.Entry pose, VertexConsumer buffer, int light, int overlay) {
            for (Vertex vertex : vertices) {
                Point p = vertex.p;
                Vector3f n = vertex.normal;
                buffer.vertex(pose, p.x, p.y, p.z).color(vertex.color).texture(p.u / 256, p.v / 256)
                        .overlay(overlay).light(light).normal(pose, n.x, n.y, n.z);
            }
        }
    }
}
