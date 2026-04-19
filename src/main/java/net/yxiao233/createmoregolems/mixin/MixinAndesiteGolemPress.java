package net.yxiao233.createmoregolems.mixin;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import net.chippymoo.creategolemsgalore.entity.custom.AndesiteGolem;
import net.chippymoo.creategolemsgalore.goals.AndesiteGolemPress;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.yxiao233.createmoregolems.common.GolemUtil;
import net.yxiao233.createmoremachines.api.content.depot.CMMDepotBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

@Mixin(AndesiteGolemPress.class)
public abstract class MixinAndesiteGolemPress {
    @Shadow @Final private AndesiteGolem golem;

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
    public static void pressDepot(BlockPos pos, AndesiteGolem golem) {
        Level level = golem.level();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof DepotBlockEntity depot) {
            ItemStack input = depot.getHeldItem();
            if (!input.isEmpty()) {
                SingleRecipeInput recipeInput = new SingleRecipeInput(input.copy());
                Optional<RecipeHolder<PressingRecipe>> maybe = level.getRecipeManager().getRecipeFor(AllRecipeTypes.PRESSING.getType(), recipeInput, level);
                if (maybe.isPresent()) {
                    PressingRecipe recipe = (PressingRecipe)((RecipeHolder<?>)maybe.get()).value();
                    ItemStack singleInput = input.copy();
                    singleInput.setCount(1);
                    ItemStack result = recipe.assemble(new SingleRecipeInput(singleInput), level.registryAccess());
                    if (!result.isEmpty()) {
                        if(blockEntity instanceof CMMDepotBlockEntity advancedDepot){
                            GolemUtil.processAdvancedDepot(level,pos,advancedDepot,1,result,input);
                        }else{
                            GolemUtil.processCommonDepot(level,pos,depot,1,result,input);
                        }
                    }
                }
            }
        }
    }
}
