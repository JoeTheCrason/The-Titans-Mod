package net.mrbt0907.thetitans.util.interfaces;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.mrbt0907.thetitans.util.network.NetworkHandler;

public interface INetworkReciever
{
	public String getID();
	public void onClientRecieved(int commandID, CompoundTag nbt);
	public void onServerRecieved(int commandID, CompoundTag nbt, ServerPlayer player);

	/**Sends data to every player in a dimension*/
	public default void sendToClients(int commandID, CompoundTag nbt, Level level)
	{
		NetworkHandler.sendToClients(getID(), commandID, nbt, level);
	}

	public default void sendToServer(int commandID, CompoundTag nbt)
	{
		NetworkHandler.sendToServer(getID(), commandID, nbt);
	}
}
