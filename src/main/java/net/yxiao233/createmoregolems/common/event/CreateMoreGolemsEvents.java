package net.yxiao233.createmoregolems.common.event;

import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.yxiao233.createmoregolems.CreateMoreGolems;
import net.yxiao233.createmoregolems.api.entity.PressableGolem;
import net.yxiao233.createmoregolems.api.entity.client.PressableGolemModel;
import net.yxiao233.createmoregolems.common.CreateMoreGolemsPlugin;
import net.yxiao233.createmoremachines.common.event.CreativeModTabContentsHandler;
import net.yxiao233.createmoremachines.common.registry.CMMCreativeModeTab;

import java.util.List;
import java.util.Objects;

@SuppressWarnings("removal")
@EventBusSubscriber(modid = CreateMoreGolems.MODID, bus = EventBusSubscriber.Bus.MOD)
public class CreateMoreGolemsEvents {
    @SubscribeEvent
    public static void onBuild(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == CMMCreativeModeTab.TAB.get()) {
            List<ItemLike> items = CreativeModTabContentsHandler.collectItems(CreateMoreGolemsPlugin.class);
            Objects.requireNonNull(event);
            items.forEach(event::accept);
        }
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        CreateMoreGolemsPlugin.getGolems().forEach((id, golem) ->{
            event.registerLayerDefinition(PressableGolemModel.LAYER_LOCATION,PressableGolemModel::createBodyLayer);
        });
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        CreateMoreGolemsPlugin.getGolems().forEach((id, golem) ->{
            event.put(golem.get(), PressableGolem.createAttributes().build());
        });
    }
}
