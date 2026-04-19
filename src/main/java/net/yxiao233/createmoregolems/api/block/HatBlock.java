package net.yxiao233.createmoregolems.api.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllBlocks;
import net.chippymoo.creategolemsgalore.entity.ModEntities;
import net.chippymoo.creategolemsgalore.entity.custom.AndesiteGolem;
import net.chippymoo.creategolemsgalore.entity.custom.BrassedAndesiteGolem;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.yxiao233.createmoregolems.CreateMoreGolems;
import net.yxiao233.createmoregolems.common.CreateMoreGolemsPlugin;
import net.yxiao233.createmoremachines.api.registry.CMMTier;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class HatBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HatBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> {
        return instance.group(ResourceLocation.CODEC.fieldOf("tier").forGetter(block -> {
            return block.getTier().getId();
        })).apply(instance, id -> new HatBlock(CMMTier.getTiers().get(id)));
    });

    private final CMMTier tier;
    private BlockPattern golemPattern;
    public HatBlock(CMMTier tier) {
        super(BlockBehaviour.Properties.of().noOcclusion().strength(4f).requiresCorrectToolForDrops().sound(SoundType.ANVIL));
        this.tier = tier;
    }

    public CMMTier getTier() {
        return tier;
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        this.trySpawnCustomGolem(level, pos);
    }

    private void trySpawnCustomGolem(Level level, BlockPos pos) {
        if (this.golemPattern == null) {
            this.golemPattern = BlockPatternBuilder.start()
                    .aisle("~")
                    .aisle("#")
                    .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(CreateMoreGolemsPlugin.getIndustrialBlocks().get(tier.getId()).get())))
                    .where('~', BlockInWorld.hasState(BlockStatePredicate.forBlock(this)))
                    .build();
        }
        BlockPattern.BlockPatternMatch match = this.golemPattern.find(level, pos);
        if (match != null) {
            for (int y = 0; y < this.golemPattern.getHeight(); y++) {
                for (int x = 0; x < this.golemPattern.getWidth(); x++) {
                    for (int z = 0; z < this.golemPattern.getDepth(); z++) {
                        BlockInWorld part = match.getBlock(x, y, z);
                        level.setBlock(part.getPos(), Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }

            BlockPos spawnPos = match.getBlock(0, 0, 0).getPos();
            BrassedAndesiteGolem golem = CreateMoreGolemsPlugin.getGolems().get(tier.getId()).get().create(level);
            if (golem != null) {
                golem.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
                        0.0F, 0.0F);
                if (level instanceof ServerLevel serverLevel) {
                    golem.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos),
                            MobSpawnType.MOB_SUMMONED, null);
                }
                level.addFreshEntity(golem);
            }
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public @NotNull String getDescriptionId() {
        String color = String.valueOf(ChatFormatting.YELLOW);
        return color + Component.translatable(Util.makeDescriptionId("tier", this.tier.getId())).getString() + String.valueOf(ChatFormatting.WHITE) + Component.translatable("block.createmoregolems.hat").getString();
    }
}
