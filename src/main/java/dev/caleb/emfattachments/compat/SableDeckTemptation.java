package dev.caleb.emfattachments.compat;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.phys.Vec3;

/** During goal selection the mob hasn't travelled yet, but the player may have already ticked. */
public final class SableDeckTemptation {
    private SableDeckTemptation() {}

    public interface PlayerCarry {
        boolean emfattachments$carriedThisTick();
    }

    public interface Range {
        void emfattachments$markTemptation();
    }

    public interface PathStart {
        void emfattachments$setStartPose(Pose3dc pose);
    }

    public interface Look {
        void emfattachments$aimAtDeckPlayer(ServerPlayer player);
    }

    public static SubLevel sharedDeck(Entity follower, Entity target) {
        if (!(follower instanceof Mob mob) || !(target instanceof ServerPlayer)
                || !(mob.level() instanceof ServerLevel level) || target.level() != level
                || !mob.onGround() || mob.isPassenger() || mob.isVehicle() || target.isPassenger()
                || !(mob.getNavigation() instanceof GroundPathNavigation)) return null;
        var deck = Sable.HELPER.getTrackingSubLevel(mob);
        if (deck == null || deck.isRemoved() || deck.getLevel() != level) return null;
        return deck == Sable.HELPER.getTrackingSubLevel(target) ? deck : null;
    }

    public static Vec3 playerLocal(SubLevel deck, Entity player) {
        boolean carried = ((PlayerCarry) player).emfattachments$carriedThisTick();
        return localPosition(deck.lastPose(), deck.logicalPose(), player.position(), carried);
    }

    static Vec3 localPosition(Pose3dc previous, Pose3dc current, Vec3 position, boolean carried) {
        return (carried ? current : previous).transformPositionInverse(position);
    }

    public static Vec3 playerAtMobPose(SubLevel deck, Entity player) {
        return deck.lastPose().transformPosition(playerLocal(deck, player));
    }

    // A cow can be 0.49 blocks past the centre of its own block. Vanilla's
    // 0.45 tolerance would make it turn back on every fresh route.
    public static boolean occupiesStart(Vec3 feet, Vec3 start) {
        return Math.abs(feet.x - start.x) <= 0.5 && Math.abs(feet.z - start.z) <= 0.5
                && Math.abs(feet.y - start.y) < 1;
    }
}
