package net.mrbt0907.thetitans.items;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.mrbt0907.thetitans.registries.SoundRegistry;
import net.mrbt0907.thetitans.util.DamageSources;

/**Swinging this sword hits everything in a wide area in front of the user*/
public class BaseTitanSword extends BaseSword
{
	public BaseTitanSword(ItemMaterial material, Properties properties)
	{
		super(material, 90.0D, properties);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack)
	{
		return UseAnim.BOW;
	}

	private void slash(LivingEntity attacker, ItemStack stack)
	{
		Level level = attacker.level();
		double range = getRange();
		Vec3 look = attacker.getLookAngle().scale(range);
		DamageSource source = DamageSources.causeTitanDamage(attacker);

		for (Entity entity : level.getEntities(attacker, attacker.getBoundingBox().inflate(range, range * 0.5D, range).move(look.x, attacker.getEyeHeight() + look.y, look.z)))
		{
			if (entity.isInvulnerableTo(source)) continue;

			if (entity instanceof PrimedTnt)
				destroy(level, attacker, entity, stack, 4.0F);
			else if (entity instanceof AbstractHurtingProjectile)
				destroy(level, attacker, entity, stack, 0.0F);
			else if (entity instanceof LivingEntity living && living.isAlive())
				hurtEnemy(stack, living, attacker);
			else if (entity instanceof PartEntity<?>)
				entity.hurt(source, getTier().getAttackDamageBonus());
		}
	}

	private static void destroy(Level level, LivingEntity attacker, Entity entity, ItemStack stack, float power)
	{
		level.explode(attacker, entity.getX(), entity.getY(), entity.getZ(), power, Level.ExplosionInteraction.NONE);
		entity.discard();
		damageItem(stack, attacker);
	}

	private static void damageItem(ItemStack stack, LivingEntity attacker)
	{
		stack.hurtAndBreak(1, attacker, entity -> entity.broadcastBreakEvent(EquipmentSlot.MAINHAND));
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
	{
		damageItem(stack, attacker);
		target.hurt(DamageSources.causeTitanDamage(attacker), getTier().getAttackDamageBonus());
		return true;
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity attacker)
	{
		if (attacker.level().isClientSide)
			attacker.playSound(SoundRegistry.get("titan.swing"), 10.0F, 0.75F);
		else
			slash(attacker, stack);
		return false;
	}

	protected double getRange()
	{
		return 7.0D;
	}
}
