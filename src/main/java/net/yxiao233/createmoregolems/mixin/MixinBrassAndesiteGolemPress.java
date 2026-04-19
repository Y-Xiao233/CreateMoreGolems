package net.yxiao233.createmoregolems.mixin;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import net.chippymoo.creategolemsgalore.entity.custom.BrassedAndesiteGolem;
import net.chippymoo.creategolemsgalore.goals.BrassedAndesiteGolemPress;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.yxiao233.createmoregolems.api.entity.ITierGolem;
import net.yxiao233.createmoregolems.common.GolemUtil;
import net.yxiao233.createmoremachines.CreateMoreMachines;
import net.yxiao233.createmoremachines.api.content.depot.CMMDepotBlockEntity;
import net.yxiao233.createmoremachines.api.registry.CMMTier;
import org.spongepowered.asm.mixin.*;

import java.util.Optional;

@Mixin(BrassedAndesiteGolemPress.class)
public abstract class MixinBrassAndesiteGolemPress{
    @Shadow @Final private BrassedAndesiteGolem golem;

    @Shadow protected abstract boolean isPressable(ItemStack stack, Level level);

    @Shadow private BlockPos targetDepot;

    /**
     * @author Y_Xiao233
     * @reason mixin
     */
    @Overwrite
    public boolean canUse() {
        return GolemUtil.canUse(this.golem.level(),this.golem.blockPosition(),this.golem.isWrenchLocked, this::isPressable,pos -> this.targetDepot = pos);
    }

    /**
     * @author Y_Xiao233
     * @reason mixin
     */
    @Overwrite
    public static void pressDepot(BlockPos pos, BrassedAndesiteGolem golem) {
        Level level = golem.level();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof DepotBlockEntity depot) {
            ItemStack input = depot.getHeldItem();
            if (!input.isEmpty()) {
                SingleRecipeInput recipeInput = new SingleRecipeInput(input.copy());
                Optional<RecipeHolder<PressingRecipe>> maybe = level.getRecipeManager().getRecipeFor(AllRecipeTypes.PRESSING.getType(), recipeInput, level);
                if (maybe.isPresent()) {
                    PressingRecipe recipe = (PressingRecipe)((RecipeHolder<?>)maybe.get()).value();
                    ItemStack output = recipe.assemble(recipeInput, level.registryAccess());
                    CMMTier brass = CMMTier.getTiers().get(CreateMoreMachines.makeId("brass"));
                    int multiple = brass == null ? 64 : brass.getProcessingMultiple();
                    if(golem instanceof ITierGolem tierGolem){
                        multiple = tierGolem.getProcessingMultiple();
                    }
                    if(depot instanceof CMMDepotBlockEntity advancedDepot){
                        GolemUtil.processAdvancedDepot(level, pos, advancedDepot, multiple, output, input);
                    }else{
                        GolemUtil.processCommonDepot(level, pos, depot, multiple, output, input);
                    }
                }
            }
        }
    }
}
