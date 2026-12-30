package net.mrbt0907.thetitans.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.mrbt0907.thetitans.registries.EntityRegistry;
import net.mrbt0907.thetitans.util.DamageSources;

/**Obliterates everything it touches*/
public class EntityUrLightning extends EntityGammaLightning
{
	public EntityUrLightning(EntityType<? extends EntityUrLightning> type, Level level)
	{
		super(type, level);
	}

	public EntityUrLightning(Level level, double x, double y, double z, boolean effectOnly)
	{
		this(EntityRegistry.UR_LIGHTNING.get(), level);
		moveTo(x, y, z);
		setVisualOnly(effectOnly);
	}

	@Override
	protected void onImpactA(ServerLevel level)
	{
		if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

		placeFire(level, blockPosition());
		for (int i = 0; i < 100; ++i)
		{
			BlockPos pos = getSurface(level, 10.0D);
			if (pos != null && pos.getY() > level.getMinBuildHeight())
				level.removeBlock(pos.below(), false);
		}
	}

	@Override
	protected void onImpactB(ServerLevel level)
	{
		DamageSource source = DamageSources.gammaBolt(level);
		for (Entity target : level.getEntities(this, getBoundingBox().inflate(8.0D), target -> target.distanceToSqr(this) < 50.0D && !isImmune(target)))
		{
			strike(level, target);
			target.invulnerableTime = 0;

			if (target instanceof Player)
			{
				target.hurt(source, 2000.0F);
				continue;
			}

			target.hurt(source, Float.MAX_VALUE);
			if (target instanceof LivingEntity living && !living.isDeadOrDying())
			{
				living.setHealth(0.0F);
				living.die(source);
			}
			target.discard();
		}
	}

	@Override
	protected float getShakeStrength()
	{
		return 0.35F;
	}

	@Override
	public float[] getColor()
	{
		return new float[] {random.nextFloat(), random.nextFloat(), random.nextFloat()};
	}
}
