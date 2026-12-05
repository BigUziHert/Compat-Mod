package dev.caleb.emfattachments.client;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WatutParticleAnchorTest {
    @Test void movingDeckKeepsTheScreenAtItsOwnerBetweenTicks() {
        Vec3 previousPlayer = new Vec3(18_000_000.125, 97.4, -21_000_000.625);
        Vec3 travel = new Vec3(16.25, -3.5, 9.125);
        Vec3 previousCamera = previousPlayer.add(4.25, 2.0, -3.75);
        Vec3 screenOffset = new Vec3(-0.65, 1.2, 0.55);
        // WATUT placed the particle before the player's last ship carry.
        Vec3 previousParticle = previousPlayer.subtract(travel).add(screenOffset);
        Vec3 currentParticle = previousPlayer.add(screenOffset);
        for (double partialTick : new double[]{0, 0.125, 0.5, 0.875, 1}) {
            Vec3 player = previousPlayer.add(travel.scale(partialTick));
            Vec3 nativeParticle = previousParticle.lerp(currentParticle, partialTick);
            Vec3 camera = previousCamera.add(travel.scale(partialTick));
            assertCenter(player, screenOffset, nativeParticle, camera);
        }
    }

    @Test void stationaryObserverSeesTheOwnerMoveEvenWithFrozenParticleHistory() {
        Vec3 previousPlayer = new Vec3(30.25, 74.5, -8.125);
        Vec3 currentPlayer = previousPlayer.add(-18, 1, 12);
        Vec3 camera = previousPlayer.add(-12.5, 2, 8.75);
        Vec3 statusOffset = new Vec3(0, 2.63, 0);
        // The idle indicator explicitly sets its previous and current positions equal.
        Vec3 frozenParticle = previousPlayer.add(statusOffset);
        for (double partialTick : new double[]{0, 0.25, 0.75, 1}) {
            assertCenter(previousPlayer.lerp(currentPlayer, partialTick), statusOffset, frozenParticle, camera);
        }
    }

    private static void assertCenter(Vec3 renderedPlayer, Vec3 offset, Vec3 nativeParticle, Vec3 camera) {
        Vec3 adjustedCamera = WatutParticleAnchor.adjustCamera(camera, renderedPlayer,
                offset.x, offset.y, offset.z, nativeParticle.x, nativeParticle.y, nativeParticle.z);
        Vec3 expected = renderedPlayer.add(offset).subtract(camera);
        // Both WATUT renderers cast to float *after* subtracting the camera in double precision.
        assertEquals(expected.x, (float) (nativeParticle.x - adjustedCamera.x), 1e-6);
        assertEquals(expected.y, (float) (nativeParticle.y - adjustedCamera.y), 1e-6);
        assertEquals(expected.z, (float) (nativeParticle.z - adjustedCamera.z), 1e-6);
    }
}
