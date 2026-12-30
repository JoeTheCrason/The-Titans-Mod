package net.mrbt0907.thetitans.util.item;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public abstract class ItemBowEX extends BowItem
{
	public final Predicate<ItemStack> arrowPredicate;
	private final int enchantability;
	protected int chargeTime = 20;
	protected int arrowAmount = 1;
	protected float arrowDamage = 0.0F;
	protected float accuracy = 1.0F;
	protected float maxVelocity = 3.0F;
	protected boolean autoFire = false;
	protected SoundEvent sound = SoundEvents.ARROW_SHOOT;

	public ItemBowEX(Predicate<ItemStack> arrowType, int enchantability, Properties properties)
	{
		super(properties);
		arrowPredicate = arrowType;
		this.enchantability = enchantability;
	}

	/**Runs when the player right clicks with this bow*/
	public abstract void onStartUse(ItemStack stack, Level level, Player shooter);
	/**Runs while the player holds right click with this bow*/
	public abstract void onTickUse(ItemStack stack, Level level, Player shooter, int timeLeft);
	/**Runs when the player releases right click with this bow in hand*/
	public abstract void onStopUse(ItemStack stack, Level level, Player shooter, int timeLeft);
	/**Runs before all arrows are shot from this bow*/
	public abstract void onShootPre(ItemStack stack, Level level, Player shooter, int timeLeft);
	/**Runs for each arrow shot from this bow. The arrow is null on the client*/
	public abstract void onShoot(ItemStack stack, Level level, Player shooter, AbstractArrow arrow, int timeLeft, int arrowIndex);
	/**Runs after all arrows are shot from this bow*/
	public abstract void onShootPost(ItemStack stack, Level level, Player shooter, int timeLeft);
	/**Runs when any arrow fails to shoot from this bow*/
	public abstract void onShootFail(ItemStack stack, Level level, Player shooter, int timeLeft);

	/**Returns the arrow that this bow will shoot*/
	public AbstractArrow onCreateArrow(ItemStack stack, Level level, Player shooter, AbstractArrow arrow, int timeLeft, int arrowIndex)
	{
		return arrow;
	}

	/**Returns where the created arrow of this bow will shoot from*/
	public Vec3 getShootPos(ItemStack stack, Level level, Player shooter, int arrowIndex)
	{
		return shooter.getEyePosition();
	}

	/**Returns the direction in which the created arrow of this bow will shoot towards*/
	public Vec2 getShootRot(ItemStack stack, Level level, Player shooter, int arrowIndex)
	{
		return shooter.getRotationVector();
	}

	/**Runs when attributes for this bow are being gathered. Add attribute modifiers in attributes. Existing values will be overwritten*/
	public void getAttributes(EquipmentSlot slot, Map<Attribute, AttributeModifier> attributes) {}

	public ItemBowEX setChargeTime(int value) {chargeTime = value; return this;}
	public ItemBowEX setArrowAmount(int value) {arrowAmount = value; return this;}
	public ItemBowEX setArrowAccuracy(float value) {accuracy = value; return this;}
	public ItemBowEX setArrowDamage(float value) {arrowDamage = value; return this;}
	public ItemBowEX setArrowVelocity(float value) {maxVelocity = value; return this;}
	public ItemBowEX setAutofire(boolean value) {autoFire = value; return this;}
	public ItemBowEX setFireSound(SoundEvent value) {sound = value; return this;}

	protected void shoot(ItemStack stack, Level level, Player shooter, int timeLeft)
	{
		onShootPre(stack, level, shooter, timeLeft);
		boolean hasInfinity = shooter.getAbilities().instabuild || stack.getEnchantmentLevel(Enchantments.INFINITY_ARROWS) > 0;
		ItemStack ammo = shooter.getProjectile(stack);
		int charge = net.minecraftforge.event.ForgeEventFactory.onArrowLoose(stack, level, shooter, getUseDuration(stack) - timeLeft, !ammo.isEmpty() || hasInfinity);
		if (charge < 0) return;

		float velocity = getVelocity(stack, charge);
		if (ammo.isEmpty() && !hasInfinity || velocity < 0.1F || arrowAmount <= 0)
		{
			onShootFail(stack, level, shooter, timeLeft);
			return;
		}

		int arrows = arrowAmount + stack.getEnchantmentLevel(Enchantments.MULTISHOT);
		int power = stack.getEnchantmentLevel(Enchantments.POWER_ARROWS);
		int punch = stack.getEnchantmentLevel(Enchantments.PUNCH_ARROWS);
		boolean flame = stack.getEnchantmentLevel(Enchantments.FLAMING_ARROWS) > 0;
		stack.hurtAndBreak(1, shooter, player -> player.broadcastBreakEvent(shooter.getUsedItemHand()));

		for (int i = 0; i < arrows; i++)
		{
			ArrowItem item = (ArrowItem) (ammo.getItem() instanceof ArrowItem ? ammo.getItem() : Items.ARROW);
			if (!level.isClientSide)
			{
				Vec3 position = getShootPos(stack, level, shooter, i);
				Vec2 rotation = getShootRot(stack, level, shooter, i);
				AbstractArrow arrow = customArrow(onCreateArrow(stack, level, shooter, item.createArrow(level, ammo, shooter), timeLeft, i));
				arrow.setPos(position);
				arrow.setBaseDamage(arrow.getBaseDamage() + arrowDamage);
				arrow.getPersistentData().putBoolean("multiShot", true);
				arrow.shootFromRotation(shooter, rotation.x, rotation.y, 0.0F, velocity * maxVelocity, accuracy * arrows);

				if (velocity == 1.0F)
					arrow.setCritArrow(true);
				if (power > 0)
					arrow.setBaseDamage(arrow.getBaseDamage() + power * 0.5D + 0.5D);
				if (punch > 0)
					arrow.setKnockback(punch);
				if (flame)
					arrow.setSecondsOnFire(100);
				if (hasInfinity)
					arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;

				level.addFreshEntity(arrow);
				onShoot(stack, level, shooter, arrow, timeLeft, i);
			}
			else
				onShoot(stack, level, shooter, null, timeLeft, i);

			if (i == 0)
				level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + velocity * 0.5F);
			shooter.awardStat(Stats.ITEM_USED.get(this));

			if (!hasInfinity)
			{
				ammo.shrink(1);
				if (ammo.isEmpty())
				{
					shooter.getInventory().removeItem(ammo);
					ammo = shooter.getProjectile(stack);
					if (ammo.isEmpty())
						break;
				}
			}
		}

		onShootPost(stack, level, shooter, timeLeft);
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity shooter, int timeLeft)
	{
		if (!(shooter instanceof Player player)) return;
		shoot(stack, level, player, timeLeft);
		onStopUse(stack, level, player, timeLeft);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player shooter, InteractionHand hand)
	{
		InteractionResultHolder<ItemStack> result = super.use(level, shooter, hand);
		if (result.getResult() != InteractionResult.FAIL)
			onStartUse(result.getObject(), level, shooter);
		return result;
	}

	@Override
	public void onUseTick(Level level, LivingEntity shooter, ItemStack stack, int timeLeft)
	{
		if (!(shooter instanceof Player player)) return;
		onTickUse(stack, level, player, timeLeft);
		int charge = getUseDuration(stack) - timeLeft;
		if (autoFire && charge > 0 && charge % getChargeTime(stack) == 0)
			shoot(stack, level, player, getUseDuration(stack) - getChargeTime(stack));
	}

	public float getVelocity(ItemStack stack, int charge)
	{
		float f = (float) charge / getChargeTime(stack);
		return Math.min((f * f + f * 2.0F) / 3.0F, 1.0F);
	}

	public int getChargeTime(ItemStack stack)
	{
		return chargeTime;
	}

	@Override
	public Predicate<ItemStack> getAllSupportedProjectiles()
	{
		return stack -> stack.getItem() instanceof ArrowItem && (arrowPredicate == null || arrowPredicate.test(stack));
	}

	@Override
	public int getEnchantmentValue()
	{
		return enchantability;
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack)
	{
		Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create(super.getAttributeModifiers(slot, stack));
		Map<Attribute, AttributeModifier> userModifiers = new HashMap<>();
		getAttributes(slot, userModifiers);
		userModifiers.forEach((attribute, modifier) ->
		{
			modifiers.removeAll(attribute);
			modifiers.put(attribute, modifier);
		});
		return modifiers;
	}
}
