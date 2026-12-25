package dev.caleb.emfattachments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.caleb.emfattachments.compat.SableDeckTemptation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TargetingConditions.class)
public abstract class SableTemptRangeMixin implements SableDeckTemptation.Range {
    @Unique private boolean emfattachments$temptation;

    @Override
    public void emfattachments$markTemptation() {
        emfattachments$temptation = true;
    }

    // Only the private copy owned by TemptGoal opts in. Preserve vanilla's
    // selector, visibility multiplier, range and other mods' targeting checks.
    @WrapOperation(method = "test", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;distanceToSqr(DDD)D"), require = 1, allow = 1)
    private double emfattachments$testRange(LivingEntity entity, double x, double y, double z,
                                            Operation<Double> original, LivingEntity source, LivingEntity target) {
        if (emfattachments$temptation) {
            var deck = SableDeckTemptation.sharedDeck(source, target);
            if (deck != null) return source.position().distanceToSqr(SableDeckTemptation.playerAtMobPose(deck, target));
        }
        return original.call(entity, x, y, z);
    }
}
