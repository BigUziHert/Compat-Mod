package dev.caleb.emfattachments.compat;

import net.neoforged.fml.ModList;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

/** Separates Core's height capability from its live user-controlled setting. */
public final class EmfSableCompatibility {
    private EmfSableCompatibility() {}

    public static boolean hasSteadyHeight() {
        return Availability.LINKED;
    }

    public static boolean steadyHeightEnabled() {
        return Availability.SUPPORTED && Core.enabled();
    }

    /** Older Core has no height feature or toggle. Newer Core's off switch also disables our fallback. */
    public static boolean allowDeckCorrection() {
        return !Availability.SUPPORTED || steadyHeightEnabled();
    }

    static boolean supportsVersion(ArtifactVersion version) {
        return version != null && version.compareTo(new DefaultArtifactVersion("2.4.0")) >= 0;
    }

    // Installed mod metadata is immutable. Delay linking Core's API until the
    // supported version has been discovered, then read its switches live.
    private static final class Availability {
        private static final ArtifactVersion VERSION = ModList.get().getModContainerById("emf_compat_core")
                .map(mod -> mod.getModInfo().getVersion()).orElse(null);
        private static final boolean SUPPORTED = supportsVersion(VERSION);
        private static final boolean LINKED = SUPPORTED && (!"2.4.0".equals(VERSION.toString())
                || sableHeightApiAvailable(strm.emfcompat.core.EMFCompatCore.class.getClassLoader()));
    }

    // Core 2.4.0 links these three public methods together and passes height through if any lookup fails.
    static boolean sableHeightApiAvailable(ClassLoader loader) {
        try {
            Class.forName("dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.EntityMovementExtension",
                    false, loader).getMethod("sable$getTrackingSubLevel");
            Class.forName("dev.ryanhcode.sable.sublevel.ClientSubLevel", false, loader)
                    .getMethod("renderPose", float.class);
            Class.forName("dev.ryanhcode.sable.companion.math.Pose3dc", false, loader)
                    .getMethod("transformPositionInverse", net.minecraft.world.phys.Vec3.class);
            return true;
        } catch (ReflectiveOperationException | LinkageError | SecurityException unavailable) {
            return false;
        }
    }

    private static final class Core {
        private static boolean enabled() {
            return strm.emfcompat.core.EMFCompatCore.isCompatEnabled()
                    && strm.emfcompat.core.EMFCompatConfig.getBoolean("core.sableSteadyHeight", true);
        }
    }
}
