package dev.systemsensor.client;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Cached quads in millimetres, with UVs on a 256-unit atlas. */
final class DeviceMesh {
    record Point(float x, float y, float z, float u, float v) {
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
