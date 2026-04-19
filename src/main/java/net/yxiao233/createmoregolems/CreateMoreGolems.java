package net.yxiao233.createmoregolems;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.yxiao233.createmoregolems.api.entity.client.PressableGolemRenderer;
import net.yxiao233.createmoregolems.common.CreateMoreGolemsPlugin;

@Mod(CreateMoreGolems.MODID)
public class CreateMoreGolems {
    public static final String MODID = "createmoregolems";
    public CreateMoreGolems(IEventBus modEventBus, ModContainer modContainer) {
    }

    @SuppressWarnings("removal")
    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            CreateMoreGolemsPlugin.getGolems().forEach((id, golem) ->{
                EntityRenderers.register(golem.get(), PressableGolemRenderer::new);
            });
        }

        @SubscribeEvent
        public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
            LivingEntity entity = event.getEntity();
            PoseStack poseStack = event.getPoseStack();

            CreateMoreGolemsPlugin.getGolems().forEach((id, golem) ->{
                if(entity.getType() == golem.get()){
                    float scale = 0.75F;
                    poseStack.scale(scale,scale,scale);
                }
            });
        }
    }
}
