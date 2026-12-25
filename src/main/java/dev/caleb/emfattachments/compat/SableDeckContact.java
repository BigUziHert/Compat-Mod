package dev.caleb.emfattachments.compat;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SableDeckContact {
    private SableDeckContact() {}

    /** Keep contacts at either end of the deck movement. Neither entity is repositioned. */
    public static boolean shouldPush(AABB movedBox, Vec3 moved, Vec3 previous, AABB waitingBox, Vec3 waiting,
                                     Pose3dc last, Pose3dc current) {
        if (movedBox.move(previous.subtract(moved)).intersects(waitingBox)) return true;
        Vec3 carried = current.transformPosition(last.transformPositionInverse(waiting));
        return movedBox.intersects(waitingBox.move(carried.subtract(waiting)));
    }
}
