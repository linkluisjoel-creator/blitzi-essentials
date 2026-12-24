package de.blitzi.blitziessentials.effects.pro;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class ProSimple {
   private static final float TAU = (float) (Math.PI * 2);
   private static final float[][] BLACK_GLOW = new float[][]{{1.9F, 0.6F}, {3.2F, 0.25F}};
   private static final float[][] STORM_GLOW = new float[][]{{2.1F, 0.4F}, {3.8F, 0.22F}};
   private static final float[][] FROST_GLOW = new float[][]{{2.1F, 0.4F}, {3.8F, 0.2F}};
   private static final String[] SPIKES = new String[]{"a", "b", "c"};

   private ProSimple() {
   }

   static void draw(String type, PoseStack m, MultiBufferSource c, float s, Quaternionf look, float yaw) {
      m.pushPose();
      m.scale(0.0625F, 0.0625F, 0.0625F);
      switch (type) {
         case "blacklightning":
            black(m, c, s, look);
            break;
         case "thunderstorm":
            storm(m, c, s, look);
            break;
         case "frostbolt":
            frost(m, c, s, look);
            break;
         default:
            sword(m, c, s, look, yaw);
      }

      m.popPose();
   }

   private static void black(PoseStack m, MultiBufferSource c, float s, Quaternionf look) {
      float a = flick(s);
      int seed = s < 0.13F ? 3 : 8;
      spot(m, c, look, 0.0F, 10.0F, 0.0F, 65.0F * a, argb(a * 0.7F, 10103807));
      VertexConsumer light = c.getBuffer(RenderTypes.dragonRays());
      Matrix4f p = m.last().pose();
      bolt(light, p, 0.0F, 0.0F, seed, a, 3.6F, 15.0F, 6, 0, BLACK_GLOW, 11541759, 6951112);
      cracks(light, p, 9, 46.0F, argb(clamp(1.35F - s) * 0.9F, 11877375), 4, outCubic(s / 0.18F));
      float r = outCubic(s / 0.45F) * 44.0F;
      ring(light, p, 0.6F, r - 5.0F, r, argb(clamp(1.0F - s / 0.5F) * 0.8F, 9053439));
      if (a > 0.0F) {
         bolt(null, p, 0.0F, 0.0F, seed, s < 0.3F ? 1.0F : a, 3.6F, 15.0F, 6, 327944, BLACK_GLOW, 0, 0, m.last(), solid(c));
      }

      debris(m, solid(c), s, 22, new int[]{1181212, 2755908, 11877375}, 60.0F, 7);
   }

   private static void storm(PoseStack m, MultiBufferSource c, float s, Quaternionf look) {
      for (int i = 0; i < 7; i++) {
         float t = s - i * 0.085F;
         if (!(t < 0.0F) && !(t > 0.7F)) {
            boolean big = i == 6;
            float an = i / 6.0F * (float) (Math.PI * 2);
            float far = big ? 0.0F : 26.0F;
            float x = (float)Math.cos(an) * far;
            float z = (float)Math.sin(an) * far;
            float a = t < 0.16F ? 1.0F : clamp(1.0F - (t - 0.16F) / 0.16F);
            spot(m, c, look, x, 4.0F, z, big ? 60.0F : 22.0F, argb(a * 0.8F, 5938431));
            VertexConsumer light = c.getBuffer(RenderTypes.dragonRays());
            Matrix4f p = m.last().pose();
            bolt(light, p, x, z, i + 20, a, big ? 2.8F : 1.5F, big ? 16.0F : 10.0F, big ? 5 : 1, 16777215, STORM_GLOW, 7320831, 2976767);
            m.pushPose();
            m.translate(x, 0.0F, z);
            ring(light, m.last().pose(), 0.6F, 0.0F, 5.0F + t * 10.0F, argb(clamp(0.7F - t) * 0.6F, 5938431));
            m.popPose();
         }
      }

      float b = s - 0.51F;
      if (b > 0.0F) {
         float r = outCubic(b / 0.4F) * 50.0F;
         ring(c.getBuffer(RenderTypes.dragonRays()), m.last().pose(), 0.7F, r - 6.0F, r, argb(clamp(1.0F - b / 0.45F), 12574975));
         debris(m, solid(c), b, 16, new int[]{16777215, 8371455}, 70.0F, 3);
      }
   }

   private static void frost(PoseStack m, MultiBufferSource c, float s, Quaternionf look) {
      float size = outCubic(s / 0.22F) * clamp((1.45F - s) / 0.3F);

      for (int i = 0; i < 9 && size > 0.01F; i++) {
         float an = i / 9.0F * (float) (Math.PI * 2) + 0.3F;
         float r = 11 + i % 3 * 4;
         float cos = (float)Math.cos(an);
         float sin = (float)Math.sin(an);
         m.pushPose();
         m.translate(cos * r, -2.0F, sin * r);
         m.mulPose(Axis.XP.rotation(sin * 0.5F));
         m.mulPose(Axis.ZP.rotation(-cos * 0.5F));
         m.mulPose(Axis.YP.rotationDegrees(i * 77));
         ProKill.model(m, c, "ice_spike", SPIKES[i * 2 % 3], size, -1);
         m.popPose();
      }

      float a = flick(s);
      spot(m, c, look, 0.0F, 12.0F, 0.0F, 60.0F * a, argb(a * 0.7F, 9430783));
      bolt(c.getBuffer(RenderTypes.dragonRays()), m.last().pose(), 0.0F, 0.0F, s < 0.13F ? 12 : 15, a, 2.5F, 15.0F, 4, 16777215, FROST_GLOW, 9430783, 3778815);
      VertexConsumer snow = solid(c);
      float fade = clamp(1.5F - s);

      for (int i = 0; i < 26; i++) {
         float an = i * 2.4F;
         float d = outCubic(s / 0.9F) * (18.0F + rnd(i, 1) * 38.0F);
         cube(
            m,
            snow,
            (float)Math.cos(an) * d,
            14.0F + outCubic(s / 0.5F) * rnd(i, 2) * 44.0F - s * s * 14.0F,
            (float)Math.sin(an) * d,
            1.4F + rnd(i, 3) * 1.4F,
            argb(fade, 16777215),
            s * 2.0F + i
         );
      }
   }

   private static void sword(PoseStack m, MultiBufferSource c, float s, Quaternionf look, float yaw) {
      float high = s < 0.2F ? (1.0F - s / 0.2F) * 200.0F : 0.0F;
      float fade = clamp((1.35F - s) / 0.25F);
      float k = s - 0.2F;
      float shake = k > 0.0F ? (float)(Math.sin(k * 45.0F) * Math.exp(-k * 9.0F) * 0.07) : 0.0F;
      if (fade > 0.0F) {
         m.pushPose();
         m.translate(0.0F, high - 7.0F, 0.0F);
         m.mulPose(Axis.YP.rotationDegrees(yaw + 20.0F));
         m.mulPose(Axis.ZP.rotation(shake));
         ProKill.model(m, c, "giant_sword", "all", 1.0F, argb(fade, 16777215));
         m.popPose();
      }

      spot(m, c, look, 0.0F, 26.0F, 0.0F, 47.0F, argb(0.35F * fade, 5941503));
      VertexConsumer light = c.getBuffer(RenderTypes.dragonRays());
      Matrix4f p = m.last().pose();
      if (high > 0.0F) {
         bar(light, p, 0.0F, high + 60.0F, 0.0F, 0.0F, high + 180.0F, 0.0F, 3.5F, argb(0.35F, 8176895));
      }

      if (k > 0.0F) {
         float r = outCubic(k / 0.4F) * 52.0F;
         ring(light, p, 0.6F, r - 7.0F, r, argb(clamp(1.0F - k / 0.45F), 11066623));
         cracks(light, p, 8, 40.0F, argb(clamp(1.1F - k) * 0.9F, 8176895), 9, outCubic(k / 0.12F));
         spot(m, c, look, 0.0F, 4.0F, 0.0F, 65.0F, argb(clamp(1.0F - k / 0.18F), 12575999));
         debris(m, solid(c), k, 22, new int[]{6120560, 8752539, 11066623}, 64.0F, 2);
      }
   }

   private static void bolt(
      VertexConsumer light, Matrix4f m, float x, float z, int seed, float a, float w, float wild, int branches, int core, float[][] glow, int near, int far
   ) {
      bolt(light, m, x, z, seed, a, w, wild, branches, core, glow, near, far, null, null);
   }

   private static void bolt(
      VertexConsumer light,
      Matrix4f m,
      float x,
      float z,
      int seed,
      float a,
      float w,
      float wild,
      int branches,
      int core,
      float[][] glow,
      int near,
      int far,
      Pose entry,
      VertexConsumer solid
   ) {
      if (!(a <= 0.0F)) {
         int n = 13;
         float[][] line = new float[n + 1][];
         line[0] = new float[]{x, 0.0F, z};

         for (int i = 1; i <= n; i++) {
            float k = Math.min(1.0F, i / 4.0F) * wild * (1.0F + i * 0.13F);
            line[i] = new float[]{x + (rnd(seed, i) - 0.5F) * k, 230.0F * i / n, z + (rnd(seed, i + 50) - 0.5F) * k};
         }

         strip(light, m, line, w, a, core, glow, near, far, entry, solid);

         for (int b = 0; b < branches; b++) {
            float[] from = line[2 + (int)(rnd(seed, b + 90) * (n - 4))];
            float an = rnd(seed, b + 70) * (float) (Math.PI * 2);
            float[][] side = new float[4][];
            side[0] = from;

            for (int k = 1; k < 4; k++) {
               side[k] = new float[]{
                  from[0] + (float)Math.cos(an) * k * 9.0F + (rnd(seed, b * 9 + k) - 0.5F) * 6.0F,
                  from[1] - k * 9 - rnd(seed, b * 7 + k) * 5.0F,
                  from[2] + (float)Math.sin(an) * k * 9.0F
               };
            }

            strip(light, m, side, w * 0.5F, a, core, glow, near, far, entry, solid);
         }
      }
   }

   private static void strip(
      VertexConsumer light, Matrix4f m, float[][] line, float w, float a, int core, float[][] glow, int near, int far, Pose entry, VertexConsumer solid
   ) {
      for (int i = 1; i < line.length; i++) {
         float[] p = line[i - 1];
         float[] q = line[i];
         if (solid != null) {
            solidBar(entry, solid, p, q, w / 2.0F, argb(a * 0.97F, core));
         } else {
            for (int g = 0; g < glow.length; g++) {
               bar(light, m, p[0], p[1], p[2], q[0], q[1], q[2], w * glow[g][0] / 2.0F, argb(glow[g][1] * a, g == 0 ? near : far));
            }

            if (core != 0) {
               bar(light, m, p[0], p[1], p[2], q[0], q[1], q[2], w / 2.0F, argb(a, core));
            }
         }
      }
   }

   private static void cracks(VertexConsumer light, Matrix4f m, int n, float length, int color, int seed, float grow) {
      for (int i = 0; i < n; i++) {
         float an = (float)i / n * (float) (Math.PI * 2) + rnd(seed, i) * 0.5F;
         float step = length * (0.6F + rnd(seed, i + 20) * 0.5F) / 4.0F;
         float x = 0.0F;
         float z = 0.0F;

         for (int k = 0; k < 4 && grow * 4.0F >= k; k++) {
            an += (rnd(seed, i * 5 + k) - 0.5F) * 1.1F;
            float nx = x + (float)Math.cos(an) * step;
            float nz = z + (float)Math.sin(an) * step;
            bar(light, m, x, 0.8F, z, nx, 0.8F, nz, (2.2F - k * 0.45F) / 2.0F, color);
            x = nx;
            z = nz;
         }
      }
   }

   private static void debris(PoseStack m, VertexConsumer vc, float s, int n, int[] colors, float speed, int seed) {
      for (int i = 0; i < n; i++) {
         float an = rnd(seed, i) * (float) (Math.PI * 2);
         float v = speed * (0.4F + rnd(seed, i + 40) * 0.8F);
         float y = (70.0F + rnd(seed, i + 80) * 70.0F) * s - 170.0F * s * s;
         if (y > -1.0F) {
            cube(
               m,
               vc,
               (float)Math.cos(an) * v * s,
               y + 2.0F,
               (float)Math.sin(an) * v * s,
               (2.0F + rnd(seed, i + 9) * 2.0F) * clamp(1.5F - s * 1.3F),
               0xFF000000 | colors[i % colors.length],
               s * 6.0F + i
            );
         }
      }
   }

   private static void cube(PoseStack m, VertexConsumer vc, float x, float y, float z, float size, int color, float turn) {
      if (!(size < 0.05F) && color >>> 24 >= 4) {
         float h = size / 2.0F;
         m.pushPose();
         m.translate(x, y, z);
         m.mulPose(Axis.XP.rotation(turn));
         m.mulPose(Axis.YP.rotation(turn * 1.3F));
         Pose e = m.last();
         int side = shade(color, 0.9F);
         int dark = shade(color, 0.78F);
         face(e, vc, -h, h, -h, h, h, -h, h, h, h, -h, h, h, color);
         face(e, vc, -h, -h, h, h, -h, h, h, -h, -h, -h, -h, -h, dark);
         face(e, vc, -h, -h, -h, h, -h, -h, h, h, -h, -h, h, -h, side);
         face(e, vc, h, -h, h, -h, -h, h, -h, h, h, h, h, h, side);
         face(e, vc, -h, -h, h, -h, -h, -h, -h, h, -h, -h, h, h, dark);
         face(e, vc, h, -h, -h, h, -h, h, h, h, h, h, h, -h, dark);
         m.popPose();
      }
   }

   private static int shade(int color, float k) {
      return color & 0xFF000000 | Math.round((color >> 16 & 0xFF) * k) << 16 | Math.round((color >> 8 & 0xFF) * k) << 8 | Math.round((color & 0xFF) * k);
   }

   private static void face(
      Pose e, VertexConsumer vc, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int c
   ) {
      corner(e, vc, dx, dy, dz, c);
      corner(e, vc, cx, cy, cz, c);
      corner(e, vc, bx, by, bz, c);
      corner(e, vc, ax, ay, az, c);
   }

   private static void corner(Pose e, VertexConsumer vc, float x, float y, float z, int c) {
      vc.addVertex(e, x, y, z).setColor(c).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0.0F, 1.0F, 0.0F);
   }

   private static VertexConsumer solid(MultiBufferSource c) {
      return c.getBuffer(RenderTypes.entityTranslucentEmissive(ProModels.WHITE));
   }

   private static void spot(PoseStack m, MultiBufferSource c, Quaternionf look, float x, float y, float z, float half, int color) {
      if (half > 0.5F && color >>> 24 > 2) {
         ProKill.lightSpot(m, c, look, x, y, z, half, color);
      }
   }

   private static Vector3f[] corners(float ax, float ay, float az, float bx, float by, float bz, float h) {
      Vector3f d = new Vector3f(bx - ax, by - ay, bz - az).normalize();
      Vector3f u = (Math.abs(d.y) > 0.9F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F)).cross(d).normalize();
      Vector3f v = new Vector3f(d).cross(u);
      Vector3f[] out = new Vector3f[8];

      for (int i = 0; i < 4; i++) {
         float su = i != 0 && i != 3 ? h : -h;
         float sv = i < 2 ? -h : h;
         float ox = u.x * su + v.x * sv;
         float oy = u.y * su + v.y * sv;
         float oz = u.z * su + v.z * sv;
         out[i] = new Vector3f(ax + ox, ay + oy, az + oz);
         out[i + 4] = new Vector3f(bx + ox, by + oy, bz + oz);
      }

      return out;
   }

   private static void bar(VertexConsumer b, Matrix4f m, float ax, float ay, float az, float bx, float by, float bz, float h, int c) {
      if (c >>> 24 >= 3) {
         Vector3f[] p = corners(ax, ay, az, bx, by, bz, h);

         for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            tri(b, m, p[i], p[j], p[j + 4], c);
            tri(b, m, p[i], p[j + 4], p[i + 4], c);
         }
      }
   }

   private static void tri(VertexConsumer b, Matrix4f m, Vector3f p, Vector3f q, Vector3f r, int c) {
      b.addVertex(m, p.x, p.y, p.z).setColor(c);
      b.addVertex(m, q.x, q.y, q.z).setColor(c);
      b.addVertex(m, r.x, r.y, r.z).setColor(c);
   }

   private static void solidBar(Pose e, VertexConsumer vc, float[] from, float[] to, float h, int c) {
      Vector3f[] p = corners(from[0], from[1], from[2], to[0], to[1], to[2], h);

      for (int i = 0; i < 4; i++) {
         int j = (i + 1) % 4;

         for (Vector3f q : new Vector3f[]{p[i], p[j], p[j + 4], p[i + 4]}) {
            corner(e, vc, q.x, q.y, q.z, c);
         }
      }
   }

   private static void ring(VertexConsumer b, Matrix4f m, float y, float r0, float r1, int c) {
      if (c >>> 24 >= 3 && !(r1 <= 0.0F)) {
         r0 = Math.max(0.0F, r0);
         int seg = 40;

         for (int i = 0; i < seg; i++) {
            float a0 = (float) (Math.PI * 2) * i / seg;
            float a1 = (float) (Math.PI * 2) * (i + 1) / seg;
            float c0 = (float)Math.cos(a0);
            float s0 = (float)Math.sin(a0);
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            Vector3f p = new Vector3f(c0 * r0, y, s0 * r0);
            Vector3f q = new Vector3f(c1 * r0, y, s1 * r0);
            Vector3f r = new Vector3f(c1 * r1, y, s1 * r1);
            Vector3f s = new Vector3f(c0 * r1, y, s0 * r1);
            tri(b, m, p, q, r, c);
            tri(b, m, p, r, s, c);
            tri(b, m, r, q, p, c);
            tri(b, m, s, r, p, c);
         }
      }
   }

   private static float flick(float s) {
      return s < 0.09F ? 1.0F : (s < 0.13F ? 0.35F : (s < 0.3F ? 1.0F : clamp(1.0F - (s - 0.3F) / 0.22F)));
   }

   private static float rnd(int a, int b) {
      double v = Math.sin(a * 127.1 + b * 311.7) * 43758.5453;
      return (float)(v - Math.floor(v));
   }

   private static float clamp(float x) {
      return Math.max(0.0F, Math.min(1.0F, x));
   }

   private static float outCubic(float x) {
      float k = 1.0F - clamp(x);
      return 1.0F - k * k * k;
   }

   private static int argb(float alpha, int rgb) {
      return Math.round(clamp(alpha) * 255.0F) << 24 | rgb & 16777215;
   }
}
