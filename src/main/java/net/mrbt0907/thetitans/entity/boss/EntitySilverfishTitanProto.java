package net.mrbt0907.thetitans.entity.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.mrbt0907.thetitans.registries.SoundRegistry;

public class EntitySilverfishTitanProto extends EntityPreTitan
{
	public EntitySilverfishTitanProto(EntityType<? extends EntitySilverfishTitanProto> type, Level level)
	{
		super(type, level);
		xpReward = 600;
	}

	@Override
	public void ignite()
	{
		super.ignite();
		playSound(SoundEvents.SILVERFISH_AMBIENT, 10.0F, 1.0F);
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return usesVanillaSounds() ? SoundEvents.SILVERFISH_AMBIENT : SoundRegistry.get("titan.silverfish.living");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source)
	{
		return usesVanillaSounds() ? SoundEvents.SILVERFISH_HURT : SoundRegistry.get("titan.silverfish.grunt");
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return usesVanillaSounds() ? SoundEvents.SILVERFISH_DEATH : SoundRegistry.get("titan.silverfish.death");
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {}

	@Override
	public double getMobHealth()
	{
		return Math.max(2000.0D * getSizeMultiplier() * getStatMultiplier(), 8.0D);
	}

	@Override
	public double getMobAttack()
	{
		return 10.0D * getSizeMultiplier() * getStatMultiplier();
	}

	@Override
	public double getMobSpeed()
	{
		double speed = Math.max(0.9D - getSizeMultiplier() * 0.0125D, 0.5D);
		if (getHealth() <= getMaxHealth() * 0.5F)
			speed *= 2.0D;
		if (getHealth() <= getMaxHealth() * 0.25F)
			speed *= 2.0D;
		return speed;
	}

	@Override
	public int[] getBarColor()
	{
		return new int[] {180 - getVariant(), 180 - getVariant(), 180 - getVariant()};
	}

	@Override
	protected EntityType<?> getBaseMob()
	{
		return EntityType.SILVERFISH;
	}

	@Override
	protected ItemLike getDropItem()
	{
		return Blocks.COBBLESTONE;
	}

	@Override
	protected MutableComponent getTitanName()
	{
		return Component.translatable("entity.omegafish.name");
	}

	@Override
	public float getBaseWidth() {return 0.4F;}

	@Override
	public float getBaseHeight() {return 0.3F;}

	@Override
	public float getBaseEyeHeight() {return 0.1F;}
}
