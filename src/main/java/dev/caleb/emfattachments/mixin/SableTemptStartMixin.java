package dev.caleb.emfattachments.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.caleb.emfattachments.compat.SableDeckTemptation;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = WalkNodeEvaluator.class, priority = 1500)
public abstract class SableTemptStartMixin implements SableDeckTemptation.PathStart {
    @Unique private Pose3dc emfattachments$startPose;

    @Override
    public void emfattachments$setStartPose(Pose3dc pose) {
        emfattachments$startPose = pose;
    }

    @TargetHandler(mixin = "dev.ryanhcode.sable.mixin.entity.entity_pathfinding.WalkNodeEvaluatorMixin",
            name = "sable$init")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE",
            target = "Ldev/ryanhcode/sable/companion/math/Pose3d;transformPositionInverse(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;",
            remap = false), require = 1, allow = 1)
    private Vec3 emfattachments$pathStart(Pose3d current, Vec3 position, Operation<Vec3> original) {
        return emfattachments$startPose == null ? original.call(current, position)
                : emfattachments$startPose.transformPositionInverse(position);
    }
}
