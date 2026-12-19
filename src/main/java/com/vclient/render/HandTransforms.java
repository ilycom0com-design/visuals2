package com.vclient.render;

import com.vclient.module.AnimationsModule;
import com.vclient.module.ModuleManager;
import com.vclient.module.ViewModelModule;
import com.vclient.util.Easing;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

/** Applied at the head of HeldItemRenderer.renderFirstPersonItem, before vanilla's own transforms. */
public final class HandTransforms {
    private HandTransforms() {
    }

    public static void apply(AbstractClientPlayerEntity player, Hand hand, float swing, MatrixStack ms) {
        boolean main = hand == Hand.MAIN_HAND;
        ViewModelModule vm = main ? ModuleManager.mainHand : ModuleManager.offHand;
        AnimationsModule an = ModuleManager.animations;

        Arm arm = main ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1.0f : -1.0f;
        // roughly where the hand sits in view space - rotations / scale pivot around it
        double px = 0.56 * side;
        double py = -0.52;
        double pz = -0.72;

        if (vm.enabled) {
            ms.translate(vm.x.smooth(), vm.y.smooth(), vm.z.smooth());
            ms.translate(px, py, pz);
            float s = (float) vm.scale.smooth();
            ms.scale(s, s, s);
            ms.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion((float) vm.rotX.smooth()));
            ms.multiply(Vector3f.POSITIVE_Y.getDegreesQuaternion((float) vm.rotY.smooth()));
            ms.multiply(Vector3f.POSITIVE_Z.getDegreesQuaternion((float) vm.rotZ.smooth()));
            ms.translate(-px, -py, -pz);
        }

        if (an.enabled && swing > 0.0f) {
            String mode = an.mode.get();
            float p = (float) Math.sin(swing * Math.PI);
            if (mode.equals("Whip")) {
                ms.translate(px, py, pz);
                ms.multiply(Vector3f.POSITIVE_Z.getDegreesQuaternion(-side * 28.0f * p));
                ms.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(-40.0f * p));
                ms.translate(-px, -py, -pz);
            } else if (mode.equals("Spin")) {
                float e = (float) Easing.inOutSine(swing);
                ms.translate(px, py, pz);
                ms.multiply(Vector3f.POSITIVE_Z.getDegreesQuaternion(360.0f * e * side));
                ms.translate(-px, -py, -pz);
            } else if (mode.equals("Poke")) {
                ms.translate(0.0, 0.0, -0.55 * p);
            }
        }
    }

    public static float swingProgress(float vanilla) {
        AnimationsModule an = ModuleManager.animations;
        if (an.enabled && an.mode.get().equals("Smooth")) {
            return (float) Easing.inOutSine(vanilla);
        }
        return vanilla;
    }

    public static float equipProgress(float vanilla) {
        AnimationsModule an = ModuleManager.animations;
        return an.enabled && an.noEquip.value ? 1.0f : vanilla;
    }
}
