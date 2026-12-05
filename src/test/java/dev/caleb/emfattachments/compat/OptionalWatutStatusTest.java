package dev.caleb.emfattachments.compat;

import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptionalWatutStatusTest {
    private static final Set<String> MIXINS = Set.of(
            "WatutStatusOwnerMixin", "WatutStatusParticleMixin", "WatutStatusRenderMixin");

    @Test void clientHooksRequireBothWatutAndSable() {
        for (String mixin : MIXINS) {
            assertTrue(enabled(mixin, Set.of("watut", "sable")), mixin);
            assertFalse(enabled(mixin, Set.of("sable")), mixin);
            assertFalse(enabled(mixin, Set.of("watut")), mixin);
            assertFalse(enabled(mixin, Set.of()), mixin);
        }
    }

    @Test void allStatusHooksRegisterOnlyOnTheClient() throws IOException {
        try (var input = getClass().getResourceAsStream("/emfattachments.mixins.json")) {
            assertNotNull(input);
            var config = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            for (String mixin : MIXINS) {
                var name = new JsonPrimitive(mixin);
                assertTrue(config.getAsJsonArray("client").contains(name), mixin);
                assertFalse(config.getAsJsonArray("mixins").contains(name), mixin);
            }
        }
    }

    private static boolean enabled(String mixin, Set<String> mods) {
        return new OptionalMixinPlugin(mods::contains)
                .shouldApplyMixin("unused", "dev.caleb.emfattachments.mixin." + mixin);
    }
}
