package dev.caleb.emfattachments.compat;

import dev.ryanhcode.sable.companion.math.Pose3d;
import java.util.Map;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SableDeckContactTest {
    private final Pose3d last = new Pose3d();
    private final Pose3d current = new Pose3d();

    @Test void fastDeckDoesNotPushASeparatedCowAtItsPreviousWorldPosition() {
        current.position().x = 4.8;
        assertFalse(push(Vec3.ZERO, new Vec3(4.8, 0, 0), new Vec3(4.6, 0, 0)));
        current.position().x = -4.8;
        assertFalse(push(Vec3.ZERO, new Vec3(-4.8, 0, 0), new Vec3(-4.6, 0, 0)));
    }

    @Test void rotatingDeckUsesBothPoses() {
        last.position().set(20, 0, 30);
        current.position().set(21, 0, 30);
        current.orientation().rotationY(Math.PI / 2);
        assertFalse(push(new Vec3(20, 0, 35), new Vec3(26, 0, 30), new Vec3(26.1, 0, 30)));
    }

    @Test void keepGenuineContactsBeforeAndAfterCarry() {
        current.position().x = .5;
        // Touching before the move, even if the source steps away.
        assertTrue(push(Vec3.ZERO, new Vec3(-.2, 0, 0), new Vec3(.6, 0, 0)));
        // A mob walked into contact on the moving deck.
        assertTrue(push(Vec3.ZERO, new Vec3(1, 0, 0), new Vec3(1.2, 0, 0)));
        current.position().x = 0;
        assertTrue(push(Vec3.ZERO, Vec3.ZERO, new Vec3(.5, 0, 0)));
    }

    private boolean push(Vec3 before, Vec3 after, Vec3 other) {
        return SableDeckContact.shouldPush(box(after), after, before, box(other), other, last, current);
    }

    private static AABB box(Vec3 p) {
        return new AABB(-.45, 0, -.45, .45, 1.4, .45).move(p);
    }

    @Test void deckPathfindingRequiresTheTestedSableAndAlexsMobsPair() {
        var fixture = new MixinDiscoveryFixture();
        for (String sable : new String[]{"absent", "2.0.6", "2.0.7", "2.0.8"}) {
            for (String alex : new String[]{"absent", "2.2.0", "2.3.0", "2.3.1"}) {
                var versions = Map.of("sable", new DefaultArtifactVersion(sable),
                        "alexsmobs", new DefaultArtifactVersion(alex));
                var selector = fixture.selector(mod -> versions.containsKey(mod)
                        && !versions.get(mod).toString().equals("absent"), (mod, v) -> true, versions);
                assertEquals(sable.equals("2.0.7") && alex.equals("2.3.0"), selector.shouldApplyMixin(
                        "com.github.alexthe666.alexsmobs.citadel.server.entity.pathfinding.raycoms.AdvancedPathNavigate",
                        "dev.caleb.emfattachments.mixin.SableAlexNavigationMixin"));
            }
        }
    }

    @Test void packetCorrectionRequiresBothVersionsWhilePushAndHeadingOnlyNeedSable() {
        var fixture = new MixinDiscoveryFixture();
        for (String sable : new String[]{"absent", "2.0.6", "2.0.7", "2.0.8"}) {
            for (String knockback : new String[]{"absent", "1.1", "1.2"}) {
                var versions = Map.of("sable", new DefaultArtifactVersion(sable),
                        "responsiveknockback", new DefaultArtifactVersion(knockback));
                var selector = fixture.selector(mod -> versions.containsKey(mod)
                        && !versions.get(mod).toString().equals("absent"), (mod, v) -> true, versions);
                String pkg = "dev.caleb.emfattachments.mixin.";
                assertEquals(sable.equals("2.0.7") && knockback.equals("1.1"),
                        selector.shouldApplyMixin("net.minecraft.server.level.ServerEntity",
                                pkg + "SableDeckEntityPacketMixin"));
                assertEquals(sable.equals("2.0.7"), selector.shouldApplyMixin("net.minecraft.world.entity.LivingEntity",
                        pkg + "SableDeckMobPushMixin"));
                assertEquals(sable.equals("2.0.7"), selector.shouldApplyMixin("net.minecraft.world.entity.LivingEntity",
                        pkg + "SableDeckHeadingMixin"));
                assertEquals(sable.equals("2.0.7"), selector.shouldApplyMixin(
                        "net.minecraft.world.entity.ai.navigation.PathNavigation", pkg + "SableDeckWaypointMixin"));
            }
        }
    }
}
