package de.blitzi.blitziessentials.effects.pro;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public final class ProModels {
   static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("blitziessentials");
   /** Weiße Textur für einfarbige Effekt-Flächen. */
   public static final Identifier WHITE = Identifier.fromNamespaceAndPath("blitziessentials", "textures/fx/white.png");
   private static final Map<String, ProModels.Model> LOADED = new HashMap<>();
   private static final int RAYS = 14;
   private static final float[] RING = new float[]{0.0F, 0.3F, 0.62F, 1.0F};
   private static final float[] POWER = new float[]{1.0F, 0.5F, 0.15F, 0.0F};

   private ProModels() {
   }

   public static ProModels.Model get(String name) {
      if (LOADED.containsKey(name)) {
         return LOADED.get(name);
      } else {
         ProModels.Model model = null;

         try (InputStream raw = ProModels.class.getResourceAsStream("/assets/blitziessentials/fx_models/" + name + ".bvm")) {
            if (raw != null) {
               model = read(name, new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw))));
            }
         } catch (Exception var7) {
            ProModels.LOGGER.warn("[Cosmetics] model {} could not be loaded: {}", name, var7.toString());
         }

         LOADED.put(name, model);
         return model;
      }
   }

   private static ProModels.Model read(String name, DataInputStream in) throws IOException {
      float size = in.readInt();
      byte[] png = new byte[in.readInt()];
      in.readFully(png);
      Map<String, ProModels.Part> parts = new HashMap<>();
      int partCount = in.readInt();

      for (int p = 0; p < partCount; p++) {
         String part = in.readUTF();
         List<float[]> solid = new ArrayList<>();
         List<float[]> glow = new ArrayList<>();
         int quads = in.readInt();

         for (int i = 0; i < quads; i++) {
            boolean glows = in.readByte() != 0;
            float[] q = new float[19];

            for (int k = 0; k < 15; k++) {
               q[k] = in.readFloat();
            }

            q[15] = (in.readShort() + 0.02F) / size;
            q[16] = (in.readShort() + 0.02F) / size;
            q[17] = (in.readShort() - 0.02F) / size;
            q[18] = (in.readShort() - 0.02F) / size;
            (glows ? glow : solid).add(q);
         }

         float[][] spots = new float[in.readInt()][];

         for (int i = 0; i < spots.length; i++) {
            float x = in.readFloat();
            float y = in.readFloat();
            float z = in.readFloat();
            float s = in.readFloat();
            int rgb = in.readInt();
            spots[i] = new float[]{x, y, z, s, rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, in.readFloat()};
         }

         parts.put(part, new ProModels.Part(solid.toArray(new float[0][]), glow.toArray(new float[0][]), spots));
      }

      NativeImage image = NativeImage.read(png);
      Identifier id = Identifier.fromNamespaceAndPath("blitziessentials", "fx_model/" + name);
      Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, image));
      return new ProModels.Model(id, parts);
   }

   public static void quads(Pose e, VertexConsumer vc, float[][] quads, float scale, int color, int light) {
      for (float[] q : quads) {
         for (int i = 0; i < 4; i++) {
            vc.addVertex(e, q[i * 3] * scale, q[i * 3 + 1] * scale, q[i * 3 + 2] * scale)
               .setColor(color)
               .setUv(i != 0 && i != 3 ? q[17] : q[15], i < 2 ? q[16] : q[18])
               .setOverlay(OverlayTexture.NO_OVERLAY)
               .setLight(light)
               .setNormal(e, q[12], q[13], q[14]);
         }
      }
   }

   public static void glow(Pose e, VertexConsumer vc, float[][] quads, float scale, int color) {
      for (float[] q : quads) {
         for (int i = 0; i < 4; i++) {
            vc.addVertex(e, q[i * 3] * scale, q[i * 3 + 1] * scale, q[i * 3 + 2] * scale)
               .setColor(color)
               .setUv(i != 0 && i != 3 ? q[17] : q[15], i < 2 ? q[16] : q[18])
               .setOverlay(OverlayTexture.NO_OVERLAY)
               .setLight(15728880)
               .setNormal(0.0F, 1.0F, 0.0F);
         }
      }
   }

   public static void spot(Pose e, VertexConsumer vc, float half, int color) {
      int rgb = color & 16777215;
      int alpha = color >>> 24;

      for (int r = 0; r < 3; r++) {
         float in = RING[r] * half;
         float out = RING[r + 1] * half;
         int inner = (int)(alpha * POWER[r]) << 24 | rgb;
         int outer = (int)(alpha * POWER[r + 1]) << 24 | rgb;

         for (int i = 0; i < 14; i++) {
            double a0 = (Math.PI * 2) * i / 14.0;
            double a1 = (Math.PI * 2) * (i + 1) / 14.0;
            float c0 = (float)Math.cos(a0);
            float s0 = (float)Math.sin(a0);
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            vc.addVertex(e, c0 * in, s0 * in, 0.0F).setColor(inner);
            vc.addVertex(e, c0 * out, s0 * out, 0.0F).setColor(outer);
            vc.addVertex(e, c1 * out, s1 * out, 0.0F).setColor(outer);
            vc.addVertex(e, c0 * in, s0 * in, 0.0F).setColor(inner);
            vc.addVertex(e, c1 * out, s1 * out, 0.0F).setColor(outer);
            vc.addVertex(e, c1 * in, s1 * in, 0.0F).setColor(inner);
         }
      }
   }

   public static int spotColor(float[] spot, float strength) {
      return Math.round(Math.min(1.0F, spot[7] * strength) * 255.0F) << 24 | (int)spot[4] << 16 | (int)spot[5] << 8 | (int)spot[6];
   }

   public record Model(Identifier texture, Map<String, ProModels.Part> parts) {
      public ProModels.Part part(String name) {
         return this.parts.get(name);
      }
   }

   public record Part(float[][] solid, float[][] glow, float[][] spots) {
   }
}
