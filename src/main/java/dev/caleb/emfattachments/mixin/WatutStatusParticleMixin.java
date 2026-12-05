package dev.caleb.emfattachments.mixin;

import dev.caleb.emfattachments.client.WatutParticleAnchor;
import dev.caleb.emfattachments.client.WatutShipPosition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "com.corosus.watut.particle.ParticleRotating", remap = false)
public abstract class WatutStatusParticleMixin extends TextureSheetParticle implements WatutParticleAnchor {
    @Unique private Player emfattachments$owner;
    @Unique private double emfattachments$offsetX;
    @Unique private double emfattachments$offsetY;
    @Unique private double emfattachments$offsetZ;

    protected WatutStatusParticleMixin(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public void emfattachments$anchorTo(Player player) {
        emfattachments$owner = player;
        emfattachments$offsetX = x - player.getX();
        emfattachments$offsetY = y - player.getY();
        emfattachments$offsetZ = z - player.getZ();
    }

    @Override
    public Vec3 emfattachments$renderCamera(Vec3 camera, float partialTick) {
        if (emfattachments$owner == null) return camera;
        Vec3 player = WatutShipPosition.renderPosition(emfattachments$owner, partialTick);
        if (player == null) return camera;
        return WatutParticleAnchor.adjustCamera(camera, player,
                emfattachments$offsetX, emfattachments$offsetY, emfattachments$offsetZ,
                Mth.lerp(partialTick, xo, x), Mth.lerp(partialTick, yo, y), Mth.lerp(partialTick, zo, z));
    }
}
