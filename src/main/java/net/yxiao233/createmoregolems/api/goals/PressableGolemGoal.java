package net.yxiao233.createmoregolems.api.goals;

import net.chippymoo.creategolemsgalore.entity.custom.BrassedAndesiteGolem;
import net.chippymoo.creategolemsgalore.goals.BrassedAndesiteGolemPress;
import net.yxiao233.createmoremachines.api.registry.CMMTier;

public class PressableGolemGoal extends BrassedAndesiteGolemPress {
    public PressableGolemGoal(BrassedAndesiteGolem golem, double speed, CMMTier tier) {
        super(golem, speed);
    }
}
