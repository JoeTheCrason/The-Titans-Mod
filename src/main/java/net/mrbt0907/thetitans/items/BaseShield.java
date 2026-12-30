package net.mrbt0907.thetitans.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;

public class BaseShield extends ShieldItem
{
	public BaseShield(int durability, Properties properties)
	{
		super(properties.durability(durability));
	}

	@Override
	public Component getName(ItemStack stack)
	{
		return Component.translatable(getDescriptionId());
	}
}
