package net.mrbt0907.thetitans.capability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.items.AbstractTitanWeapon;

public class CapabilityHandler
{
	public static final ResourceLocation TITAN_WEAPON = new ResourceLocation(TheTitans.MODID, "titan_weapon");

	public static void register(RegisterCapabilitiesEvent event)
	{
		event.register(CapabilitySpecial.class);
	}

	@SubscribeEvent
	public static void attach(AttachCapabilitiesEvent<ItemStack> event)
	{
		if (event.getObject().getItem() instanceof AbstractTitanWeapon)
			event.addCapability(TITAN_WEAPON, new CapabilitySpecial.Provider());
	}
}
