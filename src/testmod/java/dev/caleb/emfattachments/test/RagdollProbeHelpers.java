package dev.caleb.emfattachments.test;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.caleb.emfattachments.test.mixin.ArtificeRagdollSnapshotAccess;
import dev.leo.sableplayerragdoll.block.RagdollBlocks;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Sable 0.7.5 moved stored render inputs from a single map to the physical part. */
public final class RagdollProbeHelpers {
    private static final String STORED = "renderFromStored(Ldev/leo/sableplayerragdoll/block/entity/RagdollPartBlockEntity$BodyPart;";
    private static final String RENDER_ARGS = "Lnet/minecraft/world/entity/LivingEntity;"
            + "Lnet/minecraft/client/renderer/entity/RenderLayerParent;Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;IF)V";
    public static final String STORED_BLOCK = STORED + "Ldev/leo/sableplayerragdoll/block/entity/RagdollPartBlockEntity;" + RENDER_ARGS;
    public static final String STORED_MAP = STORED + "Ljava/util/Map;" + RENDER_ARGS;

    private RagdollProbeHelpers() {}

    static Method helper(String name, boolean stored) throws ReflectiveOperationException {
        Class<?> helper = Class.forName("dev.leo.sableplayerragdoll.neoforge.client." + name);
        Method method = stored
                ? helper.getDeclaredMethod("renderFromStored", BodyPart.class,
                        TestOptionalMixinPlugin.blockSnapshots() ? RagdollPartBlockEntity.class : Map.class,
                        LivingEntity.class, RenderLayerParent.class, PoseStack.class, MultiBufferSource.class, int.class, float.class)
                : helper.getDeclaredMethod("render", BodyPart.class, LivingEntity.class, RenderLayerParent.class,
                        PoseStack.class, MultiBufferSource.class, int.class, float.class);
        method.setAccessible(true);
        return method;
    }

    record Snapshot(RagdollPartBlockEntity block, boolean storesOptions) {
        Object accessories() { return storesOptions ? block : block.getAccessoriesItems(); }
        Object curios() { return storesOptions ? block : block.getCurioItems(); }
    }

    static Snapshot snapshot(Player owner, BodyPart part, String slot, String curioSlot,
            List<ItemStack> normal, List<ItemStack> cosmetic, List<Boolean> flags) {
        var block = new RagdollPartBlockEntity(BlockPos.ZERO, RagdollBlocks.ragdollPartDefaultState());
        block.configure(part, owner.getGameProfile());
        block.setCurioItems(curioSlot, normal);
        boolean storesOptions = TestOptionalMixinPlugin.blockSnapshots();
        if (storesOptions) {
            block.setAccessoriesItems(slot, normal);
            var snapshot = (ArtificeRagdollSnapshotAccess) (Object) block;
            snapshot.emfattachmentsTest$setAccessoryCosmetics(slot, cosmetic);
            snapshot.emfattachmentsTest$setCurioCosmetics(curioSlot, cosmetic);
            snapshot.emfattachmentsTest$setAccessoryOptions(slot, flags);
            snapshot.emfattachmentsTest$setCurioOptions(curioSlot, flags);
        } else {
            // The old Accessories snapshot folded the selected cosmetic into the one stored map.
            var effective = new ArrayList<>(normal);
            for (int index = 0; index < cosmetic.size(); index++) {
                if (!cosmetic.get(index).isEmpty()) effective.set(index, cosmetic.get(index));
            }
            block.setAccessoriesItems(slot, effective);
        }
        return new Snapshot(block, storesOptions);
    }
}
