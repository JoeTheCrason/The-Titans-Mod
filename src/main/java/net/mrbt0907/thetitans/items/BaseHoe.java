package net.mrbt0907.thetitans.items;

import net.minecraft.world.item.HoeItem;

public class BaseHoe extends HoeItem
{
	public BaseHoe(ItemMaterial material, Properties properties)
	{
		// Hoes always deal the damage of a bare hand
		super(material, (int) -material.getAttackDamageBonus(), 0.0F, properties);
	}
}
