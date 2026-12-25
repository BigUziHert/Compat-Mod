package dev.caleb.emfattachments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.caleb.emfattachments.compat.SableDeckTemptation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TemptGoal.class)
public abstract class SableTemptGoalMixin {
    @Shadow @Final protected PathfinderMob mob;
    @Shadow @Final private TargetingConditions targetingConditions;
    @Shadow @Final private boolean canScare;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1, allow = 1)
    private void emfattachments$markRangeCheck(CallbackInfo ci) {
        if (!canScare) ((SableDeckTemptation.Range) targetingConditions).emfattachments$markTemptation();
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/PathfinderMob;distanceToSqr(Lnet/minecraft/world/entity/Entity;)D"),
            require = 1, allow = 1)
    private double emfattachments$stopDistance(PathfinderMob actor, Entity target, Operation<Double> original) {
        var deck = canScare ? null : SableDeckTemptation.sharedDeck(actor, target);
        if (deck == null) return original.call(actor, target);
        return actor.position().distanceToSqr(SableDeckTemptation.playerAtMobPose(deck, target));
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/control/LookControl;setLookAt(Lnet/minecraft/world/entity/Entity;FF)V"),
            require = 1, allow = 1)
    private void emfattachments$followGaze(LookControl control, Entity target, float yaw, float pitch,
                                           Operation<Void> original) {
        original.call(control, target, yaw, pitch);
        if (!canScare && target instanceof ServerPlayer player && SableDeckTemptation.sharedDeck(mob, target) != null) {
            ((SableDeckTemptation.Look) control).emfattachments$aimAtDeckPlayer(player);
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;moveTo(Lnet/minecraft/world/entity/Entity;D)Z"),
            require = 1, allow = 1)
    private boolean emfattachments$followOnDeck(PathNavigation navigation, Entity target, double speed,
                                               Operation<Boolean> original) {
        var deck = canScare ? null : SableDeckTemptation.sharedDeck(mob, target);
        if (deck == null || !(navigation.getNodeEvaluator() instanceof SableDeckTemptation.PathStart start)) {
            return original.call(navigation, target, speed);
        }
        // Entity-target planning assumes both actors have moved. Give the planner
        // the player's plot coordinates and scope the start pose to this request.
        var goal = SableDeckTemptation.playerLocal(deck, target);
        start.emfattachments$setStartPose(deck.lastPose());
        try {
            boolean moving = navigation.moveTo(goal.x, goal.y, goal.z, speed);
            var path = navigation.getPath();
            if (moving && path != null && path.getNextNodeIndex() == 0 && path.getNodeCount() > 1
                    && SableDeckTemptation.occupiesStart(deck.lastPose().transformPositionInverse(mob.position()),
                            path.getEntityPosAtNode(mob, 0))) {
                path.advance();
            }
            return moving;
        } finally {
            start.emfattachments$setStartPose(null);
        }
    }
}
