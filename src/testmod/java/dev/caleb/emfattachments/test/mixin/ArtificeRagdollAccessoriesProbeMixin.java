package dev.caleb.emfattachments.test.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.caleb.emfattachments.test.ArtificeRagdollRenderProbe;
import dev.caleb.emfattachments.test.RagdollProbeHelpers;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.Group;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(targets="dev.leo.sableplayerragdoll.neoforge.client.AccessoriesRenderHelper",remap=false)
public abstract class ArtificeRagdollAccessoriesProbeMixin{
    @Group(name = "artificeStored", min = 1, max = 1)
    @WrapMethod(method = RagdollProbeHelpers.STORED_BLOCK, require = 0, expect = 0)
    private static void stored(BodyPart part,RagdollPartBlockEntity block,LivingEntity owner,RenderLayerParent<?,?> parent,PoseStack poses,MultiBufferSource buffers,int light,float partial,Operation<Void> original){
        boolean observe=ArtificeRagdollRenderProbe.local(block.skinProfile().getId());String path="accessories/stored/"+part;
        if (observe) {
            var snapshot = (ArtificeRagdollSnapshotAccess) (Object) block;
            ArtificeRagdollRenderProbe.stored(path, block.getAccessoriesItems(),
                    snapshot.emfattachmentsTest$accessoryCosmetics(), snapshot.emfattachmentsTest$accessoryOptions());
        }
        original.call(part,block,owner,parent,poses,observe?ArtificeRagdollRenderProbe.buffers(path,buffers):buffers,light,partial);
    }
    @Group(name = "artificeStored", min = 1, max = 1)
    @WrapMethod(method = RagdollProbeHelpers.STORED_MAP, require = 0, expect = 0)
    private static void storedLegacy(BodyPart part, Map<String, List<ItemStack>> items, LivingEntity owner,
            RenderLayerParent<?, ?> parent, PoseStack poses, MultiBufferSource buffers, int light,
            float partial, Operation<Void> original) {
        String path = "accessories/stored/" + part;
        boolean observe = owner != null && ArtificeRagdollRenderProbe.local(owner.getUUID());
        if (observe) ArtificeRagdollRenderProbe.stored(path, items, Map.of(), Map.of());
        original.call(part, items, owner, parent, poses,
                observe ? ArtificeRagdollRenderProbe.buffers(path, buffers) : buffers, light, partial);
    }

    @WrapMethod(method="render", require = 0, expect = 0)
    private static void live(BodyPart part,LivingEntity owner,RenderLayerParent<?,?> parent,PoseStack poses,MultiBufferSource buffers,int light,float partial,Operation<Void> original){
        original.call(part,owner,parent,poses,ArtificeRagdollRenderProbe.local(owner.getUUID())?ArtificeRagdollRenderProbe.buffers("accessories/live/"+part,buffers):buffers,light,partial);
    }
}
