package net.yxiao233.createmoregolems.api.block;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.yxiao233.createmoremachines.api.registry.CMMTier;
import org.jetbrains.annotations.NotNull;

public class IndustrialBlock extends Block {
    private final CMMTier tier;
    public IndustrialBlock(CMMTier tier) {
        super(BlockBehaviour.Properties.of().noOcclusion().strength(3f).requiresCorrectToolForDrops().sound(SoundType.HEAVY_CORE));
        this.tier = tier;
    }

    public CMMTier getTier() {
        return tier;
    }

    public @NotNull String getDescriptionId() {
        String var10000 = String.valueOf(ChatFormatting.YELLOW);
        return var10000 + Component.translatable(Util.makeDescriptionId("tier", this.tier.getId())).getString() + String.valueOf(ChatFormatting.WHITE) + Component.translatable("block.createmoregolems.industrial_block").getString();
    }
}
