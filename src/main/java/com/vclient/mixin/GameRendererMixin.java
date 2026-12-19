package com.vclient.mixin;

import com.vclient.module.ModuleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void vclient$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        // only the world projection (changingFov = true), so the held item is not magnified
        if (!changingFov || ModuleManager.zoom == null) {
            return;
        }
        double factor = ModuleManager.zoom.currentFactor();
        if (Math.abs(factor - 1.0) > 0.001) {
            cir.setReturnValue(cir.getReturnValue() / factor);
        }
    }
}
