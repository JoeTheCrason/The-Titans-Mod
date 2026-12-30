package net.mrbt0907.thetitans.items;

import net.minecraft.world.item.AxeItem;

public class BaseAxe extends AxeItem
{
	public BaseAxe(ItemMaterial material, Properties properties)
	{
		this(material, 0.0F, properties);
	}

	public BaseAxe(ItemMaterial material, float extraSpeed, Properties properties)
	{
		super(material, 6.0F, -3.0F + extraSpeed, properties);
	}
}
