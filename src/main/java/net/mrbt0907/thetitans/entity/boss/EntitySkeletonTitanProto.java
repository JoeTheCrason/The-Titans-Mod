package net.mrbt0907.thetitans.entity.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.mrbt0907.thetitans.registries.SoundRegistry;

public class EntitySkeletonTitanProto extends EntityPreTitan
{
	public EntitySkeletonTitanProto(EntityType<? extends EntitySkeletonTitanProto> type, Level level)
	{
		super(type, level);
		xpReward = 4000;
	}

	@Override
	public void ignite()
	{
		super.ignite();
		playSound(SoundEvents.SKELETON_AMBIENT, 10.0F, 1.0F);
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return usesVanillaSounds() ? SoundEvents.SKELETON_AMBIENT : SoundRegistry.get("titan.skeleton.living");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source)
	{
		return usesVanillaSounds() ? SoundEvents.SKELETON_HURT : SoundRegistry.get("titan.skeleton.grunt");
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return usesVanillaSounds() ? SoundEvents.SKELETON_DEATH : SoundRegistry.get("titan.skeleton.death");
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state)
	{
		playSound(usesVanillaSounds() ? SoundEvents.SKELETON_STEP : SoundRegistry.get("titan.step"), getSoundVolume(), getVoicePitch());
	}

	@Override
	public double getMobHealth()
	{
		return Math.max(7000.0D * getSizeMultiplier() * getStatMultiplier(), 20.0D);
	}

	@Override
	public double getMobAttack()
	{
		return 40.0D * getSizeMultiplier() * getStatMultiplier();
	}

	@Override
	public double getMobSpeed()
	{
		return Math.max(0.5D - getSizeMultiplier() * 0.075D, 0.25D);
	}

	@Override
	public int[] getBarColor()
	{
		return new int[] {240 - getVariant(), 240 - getVariant(), 240 - getVariant()};
	}

	@Override
	protected EntityType<?> getBaseMob()
	{
		return EntityType.SKELETON;
	}

	@Override
	protected ItemLike getDropItem()
	{
		if (random.nextInt(20) == 0) return Blocks.BONE_BLOCK;
		return random.nextBoolean() ? Items.ARROW : Items.BONE;
	}

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty)
	{
		super.populateDefaultEquipmentSlots(random, difficulty);
		setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
	}

	/**The arrows of this titan are not implemented yet. It only draws its bow*/
	@Override
	public void performRangedAttack(LivingEntity target, float distanceFactor)
	{
		if (distanceTo(target) > (getBbWidth() + target.getBbWidth() + getSizeMultiplier()) * 8.0F) return;
		attackTimer = 10;
		level().playSound(null, getX(), getEyeY(), getZ(), SoundEvents.SKELETON_SHOOT, SoundSource.HOSTILE, getSoundVolume(), 1.0F / (random.nextFloat() * 0.4F + 0.8F));
	}
}
