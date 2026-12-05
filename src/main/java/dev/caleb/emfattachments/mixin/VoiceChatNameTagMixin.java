package dev.caleb.emfattachments.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.caleb.emfattachments.client.SableSleepingPose;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.mixinhelpers.camera.camera_rotation.EntitySubLevelRotationHelper;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "de.maxhenkel.voicechat.voice.client.RenderEvents", remap = false)
public abstract class VoiceChatNameTagMixin {
    // The NeoForge name-tag event runs inside the dispatcher's rotated pose, before
    // Sable corrects the billboard in vanilla's separate renderNameTag call.
    @ModifyExpressionValue(method = "renderPlayerIcon", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;cameraOrientation()Lorg/joml/Quaternionf;"),
            require = 1, allow = 1)
    private Quaternionf emfattachments$faceCamera(Quaternionf camera,
            @Local(argsOnly = true) Player player, @Local(argsOnly = true) float partialTick) {
        if (!SableSleepingPose.keepsGeneralRotation(EntitySubLevelUtil.shouldKick(player), player)) return camera;
        Quaterniond orientation = EntitySubLevelRotationHelper.getEntityOrientation(player,
                subLevel -> ((ClientSubLevel) subLevel).renderPose(), partialTick, EntitySubLevelRotationHelper.Type.ENTITY);
        return emfattachments$billboard(camera, orientation);
    }

    @Unique
    private static Quaternionf emfattachments$billboard(Quaternionf camera, Quaterniondc orientation) {
        return orientation == null ? camera : new Quaternionf(orientation).conjugate().mul(camera);
    }
}
