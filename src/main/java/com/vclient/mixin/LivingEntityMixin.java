package com.vclient.mixin;

import com.vclient.module.AnimationsModule;
import com.vclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void vclient$swingDuration(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this != MinecraftClient.getInstance().player) {
            return;
        }
        AnimationsModule an = ModuleManager.animations;
        if (an != null && an.enabled) {
            cir.setReturnValue(Math.max(1, Math.round(cir.getReturnValue() * an.duration.f())));
        }
    }
}
