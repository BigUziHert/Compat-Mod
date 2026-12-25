package dev.caleb.emfattachments.client;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Tick-only policy; rendering remains subject to Entity Culling's native visibility decisions. */
public final class SablePlayerOcclusion {
    private SablePlayerOcclusion() {}

    private static final Attachments<Entity, SubLevel> SABLE = new Attachments<>() {
        @Override public boolean isClientLiving(Entity entity) {
            return entity instanceof LivingEntity && entity.level() != null && entity.level().isClientSide;
        }

        @Override public boolean isPlayer(Entity entity) {
            return entity instanceof Player;
        }

        @Override public SubLevel tracking(Entity entity) {
            return Sable.HELPER.getTrackingSubLevel(entity);
        }

        @Override public SubLevel vehicle(Entity entity) {
            return Sable.HELPER.getVehicleSubLevel(entity);
        }

        @Override public SubLevel pendingPlotPosition(Entity entity) {
            // A remote movement packet can arrive before the first complete tick
            // assigns trackingSubLevel. Tick culling must not block that assignment.
            var plotPosition = ((EntityStickExtension) entity).sable$getPlotPosition();
            return plotPosition == null ? null : Sable.HELPER.getContaining(entity.level(), plotPosition);
        }

        @Override public SubLevel containing(Entity entity) {
            return Sable.HELPER.getContaining(entity);
        }

        @Override public boolean isRemoved(SubLevel support) {
            return support.isRemoved();
        }
    };

    public static boolean keepsFullTick(boolean original, Entity entity) {
        if (original) return true;
        if (SableReducedPlayerTick.canReduce(entity)) return false;
        if (SableReducedPlayerTick.needsTransitionTick(entity)) return true;
        return resolve(original, entity, SABLE);
    }

    // The shared, allocation-free resolver makes the lifetime and short-circuit
    // contract testable without constructing Minecraft's client singleton.
    static <E, S> boolean resolve(boolean original, E entity, Attachments<E, S> attachments) {
        if (original || !attachments.isClientLiving(entity)) return original;
        if (live(attachments.tracking(entity), attachments)) return true;
        // Entity Culling's basicTick runs aiStep but skips Sable's Entity.tick
        // projection. A mob left at its old world position can stay off camera
        // indefinitely. Ordinary mobs need no vehicle or containing-plot search.
        boolean player = attachments.isPlayer(entity);
        return (player && live(attachments.vehicle(entity), attachments))
                || live(attachments.pendingPlotPosition(entity), attachments)
                || (player && live(attachments.containing(entity), attachments));
    }

    private static <E, S> boolean live(S support, Attachments<E, S> attachments) {
        return support != null && !attachments.isRemoved(support);
    }

    interface Attachments<E, S> {
        boolean isClientLiving(E entity);
        boolean isPlayer(E entity);
        S tracking(E entity);
        S vehicle(E entity);
        S pendingPlotPosition(E entity);
        S containing(E entity);
        boolean isRemoved(S support);
    }
}
