package net.mrbt0907.thetitans.entity.monster;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**This mob is not registered yet*/
public class EntityZombieVariant extends Zombie
{
	private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(EntityZombieVariant.class, EntityDataSerializers.INT);

	public EntityZombieVariant(EntityType<? extends EntityZombieVariant> type, Level level)
	{
		super(type, level);
	}

	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		entityData.define(VARIANT, 0);
	}

	public int getVariant()
	{
		return entityData.get(VARIANT);
	}

	public void setVariant(int variant)
	{
		entityData.set(VARIANT, variant);
	}

	@Override
	public Component getName()
	{
		Component customName = getCustomName();
		return customName != null ? customName : Component.translatable("entity.zombie.variant." + getVariant());
	}

	public double getMobHealth()
	{
		return switch (getVariant())
		{
			case 1 -> 80.0D;
			case 2, 6 -> 25.0D;
			case 3 -> 35.0D;
			case 4 -> 14.0D;
			case 5 -> 22.0D;
			case 7 -> 30.0D;
			case 8 -> 10.0D;
			case 9, 10 -> 16.0D;
			case 11 -> 60.0D;
			case 12 -> 400.0D;
			case 13 -> 3000.0D;
			case 14 -> 40.0D;
			default -> 20.0D;
		};
	}

	public double getMobAttack()
	{
		return switch (getVariant())
		{
			case 1, 14 -> 6.0D;
			case 2, 7 -> 4.0D;
			case 3 -> 5.0D;
			case 4, 9, 10 -> 2.0D;
			case 8 -> 1.0D;
			case 11 -> 8.0D;
			case 12 -> 30.0D;
			case 13 -> 200.0D;
			default -> 3.0D;
		};
	}

	public double getMobSpeed()
	{
		return switch (getVariant())
		{
			case 1, 13 -> 0.25D;
			case 4, 12 -> 0.3D;
			case 11 -> 0.235D;
			default -> 0.23D;
		};
	}
}
