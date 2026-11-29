package dev.caleb.emfattachments.test.mixin;

import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Native snapshot access for developer probes on Ragdolls 0.7.5 and newer. */
@Mixin(value = RagdollPartBlockEntity.class, remap = false)
public interface ArtificeRagdollSnapshotAccess {
    @Invoker("getAccessoriesCosmeticItems")
    Map<String, List<ItemStack>> emfattachmentsTest$accessoryCosmetics();

    @Invoker("getCurioCosmeticItems")
    Map<String, List<ItemStack>> emfattachmentsTest$curioCosmetics();

    @Invoker("getAccessoriesRenderOptions")
    Map<String, List<Boolean>> emfattachmentsTest$accessoryOptions();

    @Invoker("getCurioRenderOptions")
    Map<String, List<Boolean>> emfattachmentsTest$curioOptions();

    @Invoker("setAccessoriesCosmeticItems")
    void emfattachmentsTest$setAccessoryCosmetics(String slot, List<ItemStack> items);

    @Invoker("setCurioCosmeticItems")
    void emfattachmentsTest$setCurioCosmetics(String slot, List<ItemStack> items);

    @Invoker("setAccessoriesRenderOptions")
    void emfattachmentsTest$setAccessoryOptions(String slot, List<Boolean> options);

    @Invoker("setCurioRenderOptions")
    void emfattachmentsTest$setCurioOptions(String slot, List<Boolean> options);
}
