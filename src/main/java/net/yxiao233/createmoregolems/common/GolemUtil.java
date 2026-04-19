package net.yxiao233.createmoregolems.common;

import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBlock;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.yxiao233.createmoremachines.api.capabilities.BigItemStackHandler;
import net.yxiao233.createmoremachines.api.content.depot.CMMDepotBehaviour;
import net.yxiao233.createmoremachines.api.content.depot.CMMDepotBlock;
import net.yxiao233.createmoremachines.api.content.depot.CMMDepotBlockEntity;
import net.yxiao233.createmoremachines.utils.ReflectionUtil;

import java.util.function.Consumer;

public class GolemUtil {
    public static void processCommonDepot(Level level, BlockPos pos, DepotBlockEntity depot, int golemProcessMultiple, ItemStack output, ItemStack input){
        int count = Math.min(golemProcessMultiple, input.getCount());
        DepotBehaviour behaviour = ReflectionUtil.getPrivateField("depotBehaviour", DepotBehaviour.class, depot, DepotBlockEntity.class);
        ItemStackHandler outputHandler = ReflectionUtil.getPrivateField("processingOutputBuffer", ItemStackHandler.class, behaviour, DepotBehaviour.class);
        processDepot(outputHandler,output,count,input,depot,level,pos);
    }

    public static void processAdvancedDepot(Level level, BlockPos pos, CMMDepotBlockEntity depot, int golemProcessMultiple, ItemStack output, ItemStack input){
        int maxMultiple = depot.getTier().getItemCapability();
        int count = Math.min(golemProcessMultiple, Math.min(maxMultiple, input.getCount()));
        CMMDepotBehaviour behaviour = ReflectionUtil.getPrivateField("behaviour", CMMDepotBehaviour.class, depot, CMMDepotBlockEntity.class);
        BigItemStackHandler outputHandler = ReflectionUtil.getPrivateField("processingOutputBuffer", BigItemStackHandler.class, behaviour, CMMDepotBehaviour.class);
        processDepot(outputHandler,output,count,input,depot,level,pos);
    }

    private static void processDepot(ItemStackHandler outputHandler, ItemStack output, int count, ItemStack input, DepotBlockEntity depot, Level level, BlockPos pos){
        ItemStack remainder = ItemHandlerHelper.insertItemStacked(outputHandler, output.copyWithCount(count), true);
        ItemHandlerHelper.insertItemStacked(outputHandler,output.copyWithCount(count - remainder.getCount()),false);
        depot.setHeldItem(input.copyWithCount(input.getCount() - count + remainder.getCount()));

        depot.setChanged();
        level.sendBlockUpdated(pos, depot.getBlockState(), depot.getBlockState(), 3);
        soundAndParticles(level,pos);
    }

    private static void soundAndParticles(Level level, BlockPos pos){
        if (level instanceof ServerLevel server) {
            server.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7F, 1.0F);
            server.sendParticles(ParticleTypes.CRIT, (double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5, 8, 0.1, 0.1, 0.1, 0.02);
        }
    }

    public static boolean canUse(Level level, BlockPos golemPos, boolean isWrenchLocked, PressableConsumer consumer, Consumer<BlockPos> targetDepot){
        if (isWrenchLocked) {
            return false;
        } else {
            int radius = 8;

            for (BlockPos pos : BlockPos.betweenClosed(golemPos.offset(-radius, -2, -radius), golemPos.offset(radius, 2, radius))) {
                Block block = level.getBlockState(pos).getBlock();
                if (block instanceof DepotBlock || block instanceof CMMDepotBlock) {
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if (blockEntity instanceof DepotBlockEntity depot) {
                        ItemStack item = depot.getHeldItem();
                        if (!item.isEmpty() && consumer.is(item,level)) {
                            targetDepot.accept(pos.immutable());
                            return true;
                        }
                    }
                }
            }

            return false;
        }
    }

    @FunctionalInterface
    public interface PressableConsumer{
        boolean is(ItemStack heldItem, Level level);
    }
}
