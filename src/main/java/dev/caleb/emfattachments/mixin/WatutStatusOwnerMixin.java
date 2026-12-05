package dev.caleb.emfattachments.mixin;

import com.corosus.watut.PlayerStatus;
import com.llamalad7.mixinextras.sugar.Local;
import dev.caleb.emfattachments.client.WatutParticleAnchor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.corosus.watut.PlayerStatusManagerClient", remap = false)
public abstract class WatutStatusOwnerMixin {
    // Both positions now include WATUT's chosen offset. Capture it before the
    // rest of the client tick can carry the player farther on the ship.
    @Inject(method = "tickOtherPlayerClient", at = @At("TAIL"), require = 1, allow = 1)
    private void emfattachments$bindStatusParticles(Player player, CallbackInfo ci,
                                                     @Local(ordinal = 0) PlayerStatus status) {
        if (status.getParticle() instanceof WatutParticleAnchor gui) gui.emfattachments$anchorTo(player);
        if (status.getParticleIdle() instanceof WatutParticleAnchor idle) idle.emfattachments$anchorTo(player);
    }
}
