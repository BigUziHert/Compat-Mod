package dev.caleb.emfattachments.test.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.caleb.emfattachments.test.RagdollProbeHelpers;
import dev.caleb.emfattachments.test.RevivalFaceRenderProbe;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Group;

@Mixin(targets="dev.leo.sableplayerragdoll.neoforge.client.AccessoriesRenderHelper",remap=false)
public abstract class RevivalAccessoriesHelperProbeMixin {
    @Group(name = "storedProbe", min = 1, max = 1)
    @WrapMethod(method = RagdollProbeHelpers.STORED_BLOCK, require = 0, expect = 0)
    private static void stored(BodyPart part, RagdollPartBlockEntity block, LivingEntity entity,
            RenderLayerParent<?, ?> parent, PoseStack pose, MultiBufferSource buffers, int light, float partial,
            Operation<Void> original) {
        String path = "accessories/stored/" + part;
        RevivalFaceRenderProbe.stored(path, block.getAccessoriesItems(), entity);
        original.call(part, block, entity, parent, pose, RevivalFaceRenderProbe.buffers(path, buffers), light, partial);
    }

    @Group(name = "storedProbe", min = 1, max = 1)
    @WrapMethod(method = RagdollProbeHelpers.STORED_MAP, require = 0, expect = 0)
    private static void storedLegacy(BodyPart part, Map<String, List<ItemStack>> items, LivingEntity entity,
            RenderLayerParent<?, ?> parent, PoseStack pose, MultiBufferSource buffers, int light, float partial,
            Operation<Void> original) {
        String path = "accessories/stored/" + part;
        RevivalFaceRenderProbe.stored(path, items, entity);
        original.call(part, items, entity, parent, pose, RevivalFaceRenderProbe.buffers(path, buffers), light, partial);
    }
    @WrapMethod(method="render", require = 0, expect = 0)
    private static void live(BodyPart part,LivingEntity entity,RenderLayerParent<?,?> parent,PoseStack pose,MultiBufferSource buffers,int light,float partial,Operation<Void> original){
        original.call(part,entity,parent,pose,RevivalFaceRenderProbe.buffers("accessories/live/"+part,buffers),light,partial);
    }
}
