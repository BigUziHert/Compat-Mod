package dev.caleb.emfattachments.compat;

import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptionalVoiceChatNameTagTest {
    @Test void requiresVoiceChatAndSableIndependentlyOfWatut() {
        assertTrue(enabled(Set.of("voicechat", "sable")));
        assertFalse(enabled(Set.of("voicechat", "watut")));
        assertFalse(enabled(Set.of("sable", "watut")));
        assertFalse(enabled(Set.of()));
    }

    private static boolean enabled(Set<String> mods) {
        return new OptionalMixinPlugin(mods::contains).shouldApplyMixin(
                "de.maxhenkel.voicechat.voice.client.RenderEvents", "dev.caleb.emfattachments.mixin.VoiceChatNameTagMixin");
    }
}
