package net.mrbt0907.thetitans.items;

import java.util.function.Predicate;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.mrbt0907.thetitans.util.item.ItemBowEX;

public class AbstractTitanBow extends ItemBowEX
{
	public AbstractTitanBow(Predicate<ItemStack> arrowType, int enchantability, Properties properties)
	{
		super(arrowType, enchantability, properties);
	}

	@Override
	public void onStartUse(ItemStack stack, Level level, Player shooter) {}

	@Override
	public void onTickUse(ItemStack stack, Level level, Player shooter, int timeLeft) {}

	@Override
	public void onStopUse(ItemStack stack, Level level, Player shooter, int timeLeft) {}

	@Override
	public void onShootPre(ItemStack stack, Level level, Player shooter, int timeLeft) {}

	@Override
	public void onShoot(ItemStack stack, Level level, Player shooter, AbstractArrow arrow, int timeLeft, int arrowIndex) {}

	@Override
	public void onShootPost(ItemStack stack, Level level, Player shooter, int timeLeft) {}

	@Override
	public void onShootFail(ItemStack stack, Level level, Player shooter, int timeLeft) {}
}
