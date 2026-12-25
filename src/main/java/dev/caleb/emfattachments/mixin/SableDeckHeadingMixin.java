package dev.caleb.emfattachments.mixin;

import dev.caleb.emfattachments.compat.SableDeckHeading;
import dev.ryanhcode.sable.Sable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class SableDeckHeadingMixin {
    // Vanilla has saved last tick's angles. Apply just this turn before the
    // entity chooses its own movement and look targets for the new tick.
    @Inject(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;aiStep()V"),
            require = 1, expect = 1, allow = 1)
    private void emfattachments$turnWithDeck(CallbackInfo ci) {
        var actor = (LivingEntity) (Object) this;
        if (!(actor.level() instanceof ServerLevel level) || !actor.onGround()
                || !(actor instanceof Mob || actor instanceof ArmorStand stand && !stand.isMarker() && !stand.isNoGravity())
                || actor.isPassenger() || actor.isVehicle() || !actor.isAlive() || actor.isSleeping()) return;
        var deck = Sable.HELPER.getTrackingSubLevel(actor);
        if (deck == null || deck.isRemoved() || deck.getLevel() != level) return;
        float turn = SableDeckHeading.delta(deck.lastPose().orientation(), deck.logicalPose().orientation());
        if (turn == 0) return;
        // Preserve relative gaze and pitch. ArmorStand's setters also overwrite
        // interpolation history, so update only the current angles here.
        actor.setYRot(Mth.wrapDegrees(actor.getYRot() + turn));
        actor.yBodyRot = Mth.wrapDegrees(actor.yBodyRot + turn);
        actor.yHeadRot = Mth.wrapDegrees(actor.yHeadRot + turn);
    }
}
