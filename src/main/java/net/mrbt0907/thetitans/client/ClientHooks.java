package net.mrbt0907.thetitans.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.mrbt0907.thetitans.entity.god.EntityWitherzilla;
import net.mrbt0907.thetitans.entity.titan.EntityTitan;
import net.mrbt0907.thetitans.util.client.CameraHandler;

/**Client functions that are used by common classes. Never call these on the server*/
public class ClientHooks
{
	public static void shakeCamera(float strength)
	{
		CameraHandler.shakeCamera(strength);
	}

	/**Shakes the camera based on how far the player is from the titan*/
	public static void shakeCamera(EntityTitan titan, double size, float strength)
	{
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null)
			CameraHandler.shakeCamera(strength * (1.0F - Mth.clamp((float) ((player.distanceTo(titan) - size) / size), 0.0F, 1.0F)));
	}

	public static void updateTargets(CompoundTag nbt)
	{
		ClientLevel level = Minecraft.getInstance().level;
		if (level != null && level.getEntity(nbt.getInt("id")) instanceof EntityWitherzilla witherzilla)
			witherzilla.updateTargets(nbt.getCompound("targets"));
	}
}
