package dev.caleb.emfattachments.client;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public interface WatutParticleAnchor {
    void emfattachments$anchorTo(Player player);

    Vec3 emfattachments$renderCamera(Vec3 camera, float partialTick);

    // WATUT subtracts this origin from its interpolated particle coordinates before
    // emitting vertices. Translate that one draw without mutating the camera or particle.
    static Vec3 adjustCamera(Vec3 camera, Vec3 renderedPlayer, double offsetX, double offsetY, double offsetZ,
                             double particleX, double particleY, double particleZ) {
        return camera.add((particleX - renderedPlayer.x) - offsetX,
                (particleY - renderedPlayer.y) - offsetY, (particleZ - renderedPlayer.z) - offsetZ);
    }
}
