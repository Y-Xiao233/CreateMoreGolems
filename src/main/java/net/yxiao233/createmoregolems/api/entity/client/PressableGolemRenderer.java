package net.yxiao233.createmoregolems.api.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.chippymoo.creategolemsgalore.CreateGolemsGalore;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.yxiao233.createmoregolems.api.entity.PressableGolem;
import org.jetbrains.annotations.NotNull;

public class PressableGolemRenderer extends MobRenderer<PressableGolem, PressableGolemModel<PressableGolem>> {
    public PressableGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new PressableGolemModel<>(context.bakeLayer(PressableGolemModel.LAYER_LOCATION)), 0.25f);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull PressableGolem golem) {
        return ResourceLocation.fromNamespaceAndPath(CreateGolemsGalore.MOD_ID, "textures/entity/andesite_golem/andesitegolembrass.png");
    }

    @Override
    public void render(@NotNull PressableGolem entity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
