package dev.caleb.emfattachments.compat;

import org.joml.Quaterniond;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SableDeckHeadingTest {
    private static Quaterniond yaw(double degrees) {
        return new Quaterniond().rotationY(Math.toRadians(degrees));
    }

    @Test void minecraftYawIsOppositeToPositiveRotationAroundWorldY() {
        assertEquals(-90, SableDeckHeading.delta(yaw(0), yaw(90)), 1e-5);
        assertEquals(30, SableDeckHeading.delta(yaw(120), yaw(90)), 1e-5);
    }

    @Test void crossingNorthOrChangingQuaternionSignDoesNotCauseAFullTurn() {
        assertEquals(-2, SableDeckHeading.delta(yaw(179), yaw(-179)), 1e-5);
        assertEquals(2, SableDeckHeading.delta(yaw(-179), yaw(179)), 1e-5);
        assertEquals(0, SableDeckHeading.delta(yaw(30), yaw(390)), 1e-5);
    }

    @Test void worldYawIsIndependentOfAnExistingBankOrPitch() {
        var tilted = yaw(25).rotateX(.3).rotateZ(-.45);
        assertEquals(-7, SableDeckHeading.delta(tilted, yaw(7).mul(tilted)), 1e-5);
        assertEquals(0, SableDeckHeading.delta(tilted, new Quaterniond().rotationX(.2).mul(tilted)), 1e-5);
        assertEquals(0, SableDeckHeading.delta(tilted, new Quaterniond().rotationZ(.5).mul(tilted)), 1e-5);
    }

    @Test void noHorizontalTurnForDegenerateOrInvalidOrientation() {
        assertEquals(0, SableDeckHeading.delta(yaw(0), new Quaterniond().rotationX(Math.PI)));
        assertEquals(0, SableDeckHeading.delta(yaw(0), new Quaterniond(0, Double.NaN, 0, 1)));
    }
}
