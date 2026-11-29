package dev.caleb.emfattachments.mixin;

import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Ragdolls 0.7.5 introduced separate cosmetic snapshots for both equipment APIs. */
@Mixin(value = RagdollPartBlockEntity.class, remap = false)
public interface RagdollCosmeticAccess {
    @Invoker("getAccessoriesCosmeticItems")
    Map<String, List<ItemStack>> emfattachments$accessoryCosmetics();

    @Invoker("getCurioCosmeticItems")
    Map<String, List<ItemStack>> emfattachments$curioCosmetics();
}
