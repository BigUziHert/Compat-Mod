package dev.caleb.emfattachments.compat;

import java.util.List;
import java.util.Map;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MobRagdollEmfLocatorTest {
    private static final String MIXIN = "dev.caleb.emfattachments.mixin.MobRagdollEmfLocatorMixin";
    private static final String EXTRACTOR = "dev.leo.sableplayerragdoll.mob.model.RenderedModelExtractor";

    @Test
    void requiresEmfAndAnAuditedRagdollExtractor() {
        var discovery = new MixinDiscoveryFixture();
        for (String version : List.of("0.7.2", "0.7.5", "0.8.1")) {
            var versions = Map.of("sable_player_ragdoll", new DefaultArtifactVersion(version));
            var withEmf = discovery.selector(id -> id.equals("entity_model_features") || versions.containsKey(id),
                    (id, minimum) -> false, versions);
            assertTrue(withEmf.shouldApplyMixin(EXTRACTOR, MIXIN), version);
            var withoutEmf = discovery.selector(versions::containsKey, (id, minimum) -> false, versions);
            assertFalse(withoutEmf.shouldApplyMixin(EXTRACTOR, MIXIN), version);
        }
        var unverified = Map.of("sable_player_ragdoll", new DefaultArtifactVersion("0.8.2"));
        assertFalse(discovery.selector(id -> true, (id, minimum) -> true, unverified)
                .shouldApplyMixin(EXTRACTOR, MIXIN));
        assertFalse(discovery.selector(id -> true, (id, minimum) -> true, Map.of())
                .shouldApplyMixin(EXTRACTOR, MIXIN));
    }
}
