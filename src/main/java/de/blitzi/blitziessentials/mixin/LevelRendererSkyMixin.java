package de.blitzi.blitziessentials.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.systems.RenderSystem;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.sky.CustomSkyRenderer;
import de.blitzi.blitziessentials.sky.SkyManager;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Custom Sky: ersetzt den Himmel-Pass und schaltet auf Wunsch die Wolken ab. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererSkyMixin {

    @Shadow @Final private LevelTargetBundle targets;
    @Shadow @Final private LevelRenderState levelRenderState;
    @Shadow private SkyRenderer skyRenderer;
    @Shadow private ClientLevel level;

    @Inject(method = "addSkyPass", at = @At("HEAD"), cancellable = true)
    private void blitzi$customSky(FrameGraphBuilder builder, Camera camera, GpuBufferSlice fog, CallbackInfo ci) {
        ClientLevel lvl = level;
        SkyRenderer vanilla = skyRenderer;
        if (vanilla == null || !CustomSkyRenderer.shouldRender(lvl, camera)) return;
        if (SkyManager.layers(lvl).isEmpty()) return; // noch nicht fertig erzeugt: so lange Vanilla-Himmel
        var state = levelRenderState.skyRenderState;
        FramePass pass = builder.addPass("blitzi_sky");
        targets.main = pass.readsAndWrites(targets.main);
        pass.executes(() -> {
            RenderSystem.setShaderFog(fog);
            CustomSkyRenderer.render(lvl, vanilla, state);
        });
        ci.cancel();
    }

    @Inject(method = "addCloudsPass", at = @At("HEAD"), cancellable = true)
    private void blitzi$noClouds(CallbackInfo ci) {
        if (!BlitziConfig.get().sky.clouds && SkyManager.active(level)) ci.cancel();
    }
}
