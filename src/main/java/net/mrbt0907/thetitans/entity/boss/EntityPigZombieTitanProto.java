package net.mrbt0907.thetitans.entity.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.mrbt0907.thetitans.registries.SoundRegistry;

public class EntityPigZombieTitanProto extends EntityPreTitan
{
	public EntityPigZombieTitanProto(EntityType<? extends EntityPigZombieTitanProto> type, Level level)
	{
		super(type, level);
		xpReward = 5000;
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return usesVanillaSounds() ? SoundEvents.ZOMBIFIED_PIGLIN_AMBIENT : SoundRegistry.get("titan.pigzombie.living");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source)
	{
		return usesVanillaSounds() ? SoundEvents.ZOMBIFIED_PIGLIN_HURT : SoundRegistry.get("titan.pigzombie.grunt");
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return usesVanillaSounds() ? SoundEvents.ZOMBIFIED_PIGLIN_DEATH : SoundRegistry.get("titan.pigzombie.death");
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state)
	{
		playSound(usesVanillaSounds() ? SoundEvents.ZOMBIE_STEP : SoundRegistry.get("titan.step"), getSoundVolume(), getVoicePitch());
	}

	@Override
	public double getMobHealth()
	{
		return Math.max(7000.0D * getSizeMultiplier() * getStatMultiplier(), 20.0D);
	}

	@Override
	public double getMobAttack()
	{
		return 140.0D * getSizeMultiplier() * getStatMultiplier();
	}

	@Override
	public double getMobSpeed()
	{
		return Math.max(1.0D - getSizeMultiplier() * 0.075D, 0.325D);
	}

	@Override
	public int[] getBarColor()
	{
		return new int[] {230 - getVariant() / 2, 190 - getVariant() / 2, 190 - getVariant() / 2};
	}

	@Override
	protected EntityType<?> getBaseMob()
	{
		return EntityType.ZOMBIFIED_PIGLIN;
	}

	@Override
	protected ItemLike getDropItem()
	{
		int roll = random.nextInt(20);
		if (roll <= 0) return Blocks.GOLD_BLOCK;
		if (roll <= 3) return Items.GOLD_INGOT;
		if (roll <= 10) return Items.GOLD_NUGGET;
		return Items.ROTTEN_FLESH;
	}

	@Override
	public void aiStep()
	{
		super.aiStep();
		if (getTarget() != null && random.nextFloat() <= 0.01F)
			playSound(SoundEvents.ZOMBIFIED_PIGLIN_ANGRY, getSoundVolume(), 2.0F - getSizeMultiplier() * 0.05F);
	}

	@Override
	public float getVoicePitch()
	{
		return (random.nextFloat() - random.nextFloat()) * 0.2F + 1.25F - getSizeMultiplier() * (usesVanillaSounds() ? 0.05F : 0.01F);
	}

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty)
	{
		super.populateDefaultEquipmentSlots(random, difficulty);
		setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD));
	}
}
