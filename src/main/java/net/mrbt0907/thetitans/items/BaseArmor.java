package net.mrbt0907.thetitans.items;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.mrbt0907.thetitans.TheTitans;

public class BaseArmor extends ArmorItem
{
	public BaseArmor(ItemMaterial material, Type type, Properties properties)
	{
		super(material, type, properties);
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type)
	{
		return TheTitans.MODID + ":textures/armor/" + (slot == EquipmentSlot.LEGS ? "overlay/" : "") + getMaterial().getName() + ".png";
	}
}
