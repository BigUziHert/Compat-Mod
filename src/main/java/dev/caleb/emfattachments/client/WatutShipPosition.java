package dev.caleb.emfattachments.client;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class WatutShipPosition {
    private WatutShipPosition() {}

    /** World origin for WATUT's player-relative offset at the current render frame. */
    public static @Nullable Vec3 renderPosition(Player player, float partialTick) {
        if (player.isRemoved() || player.level() != Minecraft.getInstance().level) return null;

        SubLevel plot = Sable.HELPER.getContaining(player);
        SubLevel support = plot;
        if (support == null) {
            support = player.isPassenger() ? Sable.HELPER.getVehicleSubLevel(player)
                    : Sable.HELPER.getTrackingSubLevel(player);
        }
        // A sleeper can lose deck contact while the bed is still on the moving ship.
        // LevelRenderer then draws the body using ordinary world-space interpolation.
        if (support == null && player.isSleeping() && SableSleepingPose.hasLiveShipBed(player)) {
            return new Vec3(player.xOld, player.yOld, player.zOld).lerp(player.position(), partialTick);
        }
        if (!(support instanceof ClientSubLevel ship) || ship.isRemoved() || ship.getLevel() != player.level()) {
            return null;
        }

        // LevelRenderer uses xOld for the body. The camera's xo can differ on a moving deck.
        Vec3 previous = new Vec3(player.xOld, player.yOld, player.zOld);
        Vec3 current = player.position();
        if (plot != null) {
            return ship.renderPose(partialTick).transformPosition(previous.lerp(current, partialTick));
        }
        if (player.isPassenger()) {
            // Sable projects the rider into the world during positionRider, then draws around
            // the interpolated eye. Keep WATUT's world-space offset relative to that pivot.
            SubLevel tracking = Sable.HELPER.getTrackingSubLevel(player);
            if (tracking != null && tracking != ship) return null;
            Vec3 eyeCorrection = Sable.HELPER.getEyePositionInterpolated(player, partialTick)
                    .subtract(player.getEyePosition(partialTick));
            return previous.lerp(current, partialTick).add(eyeCorrection);
        }
        return deckPosition(ship.lastPose(), ship.logicalPose(), ship.renderPose(partialTick),
                previous, current, partialTick);
    }

    static Vec3 deckPosition(Pose3dc last, Pose3dc current, Pose3dc rendered,
                             Vec3 previousPlayer, Vec3 currentPlayer, float partialTick) {
        Vec3 previousLocal = last.transformPositionInverse(previousPlayer);
        Vec3 currentLocal = current.transformPositionInverse(currentPlayer);
        return rendered.transformPosition(previousLocal.lerp(currentLocal, partialTick));
    }
}
