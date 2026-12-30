package net.mrbt0907.thetitans.entity.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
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

public class EntityHuskTitanProto extends EntityPreTitan
{
	public EntityHuskTitanProto(EntityType<? extends EntityHuskTitanProto> type, Level level)
	{
		super(type, level);
		xpReward = 3000;
	}

	@Override
	public void ignite()
	{
		super.ignite();
		playSound(SoundEvents.HUSK_AMBIENT, 10.0F, 1.0F);
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return usesVanillaSounds() ? SoundEvents.HUSK_AMBIENT : SoundRegistry.get("titan.zombie.living");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source)
	{
		return usesVanillaSounds() ? SoundEvents.HUSK_HURT : SoundRegistry.get("titan.zombie.grunt");
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return usesVanillaSounds() ? SoundEvents.HUSK_DEATH : SoundRegistry.get("titan.zombie.death");
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state)
	{
		playSound(usesVanillaSounds() ? SoundEvents.HUSK_STEP : SoundRegistry.get("titan.step"), getSoundVolume(), getVoicePitch());
	}

	@Override
	public double getMobHealth()
	{
		return Math.max(7000.0D * getSizeMultiplier() * getStatMultiplier(), 20.0D);
	}

	@Override
	public double getMobAttack()
	{
		return 70.0D * getSizeMultiplier() * getStatMultiplier();
	}

	@Override
	public double getMobSpeed()
	{
		return Math.max(0.75D - getSizeMultiplier() * 0.05D, 0.25D);
	}

	@Override
	public float getSizeMultiplier()
	{
		return super.getSizeMultiplier() * 1.0625F;
	}

	@Override
	public int[] getBarColor()
	{
		return new int[] {230 - getVariant() / 2, 210 - getVariant() / 2, 150 - getVariant() / 2};
	}

	@Override
	protected EntityType<?> getBaseMob()
	{
		return EntityType.HUSK;
	}

	@Override
	protected ItemLike getDropItem()
	{
		int roll = random.nextInt(20);
		if (roll <= 0) return Blocks.IRON_BLOCK;
		if (roll <= 5) return Items.CARROT;
		if (roll <= 10) return Items.POTATO;
		return Items.ROTTEN_FLESH;
	}

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty)
	{
		super.populateDefaultEquipmentSlots(random, difficulty);
		if (random.nextFloat() < (level().getDifficulty() == Difficulty.HARD ? 0.05F : 0.01F))
			setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(random.nextInt(3) == 0 ? Items.IRON_SWORD : Items.IRON_SHOVEL));
	}
}
