package dev.caleb.emfattachments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** During AI the mob still stands at the previous deck pose. Sable carries it later in travel. */
@Mixin(PathNavigation.class)
public abstract class SableDeckWaypointMixin {
    @Shadow @Final protected Mob mob;
    @Shadow protected Path path;
    @Shadow protected float maxDistanceToWaypoint;
    @Shadow protected abstract Vec3 getTempMobPos();
    @Shadow protected abstract void doStuckDetection(Vec3 position);

    @Unique
    private SubLevel emfattachments$waypointDeck() {
        if (!((Object) this instanceof GroundPathNavigation) || !(mob.level() instanceof ServerLevel level)
                || !mob.onGround() || mob.isPassenger() || mob.isVehicle() || path == null || path.isDone()) return null;
        var deck = Sable.HELPER.getTrackingSubLevel(mob);
        if (deck == null || deck.isRemoved() || deck.getLevel() != level) return null;
        return deck == Sable.HELPER.getContaining(level, path.getNextNode().asBlockPos()) ? deck : null;
    }

    // Test the original waypoint in deck space. Rounding a projected block
    // and then adding half the mob's width in world axes fails on turns.
    @Inject(method = "followThePath", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/pathfinder/Path;getNextNodePos()Lnet/minecraft/core/BlockPos;"),
            cancellable = true, require = 1, allow = 1)
    private void emfattachments$checkDeckWaypoint(CallbackInfo ci) {
        var deck = emfattachments$waypointDeck();
        if (deck == null) return;
        Vec3 feet = deck.lastPose().transformPositionInverse(mob.position());
        Vec3 next = path.getEntityPosAtNode(mob, path.getNextNodeIndex());
        if (Math.abs(feet.x - next.x) <= maxDistanceToWaypoint
                && Math.abs(feet.z - next.z) <= maxDistanceToWaypoint && Math.abs(feet.y - next.y) < 1) {
            path.advance();
        }
        doStuckDetection(getTempMobPos());
        ci.cancel();
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/pathfinder/Path;getNextEntityPos(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/Vec3;"),
            require = 2, allow = 2)
    private Vec3 emfattachments$steerOnDeck(Path route, Entity entity, Operation<Vec3> original) {
        var deck = emfattachments$waypointDeck();
        if (deck == null) return original.call(route, entity);
        return deck.lastPose().transformPosition(route.getEntityPosAtNode(entity, route.getNextNodeIndex()));
    }
}
