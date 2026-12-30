package net.mrbt0907.thetitans.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.ForgeEventFactory;
import net.mrbt0907.thetitans.client.ClientHooks;
import net.mrbt0907.thetitans.entity.titan.EntityTitan;
import net.mrbt0907.thetitans.registries.EntityRegistry;
import net.mrbt0907.thetitans.registries.ItemRegistry;
import net.mrbt0907.thetitans.util.DamageSources;

public class EntityGammaLightning extends LightningBolt
{
	private static final EntityDataAccessor<Float> COLOR_RED = SynchedEntityData.defineId(EntityGammaLightning.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> COLOR_GREEN = SynchedEntityData.defineId(EntityGammaLightning.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> COLOR_BLUE = SynchedEntityData.defineId(EntityGammaLightning.class, EntityDataSerializers.FLOAT);
	private int lightningState = 2;
	private int boltLivingTime;
	private boolean effectOnly;

	public EntityGammaLightning(EntityType<? extends EntityGammaLightning> type, Level level)
	{
		super(type, level);
		boltLivingTime = random.nextInt(3) + 1;
		if (level.isClientSide)
			ClientHooks.shakeCamera(getShakeStrength());
	}

	public EntityGammaLightning(Level level, double x, double y, double z, boolean effectOnly, float red, float green, float blue)
	{
		this(EntityRegistry.GAMMA_LIGHTNING.get(), level);
		moveTo(x, y, z);
		setVisualOnly(effectOnly);
		entityData.set(COLOR_RED, red);
		entityData.set(COLOR_GREEN, green);
		entityData.set(COLOR_BLUE, blue);
	}

	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		entityData.define(COLOR_RED, 0.0F);
		entityData.define(COLOR_GREEN, 0.0F);
		entityData.define(COLOR_BLUE, 0.0F);
	}

	@Override
	public void setVisualOnly(boolean visualOnly)
	{
		super.setVisualOnly(visualOnly);
		effectOnly = visualOnly;
	}

	/**Replaces the behavior of vanilla lightning*/
	@Override
	public void tick()
	{
		baseTick();
		if (lightningState == 2 && !level().isClientSide)
		{
			level().playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 10000.0F, 0.5F + random.nextFloat() * 0.3F);
			level().playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2.0F, 0.5F + random.nextFloat() * 0.2F);
		}

		--lightningState;
		if (lightningState < 0)
		{
			if (boltLivingTime == 0)
			{
				if (level() instanceof ServerLevel level && !effectOnly)
					onImpactA(level);
				discard();
			}
			else if (lightningState < -random.nextInt(10))
			{
				--boltLivingTime;
				lightningState = 1;
				seed = random.nextLong();
				if (!effectOnly && level() instanceof ServerLevel level && level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK))
					placeFire(level, blockPosition());
			}
		}

		if (lightningState >= 0)
		{
			if (level().isClientSide)
				level().setSkyFlashTime(2);
			else if (!effectOnly)
				onImpactB((ServerLevel) level());
		}
	}

	/**Runs once before the lightning disappears*/
	protected void onImpactA(ServerLevel level)
	{
		if (!level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) return;

		placeFire(level, blockPosition());
		for (int i = 0; i < 16; ++i)
		{
			BlockPos pos = getSurface(level, 6.0D);
			if (pos != null)
				placeFire(level, pos);
		}
	}

	/**Runs every tick while the lightning is visible*/
	protected void onImpactB(ServerLevel level)
	{
		for (Entity target : level.getEntities(this, getBoundingBox().inflate(10.0D), target -> !target.fireImmune() && target.distanceToSqr(this) < 100.0D && !isImmune(target)))
		{
			strike(level, target);
			target.setSecondsOnFire(1000);
			target.hurt(DamageSources.gammaBolt(level), 200.0F);
			target.invulnerableTime = 0;
		}
	}

	protected void strike(ServerLevel level, Entity target)
	{
		if (!ForgeEventFactory.onEntityStruckByLightning(target, this))
			target.thunderHit(level, this);
	}

	protected static boolean isImmune(Entity target)
	{
		return target instanceof EntityGammaLightning || target instanceof EntityTitan
			|| target instanceof Player player && (player.getInventory().contains(new ItemStack(ItemRegistry.ultimaBlade.get())) || player.getInventory().contains(new ItemStack(ItemRegistry.optimaAxe.get())));
	}

	/**Returns a random position on top of the surface around this lightning. Returns null when that position is not loaded*/
	protected BlockPos getSurface(ServerLevel level, double radius)
	{
		BlockPos pos = BlockPos.containing(getX() + (random.nextDouble() * 2.0D - 1.0D) * radius, getY(), getZ() + (random.nextDouble() * 2.0D - 1.0D) * radius);
		return level.isLoaded(pos) ? level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos) : null;
	}

	protected static void placeFire(ServerLevel level, BlockPos pos)
	{
		BlockState fire = BaseFireBlock.getState(level, pos);
		if (level.getBlockState(pos).isAir() && fire.canSurvive(level, pos))
			level.setBlockAndUpdate(pos, fire);
	}

	protected float getShakeStrength()
	{
		return 0.25F;
	}

	public float[] getColor()
	{
		return new float[] {entityData.get(COLOR_RED), entityData.get(COLOR_GREEN), entityData.get(COLOR_BLUE)};
	}
}
