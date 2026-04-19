package net.yxiao233.createmoregolems.api.entity;

import com.simibubi.create.AllItems;
import net.chippymoo.creategolemsgalore.entity.custom.BrassedAndesiteGolem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.yxiao233.createmoregolems.api.goals.PressableGolemGoal;
import net.yxiao233.createmoremachines.api.registry.CMMTier;

public class PressableGolem extends BrassedAndesiteGolem implements ITierGolem{
    private final CMMTier tier;

    public PressableGolem(EntityType<? extends Animal> entityType, Level level, CMMTier tier) {
        super(entityType, level);
        this.tier = tier;
    }

    public CMMTier getTier() {
        return tier;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
        this.goalSelector.addGoal(1, new PressableGolemGoal(this,1.5,tier));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, stack -> stack.is(AllItems.ANDESITE_ALLOY), false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public int getProcessingMultiple() {
        return tier.getProcessingMultiple();
    }
}
