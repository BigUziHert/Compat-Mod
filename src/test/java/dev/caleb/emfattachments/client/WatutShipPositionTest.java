package dev.caleb.emfattachments.client;

import dev.ryanhcode.sable.companion.math.Pose3d;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WatutShipPositionTest {
    @Test void followsTheDeckArcWhileThePlayerWalksDuringFastFlight() {
        Pose3d last = new Pose3d();
        last.position().set(100, 80, 200);
        Pose3d current = new Pose3d();
        current.position().set(140, 92, 208);
        current.orientation().rotateY(Math.PI / 2);

        // The player walks four blocks out along the deck while it turns underneath them.
        Vec3 previousPlayer = new Vec3(110, 80, 200);
        Vec3 currentPlayer = new Vec3(140, 92, 194);
        for (float tick : new float[]{0, 0.25f, 0.5f, 1}) {
            Pose3d rendered = new Pose3d();
            rendered.position().set(100 + 40 * tick, 80 + 12 * tick, 200 + 8 * tick);
            double angle = tick * Math.PI / 2;
            rendered.orientation().rotateY(angle);
            Vec3 result = WatutShipPosition.deckPosition(last, current, rendered, previousPlayer, currentPlayer, tick);
            double radius = 10 + 4 * tick;
            assertEquals(rendered.position().x + radius * Math.cos(angle), result.x, 1e-8);
            assertEquals(rendered.position().y, result.y, 1e-8);
            assertEquals(rendered.position().z - radius * Math.sin(angle), result.z, 1e-8);
        }
    }
}
