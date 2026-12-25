package dev.caleb.emfattachments.compat;

import net.minecraft.util.Mth;
import org.joml.Quaterniondc;

/** Signed change in horizontal facing between two successive physics poses. */
public final class SableDeckHeading {
    private SableDeckHeading() {}

    public static float delta(Quaterniondc previous, Quaterniondc current) {
        // World-up twist of current * conjugate(previous). Minecraft yaw has
        // the opposite sign to JOML rotation around +Y.
        double y = current.y() * previous.w() - current.w() * previous.y()
                + current.x() * previous.z() - current.z() * previous.x();
        double w = current.dot(previous);
        if (!Double.isFinite(y) || !Double.isFinite(w) || y * y + w * w < 1e-12) return 0;
        return (float) Mth.wrapDegrees(-2.0 * Math.toDegrees(Math.atan2(y, w)));
    }
}
