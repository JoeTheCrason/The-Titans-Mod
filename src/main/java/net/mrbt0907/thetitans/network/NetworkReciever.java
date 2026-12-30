package net.mrbt0907.thetitans.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.client.ClientHooks;
import net.mrbt0907.thetitans.util.interfaces.INetworkReciever;

public class NetworkReciever implements INetworkReciever
{
	public static final int TARGETS = 0;

	@Override
	public String getID()
	{
		return TheTitans.MODID + "_main";
	}

	@Override
	public void onClientRecieved(int commandID, CompoundTag nbt)
	{
		if (commandID == TARGETS)
			ClientHooks.updateTargets(nbt);
	}

	@Override
	public void onServerRecieved(int commandID, CompoundTag nbt, ServerPlayer player) {}
}
