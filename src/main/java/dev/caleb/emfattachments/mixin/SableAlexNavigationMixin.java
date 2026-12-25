package dev.caleb.emfattachments.mixin;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep Alex's async chunk cache from spanning a world position and a Sable plot. */
@Pseudo
@Mixin(targets = "com.github.alexthe666.alexsmobs.citadel.server.entity.pathfinding.raycoms.AdvancedPathNavigate",
        remap = false)
public abstract class SableAlexNavigationMixin extends GroundPathNavigation {
    @Unique private GroundPathNavigation emfattachments$deckNavigation;
    @Unique private SubLevel emfattachments$pathDeck;

    protected SableAlexNavigationMixin(Mob mob, Level level) {
        super(mob, level);
    }

    @Inject(method = "moveToXYZ", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private void emfattachments$planOnDeck(double x, double y, double z, double speed,
                                            CallbackInfoReturnable<Object> cir) {
        if (!(level instanceof ServerLevel)) return;
        var target = BlockPos.containing(x, y, z);
        if (!Sable.HELPER.isInPlotGrid(level, target.getX() >> 4, target.getZ() >> 4)) return;

        // A random stroll can outlive deck contact. Never start an async job
        // for a plot target, even if the plot has since unloaded.
        cir.setReturnValue(null);
        stop();
        var deck = Sable.HELPER.getTrackingSubLevel(mob);
        if (deck == null || deck.isRemoved() || deck != Sable.HELPER.getContaining(level, target)) return;

        // Sable's ground navigator plans in plot coordinates and projects each
        // waypoint as the ship moves. Alex's path conversion loses that flag.
        var navigation = new GroundPathNavigation(mob, level);
        if (navigation.moveTo(x, y, z, speed)) {
            emfattachments$deckNavigation = navigation;
            emfattachments$pathDeck = deck;
            path = navigation.getPath();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private void emfattachments$followDeckPath(CallbackInfo ci) {
        var navigation = emfattachments$deckNavigation;
        if (navigation == null) return;
        // A new goal, a stop or a dismount ends the temporary delegation.
        if (path != navigation.getPath() || navigation.isDone() || emfattachments$pathDeck.isRemoved()
                || Sable.HELPER.getTrackingSubLevel(mob) != emfattachments$pathDeck) {
            if (path == navigation.getPath()) path = null;
            emfattachments$deckNavigation = null;
            emfattachments$pathDeck = null;
            return;
        }
        navigation.tick();
        path = navigation.getPath();
        ci.cancel();
    }
}
