package net.mrbt0907.thetitans.entity.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.mrbt0907.thetitans.registries.SoundRegistry;

public class EntityCaveSpiderTitanProto extends EntityPreTitan
{
	private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(EntityCaveSpiderTitanProto.class, EntityDataSerializers.BOOLEAN);

	public EntityCaveSpiderTitanProto(EntityType<? extends EntityCaveSpiderTitanProto> type, Level level)
	{
		super(type, level);
		xpReward = 1000;
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return usesVanillaSounds() ? SoundEvents.SPIDER_AMBIENT : SoundRegistry.get("titan.spider.living");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source)
	{
		return usesVanillaSounds() ? SoundEvents.SPIDER_HURT : SoundRegistry.get("titan.spider.grunt");
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return usesVanillaSounds() ? SoundEvents.SPIDER_DEATH : SoundRegistry.get("titan.spider.death");
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state)
	{
		playSound(usesVanillaSounds() ? SoundEvents.SPIDER_STEP : SoundRegistry.get("titan.step"), getSoundVolume(), usesVanillaSounds() ? getVoicePitch() : getVoicePitch() + 1.0F);
	}

	@Override
	public double getMobHealth()
	{
		return Math.max(4000.0D * getSizeMultiplier() * getStatMultiplier(), 12.0D);
	}

	@Override
	public double getMobAttack()
	{
		return 40.0D * getSizeMultiplier() * getStatMultiplier();
	}

	@Override
	public double getMobSpeed()
	{
		return Math.max(1.75D - getSizeMultiplier() * 0.0125D, 0.325D);
	}

	@Override
	public float getSizeMultiplier()
	{
		return super.getSizeMultiplier() * 0.7F;
	}

	@Override
	public int[] getBarColor()
	{
		return new int[] {180 - getVariant() / 2, 0, 0};
	}

	@Override
	protected EntityType<?> getBaseMob()
	{
		return EntityType.CAVE_SPIDER;
	}

	@Override
	protected ItemLike getDropItem()
	{
		int roll = random.nextInt(20);
		if (roll <= 0) return Blocks.COBWEB;
		if (roll <= 5) return Items.FERMENTED_SPIDER_EYE;
		return Items.STRING;
	}

	@Override
	public float getBaseWidth() {return 1.4F;}

	@Override
	public float getBaseHeight() {return 0.8F;}

	@Override
	public float getBaseEyeHeight() {return 0.65F;}

	@Override
	protected int getThunderChance() {return 6000;}

	@Override
	protected float getThunderDamage() {return 100.0F;}

	@Override
	protected int getStormChance() {return 800;}

	@Override
	public MobType getMobType() {return MobType.ARTHROPOD;}

	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		entityData.define(CLIMBING, false);
	}

	@Override
	public void tick()
	{
		super.tick();
		if (!level().isClientSide)
			entityData.set(CLIMBING, horizontalCollision);
	}

	@Override
	public boolean onClimbable()
	{
		return entityData.get(CLIMBING);
	}
}
