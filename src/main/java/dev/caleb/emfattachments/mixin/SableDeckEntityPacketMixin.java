package dev.caleb.emfattachments.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Use the deck pose that carried the mob to the world position being encoded. */
@Mixin(value = ServerEntity.class, priority = 1500)
public abstract class SableDeckEntityPacketMixin {
    @Shadow @Final private Entity entity;

    @TargetHandler(mixin = "dev.ryanhcode.sable.mixin.entity.entities_stick_sublevels.ServerEntityMixin",
            name = "sable$pre")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE",
            target = "Ldev/ryanhcode/sable/sublevel/SubLevel;lastPose()Ldev/ryanhcode/sable/companion/math/Pose3dc;",
            remap = false), require = 1, expect = 1, allow = 1)
    private Pose3dc emfattachments$deckPoseForMobPacket(SubLevel deck, Operation<Pose3dc> original) {
        // Responsive Knockback delays the tracker until after entity movement.
        // Using the previous inverse adds a second tick of ship motion on the client.
        if (entity instanceof LivingEntity && !(entity instanceof Player) && !entity.isPassenger()
                && !deck.isRemoved() && deck.getLevel() == entity.level()) {
            return deck.logicalPose();
        }
        return original.call(deck);
    }
}
