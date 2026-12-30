package net.mrbt0907.thetitans.items;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.mrbt0907.thetitans.util.item.ItemSwordEX;

public class BaseSword extends ItemSwordEX
{
	public BaseSword(Tier tier, double extendedAttackReach, Properties properties)
	{
		super(tier, extendedAttackReach, properties);
	}

	@Override
	public boolean onAttackPre(ItemStack stack, Level level, Player attacker, Entity victim, int victimIndex, boolean shouldCancel)
	{
		return false;
	}

	@Override
	public boolean onAttack(ItemStack stack, Level level, Player attacker, Entity victim, int victimIndex)
	{
		return false;
	}

	@Override
	public void onSwing(ItemStack stack, Level level, Player attacker) {}

	@Override
	public void onStartUse(ItemStack stack, Level level, Player attacker) {}

	@Override
	public void onTickUse(ItemStack stack, Level level, Player attacker, int timeLeft) {}

	@Override
	public void onStopUse(ItemStack stack, Level level, Player attacker, int timeLeft) {}
}
