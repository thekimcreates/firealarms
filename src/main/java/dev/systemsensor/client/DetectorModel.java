package dev.systemsensor.client;

import dev.systemsensor.SystemSensor;
import dev.systemsensor.client.DeviceMesh.Point;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Both Notifier heads use the same flanged B300-6. Coordinates in millimetres. */
final class DetectorModel {
    private final Identifier texture;
    private final DeviceMesh shell = new DeviceMesh();
    private final DeviceMesh green = new DeviceMesh(), red = new DeviceMesh();

    DetectorModel(boolean smoke) {
        texture = SystemSensor.id("textures/entity/" + (smoke ? "fsp_951" : "fst_951") + ".png");
        // The detector plugs into the base. The 19 mm depth of the base includes
        // its internal socket and is not added to the installed height.
        Point[] back = ring(77, 0);
        shell.cap(back, new Point(0,0,0), 0xbbbebf, true);
        var edge = band(back, 78, 1, 0xf7f8f8);
        edge = band(edge, 78, 3.1f, 0xe0e2e4);
        edge = band(edge, 77, 4.4f, 0xffffff);
        edge = band(edge, 54, 11.1f, 0xf1f2f3);
        edge = band(edge, 52, 11.6f, 0xc6c8cb);
        edge = band(edge, 51, 11.4f, 0x73777a);
        edge = band(edge, 51.6f, 12.6f, 0xe5e7ea);
        edge = band(edge, 52, 13.9f, 0xffffff);
        edge = band(edge, 51.8f, 15.1f, 0xe5e6ea);
        edge = band(edge, 47.2f, 23, 0xf8f9fa);
        edge = band(edge, 43, 32.7f, 0xeceef1);
        edge = band(edge, 42.4f, 34.1f, 0xffffff);
        edge = band(edge, 40.8f, 34.2f, 0xbdbfc1);
        edge = band(edge, 40.5f, 35.2f, 0xe5e6e9);
        edge = band(edge, 39.8f, 35.8f, 0xfefefe);
        edge = band(edge, 29.8f, 35.8f, 0xd0d3d5);
        if (smoke) {
            // A dark optical chamber with a ring of baffles behind the vents.
            band(edge, 29.8f, 45.8f, 0x292b30);
            for (int i = 0; i < 32; i++) {
                post(i * Math.PI / 16, 30.1f, 1.6f, 1.2f, 35.8f, 45.8f, 0x42454b);
            }
        } else {
            // Open heat-sensing gap with a small central probe.
            edge = band(edge, 6.5f, 35.8f, 0xafb3b7);
            edge = band(edge, 4, 38.4f, 0x696b70);
            band(edge, 2, 45.8f, 0x434044);
        }
        for (int i = 0; i < 4; i++) {
            post(Math.PI / 2 + i * Math.PI / 2, 33.4f, 3.3f, 3.7f, 35.6f, 46, 0xe8e9ea);
        }

        // Thin projecting cover. The photoelectric head has a recessed circular face.
        edge = ring(36.8f, 45.5f);
        shell.cap(edge, new Point(0,0,45.5f), 0xb6babc, true);
        edge = band(edge, 37.4f, 46.3f, 0xe4e6e8);
        edge = band(edge, 37.1f, 47.2f, 0xffffff);
        edge = band(edge, 34.6f, 48.6f, 0xf7f8f9);
        edge = band(edge, 27.8f, smoke ? 51 : 50.1f, 0xfdfefe);
        if (smoke) {
            edge = band(edge, 26.7f, 51, 0xf2f3f4);
            edge = band(edge, 25, 50.5f, 0xe2e5e9);
        }
        shell.cap(edge, new Point(0,0,smoke ? 50.5f : 51,112,112), 0xffffff, false);

        // Opposed status windows extend across the lip for visibility from below.
        for (int sign : new int[]{-1,1}) {
            window(shell, sign, 2.15f, 0, 0x373a3f);
            window(shell, sign, 1.55f, .10f, 0x9a9892);
            window(green, sign, 1.55f, .22f, 0x31ff73);
            window(red, sign, 1.55f, .22f, 0xff170f);
        }
    }

    private static Point[] ring(float radius, float z) {
        Point[] points = new Point[64];
        for (int i=0; i<points.length; i++) {
            double angle = i * 2 * Math.PI / points.length;
            float x = (float)Math.cos(angle)*radius, y = (float)Math.sin(angle)*radius;
            points[i] = new Point(x, y, z, 112+x, 112-y);
        }
        return points;
    }

    private Point[] band(Point[] from, float radius, float z, int color) {
        Point[] to = ring(radius, z);
        shell.band(from, to, color);
        return to;
    }

    private void post(double angle, float radius, float width, float depth, float start, float end, int color) {
        float c = (float)Math.cos(angle), s = (float)Math.sin(angle);
        Point[] a = new Point[4], b = new Point[4];
        for (int i = 0; i < 4; i++) {
            float r = radius + (i==0 || i==3 ? depth : -depth)/2;
            float t = (i<2 ? width : -width)/2;
            float x = r*c - t*s, y = r*s + t*c;
            a[i] = new Point(x,y,start);
            b[i] = new Point(x,y,end);
        }
        shell.band(a,b,color);
    }

    private static void window(DeviceMesh mesh, int sign, float w, float offset, int color) {
        float x = (43.3f + offset)*sign, y = w*sign;
        Point a = new Point(x,-y,32.5f), b = new Point(x,y,32.5f);
        Point c = new Point((42.3f+offset)*sign,y,35.95f+offset);
        Point d = new Point(c.x(),-y,c.z());
        mesh.quad(a,b,c,d,color,false);
        mesh.quad(d,c,new Point(sign*38.6f,y,c.z()),new Point(sign*38.6f,-y,c.z()),color,false);
    }

    void draw(MatrixStack matrices, VertexConsumerProvider buffers, int light, int overlay,
              boolean active, boolean blink) {
        var pose = matrices.peek();
        shell.draw(pose, buffers.getBuffer(RenderLayer.getEntityCutout(texture)), light, overlay);
        if (active || blink) {
            (active ? red : green).draw(pose, buffers.getBuffer(RenderLayer.getEyes(texture)),
                    LightmapTextureManager.MAX_LIGHT_COORDINATE, overlay);
        }
    }
}
