package de.blitzi.blitziessentials.effects.pro;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Game;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ProKill {
   public static final String[][] EFFECTS = new String[][]{
      {"lightning", "Lightning"},
      {"blacklightning", "Black Lightning"},
      {"thunderstorm", "Thunder Storm"},
      {"frostbolt", "Frost Bolt"},
      {"sworddrop", "Sword Drop"},
      {"shockwave", "Shockwave"},
      {"pillar", "Light Pillar"},
      {"popup", "Kill Popup"},
      {"soul", "Soul Rise"},
      {"ufo", "UFO"},
      {"blackhole", "Black Hole"},
      {"meteor", "Meteor"},
      {"grave", "Gravestone"},
      {"snap", "Snap"},
      {"rocket", "Rocket"},
      {"anvil", "Anvil"},
      {"tornado", "Tornado"},
      {"freeze", "Freeze"},
      {"dragon", "Dragon Bite"},
      {"reaper", "Grim Reaper"},
      {"blades", "Blade Rain"},
      {"katana", "Katana Slash"}
   };
   private static final Set<String> FIXED_COLORS = Set.of(
      "lightning", "blacklightning", "thunderstorm", "frostbolt", "sworddrop", "grave", "snap", "dragon", "reaper", "katana"
   );
   private static final long MY_KILL_MS = 5000L;
   private static final Map<Integer, Long> HITS = new HashMap<>();
   private static final Map<String, Long> HIT_NAMES = new HashMap<>();
   private static long lastAnchorUse;
   private static final long ANCHOR_KILL_MS = 3000L;
   public static final Set<Entity> SILENT = Collections.newSetFromMap(new WeakHashMap<>());
   private static int nextId = -1000000;
   private static int streak;
   private static final Map<Integer, Long> PLAYED = new HashMap<>();
   private static final Map<Integer, Integer> MAYBE_DEAD = new HashMap<>();
   private static final Map<Integer, Long> POPPED = new HashMap<>();
   private static final int WAIT_TICKS = 10;
   private static final Map<String, ArrayDeque<Vec3>> TRAIL = new HashMap<>();
   private static final int TRAIL_TICKS = 6;
   private static final Map<String, ProKill.Skin> SKINS = new HashMap<>();
   private static final Identifier KILL_SOUND = Identifier.fromNamespaceAndPath("bauloo_styles", "kill");
   private static final List<double[]> RUNNING = new ArrayList<>();
   private static final int WAVES = 10;
   private static final List<ProKill.Fx> FX = new ArrayList<>();
   private static final float[][] CUTS = new float[][]{{0.18F, 24.0F}, {0.3F, -38.0F}, {0.4F, 68.0F}, {0.49F, -8.0F}, {0.78F, -28.0F}};

   public static boolean hasColor(String effect) {
      return valid(effect) && !FIXED_COLORS.contains(effect);
   }

   private ProKill() {
   }

   public static boolean valid(String effect) {
      for (String[] e : EFFECTS) {
         if (e[0].equals(effect)) {
            return true;
         }
      }

      return false;
   }


   private static ProKill.Skin skinOf(Player player) {
      return player instanceof AbstractClientPlayer client ? skinOf(client.getSkin()) : null;
   }

   private static ProKill.Skin skinOf(PlayerSkin textures) {
      return textures != null && textures.body() != null ? new ProKill.Skin(textures.body().texturePath(), textures.model() == PlayerModelType.SLIM) : null;
   }


   private static boolean registered;

   /** Einmal beim Start: Zeichnen und Blitz-Funken. */
   public static void register() {
      if (registered) return;
      registered = true;
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         if (!RUNNING.isEmpty()) {
            if (client.level == null) {
               RUNNING.clear();
            } else {
               Iterator<double[]> it = RUNNING.iterator();
               while (it.hasNext()) {
                  double[] run = it.next();
                  int left = (int)run[3];
                  lightningWave(run[0], run[1], run[2], 10 - left);
                  if (left <= 1) it.remove(); else run[3] = left - 1;
               }
            }
         }
      });
      WorldRenderEvents.AFTER_ENTITIES.register(context -> {
         if (!FX.isEmpty()) {
            try {
               PoseStack matrices = context.matrices();
               MultiBufferSource consumers = context.consumers();
               Vec3 cam = context.worldState().cameraRenderState.pos;
               Quaternionf look = context.worldState().cameraRenderState.orientation;
               if (matrices != null && consumers != null && cam != null && look != null) render(matrices, consumers, cam, look);
            } catch (Throwable e) {
               ProModels.LOGGER.warn("Effekt-Fehler", e);
               FX.clear();
            }
         }
      });
   }

   public static void play(String effect, Vec3 at, Identifier skinTex, boolean slim, int color) {
      String name = ""; int kills = 0;
      Minecraft mc = Minecraft.getInstance();
      ClientLevel world = mc.level;
      if (world != null) {
         if ("lightning".equals(effect)) {
            LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(world, EntitySpawnReason.TRIGGERED);
            if (bolt != null) {
               bolt.setId(nextId--);
               bolt.snapTo(at.x, at.y, at.z);
               bolt.setVisualOnly(true);
               SILENT.add(bolt);
               world.addEntity(bolt);
            }

            lightningWave(at.x, at.y, at.z, 0);
            RUNNING.add(new double[]{at.x, at.y, at.z, 9.0});
         } else {
            if (FX.size() > 24) {
               FX.remove(0);
            }

            if (!"shatter".equals(effect)) {
               ProKill.Fx fx = new ProKill.Fx(effect, at, name, kills, color & 16777215);
               ProKill.Skin skin = skinTex != null ? new ProKill.Skin(skinTex, slim) : null;
               fx.skin = skin != null ? skin : skinOf(DefaultPlayerSkin.getDefaultSkin());
               if (mc.player != null) {
                  fx.yaw = (float)Math.toDegrees(Math.atan2(-(mc.player.getX() - at.x), -(mc.player.getZ() - at.z)));
               }

               fx.makeBits(world.getRandom());
               FX.add(fx);
            }
         }
      }
   }

   private static void spawn(ClientLevel world, ParticleOptions effect, double x, double y, double z, double vx, double vy, double vz) {
      world.addParticle(effect, true, true, x, y, z, vx, vy, vz);
   }

   private static void lightningWave(double x, double y, double z, int n) {
      ClientLevel world = Minecraft.getInstance().level;
      if (world != null) {
         RandomSource r = world.getRandom();
         boolean first = n == 0;

         for (int i = 0; i < (first ? 50 : 12); i++) {
            spawn(
               world,
               ParticleTypes.ELECTRIC_SPARK,
               x + r.nextGaussian() * 0.5,
               y + r.nextDouble() * 2.2,
               z + r.nextGaussian() * 0.5,
               r.nextGaussian() * 0.3,
               r.nextDouble() * 0.3,
               r.nextGaussian() * 0.3
            );
         }

         for (int i = 0; i < (first ? 24 : 4); i++) {
            spawn(
               world,
               ParticleTypes.END_ROD,
               x + r.nextGaussian() * 0.4,
               y + r.nextDouble() * 2.0,
               z + r.nextGaussian() * 0.4,
               r.nextGaussian() * 0.05,
               r.nextDouble() * 0.08,
               r.nextGaussian() * 0.05
            );
         }
      }
   }

   private static void render(PoseStack matrices, MultiBufferSource consumers, Vec3 cam, Quaternionf look) {
      long now = System.currentTimeMillis();
      FX.removeIf(fxx -> now - fxx.start > fxx.life());

      for (ProKill.Fx fx : FX) {
         float t = (float)(now - fx.start) / (float)fx.life();
         float ms = (float)(now - fx.start);
         matrices.pushPose();
         matrices.translate(fx.x - cam.x, fx.y - cam.y, fx.z - cam.z);
         String var10 = fx.type;
         switch (var10) {
            case "blacklightning":
            case "thunderstorm":
            case "frostbolt":
            case "sworddrop":
               ProSimple.draw(fx.type, matrices, consumers, ms / 1000.0F, look, fx.yaw);
               break;
            case "shockwave":
               shockwave(matrices, consumers, fx, ms);
               break;
            case "pillar":
               pillar(matrices, consumers, fx, t);
               break;
            case "popup":
               popup(matrices, consumers, fx, ms, look);
               break;
            case "shatter":
               shatter(matrices, consumers, fx, ms / 1000.0F);
               break;
            case "ufo":
               ufo(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            case "blackhole":
               blackHole(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            case "meteor":
               meteor(matrices, consumers, fx, ms / 1000.0F);
               break;
            case "grave":
               grave(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            case "snap":
               snap(matrices, consumers, fx, ms / 1000.0F);
               break;
            case "rocket":
               rocket(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            case "anvil":
               anvil(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            case "tornado":
               tornado(matrices, consumers, fx, ms / 1000.0F);
               break;
            case "freeze":
               freeze(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            case "dragon":
               dragon(matrices, consumers, fx, ms / 1000.0F);
               break;
            case "reaper":
               reaper(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            case "blades":
               blades(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            case "katana":
               katana(matrices, consumers, fx, ms / 1000.0F, look);
               break;
            default:
               soul(matrices, consumers, fx, t, look);
         }

         matrices.popPose();
      }
   }

   private static void shockwave(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float ms) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f m = matrices.last().pose();

      for (int ring = 0; ring < 2; ring++) {
         float t = (ms - ring * 180) / 900.0F;
         if (!(t <= 0.0F) && !(t >= 1.0F)) {
            float radius = 0.4F + (ring == 0 ? 5.0F : 3.6F) * easeOut(t);
            float fade = (float)Math.pow(1.0F - t, 1.4);
            float width = 0.18F + 0.5F * (1.0F - t);
            int bright = argb(fade, ring == 0 ? fx.color : lighten(fx.color, 0.5F));
            int none = argb(0.0F, fx.color);
            annulus(glow, m, 0.03F, radius - width, radius, none, bright);
            annulus(glow, m, 0.03F, radius, radius + width * 0.6F, bright, none);
            wall(glow, m, radius, 0.03F, 0.03F + 0.9F * (1.0F - t), bright, none);
         }
      }

      float flash = 1.0F - ms / 250.0F;
      if (flash > 0.0F) {
         annulus(glow, m, 0.04F, 0.0F, 1.6F, argb(flash, 16777215), argb(0.0F, fx.color));
      }
   }

   private static void pillar(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float t) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f m = matrices.last().pose();
      float grow = easeOut(Math.min(1.0F, t / 0.12F));
      float height = 2.0F + 40.0F * grow;
      float fade = t < 0.25F ? 1.0F : 1.0F - (t - 0.25F) / 0.75F;
      fade *= fade;
      float thin = 1.0F - 0.6F * t;
      matrices.pushPose();
      matrices.mulPose(Axis.YP.rotationDegrees(t * 240.0F));
      m = matrices.last().pose();
      tube(glow, m, 0.9F * thin, height, argb(fade * 0.25F, fx.color), argb(0.0F, fx.color));
      tube(glow, m, 0.45F * thin, height, argb(fade * 0.7F, fx.color), argb(0.0F, fx.color));
      tube(glow, m, 0.16F * thin, height, argb(fade, 16777215), argb(fade * 0.2F, 16777215));
      matrices.popPose();
      m = matrices.last().pose();
      annulus(glow, m, 0.03F, 0.0F, 1.8F * thin, argb(fade * 0.8F, fx.color), argb(0.0F, fx.color));
      if (t < 0.35F) {
         float k = t / 0.35F;
         float r = 0.5F + 2.5F * easeOut(k);
         annulus(glow, m, 0.05F + k * 0.3F, r - 0.15F, r + 0.15F, argb(1.0F - k, 16777215), argb(0.0F, fx.color));
      }
   }

   private static void popup(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float ms, Quaternionf look) {
      Font font = Minecraft.getInstance().font;
      float t = ms / (float)fx.life();
      float pop = ms < 180.0F ? 1.6F - 0.6F * easeOut(ms / 180.0F) : 1.0F;
      float fade = t > 0.75F ? 1.0F - (t - 0.75F) / 0.25F : Math.min(1.0F, ms / 120.0F);
      float rise = 2.3F + 0.9F * easeOut(t);
      matrices.pushPose();
      matrices.translate(0.0F, rise, 0.0F);
      matrices.mulPose(look);
      float s = 0.045F * pop;
      matrices.scale(s, -s, s);
      Component big = Component.literal(fx.streak > 0 ? "+1 KILL" : "KILL").withStyle(ChatFormatting.BOLD);
      label(font, matrices, consumers, big, 0.0F, fx.color, fade);
      matrices.scale(0.55F, 0.55F, 0.55F);
      label(font, matrices, consumers, Component.literal(fx.name), 20.0F, 16777215, fade);
      if (fx.streak >= 2) {
         Component row = Component.literal(fx.streak + "x STREAK").withStyle(ChatFormatting.BOLD);
         label(font, matrices, consumers, row, 32.0F, lighten(fx.color, 0.45F), fade);
      }

      matrices.popPose();
   }

   private static void label(Font font, PoseStack matrices, MultiBufferSource consumers, Component text, float y, int rgb, float fade) {
      int alpha = Math.max(5, Math.round(fade * 255.0F));
      float x = -font.width(text) / 2.0F;
      Matrix4f m = matrices.last().pose();
      font.drawInBatch(text, x + 1.0F, y + 1.0F, Math.max(5, alpha / 2) << 24 | darken(rgb), false, m, consumers, DisplayMode.SEE_THROUGH, 0, 15728880);
      matrices.pushPose();
      matrices.translate(0.0F, 0.0F, -0.02F);
      font.drawInBatch(text, x, y, alpha << 24 | rgb, false, matrices.last().pose(), consumers, DisplayMode.SEE_THROUGH, 0, 15728880);
      matrices.popPose();
   }

   private static void shatter(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec) {
      VertexConsumer solid = consumers.getBuffer(RenderTypes.debugQuads());
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      float gravity = 16.0F;
      float fade = sec > 1.9F ? 1.0F - (sec - 1.9F) / 0.7F : 1.0F;

      for (float[] b : fx.bits) {
         float land = landTime(b[1], b[4], gravity);
         float ft = Math.min(sec, land);
         float px = b[0] + b[3] * ft * 0.6F;
         float pz = b[2] + b[5] * ft * 0.6F;
         float py = Math.max(0.0F, b[1] + b[4] * ft - 0.5F * gravity * ft * ft);
         float size = b[6] * (sec > 1.9F ? fade : 1.0F);
         if (!(size <= 0.005F)) {
            int rgb = b[7] < 0.25F ? 16777215 : (b[7] < 0.6F ? fx.color : darken(fx.color));
            matrices.pushPose();
            matrices.translate(px, py + size / 2.0F, pz);
            matrices.mulPose(Axis.YP.rotationDegrees(b[8] * ft));
            matrices.mulPose(Axis.XP.rotationDegrees(b[8] * 0.7F * ft));
            Matrix4f m = matrices.last().pose();
            cube(solid, m, size / 2.0F, argb(fade, rgb));
            if (sec < land) {
               cube(glow, m, size * 0.9F, argb(0.25F * fade, fx.color));
            }

            matrices.popPose();
         }
      }

      if (sec < 0.3F) {
         Matrix4f m = matrices.last().pose();
         float k = sec / 0.3F;
         annulus(glow, m, 0.03F, 0.0F, 1.2F + k * 1.5F, argb(1.0F - k, 16777215), argb(0.0F, fx.color));
      }
   }

   private static void soul(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float t, Quaternionf look) {
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      float rise = 3.2F * easeIn(t);
      float fade = t < 0.1F ? t / 0.1F : 1.0F - (t - 0.1F) / 0.9F;
      float sway = (float)Math.sin(t * Math.PI * 3.0) * 6.0F;
      Vector3f forward = new Vector3f(0.0F, 0.0F, -1.0F).rotate(look);
      float yaw = (float)Math.toDegrees(Math.atan2(forward.x, forward.z));
      matrices.pushPose();
      matrices.translate(0.0F, rise, 0.0F);
      matrices.mulPose(Axis.YP.rotationDegrees(yaw + 180.0F + sway));
      float px = 0.05875F;
      int body = argb(0.55F * fade, fx.color);
      int shell = argb(0.18F * fade, lighten(fx.color, 0.4F));
      float arms = 20.0F + 110.0F * easeOut(Math.min(1.0F, t * 2.0F));
      part(matrices, glow, 0.0F, 28.0F, 0.0F, 4.0F, 4.0F, 4.0F, px, body, shell);
      part(matrices, glow, 0.0F, 18.0F, 0.0F, 4.0F, 6.0F, 2.0F, px, body, shell);
      part(matrices, glow, -2.0F, 6.0F, 0.0F, 2.0F, 6.0F, 2.0F, px, body, shell);
      part(matrices, glow, 2.0F, 6.0F, 0.0F, 2.0F, 6.0F, 2.0F, px, body, shell);

      for (int side = -1; side <= 1; side += 2) {
         matrices.pushPose();
         matrices.translate(side * 6 * px, 23.0F * px, 0.0F);
         matrices.mulPose(Axis.ZP.rotationDegrees(side * arms));
         part(matrices, glow, 0.0F, -5.0F, 0.0F, 2.0F, 6.0F, 2.0F, px, body, shell);
         matrices.popPose();
      }

      matrices.popPose();
      Matrix4f m = matrices.last().pose();
      annulus(glow, m, 0.03F, 0.0F, 1.3F, argb(0.6F * (1.0F - t), fx.color), argb(0.0F, fx.color));
   }

   private static void part(PoseStack matrices, VertexConsumer glow, float cx, float cy, float cz, float hx, float hy, float hz, float px, int body, int shell) {
      matrices.pushPose();
      matrices.translate(cx * px, cy * px, cz * px);
      Matrix4f m = matrices.last().pose();
      box(glow, m, hx * px, hy * px, hz * px, body);
      box(glow, m, (hx + 0.6F) * px, (hy + 0.6F) * px, (hz + 0.6F) * px, shell);
      matrices.popPose();
   }

   private static void ufo(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float hover = 5.5F;
      float ux;
      float uy;
      float tilt;
      if (sec < 0.12F) {
         float k = easeOut(sec / 0.12F);
         ux = 0.0F;
         uy = hover + 2.5F * (1.0F - k);
         tilt = 0.0F;
      } else if (sec < 2.3F) {
         ux = 0.0F;
         uy = hover + (float)Math.sin(sec * 4.0F) * 0.12F;
         tilt = (float)Math.sin(sec * 3.0F) * 4.0F;
      } else {
         float k = easeIn((sec - 2.3F) / 0.6F);
         ux = 16.0F * k;
         uy = hover + 24.0F * k;
         tilt = 30.0F * k;
      }

      float beam = Math.min(clamp((sec - 0.04F) / 0.08F), clamp((2.3F - sec) / 0.2F));
      float lift = clamp((sec - 0.05F) / 1.8F);
      if (lift < 1.0F) {
         float k = lift * lift * (3.0F - 2.0F * lift);
         float s = 1.0F - 0.65F * k;
         matrices.pushPose();
         matrices.translate(0.0F, (uy - 0.4F - 1.9F * s) * k, 0.0F);
         matrices.mulPose(Axis.YP.rotationDegrees(faceYaw(look) + sec * 200.0F));
         matrices.mulPose(Axis.XP.rotationDegrees((float)Math.sin(sec * 5.0F) * 8.0F));
         matrices.scale(s, s, s);
         figure(matrices, consumers, fx.skin, 25.0F + 130.0F * easeOut(clamp(sec / 0.4F)));
         matrices.popPose();
      }

      matrices.pushPose();
      matrices.translate(ux, uy, 0.0F);
      matrices.mulPose(Axis.ZP.rotationDegrees(tilt));
      matrices.mulPose(Axis.YP.rotationDegrees(sec * 140.0F));
      VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));
      Pose e = matrices.last();
      frustum(e, vc, -0.34F, 1.1F, -0.12F, 1.75F, 24, -11906468, 0, -12959672);
      frustum(e, vc, -0.12F, 1.75F, 0.06F, 2.4F, 24, -7497820, 0, 0);
      frustum(e, vc, 0.06F, 2.4F, 0.2F, 2.2F, 24, -5655874, 0, 0);
      frustum(e, vc, 0.2F, 2.2F, 0.4F, 1.15F, 24, -3945515, -4932410, 0);
      ebox(e, vc, -0.17F, 0.4F, -0.15F, 0.17F, 0.72F, 0.15F, -8660885);
      ebox(e, vc, -0.13F, 0.53F, -0.165F, -0.03F, 0.61F, -0.14F, -15724528);
      ebox(e, vc, 0.03F, 0.53F, -0.165F, 0.13F, 0.61F, -0.14F, -15724528);
      vc = consumers.getBuffer(RenderTypes.entityTranslucentEmissive(ProModels.WHITE));
      e = matrices.last();
      int chase = (int)(sec * 12.0F);

      for (int i = 0; i < 16; i++) {
         double a = (Math.PI * 2) * i / 16.0;
         float lx = (float)Math.cos(a) * 2.42F;
         float lz = (float)Math.sin(a) * 2.42F;
         int col = (i + chase) % 4 == 0 ? 0xFF000000 | lighten(fx.color, 0.25F) : -788533072;
         ebox(e, vc, lx - 0.08F, 0.02F, lz - 0.08F, lx + 0.08F, 0.14F, lz + 0.08F, col);
      }

      frustum(e, vc, -0.36F, 0.85F, -0.35F, 0.85F, 24, 0, 0, argb(0.4F + 0.6F * beam, lighten(fx.color, 0.4F)));
      int glass = -1935677185;
      frustum(e, vc, 0.4F, 1.0F, 0.62F, 0.95F, 24, glass, 0, 0);
      frustum(e, vc, 0.62F, 0.95F, 0.82F, 0.75F, 24, glass, 0, 0);
      frustum(e, vc, 0.82F, 0.75F, 0.95F, 0.45F, 24, glass, glass, 0);
      matrices.popPose();
      if (beam > 0.0F) {
         float flick = beam * (0.85F + 0.15F * (float)Math.sin(sec * 37.0F));
         float top = uy - 0.35F;
         matrices.pushPose();
         matrices.translate(ux, 0.0F, 0.0F);
         Matrix4f m = matrices.last().pose();
         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
         cone(glow, m, 1.7F, 0.75F, top, argb(0.35F * flick, fx.color), argb(0.12F * flick, fx.color));
         cone(glow, m, 0.9F, 0.4F, top, argb(0.5F * flick, lighten(fx.color, 0.5F)), argb(0.2F * flick, 16777215));

         for (int i = 0; i < 4; i++) {
            float f = (sec * 0.9F + i / 4.0F) % 1.0F;
            float r = 1.7F - 0.95F * f;
            annulus(glow, m, f * top, r - 0.1F, r + 0.06F, argb(0.9F * flick * (1.0F - f), 16777215), argb(0.0F, fx.color));
         }

         annulus(glow, m, 0.03F, 0.0F, 2.2F, argb(0.7F * flick, fx.color), argb(0.0F, fx.color));
         matrices.popPose();
      }
   }

   private static void blackHole(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float cy = 2.4F;
      float size = sec < 0.08F ? 0.8F * easeOut(sec / 0.08F) : (sec < 2.1F ? 0.8F : 0.8F * (1.0F - easeIn((sec - 2.1F) / 0.3F)));
      float pull = clamp(sec / 1.9F);
      if (pull < 1.0F) {
         float k = easeIn(pull);
         float s = 1.0F - k;
         matrices.pushPose();
         matrices.translate(0.0F, 0.94F + (cy - 0.94F) * k, 0.0F);
         matrices.mulPose(Axis.YP.rotationDegrees(faceYaw(look) + sec * sec * 260.0F));
         matrices.mulPose(Axis.XP.rotationDegrees(k * 70.0F));
         matrices.scale(s * (1.0F - 0.5F * k), s * (1.0F + 2.2F * k), s * (1.0F - 0.5F * k));
         matrices.translate(0.0F, -0.94F, 0.0F);
         figure(matrices, consumers, fx.skin, 20.0F + 140.0F * k);
         matrices.popPose();
      }

      matrices.pushPose();
      matrices.translate(0.0F, cy, 0.0F);
      if (size > 0.01F) {
         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));
         sphere(matrices.last(), vc, size, -16777216);
         matrices.pushPose();
         matrices.mulPose(Axis.XP.rotationDegrees(18.0F));
         matrices.mulPose(Axis.YP.rotationDegrees(-sec * 260.0F));
         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
         swirl(glow, matrices.last().pose(), size * 1.25F, size * 3.4F, fx.color);
         matrices.popPose();
         matrices.pushPose();
         matrices.mulPose(look);
         matrices.mulPose(Axis.XP.rotationDegrees(90.0F));
         Matrix4f m = matrices.last().pose();
         annulus(glow, m, 0.0F, size * 0.98F, size * 1.12F, argb(0.9F, lighten(fx.color, 0.6F)), argb(0.6F, fx.color));
         annulus(glow, m, 0.0F, size * 1.12F, size * 1.9F, argb(0.6F, fx.color), argb(0.0F, fx.color));
         matrices.popPose();
         if (sec < 2.2F) {
            for (float[] b : fx.bits) {
               float p = (sec * b[3] + b[4]) % 1.0F;
               float r = b[0] * (1.0F - p) * (1.0F - p) + size;
               float a = b[1] + p * 7.0F;
               float fade = Math.min(1.0F, p * 5.0F) * Math.min(1.0F, sec * 5.0F) * Math.min(1.0F, (2.2F - sec) * 3.0F);
               matrices.pushPose();
               matrices.translate(Math.cos(a) * r, b[2] * (1.0F - p), Math.sin(a) * r);
               cube(glow, matrices.last().pose(), b[5] * (1.0F - 0.5F * p), argb(fade * 0.8F, lighten(fx.color, 0.2F + 0.6F * p)));
               matrices.popPose();
            }
         }
      }

      if (sec > 2.35F) {
         float k = clamp((sec - 2.35F) / 0.4F);
         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
         float r = 0.3F + 3.2F * easeOut(k);
         matrices.pushPose();
         matrices.mulPose(look);
         matrices.mulPose(Axis.XP.rotationDegrees(90.0F));
         Matrix4f m = matrices.last().pose();
         annulus(glow, m, 0.0F, r - 0.35F, r, argb(0.0F, fx.color), argb(1.0F - k, lighten(fx.color, 0.6F)));
         annulus(glow, m, 0.0F, 0.0F, 0.2F + 1.5F * (1.0F - k), argb(1.0F - k, 16777215), argb(0.0F, fx.color));
         matrices.popPose();
      }

      matrices.popPose();
   }

   private static void meteor(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec) {
      float fall = 0.13F;
      float sx = 5.0F;
      float sy = 13.0F;
      float sz = -4.0F;
      if (!(sec < fall)) {
         float t = sec - fall;
         shockwave(matrices, consumers, fx, t * 1000.0F);
         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
         float heat = 1.0F - clamp(t / 1.9F);
         annulus(glow, matrices.last().pose(), 0.04F, 0.0F, 1.7F, argb(0.8F * heat, 16747050), argb(0.0F, 16723984));
         if (t < 0.2F) {
            float k = t / 0.2F;
            matrices.pushPose();
            matrices.translate(0.0F, 0.6F, 0.0F);
            cube(glow, matrices.last().pose(), 0.4F + 0.5F * easeOut(k), argb(0.6F * (1.0F - k) * (1.0F - k), 16760912));
            matrices.popPose();
         }

         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));

         for (float[] b : fx.bits) {
            float size = b[6] * (t > 1.4F ? Math.max(0.0F, 1.0F - (t - 1.4F) / 0.6F) : 1.0F);
            if (size > 0.01F) {
               int col = b[7] < 0.3F ? -1546722 : (b[7] < 0.65F ? -12965342 : -10858424);
               flyingBox(matrices, vc, b, t, 18.0F, size, col);
            }
         }
      } else {
         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());

         for (int i = 12; i >= 1; i--) {
            float k = Math.max(0.0F, sec - i * 0.006F) / fall;
            float f = i / 12.0F;
            matrices.pushPose();
            matrices.translate(sx * (1.0F - k), 0.5F + sy * (1.0F - k), sz * (1.0F - k));
            cube(glow, matrices.last().pose(), 0.55F * (1.0F - f * 0.7F), argb(0.75F * (1.0F - f), blend(16769136, 16723984, f)));
            matrices.popPose();
         }

         float k = sec / fall;
         matrices.pushPose();
         matrices.translate(sx * (1.0F - k), 0.5F + sy * (1.0F - k), sz * (1.0F - k));
         matrices.mulPose(Axis.XP.rotationDegrees(sec * 500.0F));
         matrices.mulPose(Axis.ZP.rotationDegrees(sec * 340.0F));
         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));
         Pose e = matrices.last();
         ebox(e, vc, -0.45F, -0.45F, -0.45F, 0.45F, 0.45F, 0.45F, -13754856);
         ebox(e, vc, -0.3F, 0.4F, -0.35F, 0.25F, 0.55F, 0.2F, -12834272);
         ebox(e, vc, -0.55F, -0.2F, -0.1F, -0.4F, 0.25F, 0.3F, -14411758);
         ebox(e, vc, 0.1F, -0.55F, -0.3F, 0.4F, -0.4F, 0.1F, -1546722);
         glow = consumers.getBuffer(RenderTypes.lightning());
         cube(glow, matrices.last().pose(), 0.62F, argb(0.55F, 16742944));
         matrices.popPose();
      }
   }

   private static void grave(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float rise = sec < 0.15F ? easeOut(sec / 0.15F) : (sec > 3.3F ? 1.0F - easeIn((sec - 3.3F) / 0.6F) : 1.0F);
      float shake = sec < 0.25F ? (float)Math.sin(sec * 90.0F) * 0.04F * (1.0F - sec / 0.25F) : 0.0F;
      if (sec > 0.1F && sec < 2.5F) {
         soul(matrices, consumers, fx, (sec - 0.1F) / 2.4F, look);
      }

      if (sec < 1.6F) {
         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));

         for (float[] b : fx.bits) {
            float size = b[6] * (sec > 1.0F ? Math.max(0.0F, 1.0F - (sec - 1.0F) / 0.6F) : 1.0F);
            if (size > 0.01F) {
               int col = b[7] < 0.2F ? -10581446 : (b[7] < 0.6F ? -9745874 : -11651808);
               flyingBox(matrices, vc, b, sec, 16.0F, size, col);
            }
         }
      }

      matrices.pushPose();
      matrices.translate(shake, -1.35F * (1.0F - rise), 0.0F);
      matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw));
      VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));
      Pose e = matrices.last();
      int stone = -6513504;
      ebox(e, vc, -0.55F, 0.0F, -0.32F, 0.55F, 0.16F, 0.32F, -9539984);
      ebox(e, vc, -0.4F, 0.16F, -0.11F, 0.4F, 1.12F, 0.11F, stone);
      ebox(e, vc, -0.33F, 1.12F, -0.11F, 0.33F, 1.22F, 0.11F, stone);
      ebox(e, vc, -0.2F, 1.22F, -0.11F, 0.2F, 1.28F, 0.11F, stone);
      ebox(e, vc, -0.41F, 0.16F, -0.125F, -0.16F, 0.3F, 0.0F, -10716618);
      ebox(e, vc, 0.18F, 0.16F, -0.125F, 0.41F, 0.22F, 0.0F, -11572434);
      ebox(e, vc, -0.21F, 1.24F, -0.08F, 0.02F, 1.3F, 0.08F, -10716618);
      Font font = Minecraft.getInstance().font;
      matrices.pushPose();
      matrices.translate(0.0F, 0.9F, -0.113F);
      float s = 0.014F;
      matrices.scale(-s, -s, -s);
      engrave(font, matrices, consumers, Component.literal("R.I.P").withStyle(ChatFormatting.BOLD), 3158068);
      matrices.translate(0.0F, 14.0F, 0.0F);
      Component name = Component.literal(fx.name);
      float fit = Math.min(0.62F, 48.0F / Math.max(1, font.width(name)));
      matrices.scale(fit, fit, fit);
      engrave(font, matrices, consumers, name, 2763310);
      matrices.popPose();
      matrices.popPose();
   }

   private static void flyingBox(PoseStack matrices, VertexConsumer vc, float[] b, float sec, float gravity, float size, int col) {
      float land = landTime(b[1], b[4], gravity);
      float ft = Math.min(sec, land);
      float px = b[0] + b[3] * ft * 0.6F;
      float pz = b[2] + b[5] * ft * 0.6F;
      float py = Math.max(0.0F, b[1] + b[4] * ft - 0.5F * gravity * ft * ft);
      matrices.pushPose();
      matrices.translate(px, py + size / 2.0F, pz);
      matrices.mulPose(Axis.YP.rotationDegrees(b[8] * ft));
      matrices.mulPose(Axis.XP.rotationDegrees(b[8] * 0.7F * ft));
      float h = size / 2.0F;
      ebox(matrices.last(), vc, -h, -h, -h, h, h, h, col);
      matrices.popPose();
   }

   private static void engrave(Font font, PoseStack matrices, MultiBufferSource consumers, Component text, int rgb) {
      font.drawInBatch(
         text, -font.width(text) / 2.0F, 0.0F, 0xFF000000 | rgb, false, matrices.last().pose(), consumers, DisplayMode.POLYGON_OFFSET, 0, 15728880
      );
   }

   private static float faceYaw(Quaternionf look) {
      Vector3f forward = new Vector3f(0.0F, 0.0F, -1.0F).rotate(look);
      return (float)Math.toDegrees(Math.atan2(forward.x, forward.z));
   }

   private static void snap(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec) {
      if (fx.skin != null && fx.bits != null) {
         float p = 0.05875F;
         matrices.pushPose();
         matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw));
         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityTranslucent(fx.skin.texture()));
         float body = 1.0F - clamp((sec - 0.05F) / 0.5F);
         if (body > 0.01F) {
            figureParts(matrices, vc, fx.skin, 6.0F, argb(body, 16777215));
         }

         Pose e = matrices.last();

         for (float[] b : fx.bits) {
            float age = sec - b[5];
            float x = b[0] * p;
            float y = b[1] * p;
            float z = b[2] * p;
            float half = p * 0.5F;
            float alpha = 1.0F - body;
            if (age > 0.0F) {
               float swirl = (float)Math.sin(age * 6.0F + b[9]) * 0.15F;
               x += b[6] * age + swirl;
               y += b[7] * age + 0.4F * age * age;
               z += b[8] * age + swirl * 0.5F;
               alpha *= 1.0F - clamp(age / 1.3F);
               half *= 1.0F - 0.6F * clamp(age / 1.3F);
            }

            if (alpha > 0.02F) {
               pixelBox(e, vc, x, y, z, half, b[3], b[4], argb(alpha, 16777215));
            }
         }

         matrices.popPose();
      }
   }

   private static void rocket(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float up = 1.1F;
      float top = 10.0F;
      if (sec < up) {
         float ry = top * easeIn(sec / up);
         matrices.pushPose();
         matrices.translate(0.0F, ry, 0.0F);
         matrices.mulPose(Axis.ZP.rotationDegrees((float)Math.sin(sec * 30.0F) * 3.0F * (sec / up)));
         matrices.pushPose();
         matrices.translate(0.0F, 0.95F, 0.0F);
         matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw + sec * 120.0F));
         figure(matrices, consumers, fx.skin, 150.0F);
         matrices.popPose();
         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));
         frustum(matrices.last(), vc, 0.0F, 0.24F, 0.95F, 0.24F, 12, -3657684, -1515312, -12961222);
         frustum(matrices.last(), vc, 0.4F, 0.25F, 0.55F, 0.25F, 12, -856346, 0, 0);

         for (int i = 0; i < 4; i++) {
            matrices.pushPose();
            matrices.mulPose(Axis.YP.rotationDegrees(i * 90 + 45));
            ebox(matrices.last(), vc, 0.2F, 0.0F, -0.03F, 0.45F, 0.35F, 0.03F, -7725542);
            matrices.popPose();
         }

         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());

         for (int i = 0; i < 6; i++) {
            float flick = 0.8F + 0.4F * (float)Math.abs(Math.sin(sec * 47.0F + i * 1.7));
            matrices.pushPose();
            matrices.translate(0.0F, -0.12F - i * 0.2F, 0.0F);
            cube(glow, matrices.last().pose(), (0.2F - i * 0.025F) * flick, argb(0.9F * (1.0F - i / 6.0F), blend(16773280, 16728080, i / 5.0F)));
            matrices.popPose();
         }

         matrices.popPose();
         VertexConsumer smoke = consumers.getBuffer(RenderTypes.entityTranslucentEmissive(ProModels.WHITE));

         for (int i = 1; i <= 14; i++) {
            float tau = sec - i * 0.06F;
            if (tau < 0.0F) {
               break;
            }

            float py = top * easeIn(tau / up) - 0.4F;
            float h = 0.18F + i * 0.05F;
            ebox(matrices.last(), smoke, -h, py - h, -h, h, py + h, h, argb(0.45F * (1.0F - i / 15.0F), 13158600));
         }

         if (sec < 0.5F) {
            float k = sec / 0.5F;
            float r = 0.4F + 2.2F * easeOut(k);
            glow = consumers.getBuffer(RenderTypes.lightning());
            annulus(glow, matrices.last().pose(), 0.04F, r - 0.4F, r, argb(0.0F, 16777215), argb(0.6F * (1.0F - k), 16767136));
         }
      } else {
         float t = sec - up;
         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
         matrices.pushPose();
         matrices.translate(0.0F, top + 1.4F, 0.0F);
         if (t < 0.2F) {
            matrices.pushPose();
            matrices.mulPose(look);
            matrices.mulPose(Axis.XP.rotationDegrees(90.0F));
            float k = t / 0.2F;
            annulus(glow, matrices.last().pose(), 0.0F, 0.0F, 0.5F + 2.0F * k, argb(1.0F - k, 16777215), argb(0.0F, fx.color));
            matrices.popPose();
         }

         float fade = 1.0F - clamp(t / 1.3F);

         for (float[] b : fx.bits) {
            int col = b[4] < 0.45F ? fx.color : (b[4] < 0.75F ? lighten(fx.color, 0.6F) : 16770720);

            for (int k = 0; k < 3; k++) {
               float tt = Math.max(0.0F, t - k * 0.05F);
               float d = b[3] * (1.0F - (float)Math.exp(-tt * 3.0F));
               matrices.pushPose();
               matrices.translate(b[0] * d, b[1] * d - 1.2F * tt * tt, b[2] * d);
               cube(glow, matrices.last().pose(), 0.07F * (1.0F - k * 0.3F), argb(fade * (1.0F - k * 0.3F), col));
               matrices.popPose();
            }
         }

         matrices.popPose();
      }
   }

   private static void anvil(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float hit = 0.14F;
      float sink = sec > 2.0F ? 1.4F * easeIn((sec - 2.0F) / 0.5F) : 0.0F;
      matrices.pushPose();
      matrices.translate(0.0F, -sink, 0.0F);
      matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw));
      if (sec < hit) {
         figure(matrices, consumers, fx.skin, 160.0F);
      } else {
         matrices.pushPose();
         matrices.scale(1.45F, 0.11F, 1.45F);
         figure(matrices, consumers, fx.skin, 85.0F);
         matrices.popPose();
      }

      float ay;
      if (sec < hit) {
         float k = sec / hit;
         ay = 0.2F + 9.0F * (1.0F - k * k);
      } else {
         float b = (sec - hit) / 0.28F;
         ay = 0.2F + (b < 1.0F ? 0.35F * (float)Math.sin(Math.PI * b) : 0.0F);
      }

      matrices.pushPose();
      matrices.translate(0.0F, ay, 0.0F);
      VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));
      Pose e = matrices.last();
      ebox(e, vc, -0.4F, 0.0F, -0.3F, 0.4F, 0.22F, 0.3F, -12698046);
      ebox(e, vc, -0.2F, 0.22F, -0.18F, 0.2F, 0.5F, 0.18F, -13224390);
      ebox(e, vc, -0.5F, 0.5F, -0.32F, 0.5F, 0.85F, 0.32F, -11513770);
      matrices.popPose();
      matrices.popPose();
      matrices.pushPose();
      matrices.translate(0.0F, -sink, 0.0F);
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      if (sec > hit && sec < hit + 0.5F) {
         float k = (sec - hit) / 0.5F;
         float r = 0.5F + 2.0F * easeOut(k);
         annulus(glow, matrices.last().pose(), 0.04F, r - 0.35F, r, argb(0.0F, 16777215), argb(0.7F * (1.0F - k), 16777215));
      }

      if (sec > hit) {
         float a = clamp((sec - hit) / 0.15F) * (sec > 1.9F ? 1.0F - clamp((sec - 1.9F) / 0.3F) : 1.0F);

         for (int i = 0; i < 4; i++) {
            double ang = sec * 5.0F + i * Math.PI / 2.0;
            matrices.pushPose();
            matrices.translate(Math.cos(ang) * 0.6, ay + 1.15F + 0.06F * Math.sin(sec * 9.0F + i), Math.sin(ang) * 0.6);
            matrices.mulPose(look);
            star(glow, matrices.last().pose(), 0.2F, argb(a, i % 2 == 0 ? 16769088 : lighten(fx.color, 0.3F)));
            matrices.popPose();
         }
      }

      matrices.popPose();
   }

   private static void tornado(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec) {
      float grow = easeOut(clamp(sec / 0.15F)) * (sec > 2.4F ? 1.0F - easeIn(clamp((sec - 2.4F) / 0.45F)) : 1.0F);
      float height = 7.0F * grow;
      if (sec < 2.6F) {
         float lift = clamp(sec / 2.0F);
         float y = 6.0F * (float)Math.pow(lift, 1.4);
         float r = Math.min(1.0F, sec / 0.3F) * (funnel(y) + 0.25F);
         double ang = sec * 8.0F;
         float s = 1.0F;
         if (sec > 2.0F) {
            float k = (sec - 2.0F) / 0.6F;
            r += 10.0F * k;
            y += 4.0F * k;
            s = 1.0F - k;
         }

         Vector3f off = twist(sec, y, height);
         matrices.pushPose();
         matrices.translate(off.x + Math.cos(ang) * r, y, off.z + Math.sin(ang) * r);
         matrices.mulPose(Axis.YP.rotationDegrees(sec * 300.0F));
         matrices.mulPose(Axis.XP.rotationDegrees(sec * 260.0F));
         matrices.scale(s, s, s);
         matrices.translate(0.0F, -0.94F, 0.0F);
         figure(matrices, consumers, fx.skin, 120.0F);
         matrices.popPose();
      }

      VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));

      for (float[] b : fx.bits) {
         float y = (b[1] + sec * 0.3F) % 1.0F * height;
         double ang = b[0] + sec * b[2] * 5.0F;
         float r = funnel(y) + 0.2F;
         Vector3f off = twist(sec, y, height);
         float h = b[3] * grow / 2.0F;
         int col = b[4] < 0.3F ? -10581446 : (b[4] < 0.7F ? -9745874 : -8750470);
         matrices.pushPose();
         matrices.translate(off.x + Math.cos(ang) * r, y, off.z + Math.sin(ang) * r);
         matrices.mulPose(Axis.XP.rotationDegrees(sec * 400.0F + b[0] * 50.0F));
         ebox(matrices.last(), vc, -h, -h, -h, h, h, h, col);
         matrices.popPose();
      }

      if (height > 0.05F) {
         VertexConsumer air = consumers.getBuffer(RenderTypes.entityTranslucentEmissive(ProModels.WHITE));
         int bands = 14;
         int grey = blend(13160150, fx.color, 0.25F);

         for (int j = 0; j < bands; j++) {
            float y0 = j * height / bands;
            float y1 = y0 + height / bands * 0.8F;
            Vector3f off = twist(sec, (y0 + y1) / 2.0F, height);
            matrices.pushPose();
            matrices.translate(off.x, 0.0F, off.z);
            matrices.mulPose(Axis.YP.rotationDegrees(sec * 600.0F + j * 25));
            frustum(matrices.last(), air, y0, funnel(y0), y1, funnel(y1), 16, argb(0.16F + 0.08F * (j % 2), grey), 0, 0);
            frustum(matrices.last(), air, y0, funnel(y0) * 0.7F, y1, funnel(y1) * 0.7F, 16, argb(0.12F, lighten(grey, 0.5F)), 0, 0);
            matrices.popPose();
         }

         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
         annulus(glow, matrices.last().pose(), 0.04F, 0.0F, 2.0F, argb(0.45F * grow, fx.color), argb(0.0F, fx.color));
      }
   }

   private static float funnel(float y) {
      return 0.35F + 0.28F * y;
   }

   private static Vector3f twist(float sec, float y, float height) {
      float k = 0.25F * y / Math.max(1.0F, height);
      return new Vector3f((float)Math.sin(sec * 2.5 + y * 0.6) * k, 0.0F, (float)Math.cos(sec * 2.1 + y * 0.5) * k);
   }

   private static void freeze(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float crack = 1.15F;
      matrices.pushPose();
      matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw));
      if (sec < crack) {
         float form = easeOut(clamp(sec / 0.12F));
         float shiver = sec > 0.85F ? (float)Math.sin(sec * 80.0F) * 0.025F : 0.0F;
         matrices.translate(shiver, 0.0F, 0.0F);
         figure(matrices, consumers, fx.skin, 35.0F, -6502160);
         VertexConsumer ice = consumers.getBuffer(RenderTypes.entityTranslucentEmissive(ProModels.WHITE));
         Pose e = matrices.last();
         float h = 2.05F * form;
         ebox(e, ice, -0.5F, 0.0F, -0.38F, 0.5F, h, 0.38F, argb(0.42F, 11065599));
         int edge = argb(0.75F, 15136511);

         for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
               float ex = sx * 0.49F;
               float ez = sz * 0.37F;
               ebox(e, ice, ex - 0.03F, 0.0F, ez - 0.03F, ex + 0.03F, h, ez + 0.03F, edge);
            }
         }

         ebox(e, ice, -0.52F, h - 0.04F, -0.4F, 0.52F, h + 0.02F, 0.4F, edge);
         float g = sec * 1.6F % 1.0F;
         float gy = g * h;
         ebox(e, ice, -0.5F, gy, -0.4F, 0.5F, Math.min(h, gy + 0.12F), -0.385F, argb(0.5F * (1.0F - g), 16777215));
      } else {
         float t = sec - crack;
         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));

         for (float[] b : fx.bits) {
            float size = b[6] * (t > 0.8F ? Math.max(0.0F, 1.0F - (t - 0.8F) / 0.45F) : 1.0F);
            if (size > 0.01F) {
               int col = b[7] < 0.3F ? -1 : (b[7] < 0.7F ? -3281921 : -7419664);
               flyingBox(matrices, vc, b, t, 18.0F, size, col);
            }
         }

         if (t < 0.3F) {
            float k = t / 0.3F;
            VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
            annulus(glow, matrices.last().pose(), 0.04F, 0.0F, 0.6F + 2.2F * easeOut(k), argb(0.8F * (1.0F - k), 15136511), argb(0.0F, fx.color));
            matrices.pushPose();
            matrices.translate(0.0F, 1.0F, 0.0F);
            matrices.mulPose(look);
            matrices.mulPose(Axis.XP.rotationDegrees(90.0F));
            annulus(glow, matrices.last().pose(), 0.0F, 0.0F, 0.5F + 1.2F * k, argb(1.0F - k, 16777215), argb(0.0F, 11065599));
            matrices.popPose();
         }
      }

      matrices.popPose();
   }

   private static void star(VertexConsumer b, Matrix4f m, float r, int c) {
      float ri = r * 0.45F;

      for (int i = 0; i < 5; i++) {
         double tip = (-Math.PI / 2) + i * Math.PI * 2.0 / 5.0;
         double a0 = tip - (Math.PI / 5);
         double a1 = tip + (Math.PI / 5);
         quad(
            b,
            m,
            0.0F,
            0.0F,
            0.0F,
            c,
            (float)Math.cos(a0) * ri,
            (float)(-Math.sin(a0)) * ri,
            0.0F,
            c,
            (float)Math.cos(tip) * r,
            (float)(-Math.sin(tip)) * r,
            0.0F,
            c,
            (float)Math.cos(a1) * ri,
            (float)(-Math.sin(a1)) * ri,
            0.0F,
            c
         );
      }
   }

   private static void glowLine(VertexConsumer b, Matrix4f m, float ax, float ay, float az, float bx, float by, float bz, float w, int c) {
      quad(b, m, ax, ay - w, az, c, bx, by - w, bz, c, bx, by + w, bz, c, ax, ay + w, az, c);
      quad(b, m, ax - w, ay, az - w, c, bx - w, by, bz - w, c, bx + w, by, bz + w, c, ax + w, ay, az + w, c);
   }

   private static float easeOutBack(float t) {
      float k = clamp(t) - 1.0F;
      float c = 1.9F;
      return 1.0F + (c + 1.0F) * k * k * k + c * k * k;
   }

   private static float easeInOut(float t) {
      float k = clamp(t);
      return k * k * (3.0F - 2.0F * k);
   }

   static void model(PoseStack matrices, MultiBufferSource consumers, String name, String part, float size, int tint) {
      ProModels.Model m = ProModels.get(name);
      ProModels.Part p = m == null ? null : m.part(part);
      if (p != null && !(size < 5.0E-4F)) {
         Pose e = matrices.last();
         if (p.solid().length > 0) {
            ProModels.quads(e, consumers.getBuffer(RenderTypes.entityCutoutNoCull(m.texture())), p.solid(), size, tint, 15728880);
         }

         if (p.glow().length > 0) {
            ProModels.glow(e, consumers.getBuffer(RenderTypes.entityTranslucentEmissive(m.texture())), p.glow(), size, tint);
         }
      }
   }

   static void lightSpot(PoseStack matrices, MultiBufferSource consumers, Quaternionf look, float x, float y, float z, float half, int color) {
      matrices.pushPose();
      matrices.translate(x, y, z);
      matrices.mulPose(matrices.last().pose().getNormalizedRotation(new Quaternionf()).invert());
      matrices.mulPose(look);
      ProModels.spot(matrices.last(), consumers.getBuffer(RenderTypes.dragonRays()), half, color);
      matrices.popPose();
   }

   private static void dragon(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec) {
      float bite = 0.62F;
      float down = 1.45F;
      float heat = Math.min(1.0F, sec / 0.25F) * (1.0F - clamp((sec - 1.7F) / 0.7F));
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f ground = matrices.last().pose();
      annulus(glow, ground, 0.03F, 0.0F, 1.5F, argb(0.75F * heat, 16756800), argb(0.45F * heat, 16726544));
      annulus(glow, ground, 0.03F, 1.5F, 2.3F, argb(0.45F * heat, 16726544), argb(0.0F, 16726544));
      if (sec > bite && sec < bite + 0.4F) {
         float k = (sec - bite) / 0.4F;
         float r = 0.8F + 3.2F * easeOut(k);
         annulus(glow, ground, 0.05F, r - 0.5F, r, argb(0.0F, 16765056), argb(0.9F * (1.0F - k), 16765056));
      }

      if (sec < bite) {
         matrices.pushPose();
         float lift = easeOut((sec - 0.28F) / 0.3F) * 0.45F;
         matrices.translate(0.0F, lift, 0.0F);
         matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw));
         figure(matrices, consumers, fx.skin, 15.0F + 120.0F * clamp((sec - 0.25F) / 0.25F));
         matrices.popPose();
      }

      float y = sec < 0.22F ? -3.4F : (sec < down ? -3.4F + 3.2F * easeOutBack((sec - 0.22F) / 0.3F) : -0.2F - 3.4F * easeIn((sec - down) / 0.4F));
      if (sec > 0.2F && sec < down + 0.42F) {
         float open = sec < bite - 0.1F ? 33.0F * clamp((sec - 0.2F) / 0.2F) : 33.0F * (1.0F - easeIn((sec - bite + 0.1F) / 0.1F));
         if (sec > bite + 0.18F && sec < bite + 0.5F) {
            open = 11.0F * (float)Math.sin((sec - bite - 0.18F) / 0.32F * Math.PI);
         }

         float shake = sec > bite && sec < down ? (float)Math.sin(sec * 55.0F) * 3.2F * (1.0F - clamp((sec - bite) / 0.7F)) : 0.0F;
         matrices.pushPose();
         matrices.translate(0.0F, y, 0.0F);
         matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw - 62.0F + shake));
         float size = 0.07F;
         matrices.pushPose();
         matrices.mulPose(Axis.XP.rotationDegrees(open));
         model(matrices, consumers, "dragon_bite", "upper", size, -1);
         matrices.popPose();
         matrices.pushPose();
         matrices.mulPose(Axis.XP.rotationDegrees(-open));
         model(matrices, consumers, "dragon_bite", "lower", size, -1);
         matrices.popPose();
         matrices.popPose();
      }

      if (sec > 0.22F) {
         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));

         for (float[] b : fx.bits) {
            float t = sec - 0.22F;
            float size = b[6] * (t > 1.2F ? Math.max(0.0F, 1.0F - (t - 1.2F) / 0.6F) : 1.0F);
            if (size > 0.01F) {
               flyingBox(matrices, vc, b, t, 17.0F, size, b[7] < 0.35F ? -30166 : (b[7] < 0.7F ? -11914204 : -9745874));
            }
         }
      }
   }

   private static void reaper(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float hit = 1.12F;
      float leave = 2.45F;
      int violet = 10506495;
      matrices.pushPose();
      matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw));
      float fall = clamp((sec - hit - 0.06F) / 0.45F);
      float sink = clamp((sec - 2.0F) / 0.5F);
      if (sink < 1.0F) {
         matrices.pushPose();
         matrices.translate(0.0F, 0.12F * fall - 0.45F * sink, 0.0F);
         matrices.mulPose(Axis.XP.rotationDegrees(-88.0F * easeIn(fall)));
         figure(matrices, consumers, fx.skin, 8.0F + 40.0F * fall, 0xFF000000 | blend(16777215, 4864614, fall));
         matrices.popPose();
      }

      float show = easeOut(sec / 0.5F) * (1.0F - easeIn((sec - leave) / 0.5F));
      if (show > 0.02F) {
         matrices.pushPose();
         matrices.translate(-0.15F, 0.12F + 0.07F * (float)Math.sin(sec * 3.2F) - 1.1F * (1.0F - show), 1.15F);
         matrices.mulPose(Axis.YP.rotationDegrees(180.0F));
         matrices.mulPose(Axis.XP.rotationDegrees(6.0F + 8.0F * clamp((sec - 0.9F) / 0.2F) * (1.0F - clamp((sec - 1.5F) / 0.4F))));
         matrices.scale(0.6F + 0.4F * show, show, 0.6F + 0.4F * show);
         float size = 0.0675F;
         model(matrices, consumers, "reaper", "body", size, -1);
         float wind = easeInOut((sec - 0.5F) / 0.45F);
         float swing = easeInOut((sec - 0.98F) / 0.17F);
         float back = easeInOut((sec - 1.5F) / 0.6F);
         float roll = 14.0F + 34.0F * wind - 128.0F * swing + 80.0F * back;
         matrices.pushPose();
         matrices.translate(9.0F * size, 18.0F * size, 7.5F * size);
         matrices.mulPose(Axis.XP.rotationDegrees(26.0F * swing * (1.0F - back)));
         matrices.mulPose(Axis.ZP.rotationDegrees(roll));
         model(matrices, consumers, "reaper", "scythe", size, -1);
         matrices.popPose();

         for (int i = 0; i < 2; i++) {
            Vector3f shoulder = new Vector3f(i == 0 ? 5.0F : -4.0F, 22.0F, 2.0F);
            Vector3f to = new Vector3f(0.5F, i == 0 ? 5.0F : -10.0F, 0.5F)
               .rotateZ((float)Math.toRadians(roll))
               .rotateX((float)Math.toRadians(26.0F * swing * (1.0F - back)))
               .add(9.0F, 18.0F, 7.5F)
               .sub(shoulder);
            matrices.pushPose();
            matrices.translate(shoulder.x * size, shoulder.y * size, shoulder.z * size);
            matrices.mulPose(new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(to).normalize()));
            matrices.scale(1.0F, to.length() / 16.0F, 1.0F);
            model(matrices, consumers, "reaper", "arm", size, -1);
            matrices.popPose();
         }

         lightSpot(matrices, consumers, look, 0.0F, 31.0F * size, 6.5F * size, 0.5F, argb(0.35F * show, violet));
         matrices.popPose();
      }

      matrices.popPose();
      if (sec > 1.0F && sec < 1.5F) {
         matrices.pushPose();
         matrices.translate(0.0F, 1.15F, 0.0F);
         matrices.mulPose(look);
         matrices.mulPose(Axis.ZP.rotationDegrees(-22.0F));
         slash(
            consumers.getBuffer(RenderTypes.lightning()),
            matrices.last().pose(),
            clamp((sec - 1.0F) / 0.13F),
            1.0F - clamp((sec - 1.15F) / 0.35F),
            2.3F,
            0.3F,
            violet
         );
         matrices.popPose();
      }

      if (sec > hit + 0.25F && sec < leave + 0.3F) {
         float k = clamp((sec - hit - 0.25F) / (leave - hit));
         float fade = Math.min(1.0F, k * 6.0F) * (1.0F - easeIn((k - 0.75F) / 0.25F));
         float sy = 0.5F + 2.1F * easeInOut(k);
         float sx = 0.35F * (float)Math.sin(k * 9.0F) * (1.0F - k);
         lightSpot(matrices, consumers, look, sx, sy, 0.0F, 0.75F, argb(0.6F * fade, violet));
         lightSpot(matrices, consumers, look, sx, sy, 0.0F, 0.3F, argb(fade, 15786239));
      }

      float puff = Math.max(1.0F - clamp(sec / 1.1F), clamp((sec - leave + 0.15F) / 0.3F)) * (1.0F - clamp((sec - 2.95F) / 0.35F));
      VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));
      double a0 = Math.toRadians(fx.yaw);

      for (float[] b : fx.bits) {
         float p = (sec * b[3] + b[4]) % 1.0F;
         float s = b[5] * (float)Math.sin(p * Math.PI) * (0.35F + 0.95F * puff) * Math.min(1.0F, sec * 5.0F) * (1.0F - clamp((sec - 2.95F) / 0.35F));
         if (s > 0.012F) {
            matrices.pushPose();
            matrices.translate(Math.sin(a0) * 1.15 + Math.cos(b[0]) * b[1], b[2] + p * (0.5F + 1.8F * puff), Math.cos(a0) * 1.15 + Math.sin(b[0]) * b[1]);
            matrices.mulPose(Axis.YP.rotationDegrees(b[0] * 57.0F + sec * 90.0F));
            ebox(matrices.last(), vc, -s, -s, -s, s, s, s, b[4] < 0.3F ? -11915405 : (b[4] < 0.65F ? -14411213 : -15528676));
            matrices.popPose();
         }
      }
   }

   private static void blades(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float big = 1.12F;
      int n = 9;
      int tint = 0xFF000000 | lighten(fx.color, 0.4F);
      VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());
      Matrix4f ground = matrices.last().pose();
      float on = easeOut(sec / 0.3F) * (1.0F - clamp((sec - 1.9F) / 0.6F));
      annulus(glow, ground, 0.03F, 1.72F * on, 1.82F * on, argb(0.95F * on, lighten(fx.color, 0.5F)), argb(0.95F * on, fx.color));
      annulus(glow, ground, 0.03F, 0.0F, 1.72F * on, argb(0.0F, fx.color), argb(0.35F * on, fx.color));

      for (int i = 0; i < 6; i++) {
         float a = (float)(i * Math.PI / 3.0 + sec * 0.8);
         float b = a + (float) (Math.PI * 2.0 / 3.0);
         float r = 1.72F * on;
         glowLine(
            glow,
            ground,
            (float)Math.cos(a) * r,
            0.04F,
            (float)Math.sin(a) * r,
            (float)Math.cos(b) * r,
            0.04F,
            (float)Math.sin(b) * r,
            0.018F,
            argb(0.7F * on, lighten(fx.color, 0.4F))
         );
      }

      if (sec > big && sec < big + 0.55F) {
         float k = (sec - big) / 0.55F;
         float r = 0.4F + 4.2F * easeOut(k);
         annulus(glow, ground, 0.05F, r - 0.7F, r, argb(0.0F, fx.color), argb(1.0F - k, lighten(fx.color, 0.5F)));
         wall(glow, ground, r * 0.9F, 0.0F, 0.9F * (1.0F - k), argb(0.6F * (1.0F - k), fx.color), argb(0.0F, fx.color));
      }

      if (sec < big + 0.05F) {
         matrices.pushPose();
         matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw));
         figure(matrices, consumers, fx.skin, 10.0F + 60.0F * clamp((sec - 0.3F) / 0.5F));
         matrices.popPose();
      }

      float gone = clamp((sec - 1.85F) / 0.45F);

      for (int i = 0; i <= n; i++) {
         boolean last = i == n;
         float land = last ? big : 0.22F + i * 0.075F;
         float t = sec - land;
         if (!(t < -0.16F) && !(gone >= 1.0F)) {
            float size = (last ? 5.2F : 2.1F) / 16.0F * (1.0F - easeIn(gone));
            float high = t < 0.0F ? -t / 0.16F * 9.0F : 0.0F;
            float tremble = t > 0.0F && t < 0.3F ? (float)Math.sin(t * 90.0F) * 5.0F * (1.0F - t / 0.3F) : 0.0F;
            matrices.pushPose();
            if (!last) {
               matrices.mulPose(Axis.YP.rotationDegrees(i * 4 % n * 360.0F / n));
               matrices.translate(0.0F, 0.0F, 1.25F);
               matrices.mulPose(Axis.XP.rotationDegrees(17.0F + tremble));
            } else {
               matrices.mulPose(Axis.YP.rotationDegrees(faceYaw(look)));
               matrices.mulPose(Axis.ZP.rotationDegrees(tremble * 0.4F));
            }

            matrices.translate(0.0F, high + (last ? 13.6F : 13.2F) * size + 1.5F * easeIn(gone), 0.0F);
            matrices.mulPose(Axis.XP.rotationDegrees(180.0F));
            model(matrices, consumers, "blade_halo", "edge", size, tint);
            model(matrices, consumers, "blade_halo", "core", size, -1);
            matrices.popPose();
            if (t >= 0.0F && t < 0.25F) {
               float k = t / 0.25F;
               lightSpot(
                  matrices,
                  consumers,
                  look,
                  last ? 0.0F : (float)Math.sin(Math.toRadians(i * 4 % n * 360.0F / n)) * 1.25F,
                  0.15F,
                  last ? 0.0F : (float)Math.cos(Math.toRadians(i * 4 % n * 360.0F / n)) * 1.25F,
                  (last ? 3.2F : 0.8F) * (0.5F + 0.5F * k),
                  argb(0.9F * (1.0F - k), lighten(fx.color, 0.45F))
               );
            }
         }
      }

      if (sec > big) {
         float t = sec - big;
         float fade = 1.0F - clamp((t - 0.7F) / 0.8F);
         VertexConsumer sparks = consumers.getBuffer(RenderTypes.lightning());

         for (float[] b : fx.bits) {
            float d = b[3] * (1.0F - (float)Math.exp(-t * 2.2F)) / 2.2F * 2.0F;
            float y = 0.5F + b[1] * d - 1.1F * t * t;
            if (fade > 0.02F && y > 0.02F) {
               matrices.pushPose();
               matrices.translate(b[0] * d, y, b[2] * d);
               cube(sparks, matrices.last().pose(), b[4] * fade, argb(0.95F * fade, lighten(fx.color, 0.35F)));
               matrices.popPose();
            }
         }
      }
   }

   private static void slash(VertexConsumer b, Matrix4f m, float grow, float alpha, float half, float thick, int rgb) {
      if (!(grow <= 0.0F) && !(alpha <= 0.0F)) {
         int seg = 22;

         for (int i = 0; i < seg; i++) {
            float u0 = (float)i / seg;
            float u1 = (float)(i + 1) / seg;
            if (u0 >= grow) {
               break;
            }

            float x0 = (u0 * 2.0F - 1.0F) * half;
            float x1 = (u1 * 2.0F - 1.0F) * half;
            float w0 = thick * (float)Math.sin(u0 * Math.PI) * (0.4F + 0.6F * alpha);
            float w1 = thick * (float)Math.sin(u1 * Math.PI) * (0.4F + 0.6F * alpha);
            float y0 = 0.22F * half * (float)Math.sin(u0 * Math.PI) - 0.15F * half;
            float y1 = 0.22F * half * (float)Math.sin(u1 * Math.PI) - 0.15F * half;
            int edge = argb(0.0F, rgb);
            int mid = argb(alpha * 0.85F, rgb);
            int hot = argb(alpha, 16777215);
            quad(b, m, x0, y0 - w0, 0.0F, edge, x1, y1 - w1, 0.0F, edge, x1, y1, 0.0F, mid, x0, y0, 0.0F, mid);
            quad(b, m, x0, y0, 0.0F, mid, x1, y1, 0.0F, mid, x1, y1 + w1, 0.0F, edge, x0, y0 + w0, 0.0F, edge);
            quad(b, m, x0, y0 - w0 * 0.2F, 0.01F, hot, x1, y1 - w1 * 0.2F, 0.01F, hot, x1, y1 + w1 * 0.2F, 0.01F, hot, x0, y0 + w0 * 0.2F, 0.01F, hot);
         }
      }
   }

   private static void katana(PoseStack matrices, MultiBufferSource consumers, ProKill.Fx fx, float sec, Quaternionf look) {
      float part = 1.05F;
      float t = sec - part;
      float melt = clamp((sec - 2.1F) / 0.45F);
      matrices.pushPose();
      matrices.mulPose(Axis.YP.rotationDegrees(fx.yaw));
      if (t < 0.0F) {
         float jolt = 0.0F;

         for (float[] cut : CUTS) {
            float d = sec - cut[0];
            if (d > 0.0F && d < 0.1F) {
               jolt = 0.05F * (1.0F - d / 0.1F) * (cut[1] > 0.0F ? 1 : -1);
            }
         }

         matrices.translate(jolt, 0.0F, 0.0F);
         figure(matrices, consumers, fx.skin, 12.0F);
      } else if (melt < 1.0F) {
         float s = 1.0F - melt;
         matrices.pushPose();
         matrices.mulPose(Axis.XP.rotationDegrees(-86.0F * easeIn((t - 0.12F) / 0.5F)));
         matrices.scale(s, s, s);
         figureHalf(matrices, consumers, fx.skin, false, 0.0F);
         matrices.popPose();
         matrices.pushPose();
         float slide = easeInOut(t / 0.3F);
         float drop = easeIn((t - 0.1F) / 0.45F);
         matrices.translate(0.55F * slide, -0.5F * drop, -0.25F * drop);
         matrices.translate(0.0F, 0.705F, 0.0F);
         matrices.mulPose(Axis.ZP.rotationDegrees(-12.0F * slide - 76.0F * drop));
         matrices.scale(s, s, s);
         matrices.translate(0.0F, -0.705F, 0.0F);
         figureHalf(matrices, consumers, fx.skin, true, 12.0F + 70.0F * drop);
         matrices.popPose();
      }

      if (sec > 0.95F) {
         float in = clamp((sec - 0.95F) / 0.12F);
         float size = 0.059375F;
         float tremble = sec < 1.4F && in >= 1.0F ? (float)Math.sin(sec * 80.0F) * 5.0F * (1.0F - clamp((sec - 1.07F) / 0.33F)) : 0.0F;
         matrices.pushPose();
         matrices.translate(-1.05F, 28.0F * size + 7.0F * (1.0F - in) - 2.6F * easeIn((sec - 2.4F) / 0.45F), 0.2F);
         matrices.mulPose(Axis.ZP.rotationDegrees(168.0F + tremble));
         model(matrices, consumers, "katana", "main", size, -1);
         matrices.popPose();
      }

      matrices.popPose();
      if (sec < 1.4F) {
         VertexConsumer glow = consumers.getBuffer(RenderTypes.lightning());

         for (int i = 0; i < CUTS.length; i++) {
            float d = sec - CUTS[i][0];
            boolean last = i == CUTS.length - 1;
            if (d > 0.0F && d < (last ? 0.6F : 0.34F)) {
               matrices.pushPose();
               matrices.translate(0.0F, last ? 0.95F : 1.1F, 0.0F);
               matrices.mulPose(look);
               matrices.mulPose(Axis.ZP.rotationDegrees(CUTS[i][1]));
               matrices.translate(0.0F, 0.0F, 0.5F);
               slash(
                  glow,
                  matrices.last().pose(),
                  clamp(d / 0.06F),
                  1.0F - clamp((d - 0.08F) / (last ? 0.5F : 0.26F)),
                  last ? 3.1F : 1.9F,
                  last ? 0.3F : 0.16F,
                  last ? 16734840 : 12576511
               );
               matrices.popPose();
            }
         }
      }

      if (t > -0.25F) {
         float p = t + 0.25F;
         VertexConsumer vc = consumers.getBuffer(RenderTypes.entityCutoutNoCull(ProModels.WHITE));

         for (float[] b : fx.bits) {
            float out = (1.0F - (float)Math.exp(-p * 1.9F)) / 1.9F;
            float y = Math.max(0.03F, b[1] + b[4] * out * 1.25F - 0.55F * p * p * 0.6F);
            float s = b[6] * (1.0F - clamp((sec - 2.5F) / 0.45F));
            if (!(s < 0.008F)) {
               float sway = y > 0.04F ? (float)Math.sin(p * 4.0F + b[8]) * 0.14F : 0.0F;
               matrices.pushPose();
               matrices.translate(b[0] + b[3] * out * 1.5F + sway, y, b[2] + b[5] * out * 1.5F);
               if (y > 0.04F) {
                  matrices.mulPose(Axis.YP.rotationDegrees(b[8] + p * 160.0F));
                  matrices.mulPose(Axis.XP.rotationDegrees(b[8] * 2.0F + p * 220.0F));
               }

               ebox(matrices.last(), vc, -s, -s * 0.18F, -s * 0.7F, s, s * 0.18F, s * 0.7F, b[7] < 0.4F ? -15658 : (b[7] < 0.8F ? -25155 : -6418));
               matrices.popPose();
            }
         }
      }
   }

   private static void figureHalf(PoseStack matrices, MultiBufferSource consumers, ProKill.Skin skin, boolean upper, float arms) {
      if (skin != null) {
         figureParts(matrices, consumers.getBuffer(RenderTypes.entityCutoutNoCull(skin.texture())), skin, arms, -1, !upper, upper);
      }
   }

   private static void figure(PoseStack matrices, MultiBufferSource consumers, ProKill.Skin skin, float arms) {
      figure(matrices, consumers, skin, arms, -1);
   }

   private static void figure(PoseStack matrices, MultiBufferSource consumers, ProKill.Skin skin, float arms, int tint) {
      if (skin != null) {
         figureParts(matrices, consumers.getBuffer(RenderTypes.entityCutoutNoCull(skin.texture())), skin, arms, tint);
      }
   }

   private static void figureParts(PoseStack matrices, VertexConsumer vc, ProKill.Skin skin, float arms, int tint) {
      figureParts(matrices, vc, skin, arms, tint, true, true);
   }

   private static void figureParts(PoseStack matrices, VertexConsumer vc, ProKill.Skin skin, float arms, int tint, boolean legs, boolean upper) {
      float p = 0.05875F;
      int aw = skin.slim() ? 3 : 4;
      Pose e = matrices.last();
      if (legs) {
         limb(e, vc, p, 0.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, 0.0F, 16.0F, 0.0F, 32.0F, 0.25F, tint);
         limb(e, vc, p, -4.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, 16.0F, 48.0F, 0.0F, 48.0F, 0.25F, tint);
      }

      if (upper) {
         limb(e, vc, p, -4.0F, 12.0F, -2.0F, 8.0F, 12.0F, 4.0F, 16.0F, 16.0F, 16.0F, 32.0F, 0.25F, tint);
         limb(e, vc, p, -4.0F, 24.0F, -4.0F, 8.0F, 8.0F, 8.0F, 0.0F, 0.0F, 32.0F, 0.0F, 0.5F, tint);

         for (int side = -1; side <= 1; side += 2) {
            boolean right = side > 0;
            matrices.pushPose();
            matrices.translate(side * (4.0F + aw / 2.0F) * p, 22.0F * p, 0.0F);
            matrices.mulPose(Axis.ZP.rotationDegrees(side * arms));
            limb(
               matrices.last(),
               vc,
               p,
               -aw / 2.0F,
               -10.0F,
               -2.0F,
               aw,
               12.0F,
               4.0F,
               right ? 40.0F : 32.0F,
               right ? 16.0F : 48.0F,
               right ? 40.0F : 48.0F,
               right ? 32.0F : 48.0F,
               0.25F,
               tint
            );
            matrices.popPose();
         }
      }
   }

   private static void limb(
      Pose e, VertexConsumer vc, float p, float x, float y, float z, float w, float h, float d, float u, float v, float ou, float ov, float grow, int tint
   ) {
      skinBox(e, vc, x * p, y * p, z * p, (x + w) * p, (y + h) * p, (z + d) * p, u, v, w, h, d, tint);
      skinBox(e, vc, (x - grow) * p, (y - grow) * p, (z - grow) * p, (x + w + grow) * p, (y + h + grow) * p, (z + d + grow) * p, ou, ov, w, h, d, tint);
   }

   private static void skinBox(
      Pose e, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, float u, float v, float w, float h, float d, int c
   ) {
      tface(e, vc, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, u + d, v + d, u + d + w, v + d + h, c, 0.0F, 0.0F, -1.0F);
      tface(e, vc, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, u + 2.0F * d + w, v + d, u + 2.0F * d + 2.0F * w, v + d + h, c, 0.0F, 0.0F, 1.0F);
      tface(e, vc, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, u, v + d, u + d, v + d + h, c, 1.0F, 0.0F, 0.0F);
      tface(e, vc, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, u + d + w, v + d, u + 2.0F * d + w, v + d + h, c, -1.0F, 0.0F, 0.0F);
      tface(e, vc, x1, y1, z1, x0, y1, z1, x0, y1, z0, x1, y1, z0, u + d, v, u + d + w, v + d, c, 0.0F, 1.0F, 0.0F);
      tface(e, vc, x1, y0, z0, x0, y0, z0, x0, y0, z1, x1, y0, z1, u + d + w, v, u + d + 2.0F * w, v + d, c, 0.0F, -1.0F, 0.0F);
   }

   private static void pixelBox(Pose e, VertexConsumer vc, float x, float y, float z, float h, float u, float v, int c) {
      float u0 = u + 0.25F;
      float v0 = v + 0.25F;
      float u1 = u + 0.75F;
      float v1 = v + 0.75F;
      float x0 = x - h;
      float x1 = x + h;
      float y0 = y - h;
      float y1 = y + h;
      float z0 = z - h;
      float z1 = z + h;
      tface(e, vc, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, u0, v0, u1, v1, c, 0.0F, 0.0F, -1.0F);
      tface(e, vc, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, u0, v0, u1, v1, c, 0.0F, 0.0F, 1.0F);
      tface(e, vc, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, u0, v0, u1, v1, c, 1.0F, 0.0F, 0.0F);
      tface(e, vc, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, u0, v0, u1, v1, c, -1.0F, 0.0F, 0.0F);
      tface(e, vc, x1, y1, z1, x0, y1, z1, x0, y1, z0, x1, y1, z0, u0, v0, u1, v1, c, 0.0F, 1.0F, 0.0F);
      tface(e, vc, x1, y0, z0, x0, y0, z0, x0, y0, z1, x1, y0, z1, u0, v0, u1, v1, c, 0.0F, -1.0F, 0.0F);
   }

   private static void tface(
      Pose e,
      VertexConsumer vc,
      float ax,
      float ay,
      float az,
      float bx,
      float by,
      float bz,
      float cx,
      float cy,
      float cz,
      float dx,
      float dy,
      float dz,
      float u0,
      float v0,
      float u1,
      float v1,
      int c,
      float nx,
      float ny,
      float nz
   ) {
      float k = 0.015625F;
      ev(e, vc, ax, ay, az, u0 * k, v0 * k, c, nx, ny, nz);
      ev(e, vc, bx, by, bz, u1 * k, v0 * k, c, nx, ny, nz);
      ev(e, vc, cx, cy, cz, u1 * k, v1 * k, c, nx, ny, nz);
      ev(e, vc, dx, dy, dz, u0 * k, v1 * k, c, nx, ny, nz);
   }

   private static void ev(Pose e, VertexConsumer vc, float x, float y, float z, float u, float v, int color, float nx, float ny, float nz) {
      vc.addVertex(e, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(e, nx, ny, nz);
   }

   private static void eface(
      Pose e,
      VertexConsumer vc,
      float ax,
      float ay,
      float az,
      float bx,
      float by,
      float bz,
      float cx,
      float cy,
      float cz,
      float dx,
      float dy,
      float dz,
      int color,
      float nx,
      float ny,
      float nz
   ) {
      ev(e, vc, ax, ay, az, 0.0F, 0.0F, color, nx, ny, nz);
      ev(e, vc, bx, by, bz, 1.0F, 0.0F, color, nx, ny, nz);
      ev(e, vc, cx, cy, cz, 1.0F, 1.0F, color, nx, ny, nz);
      ev(e, vc, dx, dy, dz, 0.0F, 1.0F, color, nx, ny, nz);
   }

   private static void ebox(Pose e, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, int c) {
      eface(e, vc, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, c, 0.0F, 0.0F, -1.0F);
      eface(e, vc, x1, y0, z1, x0, y0, z1, x0, y1, z1, x1, y1, z1, c, 0.0F, 0.0F, 1.0F);
      eface(e, vc, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1, c, -1.0F, 0.0F, 0.0F);
      eface(e, vc, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, c, 1.0F, 0.0F, 0.0F);
      eface(e, vc, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, c, 0.0F, 1.0F, 0.0F);
      eface(e, vc, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, c, 0.0F, -1.0F, 0.0F);
   }

   private static void frustum(Pose e, VertexConsumer vc, float y0, float r0, float y1, float r1, int seg, int side, int top, int bottom) {
      for (int i = 0; i < seg; i++) {
         double a0 = (Math.PI * 2) * i / seg;
         double a1 = (Math.PI * 2) * (i + 1) / seg;
         float c0 = (float)Math.cos(a0);
         float s0 = (float)Math.sin(a0);
         float c1 = (float)Math.cos(a1);
         float s1 = (float)Math.sin(a1);
         float nx = (float)Math.cos((a0 + a1) / 2.0);
         float nz = (float)Math.sin((a0 + a1) / 2.0);
         if (side != 0) {
            eface(e, vc, c0 * r0, y0, s0 * r0, c1 * r0, y0, s1 * r0, c1 * r1, y1, s1 * r1, c0 * r1, y1, s0 * r1, side, nx, 0.0F, nz);
         }

         if (top != 0) {
            eface(e, vc, 0.0F, y1, 0.0F, 0.0F, y1, 0.0F, c1 * r1, y1, s1 * r1, c0 * r1, y1, s0 * r1, top, 0.0F, 1.0F, 0.0F);
         }

         if (bottom != 0) {
            eface(e, vc, 0.0F, y0, 0.0F, 0.0F, y0, 0.0F, c1 * r0, y0, s1 * r0, c0 * r0, y0, s0 * r0, bottom, 0.0F, -1.0F, 0.0F);
         }
      }
   }

   private static void sphere(Pose e, VertexConsumer vc, float r, int color) {
      int rings = 10;
      int seg = 18;

      for (int j = 0; j < rings; j++) {
         double p0 = Math.PI * j / rings - (Math.PI / 2);
         double p1 = Math.PI * (j + 1) / rings - (Math.PI / 2);
         float y0 = (float)Math.sin(p0) * r;
         float y1 = (float)Math.sin(p1) * r;
         float q0 = (float)Math.cos(p0) * r;
         float q1 = (float)Math.cos(p1) * r;
         float ny = (float)Math.sin((p0 + p1) / 2.0);

         for (int i = 0; i < seg; i++) {
            double a0 = (Math.PI * 2) * i / seg;
            double a1 = (Math.PI * 2) * (i + 1) / seg;
            float c0 = (float)Math.cos(a0);
            float s0 = (float)Math.sin(a0);
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            eface(e, vc, c0 * q0, y0, s0 * q0, c1 * q0, y0, s1 * q0, c1 * q1, y1, s1 * q1, c0 * q1, y1, s0 * q1, color, c0, ny, s0);
         }
      }
   }

   private static void cone(VertexConsumer b, Matrix4f m, float r0, float r1, float h, int bottom, int top) {
      int seg = 24;

      for (int i = 0; i < seg; i++) {
         double a0 = (Math.PI * 2) * i / seg;
         double a1 = (Math.PI * 2) * (i + 1) / seg;
         float c0 = (float)Math.cos(a0);
         float s0 = (float)Math.sin(a0);
         float c1 = (float)Math.cos(a1);
         float s1 = (float)Math.sin(a1);
         quad(b, m, c0 * r0, 0.0F, s0 * r0, bottom, c1 * r0, 0.0F, s1 * r0, bottom, c1 * r1, h, s1 * r1, top, c0 * r1, h, s0 * r1, top);
      }
   }

   private static void swirl(VertexConsumer b, Matrix4f m, float r1, float r2, int rgb) {
      int seg = 48;
      int bands = 6;

      for (int j = 0; j < bands; j++) {
         float fa = (float)j / bands;
         float fb = (float)(j + 1) / bands;
         float ra = r1 + (r2 - r1) * fa;
         float rb = r1 + (r2 - r1) * fb;

         for (int i = 0; i < seg; i++) {
            double a0 = (Math.PI * 2) * i / seg;
            double a1 = (Math.PI * 2) * (i + 1) / seg;
            float c0 = (float)Math.cos(a0);
            float s0 = (float)Math.sin(a0);
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            quad(
               b,
               m,
               c0 * ra,
               0.0F,
               s0 * ra,
               swirlColor(a0, fa, rgb),
               c1 * ra,
               0.0F,
               s1 * ra,
               swirlColor(a1, fa, rgb),
               c1 * rb,
               0.0F,
               s1 * rb,
               swirlColor(a1, fb, rgb),
               c0 * rb,
               0.0F,
               s0 * rb,
               swirlColor(a0, fb, rgb)
            );
         }
      }
   }

   private static int swirlColor(double angle, float out, int rgb) {
      float arm = (float)(0.5 + 0.5 * Math.cos(2.0 * angle + out * 5.0F));
      float alpha = (0.25F + 0.75F * arm) * (1.0F - out) * (1.0F - out);
      return argb(alpha, lighten(rgb, 0.7F * (1.0F - out)));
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

   private static void tube(VertexConsumer b, Matrix4f m, float r, float h, int bottom, int top) {
      int seg = 12;

      for (int i = 0; i < seg; i++) {
         double a0 = (Math.PI * 2) * i / seg;
         double a1 = (Math.PI * 2) * (i + 1) / seg;
         float x0 = (float)Math.cos(a0) * r;
         float z0 = (float)Math.sin(a0) * r;
         float x1 = (float)Math.cos(a1) * r;
         float z1 = (float)Math.sin(a1) * r;
         quad(b, m, x0, 0.0F, z0, bottom, x1, 0.0F, z1, bottom, x1, h, z1, top, x0, h, z0, top);
      }
   }

   private static void box(VertexConsumer b, Matrix4f m, float hx, float hy, float hz, int c) {
      quad(b, m, -hx, -hy, -hz, c, hx, -hy, -hz, c, hx, hy, -hz, c, -hx, hy, -hz, c);
      quad(b, m, -hx, -hy, hz, c, hx, -hy, hz, c, hx, hy, hz, c, -hx, hy, hz, c);
      quad(b, m, -hx, -hy, -hz, c, -hx, -hy, hz, c, -hx, hy, hz, c, -hx, hy, -hz, c);
      quad(b, m, hx, -hy, -hz, c, hx, -hy, hz, c, hx, hy, hz, c, hx, hy, -hz, c);
      quad(b, m, -hx, hy, -hz, c, hx, hy, -hz, c, hx, hy, hz, c, -hx, hy, hz, c);
      quad(b, m, -hx, -hy, -hz, c, hx, -hy, -hz, c, hx, -hy, hz, c, -hx, -hy, hz, c);
   }

   private static void cube(VertexConsumer b, Matrix4f m, float h, int c) {
      box(b, m, h, h, h, c);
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

   private static int darken(int rgb) {
      return rgb >> 1 & 8355711;
   }

   private static float easeOut(float t) {
      float k = 1.0F - Math.max(0.0F, Math.min(1.0F, t));
      return 1.0F - k * k * k;
   }

   private static float clamp(float t) {
      return Math.max(0.0F, Math.min(1.0F, t));
   }

   private static int blend(int a, int b, float k) {
      int r = Math.round((a >> 16 & 0xFF) + ((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * k);
      int g = Math.round((a >> 8 & 0xFF) + ((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * k);
      int bl = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * k);
      return r << 16 | g << 8 | bl;
   }

   private static float easeIn(float t) {
      float k = Math.max(0.0F, Math.min(1.0F, t));
      return k * k;
   }

   private static final class Fx {
      final String type;
      final double x;
      final double y;
      final double z;
      final long start = System.currentTimeMillis();
      final String name;
      final int streak;
      final int color;
      float[][] bits;
      ProKill.Skin skin;
      float yaw;

      Fx(String type, Vec3 at, String name, int streak, int color) {
         this.type = type;
         this.x = at.x;
         this.y = at.y;
         this.z = at.z;
         this.name = name;
         this.streak = streak;
         this.color = color;
      }

      long life() {
         String var1 = this.type;

         return switch (var1) {
            case "blacklightning", "frostbolt" -> 1500L;
            case "thunderstorm", "sworddrop" -> 1400L;
            case "shockwave" -> 1100L;
            case "pillar" -> 1600L;
            case "popup" -> 2400L;
            case "shatter" -> 2600L;
            case "ufo" -> 3000L;
            case "blackhole" -> 2800L;
            case "meteor" -> 2400L;
            case "grave" -> 3900L;
            case "snap" -> 2500L;
            case "rocket" -> 2500L;
            case "anvil" -> 2500L;
            case "tornado" -> 2900L;
            case "freeze" -> 2400L;
            case "dragon" -> 2500L;
            case "reaper" -> 3300L;
            case "blades" -> 2700L;
            case "katana" -> 3000L;
            default -> 2200L;
         };
      }

      void makeBits(RandomSource r) {
         String var2 = this.type;
         switch (var2) {
            case "meteor":
               this.bits = new float[30][];

               for (int i = 0; i < this.bits.length; i++) {
                  double a = r.nextDouble() * Math.PI * 2.0;
                  double speed = 2.0 + r.nextDouble() * 4.5;
                  this.bits[i] = new float[]{
                     (float)(r.nextGaussian() * 0.3),
                     (float)(0.1 + r.nextDouble() * 0.4),
                     (float)(r.nextGaussian() * 0.3),
                     (float)(Math.cos(a) * speed),
                     (float)(4.0 + r.nextDouble() * 5.0),
                     (float)(Math.sin(a) * speed),
                     (float)(0.12 + r.nextDouble() * 0.16),
                     (float)r.nextDouble(),
                     (float)(r.nextGaussian() * 600.0)
                  };
               }
               break;
            case "grave":
               this.bits = new float[22][];

               for (int i = 0; i < this.bits.length; i++) {
                  double a = r.nextDouble() * Math.PI * 2.0;
                  double speed = 0.8 + r.nextDouble() * 1.6;
                  this.bits[i] = new float[]{
                     (float)(Math.cos(a) * 0.45),
                     0.05F,
                     (float)(Math.sin(a) * 0.3),
                     (float)(Math.cos(a) * speed),
                     (float)(2.5 + r.nextDouble() * 2.5),
                     (float)(Math.sin(a) * speed),
                     (float)(0.07 + r.nextDouble() * 0.08),
                     (float)r.nextDouble(),
                     (float)(r.nextGaussian() * 500.0)
                  };
               }
               break;
            case "blackhole":
               this.bits = new float[48][];

               for (int i = 0; i < this.bits.length; i++) {
                  this.bits[i] = new float[]{
                     (float)(3.0 + r.nextDouble() * 3.5),
                     (float)(r.nextDouble() * Math.PI * 2.0),
                     (float)(r.nextGaussian() * 0.9),
                     (float)(0.55 + r.nextDouble() * 0.6),
                     (float)r.nextDouble(),
                     (float)(0.02 + r.nextDouble() * 0.03)
                  };
               }
               break;
            case "snap":
               List<float[]> flakes = new ArrayList<>();
               int aw = this.skin != null && this.skin.slim() ? 3 : 4;
               float[][] parts = new float[][]{
                  {-4.0F, 24.0F, 8.0F, 8.0F, -4.0F, 0.0F, 0.0F, 8.0F},
                  {-4.0F, 12.0F, 8.0F, 12.0F, -2.0F, 16.0F, 16.0F, 4.0F},
                  {0.0F, 0.0F, 4.0F, 12.0F, -2.0F, 0.0F, 16.0F, 4.0F},
                  {-4.0F, 0.0F, 4.0F, 12.0F, -2.0F, 16.0F, 48.0F, 4.0F},
                  {4.0F, 12.0F, aw, 12.0F, -2.0F, 40.0F, 16.0F, 4.0F},
                  {-4 - aw, 12.0F, aw, 12.0F, -2.0F, 32.0F, 48.0F, 4.0F}
               };

               for (float[] q : parts) {
                  for (int i = 0; i < q[2]; i++) {
                     for (int j = 0; j < q[3]; j++) {
                        float x = q[0] + q[2] - i - 0.5F;
                        float y = q[1] + q[3] - j - 0.5F;
                        flakes.add(
                           new float[]{
                              x,
                              y,
                              q[4] + 0.5F,
                              q[5] + q[7] + i,
                              q[6] + q[7] + j,
                              0.15F + 0.55F * (x + 8.0F) / 16.0F + 0.35F * r.nextFloat(),
                              -(0.6F + r.nextFloat() * 1.2F),
                              0.1F + r.nextFloat() * 0.5F,
                              (float)r.nextGaussian() * 0.3F,
                              r.nextFloat() * 6.0F
                           }
                        );
                     }
                  }
               }

               this.bits = flakes.toArray(new float[0][]);
               break;
            case "rocket":
               this.bits = new float[80][];

               for (int i = 0; i < this.bits.length; i++) {
                  Vector3f d = new Vector3f((float)r.nextGaussian(), (float)r.nextGaussian(), (float)r.nextGaussian()).normalize();
                  this.bits[i] = new float[]{d.x, d.y, d.z, 3.0F + r.nextFloat() * 2.5F, r.nextFloat()};
               }
               break;
            case "tornado":
               this.bits = new float[30][];

               for (int i = 0; i < this.bits.length; i++) {
                  this.bits[i] = new float[]{
                     (float)(r.nextDouble() * Math.PI * 2.0), r.nextFloat(), 0.6F + r.nextFloat() * 0.8F, 0.08F + r.nextFloat() * 0.12F, r.nextFloat()
                  };
               }
               break;
            case "freeze":
               this.bits = new float[36][];

               for (int i = 0; i < this.bits.length; i++) {
                  double a = r.nextDouble() * Math.PI * 2.0;
                  double speed = 1.5 + r.nextDouble() * 2.5;
                  this.bits[i] = new float[]{
                     (float)(r.nextGaussian() * 0.2),
                     (float)(0.2 + r.nextDouble() * 1.8),
                     (float)(r.nextGaussian() * 0.2),
                     (float)(Math.cos(a) * speed),
                     (float)(2.0 + r.nextDouble() * 3.0),
                     (float)(Math.sin(a) * speed),
                     (float)(0.08 + r.nextDouble() * 0.14),
                     (float)r.nextDouble(),
                     (float)(r.nextGaussian() * 700.0)
                  };
               }
               break;
            case "dragon":
               this.bits = new float[34][];

               for (int i = 0; i < this.bits.length; i++) {
                  double a = r.nextDouble() * Math.PI * 2.0;
                  double speed = 1.0 + r.nextDouble() * 2.6;
                  this.bits[i] = new float[]{
                     (float)(Math.cos(a) * 0.9),
                     0.05F,
                     (float)(Math.sin(a) * 0.9),
                     (float)(Math.cos(a) * speed),
                     (float)(3.5 + r.nextDouble() * 4.0),
                     (float)(Math.sin(a) * speed),
                     (float)(0.07 + r.nextDouble() * 0.12),
                     (float)r.nextDouble(),
                     (float)(r.nextGaussian() * 600.0)
                  };
               }
               break;
            case "reaper":
               this.bits = new float[40][];

               for (int i = 0; i < this.bits.length; i++) {
                  this.bits[i] = new float[]{
                     (float)(r.nextDouble() * Math.PI * 2.0),
                     0.2F + r.nextFloat() * 0.75F,
                     r.nextFloat() * 0.5F,
                     0.5F + r.nextFloat() * 0.7F,
                     r.nextFloat(),
                     0.08F + r.nextFloat() * 0.13F
                  };
               }
               break;
            case "blades":
               this.bits = new float[60][];

               for (int i = 0; i < this.bits.length; i++) {
                  Vector3f d = new Vector3f((float)r.nextGaussian(), Math.abs((float)r.nextGaussian()) * 0.8F, (float)r.nextGaussian()).normalize();
                  this.bits[i] = new float[]{d.x, d.y, d.z, 2.0F + r.nextFloat() * 3.5F, 0.03F + r.nextFloat() * 0.05F};
               }
               break;
            case "katana":
               this.bits = new float[52][];

               for (int i = 0; i < this.bits.length; i++) {
                  this.bits[i] = new float[]{
                     (float)r.nextGaussian() * 0.35F,
                     0.5F + r.nextFloat() * 1.3F,
                     (float)r.nextGaussian() * 0.3F,
                     (float)r.nextGaussian() * 1.5F,
                     0.8F + r.nextFloat() * 1.8F,
                     (float)r.nextGaussian() * 1.5F,
                     0.045F + r.nextFloat() * 0.045F,
                     r.nextFloat(),
                     r.nextFloat() * 360.0F
                  };
               }
               break;
            default:
               this.bits = null;
         }
      }
   }

   private record Skin(Identifier texture, boolean slim) {
   }
}
