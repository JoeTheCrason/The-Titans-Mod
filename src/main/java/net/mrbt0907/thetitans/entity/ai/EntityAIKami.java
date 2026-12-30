package net.mrbt0907.thetitans.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.mrbt0907.thetitans.TheTitans;

public class EntityAIKami extends Goal
{
	private final Mob entity;

	public EntityAIKami(Mob entity)
	{
		this.entity = entity;
	}

	@Override
	public boolean canUse()
	{
		return true;
	}

	@Override
	public void start()
	{
		if (entity.tickCount % 20 == 0)
			TheTitans.info("I IS ALIVE!");
	}
}
