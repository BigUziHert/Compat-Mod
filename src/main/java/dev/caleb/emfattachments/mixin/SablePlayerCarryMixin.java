package dev.caleb.emfattachments.mixin;

import dev.caleb.emfattachments.compat.SableDeckTemptation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class SablePlayerCarryMixin implements SableDeckTemptation.PlayerCarry {
    @Unique private int emfattachments$playerTick = Integer.MIN_VALUE;

    // Sable carries players at the beginning of ServerPlayer.tick. Other entities
    // may tick on either side of that call, especially after a player rejoins.
    @Inject(method = "tick", at = @At("TAIL"), require = 1, allow = 1)
    private void emfattachments$recordPlayerTick(CallbackInfo ci) {
        emfattachments$playerTick = ((ServerPlayer) (Object) this).serverLevel().getServer().getTickCount();
    }

    @Override
    public boolean emfattachments$carriedThisTick() {
        return emfattachments$playerTick == ((ServerPlayer) (Object) this).serverLevel().getServer().getTickCount();
    }
}
