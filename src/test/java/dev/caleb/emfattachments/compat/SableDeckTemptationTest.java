package dev.caleb.emfattachments.compat;

import dev.ryanhcode.sable.companion.math.Pose3d;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SableDeckTemptationTest {
    private final Pose3d last = new Pose3d();
    private final Pose3d current = new Pose3d();

    @Test void playerAndCowUseTheSameDeckCoordinatesInEitherTickOrder() {
        var origin = new Vec3(20481032, 129, 20493320);
        last.rotationPoint().set(origin.x, origin.y, origin.z);
        current.rotationPoint().set(last.rotationPoint());
        last.position().set(25, 90, -40);
        last.orientation().rotationY(Math.toRadians(179));
        current.position().set(29.8, 90, -40);
        current.orientation().rotationY(Math.toRadians(-178));
        var target = origin.add(4, 0, -3);
        var before = last.transformPosition(target);
        var after = current.transformPosition(target);
        assertTrue(before.distanceTo(after) > 4);
        assertEquals(0, target.distanceTo(SableDeckTemptation.localPosition(last, current, before, false)), 1e-7);
        assertEquals(0, target.distanceTo(SableDeckTemptation.localPosition(last, current, after, true)), 1e-7);
    }

    @Test void fastTranslationDoesNotDropAnInRangeTargetOrReverseTheLookDirection() {
        current.position().x = 4.8;
        var cow = Vec3.ZERO;
        var ahead = new Vec3(7, 0, 0);
        var behind = new Vec3(-2, 0, 0);
        assertTrue(current.transformPosition(ahead).distanceTo(cow) > 10);
        assertTrue(current.transformPosition(behind).x > 0);
        for (var target : new Vec3[]{ahead, behind, new Vec3(11, 0, 0)}) {
            var local = SableDeckTemptation.localPosition(last, current, current.transformPosition(target), true);
            var aligned = last.transformPosition(local);
            assertEquals(target.x, aligned.x, 1e-7);
            assertEquals(target.distanceTo(cow) < 2.5, aligned.distanceTo(cow) < 2.5);
            assertEquals(target.distanceTo(cow) <= 10, aligned.distanceTo(cow) <= 10);
        }
    }

    @Test void aReplannedRouteDoesNotTurnTheCowBackToTheCentreOfItsOwnBlock() {
        var start = new Vec3(-1, 0, 3);
        assertTrue(SableDeckTemptation.occupiesStart(new Vec3(-0.506, 0, 2.993), start));
        assertTrue(SableDeckTemptation.occupiesStart(start.add(-0.49, 0, 0.49), start));
        assertFalse(SableDeckTemptation.occupiesStart(start.add(0.51, 0, 0), start));
        assertFalse(SableDeckTemptation.occupiesStart(start.add(0, 1, 0), start));
    }

    @Test void temptationHooksRequireTheSameSableVersion() {
        var fixture = new MixinDiscoveryFixture();
        for (String version : new String[]{"absent", "2.0.6", "2.0.7", "2.0.8"}) {
            var selector = fixture.selector(mod -> mod.equals("sable") && !version.equals("absent"),
                    (mod, v) -> true, Map.of("sable", new DefaultArtifactVersion(version)));
            for (String hook : new String[]{"PlayerCarry", "TemptGoal", "TemptLook", "TemptRange", "TemptStart"}) {
                assertEquals(version.equals("2.0.7"), selector.shouldApplyMixin("unused",
                        "dev.caleb.emfattachments.mixin.Sable" + hook + "Mixin"));
            }
        }
    }
}
