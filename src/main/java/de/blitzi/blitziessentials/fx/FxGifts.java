package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Geschenke-Explosion: kleine Päckchen mit goldener Schleife fliegen auf, drehen sich, fallen und schrumpfen. */
public class FxGifts implements Fx {

    /** Ein Päckchen: Ursprung = Mitte, 8×8×8 Pixel. Hauptfarbe = Papier. */
    private static final VoxelModel GIFT = VoxelModel.builder()
            .p(-4, -4, -4, 8, 8, 8)
            .c(0xF2C23A, -1, -4.05f, -4.05f, 2, 8.1f, 8.1f)
            .c(0xF2C23A, -4.05f, -4.05f, -1, 8.1f, 8.1f, 2)
            .c(0xF2C23A, -3, -5.6f, -0.8f, 2.4f, 1.6f, 1.6f)
            .c(0xF2C23A, 0.6f, -5.6f, -0.8f, 2.4f, 1.6f, 1.6f)
            .c(0xD9A520, -0.9f, -5.2f, -0.9f, 1.8f, 1.2f, 1.8f)
            .build();

    private static final class Gift {
        Vec3 pos, prev, vel;
        float rotX, rotY, spinX, spinY, size;
        int color;
    }

    private final List<Gift> gifts = new ArrayList<>();
    private final int duration;
    private int age;

    public FxGifts(Vec3 center, int[] colors, int durationTicks) {
        this.duration = durationTicks;
        RandomSource r = RandomSource.create();
        int n = 9;
        for (int i = 0; i < n; i++) {
            Gift g = new Gift();
            g.pos = g.prev = center;
            double a = Math.PI * 2 * i / n + r.nextDouble() * 0.4;
            double out = 0.12 + r.nextDouble() * 0.08;
            g.vel = new Vec3(Math.cos(a) * out, 0.3 + r.nextDouble() * 0.15, Math.sin(a) * out);
            g.size = 0.7f + r.nextFloat() * 0.5f;
            g.spinX = (r.nextFloat() - 0.5f) * 30;
            g.spinY = (r.nextFloat() - 0.5f) * 30;
            g.color = colors[i % colors.length];
            gifts.add(g);
        }
    }

    @Override
    public boolean tick() {
        for (Gift g : gifts) {
            g.prev = g.pos;
            g.pos = g.pos.add(g.vel);
            g.vel = g.vel.scale(0.93).add(0, -0.03, 0);
            g.rotX += g.spinX;
            g.rotY += g.spinY;
        }
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
        float t = (age + ctx.partialTick()) / duration;
        float shrink = t < 0.7f ? 1f : 1f - (t - 0.7f) / 0.3f;
        PoseStack pose = ctx.pose();
        for (Gift g : gifts) {
            Vec3 p = g.prev.lerp(g.pos, ctx.partialTick());
            pose.pushPose();
            ctx.translateTo(p);
            pose.mulPose(Axis.YP.rotationDegrees(g.rotY));
            pose.mulPose(Axis.XP.rotationDegrees(g.rotX));
            float s = g.size * shrink;
            pose.scale(s, s, s);
            GIFT.reset();
            GIFT.render(pose, ctx.collector(), FxDraw.lightAt(ctx, p), VoxelModel.Colors.of(g.color), 1f);
            pose.popPose();
        }
    }
}
