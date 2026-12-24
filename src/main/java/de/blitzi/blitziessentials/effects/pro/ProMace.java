package de.blitzi.blitziessentials.effects.pro;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ProMace {
   public static final String[][] EFFECTS = new String[][]{
      {"ring", "Shockwave Ring"},
      {"crater", "Crater"},
      {"lightning", "Lightning Slam"},
      {"anime", "Anime Impact"},
      {"meteor", "Meteor Impact"},
      {"shatter", "Glass Shatter"},
      {"gravity", "Gravity Pulse"},
      {"damage", "Damage Number"}
   };
   private static final List<ProMace.Fx> FX = new ArrayList<>();
   private static final Random RANDOM = new Random();

   private ProMace() {
   }

   public static boolean valid(String effect) {
      for (String[] e : EFFECTS) {
         if (e[0].equals(effect)) {
            return true;
         }
      }

      return false;
   }

   static float smashBonus(double fall) {
      if (fall <= 3.0) {
         return (float)(4.0 * fall);
      } else {
         return fall <= 8.0 ? (float)(12.0 + 2.0 * (fall - 3.0)) : (float)(22.0 + (fall - 8.0));
      }
   }

   public static void play(String effect, Vec3 at, double fall, float height, int color) {
      if ("lightning".equals(effect)) {
         ProKill.play("lightning", at, null, false, color);
      }

      if (FX.size() > 16) {
         FX.remove(0);
      }

      FX.add(new ProMace.Fx(effect, at, fall, height, color & 16777215));
   }

   private static boolean registered;

   public static void register() {
      if (registered) return;
      registered = true;
      WorldRenderEvents.AFTER_ENTITIES.register( context -> {
         if (!FX.isEmpty()) {
            try {
               PoseStack matrices = context.matrices();
               MultiBufferSource consumers = context.consumers();
               Vec3 cam = context.worldState().cameraRenderState.pos;
               Quaternionf look = context.worldState().cameraRenderState.orientation;
               if (matrices != null && consumers != null && cam != null && look != null) {
                  render(matrices, consumers, cam, look);
               }
            } catch (Throwable var5) {
               ProModels.LOGGER.warn("Effekt-Fehler", var5);
               FX.clear();
            }
         }
      });
   }

   private static void render(PoseStack matrices, MultiBufferSource consumers, Vec3 cam, Quaternionf look) {
      long now = System.currentTimeMillis();
      FX.removeIf(fxx -> now - fxx.start > fxx.life());
      Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F).rotate(look);
      Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F).rotate(look);

      for (ProMace.Fx fx : FX) {
         float sec = (float)(now - fx.start) / 1000.0F;
         float t = (float)(now - fx.start) / (float)fx.life();
         matrices.pushPose();
         matrices.translate(fx.x - cam.x, fx.y - cam.y, fx.z - cam.z);
         String var12 = fx.type;
         switch (var12) {
            case "ring":
               ring(matrices, consumers, fx, t);
               break;
            case "crater":
               crater(matrices, consumers, fx, sec, t);
               break;
            case "lightning":
               lightning(matrices, consumers, fx, t);
               break;
            case "anime":
               anime(matrices, consumers, fx, t, right, up);
               break;
            case "meteor":
               meteor(matrices, consumers, fx, sec, right, up);
               break;
            case "shatter":
               shatter(matrices, consumers, fx, sec, t, right, up);
               break;
            case "gravity":
               gravity(matrices, consumers, fx, t);
               break;
            default:
               damage(matrices, consumers, fx, t, look);
         }

         matrices.popPose();
      }
   }

   private static void ring(PoseStack matrices, MultiBufferSource consumers, ProMace.Fx fx, float t) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f m = matrices.last().pose();
      float p = fx.power;

      for (int r = 0; r < 2; r++) {
         float k = clamp((t - r * 0.15F) / 0.75F);
         if (!(k <= 0.0F) && !(k >= 1.0F)) {
            float radius = 0.3F + (r == 0 ? 5.5F : 3.8F) * p * easeOut(k);
            float width = (0.2F + 0.6F * (1.0F - k)) * p;
            int bright = argb((float)Math.pow(1.0F - k, 1.3), r == 0 ? fx.color : lighten(fx.color, 0.55F));
            int none = argb(0.0F, fx.color);
            annulus(glow, m, 0.03F, Math.max(0.0F, radius - width), radius, none, bright);
            annulus(glow, m, 0.03F, radius, radius + width * 0.6F, bright, none);
            wall(glow, m, radius, 0.02F, 0.6F * p * (1.0F - k), bright, none);
         }
      }

      float grow = easeOut(clamp(t / 0.18F));
      float fade = 1.0F - clamp((t - 0.35F) / 0.65F);

      for (float[] c : fx.bits) {
         float len = c[1] * p * grow;
         float a = c[0];
         float px = 0.0F;
         float pz = 0.0F;
         int steps = 6;

         for (int i = 1; i <= steps; i++) {
            float f = (float)i / steps;
            float wig = (float)Math.sin(c[2] + i * 2.3) * 0.35F;
            float nx = (float)Math.cos(a + wig * 0.4F) * len * f;
            float nz = (float)Math.sin(a + wig * 0.4F) * len * f;
            float w = 0.06F * p * (1.0F - f * 0.7F);
            int col = argb(fade * (1.0F - f * 0.5F), lighten(fx.color, 0.3F));
            ribbonFlat(glow, m, px, pz, nx, nz, w, 0.035F, col);
            px = nx;
            pz = nz;
         }
      }
   }

   private static void crater(PoseStack matrices, MultiBufferSource consumers, ProMace.Fx fx, float sec, float t) {
      float gravity = 18.0F;
      float fade = sec > 1.3F ? 1.0F - (sec - 1.3F) / 0.6F : 1.0F;
      VertexConsumer solid = consumers.getBuffer(RenderTypes.debugQuads());
      Matrix4f m = matrices.last().pose();
      int[] shades = new int[]{7031342, 8026746, 5913634, 9211020, 4862496};

      for (float[] b : fx.bits) {
         float land = landTime(b[1], b[4] * fx.power, gravity);
         float ft = Math.min(sec, land);
         float px = b[0] + b[3] * ft * 0.55F * fx.power;
         float pz = b[2] + b[5] * ft * 0.55F * fx.power;
         float py = Math.max(0.0F, b[1] + b[4] * fx.power * ft - 0.5F * gravity * ft * ft);
         float size = b[6] * (0.7F + 0.5F * fx.power) * fade;
         if (!(size <= 0.01F)) {
            matrices.pushPose();
            matrices.translate(px, py + size / 2.0F, pz);
            matrices.mulPose(new Quaternionf().rotationXYZ(b[8] * ft * 0.017F, b[8] * ft * 0.012F, 0.0F));
            int col = 0xFF000000 | shades[(int)(b[7] * shades.length) % shades.length];
            box(solid, matrices.last().pose(), size / 2.0F, size / 2.0F, size / 2.0F, col);
            matrices.popPose();
         }
      }

      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      m = matrices.last().pose();
      float k = easeOut(clamp(t / 0.7F));
      float radius = (0.5F + 3.2F * k) * fx.power;
      float a = 0.35F * (1.0F - clamp(t));
      annulus(glow, m, 0.05F, radius * 0.4F, radius, argb(0.0F, 14207144), argb(a, 14207144));
      annulus(glow, m, 0.05F, radius, radius * 1.25F, argb(a, 14207144), argb(0.0F, 14207144));
      wall(glow, m, radius, 0.05F, 0.9F * fx.power * (1.0F - k * 0.5F), argb(a * 0.7F, 14207144), argb(0.0F, 14207144));
   }

   private static void lightning(PoseStack matrices, MultiBufferSource consumers, ProMace.Fx fx, float t) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f m = matrices.last().pose();
      float flash = (float)Math.pow(1.0F - clamp(t / 0.4F), 2.0);
      annulus(glow, m, 0.04F, 0.0F, 1.8F * fx.power, argb(flash * 0.9F, 14544639), argb(0.0F, 6990079));
      float k = easeOut(t);
      float radius = (0.5F + 4.0F * k) * fx.power;
      int c = argb(1.0F - t, 9095423);
      annulus(glow, m, 0.04F, radius - 0.15F, radius, argb(0.0F, 9095423), c);
      annulus(glow, m, 0.04F, radius, radius + 0.1F, c, argb(0.0F, 9095423));
   }

   private static void anime(PoseStack matrices, MultiBufferSource consumers, ProMace.Fx fx, float t, Vector3f right, Vector3f up) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f m = matrices.last().pose();
      float cy = fx.height * 0.55F;
      float flash = (float)Math.pow(1.0F - clamp(t / 0.35F), 1.5);
      if (flash > 0.0F) {
         float size = (1.2F + 1.6F * fx.power) * (0.6F + 0.4F * (1.0F - flash));

         for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 4.0;
            Vector3f d = new Vector3f(right).mul((float)Math.cos(a)).add(new Vector3f(up).mul((float)Math.sin(a)));
            Vector3f n = new Vector3f(right).mul((float)(-Math.sin(a))).add(new Vector3f(up).mul((float)Math.cos(a)));
            float w = i % 2 == 0 ? 0.12F : 0.06F;
            spike(glow, m, 0.0F, cy, 0.0F, d, n, size * (i % 2 == 0 ? 1.0F : 0.6F), w, argb(flash, 16777215));
         }

         disc(glow, m, 0.0F, cy, 0.0F, right, up, 0.9F * fx.power * flash + 0.2F, argb(flash * 0.8F, lighten(fx.color, 0.6F)), argb(0.0F, fx.color));
      }

      for (float[] l : fx.bits) {
         float k = clamp((t - l[3]) / 0.5F);
         if (!(k <= 0.0F) && !(k >= 1.0F)) {
            Vector3f d = new Vector3f(right).mul((float)Math.cos(l[0])).add(new Vector3f(up).mul((float)Math.sin(l[0])));
            Vector3f n = new Vector3f(right).mul((float)(-Math.sin(l[0]))).add(new Vector3f(up).mul((float)Math.cos(l[0])));
            float inner = (0.6F + 2.2F * easeOut(k)) * fx.power;
            float len = l[1] * fx.power * (1.0F - k * 0.5F);
            Vector3f a = new Vector3f(d).mul(inner);
            Vector3f b = new Vector3f(d).mul(inner + len);
            int c0 = argb(0.0F, 16777215);
            int c1 = argb((1.0F - k) * 0.95F, 16777215);
            float w = l[2];
            quad(
               glow,
               m,
               a.x + n.x * w * 0.2F,
               cy + a.y + n.y * w * 0.2F,
               a.z + n.z * w * 0.2F,
               c1,
               a.x - n.x * w * 0.2F,
               cy + a.y - n.y * w * 0.2F,
               a.z - n.z * w * 0.2F,
               c1,
               b.x - n.x * w,
               cy + b.y - n.y * w,
               b.z - n.z * w,
               c0,
               b.x + n.x * w,
               cy + b.y + n.y * w,
               b.z + n.z * w,
               c0
            );
         }
      }
   }

   private static void meteor(PoseStack matrices, MultiBufferSource consumers, ProMace.Fx fx, float sec, Vector3f right, Vector3f up) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f m = matrices.last().pose();
      float fallTime = 0.12F;
      if (sec < fallTime) {
         float k = sec / fallTime;
         float h = 9.0F * (1.0F - k);
         disc(glow, m, 0.0F, h + 0.3F, 0.0F, right, up, 0.7F, argb(1.0F, 16769184), argb(0.0F, 16738842));
         tube(glow, m, 0.25F, h + 0.3F, h + 5.0F, argb(0.8F, 16747050), argb(0.0F, 16726538));
      } else {
         float bt = (sec - fallTime) / 1.3F;
         float swell = easeOut(clamp(bt / 0.35F));
         float cool = 1.0F - clamp(bt / 0.6F);
         if (cool > 0.0F) {
            disc(
               glow, m, 0.0F, 0.8F, 0.0F, right, up, (0.6F + 2.4F * swell) * fx.power, argb(cool, blend(16777215, 16747050, 1.0F - cool)), argb(0.0F, 16726538)
            );
         }

         float ring = (0.4F + 4.5F * easeOut(clamp(bt / 0.8F))) * fx.power;
         float rf = 1.0F - clamp(bt / 0.8F);
         annulus(glow, m, 0.04F, ring * 0.8F, ring, argb(0.0F, 16738842), argb(rf, 16747050));
         annulus(glow, m, 0.04F, ring, ring * 1.08F, argb(rf, 16747050), argb(0.0F, 16738842));
         float es = sec - fallTime;

         for (float[] b : fx.bits) {
            float px = b[0] * b[3] * es * fx.power;
            float pz = b[2] * b[3] * es * fx.power;
            float py = 0.5F + b[1] * b[3] * es * fx.power - 6.0F * es * es;
            if (!(py < 0.0F)) {
               float life = 1.0F - clamp(es / 1.2F);
               disc(glow, m, px, py, pz, right, up, b[4], argb(life, 16756816), argb(0.0F, 16734736));
            }
         }
      }
   }

   private static void shatter(PoseStack matrices, MultiBufferSource consumers, ProMace.Fx fx, float sec, float t, Vector3f right, Vector3f up) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f m = matrices.last().pose();
      float cy = fx.height * 0.55F;
      float crack = 1.0F - clamp(t / 0.3F);
      if (crack > 0.0F) {
         for (int i = 0; i < 9; i++) {
            double a = i * Math.PI * 2.0 / 9.0 + 0.3;
            Vector3f d = new Vector3f(right).mul((float)Math.cos(a)).add(new Vector3f(up).mul((float)Math.sin(a)));
            Vector3f n = new Vector3f(right).mul((float)(-Math.sin(a))).add(new Vector3f(up).mul((float)Math.cos(a)));
            spike(glow, m, 0.0F, cy, 0.0F, d, n, (1.0F + 0.8F * (i % 3) / 2.0F) * fx.power, 0.025F, argb(crack, 15268095));
         }
      }

      for (float[] b : fx.bits) {
         float speed = b[3] * 0.6F * fx.power;
         float px = b[0] * speed * sec;
         float pz = b[2] * speed * sec;
         float py = cy + b[1] * speed * sec - 7.0F * sec * sec;
         if (py < 0.02F) {
            py = 0.02F;
         }

         float life = 1.0F - clamp((sec - 0.6F) / 0.9F);
         if (!(life <= 0.0F)) {
            float s = b[4] * 1.6F;
            double spin = Math.toRadians(b[5] * sec) + b[6];
            Vector3f d1 = new Vector3f(right).mul((float)Math.cos(spin) * s).add(new Vector3f(up).mul((float)Math.sin(spin) * s));
            Vector3f d2 = new Vector3f(right).mul((float)Math.cos(spin + 2.2) * s * 0.7F).add(new Vector3f(up).mul((float)Math.sin(spin + 2.2) * s * 0.7F));
            int edge = argb(life * 0.9F, 15792895);
            int fill = argb(life * 0.35F, 10149119);
            quad(glow, m, px, py, pz, edge, px + d1.x, py + d1.y, pz + d1.z, fill, px + d2.x, py + d2.y, pz + d2.z, fill, px + d2.x, py + d2.y, pz + d2.z, fill);
         }
      }
   }

   private static void gravity(PoseStack matrices, MultiBufferSource consumers, ProMace.Fx fx, float t) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f m = matrices.last().pose();
      int col = fx.color;
      float pull = 0.3F;
      if (!(t < pull)) {
         float k = (t - pull) / (1.0F - pull);
         float r = (0.3F + 6.0F * easeOut(k)) * fx.power;
         int bright = argb((float)Math.pow(1.0F - k, 1.2), lighten(col, 0.35F));
         annulus(glow, m, 0.05F, Math.max(0.0F, r - 0.5F * fx.power), r, argb(0.0F, col), bright);
         annulus(glow, m, 0.05F, r, r + 0.25F, bright, argb(0.0F, col));
         wall(glow, m, r, 0.05F, 1.6F * fx.power * (1.0F - k), bright, argb(0.0F, col));
         float flash = 1.0F - clamp(k / 0.25F);
         tube(glow, m, 0.4F * fx.power, 0.0F, 3.5F * fx.power, argb(flash, lighten(col, 0.6F)), argb(0.0F, col));
      } else {
         float k = t / pull;

         for (int i = 0; i < 3; i++) {
            float kk = clamp(k * 1.3F - i * 0.15F);
            float r = (4.2F - 3.9F * easeIn(kk)) * fx.power;
            float a = (float)Math.sin(Math.PI * kk) * 0.8F;
            annulus(glow, m, 0.05F + i * 0.02F, Math.max(0.0F, r - 0.12F), r, argb(0.0F, col), argb(a, lighten(col, 0.4F)));
            annulus(glow, m, 0.05F + i * 0.02F, r, r + 0.12F, argb(a, lighten(col, 0.4F)), argb(0.0F, col));
         }

         tube(glow, m, 0.15F + 0.2F * k, 0.0F, fx.height * k, argb(0.6F * k, col), argb(0.0F, col));
      }
   }

   private static void damage(PoseStack matrices, MultiBufferSource consumers, ProMace.Fx fx, float t, Quaternionf look) {
      Font font = Minecraft.getInstance().font;
      float ms = t * (float)fx.life();
      float pop = ms < 160.0F ? 1.8F - 0.8F * easeOut(ms / 160.0F) : 1.0F;
      float fade = t > 0.7F ? 1.0F - (t - 0.7F) / 0.3F : 1.0F;
      matrices.pushPose();
      matrices.translate(0.0F, fx.height + 0.6F + 0.8F * easeOut(t), 0.0F);
      matrices.mulPose(look);
      float s = 0.05F * pop * (0.85F + 0.25F * fx.power);
      matrices.scale(s, -s, s);
      int rgb = fx.damage < 12.0F ? 16770138 : (fx.damage < 22.0F ? 16751146 : 16726586);
      String value = fx.damage == Math.floor(fx.damage) ? String.valueOf((int)fx.damage) : String.format(Locale.ROOT, "%.1f", fx.damage);
      label(font, matrices, consumers, Component.literal("+" + value).withStyle(ChatFormatting.BOLD), 0.0F, rgb, fade);
      matrices.scale(0.5F, 0.5F, 0.5F);
      label(font, matrices, consumers, Component.literal("SMASH").withStyle(ChatFormatting.BOLD), 20.0F, 16777215, fade);
      matrices.popPose();
   }

   private static void label(Font font, PoseStack matrices, MultiBufferSource consumers, Component text, float y, int rgb, float fade) {
      int alpha = Math.max(5, Math.round(fade * 255.0F));
      float x = -font.width(text) / 2.0F;
      font.drawInBatch(
         text,
         x + 1.0F,
         y + 1.0F,
         Math.max(5, alpha / 2) << 24 | rgb >> 2 & 4144959,
         false,
         matrices.last().pose(),
         consumers,
         DisplayMode.SEE_THROUGH,
         0,
         15728880
      );
      matrices.pushPose();
      matrices.translate(0.0F, 0.0F, -0.02F);
      font.drawInBatch(text, x, y, alpha << 24 | rgb, false, matrices.last().pose(), consumers, DisplayMode.SEE_THROUGH, 0, 15728880);
      matrices.popPose();
   }

   private static void ribbonFlat(VertexConsumer b, Matrix4f m, float x0, float z0, float x1, float z1, float w, float y, int c) {
      float dx = x1 - x0;
      float dz = z1 - z0;
      float len = (float)Math.sqrt(dx * dx + dz * dz);
      if (!(len < 1.0E-4F)) {
         float nx = -dz / len * w;
         float nz = dx / len * w;
         quad(b, m, x0 + nx, y, z0 + nz, c, x0 - nx, y, z0 - nz, c, x1 - nx, y, z1 - nz, c, x1 + nx, y, z1 + nz, c);
      }
   }

   private static void spike(VertexConsumer b, Matrix4f m, float x, float y, float z, Vector3f d, Vector3f n, float len, float w, int c) {
      int none = c & 16777215;
      quad(
         b,
         m,
         x + n.x * w,
         y + n.y * w,
         z + n.z * w,
         c,
         x - n.x * w,
         y - n.y * w,
         z - n.z * w,
         c,
         x + d.x * len,
         y + d.y * len,
         z + d.z * len,
         none,
         x + d.x * len,
         y + d.y * len,
         z + d.z * len,
         none
      );
      quad(
         b,
         m,
         x + n.x * w,
         y + n.y * w,
         z + n.z * w,
         c,
         x - n.x * w,
         y - n.y * w,
         z - n.z * w,
         c,
         x - d.x * len * 0.15F,
         y - d.y * len * 0.15F,
         z - d.z * len * 0.15F,
         none,
         x - d.x * len * 0.15F,
         y - d.y * len * 0.15F,
         z - d.z * len * 0.15F,
         none
      );
   }

   private static void disc(VertexConsumer b, Matrix4f m, float x, float y, float z, Vector3f right, Vector3f up, float r, int center, int edge) {
      int seg = 20;

      for (int i = 0; i < seg; i++) {
         double a0 = (Math.PI * 2) * i / seg;
         double a1 = (Math.PI * 2) * (i + 1) / seg;
         float c0 = (float)Math.cos(a0) * r;
         float s0 = (float)Math.sin(a0) * r;
         float c1 = (float)Math.cos(a1) * r;
         float s1 = (float)Math.sin(a1) * r;
         quad(
            b,
            m,
            x,
            y,
            z,
            center,
            x,
            y,
            z,
            center,
            x + right.x * c1 + up.x * s1,
            y + right.y * c1 + up.y * s1,
            z + right.z * c1 + up.z * s1,
            edge,
            x + right.x * c0 + up.x * s0,
            y + right.y * c0 + up.y * s0,
            z + right.z * c0 + up.z * s0,
            edge
         );
      }
   }

   private static void annulus(VertexConsumer b, Matrix4f m, float y, float r1, float r2, int c1, int c2) {
      int seg = 48;

      for (int i = 0; i < seg; i++) {
         double a0 = (Math.PI * 2) * i / seg;
         double a1 = (Math.PI * 2) * (i + 1) / seg;
         float c0 = (float)Math.cos(a0);
         float s0 = (float)Math.sin(a0);
         float cc = (float)Math.cos(a1);
         float s1 = (float)Math.sin(a1);
         quad(b, m, c0 * r1, y, s0 * r1, c1, cc * r1, y, s1 * r1, c1, cc * r2, y, s1 * r2, c2, c0 * r2, y, s0 * r2, c2);
      }
   }

   private static void wall(VertexConsumer b, Matrix4f m, float r, float y1, float y2, int c1, int c2) {
      int seg = 48;

      for (int i = 0; i < seg; i++) {
         double a0 = (Math.PI * 2) * i / seg;
         double a1 = (Math.PI * 2) * (i + 1) / seg;
         float x0 = (float)Math.cos(a0) * r;
         float z0 = (float)Math.sin(a0) * r;
         float x1 = (float)Math.cos(a1) * r;
         float z1 = (float)Math.sin(a1) * r;
         quad(b, m, x0, y1, z0, c1, x1, y1, z1, c1, x1, y2, z1, c2, x0, y2, z0, c2);
      }
   }

   private static void tube(VertexConsumer b, Matrix4f m, float r, float y0, float y1, int bottom, int top) {
      int seg = 12;

      for (int i = 0; i < seg; i++) {
         double a0 = (Math.PI * 2) * i / seg;
         double a1 = (Math.PI * 2) * (i + 1) / seg;
         float x0 = (float)Math.cos(a0) * r;
         float z0 = (float)Math.sin(a0) * r;
         float x1 = (float)Math.cos(a1) * r;
         float z1 = (float)Math.sin(a1) * r;
         quad(b, m, x0, y0, z0, bottom, x1, y0, z1, bottom, x1, y1, z1, top, x0, y1, z0, top);
      }
   }

   private static void box(VertexConsumer b, Matrix4f m, float hx, float hy, float hz, int c) {
      int side = shade(c, 0.8F);
      int bottom = shade(c, 0.55F);
      quad(b, m, -hx, -hy, -hz, side, hx, -hy, -hz, side, hx, hy, -hz, side, -hx, hy, -hz, side);
      quad(b, m, -hx, -hy, hz, side, hx, -hy, hz, side, hx, hy, hz, side, -hx, hy, hz, side);
      quad(b, m, -hx, -hy, -hz, side, -hx, -hy, hz, side, -hx, hy, hz, side, -hx, hy, -hz, side);
      quad(b, m, hx, -hy, -hz, side, hx, -hy, hz, side, hx, hy, hz, side, hx, hy, -hz, side);
      quad(b, m, -hx, hy, -hz, c, hx, hy, -hz, c, hx, hy, hz, c, -hx, hy, hz, c);
      quad(b, m, -hx, -hy, -hz, bottom, hx, -hy, -hz, bottom, hx, -hy, hz, bottom, -hx, -hy, hz, bottom);
   }

   private static int shade(int argb, float k) {
      int r = Math.round((argb >> 16 & 0xFF) * k);
      int g = Math.round((argb >> 8 & 0xFF) * k);
      int b = Math.round((argb & 0xFF) * k);
      return argb & 0xFF000000 | r << 16 | g << 8 | b;
   }

   private static void quad(
      VertexConsumer b,
      Matrix4f m,
      float x1,
      float y1,
      float z1,
      int c1,
      float x2,
      float y2,
      float z2,
      int c2,
      float x3,
      float y3,
      float z3,
      int c3,
      float x4,
      float y4,
      float z4,
      int c4
   ) {
      b.addVertex(m, x1, y1, z1).setColor(c1);
      b.addVertex(m, x2, y2, z2).setColor(c2);
      b.addVertex(m, x3, y3, z3).setColor(c3);
      b.addVertex(m, x4, y4, z4).setColor(c4);
      b.addVertex(m, x4, y4, z4).setColor(c4);
      b.addVertex(m, x3, y3, z3).setColor(c3);
      b.addVertex(m, x2, y2, z2).setColor(c2);
      b.addVertex(m, x1, y1, z1).setColor(c1);
   }

   private static float landTime(float y0, float v, float g) {
      return (float)((v + Math.sqrt(v * v + 2.0F * g * y0)) / g);
   }

   private static int argb(float alpha, int rgb) {
      int a = Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F);
      return a << 24 | rgb & 16777215;
   }

   private static int lighten(int rgb, float k) {
      int r = rgb >> 16 & 0xFF;
      int g = rgb >> 8 & 0xFF;
      int b = rgb & 0xFF;
      r += Math.round((255 - r) * k);
      g += Math.round((255 - g) * k);
      b += Math.round((255 - b) * k);
      return r << 16 | g << 8 | b;
   }

   private static int blend(int a, int b, float k) {
      int r = Math.round((a >> 16 & 0xFF) + ((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * k);
      int g = Math.round((a >> 8 & 0xFF) + ((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * k);
      int bl = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * k);
      return r << 16 | g << 8 | bl;
   }

   private static float easeOut(float t) {
      float k = 1.0F - clamp(t);
      return 1.0F - k * k * k;
   }

   private static float easeIn(float t) {
      float k = clamp(t);
      return k * k;
   }

   private static float clamp(float t) {
      return Math.max(0.0F, Math.min(1.0F, t));
   }

   private static final class Fx {
      final String type;
      final double x;
      final double y;
      final double z;
      final long start = System.currentTimeMillis();
      final float power;
      final float damage;
      final float height;
      final int color;
      final float[][] bits;

      Fx(String type, Vec3 at, double fall, float height, int color) {
         this.type = type;
         this.x = at.x;
         this.y = at.y;
         this.z = at.z;
         this.power = (float)Math.max(0.4, Math.min(1.6, fall / 8.0));
         this.damage = ProMace.smashBonus(fall);
         this.height = height;
         this.color = color;
         this.bits = this.makeBits();
      }

      long life() {
         String var1 = this.type;

         return switch (var1) {
            case "ring" -> 1200L;
            case "crater" -> 1900L;
            case "lightning" -> 700L;
            case "anime" -> 650L;
            case "meteor" -> 1500L;
            case "shatter" -> 1500L;
            case "gravity" -> 1300L;
            default -> 1700L;
         };
      }

      float[][] makeBits() {
         int n = switch (this.type) {
            case "ring" -> 14;
            case "crater" -> 34;
            case "anime" -> 26;
            case "meteor" -> 40;
            case "shatter" -> 30;
            default -> 0;
         };
         float[][] out = new float[n][];

         for (int i = 0; i < n; i++) {
            double a = ProMace.RANDOM.nextDouble() * Math.PI * 2.0;
            String var6 = this.type;

            out[i] = switch (var6) {
               case "ring" -> new float[]{
                  (float)(i * Math.PI * 2.0 / n + ProMace.RANDOM.nextGaussian() * 0.15),
                  2.0F + ProMace.RANDOM.nextFloat() * 2.2F,
                  ProMace.RANDOM.nextFloat() * 100.0F
               };
               case "crater" -> {
                  double speed = 1.5 + ProMace.RANDOM.nextDouble() * 3.5;
                  yield new float[]{
                     (float)(Math.cos(a) * 0.5),
                     0.05F,
                     (float)(Math.sin(a) * 0.5),
                     (float)(Math.cos(a) * speed),
                     (float)(3.5 + ProMace.RANDOM.nextDouble() * 4.5),
                     (float)(Math.sin(a) * speed),
                     0.1F + ProMace.RANDOM.nextFloat() * 0.16F,
                     ProMace.RANDOM.nextFloat(),
                     (float)(ProMace.RANDOM.nextGaussian() * 600.0)
                  };
               }
               case "anime" -> new float[]{
                  (float)a, 1.2F + ProMace.RANDOM.nextFloat() * 1.6F, 0.02F + ProMace.RANDOM.nextFloat() * 0.05F, ProMace.RANDOM.nextFloat() * 0.25F
               };
               case "meteor", "shatter" -> {
                  Vector3f d = new Vector3f(
                        (float)ProMace.RANDOM.nextGaussian(),
                        Math.abs((float)ProMace.RANDOM.nextGaussian()) + 0.3F,
                        (float)ProMace.RANDOM.nextGaussian()
                     )
                     .normalize();
                  yield new float[]{
                     d.x,
                     d.y,
                     d.z,
                     3.0F + ProMace.RANDOM.nextFloat() * 4.0F,
                     0.05F + ProMace.RANDOM.nextFloat() * 0.12F,
                     (float)(ProMace.RANDOM.nextGaussian() * 720.0),
                     ProMace.RANDOM.nextFloat() * 6.28F
                  };
               }
               default -> new float[0];
            };
         }

         return out;
      }
   }
}
