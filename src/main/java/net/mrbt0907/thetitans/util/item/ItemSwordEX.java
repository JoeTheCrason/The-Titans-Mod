package net.mrbt0907.thetitans.util.item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;

public abstract class ItemSwordEX extends SwordItem
{
	public static final UUID ATTACK_REACH_UUID = UUID.fromString("48e66d5e-b050-4c55-a08f-cadfbbd48bda");
	public final double attackReach;
	private int targetIndex;

	public ItemSwordEX(Tier tier, double extendedAttackReach, Properties properties)
	{
		super(tier, 3, -2.4F, properties);
		attackReach = extendedAttackReach;
	}

	/**Runs before the vanilla damage triggers on the victim. Return true to cancel vanilla damage calculations. Return shouldCancel to use the vanilla result. Also cancels onAttack()*/
	public abstract boolean onAttackPre(ItemStack stack, Level level, Player attacker, Entity victim, int victimIndex, boolean shouldCancel);
	/**Runs after the vanilla damage triggers on the victim. Return true to continue further vanilla itemstack operations. Return shouldContinue to use the vanilla result*/
	public abstract boolean onAttack(ItemStack stack, Level level, Player attacker, Entity victim, int victimIndex);
	/**Runs when the player swings this sword at anytime*/
	public abstract void onSwing(ItemStack stack, Level level, Player attacker);
	/**Runs when the player right clicks with this sword*/
	public abstract void onStartUse(ItemStack stack, Level level, Player attacker);
	/**Runs while the player holds right click with this sword*/
	public abstract void onTickUse(ItemStack stack, Level level, Player attacker, int timeLeft);
	/**Runs when the player releases right click with this sword in hand*/
	public abstract void onStopUse(ItemStack stack, Level level, Player attacker, int timeLeft);
	/**Returns a list of additional entities this sword should attempt to attack. Return null or an empty list to just attack the original target if they exist*/
	public List<Entity> getTargets(ItemStack stack, Level level, Player attacker)
	{
		return null;
	}
	/**Runs when attributes for this sword are being gathered. Add attribute modifiers in attributes. Existing values will be overwritten*/
	public void getAttributes(EquipmentSlot slot, Map<Attribute, AttributeModifier> attributes) {}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker)
	{
		if (!(attacker instanceof Player player)) return super.hurtEnemy(stack, victim, attacker);
		return onAttack(stack, attacker.level(), player, victim, targetIndex) && super.hurtEnemy(stack, victim, attacker);
	}

	@Override
	public boolean onLeftClickEntity(ItemStack stack, Player player, Entity victim)
	{
		boolean shouldStopAttack = super.onLeftClickEntity(stack, player, victim);
		if (targetIndex < 0)
			swingAt(stack, player);

		int index = Math.max(targetIndex, 0);
		ItemStack offhand = player.getOffhandItem();
		if (offhand.getItem() instanceof ItemSwordEX sword)
			sword.onAttackPre(offhand, player.level(), player, victim, index, shouldStopAttack);

		return onAttackPre(stack, player.level(), player, victim, index, shouldStopAttack) || shouldStopAttack;
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity attacker)
	{
		if (attacker instanceof Player player)
			swingAt(stack, player);
		return super.onEntitySwing(stack, attacker);
	}

	private void swingAt(ItemStack stack, Player player)
	{
		onSwing(stack, player.level(), player);
		List<Entity> targets = getTargets(stack, player.level(), player);
		if (targets != null)
			for (int i = 0; i < targets.size(); i++)
			{
				targetIndex = i + 1;
				player.attack(targets.get(i));
			}
		targetIndex = -1;
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity attacker, int timeLeft)
	{
		if (attacker instanceof Player player)
			onStopUse(stack, level, player, timeLeft);
	}

	@Override
	public void onUseTick(Level level, LivingEntity attacker, ItemStack stack, int timeLeft)
	{
		if (attacker instanceof Player player)
			onTickUse(stack, level, player, timeLeft);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player attacker, InteractionHand hand)
	{
		InteractionResultHolder<ItemStack> result = super.use(level, attacker, hand);
		if (result.getResult() != InteractionResult.FAIL)
			onStartUse(result.getObject(), level, attacker);
		return result;
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack)
	{
		Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create(super.getAttributeModifiers(slot, stack));
		if (slot == EquipmentSlot.MAINHAND && attackReach != 0.0D)
			modifiers.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(ATTACK_REACH_UUID, "Weapon modifier", attackReach, AttributeModifier.Operation.ADDITION));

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
