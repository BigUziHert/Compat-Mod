package dev.caleb.emfattachments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.leo.sableplayerragdoll.mob.model.ExtractedMobModel.PartRole;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.models.parts.EMFModelPartCustom;

@Mixin(targets = "dev.leo.sableplayerragdoll.mob.model.RenderedModelExtractor", remap = false)
public abstract class MobRagdollEmfLocatorMixin {
    // An EMF animation locator has no physical surface. Keep it in the model hierarchy as an
    // attachment so Ragdolls cannot turn it into an eight-pixel collider with its glass fallback.
    @WrapOperation(method = "collectPart", at = @At(value = "INVOKE",
            target = "Ldev/leo/sableplayerragdoll/mob/model/RenderedModelExtractor;inferAttachment(Ljava/lang/String;Ldev/leo/sableplayerragdoll/mob/model/ExtractedMobModel$PartRole;Ljava/util/List;)Z"),
            require = 1, allow = 1)
    private static boolean emfattachments$classifyLocator(String name, PartRole role, List<?> boxes,
            Operation<Boolean> original, @Local(argsOnly = true) ModelPart part) {
        return (boxes.isEmpty() && part instanceof EMFModelPartCustom) || original.call(name, role, boxes);
    }
}
