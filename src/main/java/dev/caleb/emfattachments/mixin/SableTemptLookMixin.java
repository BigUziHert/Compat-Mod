package dev.caleb.emfattachments.mixin;

import dev.caleb.emfattachments.compat.SableDeckTemptation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LookControl.class)
public abstract class SableTemptLookMixin implements SableDeckTemptation.Look {
    @Shadow @Final protected Mob mob;
    @Shadow protected int lookAtCooldown;
    @Shadow protected double wantedX;
    @Shadow protected double wantedY;
    @Shadow protected double wantedZ;
    @Unique private ServerPlayer emfattachments$temptingPlayer;

    @Override
    public void emfattachments$aimAtDeckPlayer(ServerPlayer player) {
        emfattachments$temptingPlayer = player;
    }

    @Inject(method = "setLookAt(DDDFF)V", at = @At("HEAD"), require = 1, allow = 1)
    private void emfattachments$replaceLookTarget(CallbackInfo ci) {
        emfattachments$temptingPlayer = null;
    }

    // TemptGoal updates every other tick. A cached world point would be several
    // blocks behind the player by the time LookControl uses it a second time.
    @Inject(method = "tick", at = @At("HEAD"), require = 1, allow = 1)
    private void emfattachments$refreshGaze(CallbackInfo ci) {
        var player = emfattachments$temptingPlayer;
        if (player == null) return;
        var deck = SableDeckTemptation.sharedDeck(mob, player);
        if (deck == null || player.isRemoved() || lookAtCooldown <= 1) emfattachments$temptingPlayer = null;
        if (deck == null || player.isRemoved() || lookAtCooldown <= 0) return;
        var target = SableDeckTemptation.playerAtMobPose(deck, player);
        wantedX = target.x;
        wantedY = target.y + player.getEyeHeight();
        wantedZ = target.z;
    }
}
