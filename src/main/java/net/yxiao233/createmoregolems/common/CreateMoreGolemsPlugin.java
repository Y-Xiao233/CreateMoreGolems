package net.yxiao233.createmoregolems.common;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.EntityEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.yxiao233.createmoregolems.CreateMoreGolems;
import net.yxiao233.createmoregolems.api.block.HatBlock;
import net.yxiao233.createmoregolems.api.block.IndustrialBlock;
import net.yxiao233.createmoregolems.api.entity.PressableGolem;
import net.yxiao233.createmoremachines.api.registry.CMMPlugin;
import net.yxiao233.createmoremachines.api.registry.CMMTier;
import net.yxiao233.createmoremachines.api.registry.ICMMPlugin;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@CMMPlugin
public class CreateMoreGolemsPlugin implements ICMMPlugin {
    private static final Map<ResourceLocation, BlockEntry<HatBlock>> HATS = new HashMap<>();
    private static final Map<ResourceLocation, BlockEntry<IndustrialBlock>> INDUSTRIAL_BLOCKS = new HashMap<>();
    private static final Map<ResourceLocation, EntityEntry<PressableGolem>> GOLEMS = new HashMap<>();
    @Override
    public void registryRegistrate() {
        CMMTier.createRegistrate(CreateMoreGolems.MODID);
    }

    @Override
    public void onPostRegister() {
        CreateRegistrate registrate = CMMTier.getRegistrate(CreateMoreGolems.MODID);
        registryIndustrialBlock(registrate,INDUSTRIAL_BLOCKS);
        registryHats(registrate,HATS);
        registryGolems(registrate,GOLEMS);
    }

    public static Map<ResourceLocation, BlockEntry<HatBlock>> getHats() {
        return Collections.unmodifiableMap(HATS);
    }

    public static Map<ResourceLocation, EntityEntry<PressableGolem>> getGolems() {
        return Collections.unmodifiableMap(GOLEMS);
    }

    public static Map<ResourceLocation, BlockEntry<IndustrialBlock>> getIndustrialBlocks() {
        return Collections.unmodifiableMap(INDUSTRIAL_BLOCKS);
    }

    private void registryIndustrialBlock(CreateRegistrate registrate, Map<ResourceLocation, BlockEntry<IndustrialBlock>> industrialBlocks){
        CMMTier.getTiers().forEach((id, tier) ->{
            if(!id.getPath().equals("brass")){
                industrialBlocks.put(id, registrate.block(id.getPath() + "_industrial_block",properties -> new IndustrialBlock(tier))
                        .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                        .setData(ProviderType.BLOCKSTATE, NonNullBiConsumer.noop())
                        .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
                        .item().build()
                        .register()
                );
            }
        });
    }

    private void registryHats(CreateRegistrate registrate, Map<ResourceLocation, BlockEntry<HatBlock>> hats){
        CMMTier.getTiers().forEach((id, tier) ->{
            if(!id.getPath().equals("brass")){
                hats.put(id, registrate.block(id.getPath() + "_hat",properties -> new HatBlock(tier))
                        .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                        .setData(ProviderType.BLOCKSTATE, NonNullBiConsumer.noop())
                        .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
                        .item().build()
                        .register()
                );
            }
        });
    }

    private void registryGolems(CreateRegistrate registrate, Map<ResourceLocation, EntityEntry<PressableGolem>> golems){
        CMMTier.getTiers().forEach((id, tier) ->{
            if(!id.getPath().equals("brass")){
                golems.put(id, registrate.entity(id.getPath() + "_golem",(EntityType.EntityFactory<PressableGolem>) (entityType, level) -> new PressableGolem(entityType,level,tier), MobCategory.CREATURE)
                        .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                        .register()
                );
            }
        });
    }
}
