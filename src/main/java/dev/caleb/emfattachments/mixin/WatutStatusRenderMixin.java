package dev.caleb.emfattachments.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.caleb.emfattachments.client.WatutParticleAnchor;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Dynamic screens override the renderer that WATUT uses for its typing and static icons.
@Mixin(targets = {"com.corosus.watut.particle.ParticleRotating", "com.corosus.watut.particle.ParticleDynamic"},
        remap = false)
public abstract class WatutStatusRenderMixin {
    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;getPosition()Lnet/minecraft/world/phys/Vec3;"),
            require = 1, allow = 1)
    private Vec3 emfattachments$followRenderedPlayer(Vec3 camera, @Local(argsOnly = true) float partialTick) {
        return ((WatutParticleAnchor) this).emfattachments$renderCamera(camera, partialTick);
    }
}
