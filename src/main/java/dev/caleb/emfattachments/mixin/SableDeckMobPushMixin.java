package dev.caleb.emfattachments.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.caleb.emfattachments.compat.SableDeckContact;
import dev.ryanhcode.sable.Sable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A mob carried earlier in the tick can overlap a neighbor's previous world position. */
@Mixin(value = LivingEntity.class, priority = 1500)
public abstract class SableDeckMobPushMixin {
    @Unique private int emfattachments$carriedTick = Integer.MIN_VALUE;

    // Sable records inherited velocity immediately after applying the deck movement.
    @TargetHandler(mixin = "dev.ryanhcode.sable.mixin.entity.entity_sublevel_collision.LivingEntityMixin",
            name = "sable$beforeAnimation")
    @Inject(method = "@MixinSquared:Handler", at = @At(value = "INVOKE",
            target = "Lorg/joml/Vector3d;set(DDD)Lorg/joml/Vector3d;", remap = false, shift = At.Shift.AFTER),
            require = 1, expect = 1, allow = 1)
    private void emfattachments$recordCarry(CallbackInfo ci) {
        if ((Object) this instanceof Mob mob && mob.level() instanceof ServerLevel level) {
            emfattachments$carriedTick = level.getServer().getTickCount();
        }
    }

    @WrapWithCondition(method = "pushEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;doPush(Lnet/minecraft/world/entity/Entity;)V"),
            require = 1, expect = 1, allow = 1)
    private boolean emfattachments$checkDeckContact(LivingEntity source, Entity other) {
        if (!(source instanceof Mob) || !(other instanceof Mob) || !(source.level() instanceof ServerLevel level)
                || source.isPassenger() || source.isVehicle() || other.isPassenger() || other.isVehicle()) return true;
        int tick = level.getServer().getTickCount();
        if (emfattachments$carriedTick != tick
                || ((SableDeckMobPushMixin) (Object) other).emfattachments$carriedTick != tick - 1) return true;
        var deck = Sable.HELPER.getTrackingSubLevel(source);
        if (deck == null || deck.isRemoved() || deck != Sable.HELPER.getTrackingSubLevel(other)) return true;
        return SableDeckContact.shouldPush(source.getBoundingBox(), source.position(), source.getPosition(0),
                other.getBoundingBox(), other.position(), deck.lastPose(), deck.logicalPose());
    }
}
