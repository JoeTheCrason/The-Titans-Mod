package net.mrbt0907.thetitans.util.network;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.mrbt0907.thetitans.util.interfaces.INetworkReciever;

public class PacketNBT
{
	private static final Map<String, INetworkReciever> RECIEVERS = new HashMap<>();
	private final String recieverID;
	private final int commandID;
	private final CompoundTag nbt;

	public PacketNBT(String id, int index, CompoundTag nbt)
	{
		this.recieverID = id;
		this.commandID = index;
		this.nbt = nbt;
	}

	public PacketNBT(FriendlyByteBuf buffer)
	{
		this(buffer.readUtf(), buffer.readInt(), buffer.readNbt());
	}

	public static void register(INetworkReciever reciever)
	{
		if (RECIEVERS.putIfAbsent(reciever.getID(), reciever) != null)
			throw new IllegalArgumentException("Network reciever " + reciever.getID() + " was already registered");
	}

	public void toBytes(FriendlyByteBuf buffer)
	{
		buffer.writeUtf(recieverID);
		buffer.writeInt(commandID);
		buffer.writeNbt(nbt);
	}

	public void onMessage(Supplier<NetworkEvent.Context> supplier)
	{
		NetworkEvent.Context context = supplier.get();
		context.enqueueWork(() ->
		{
			INetworkReciever reciever = RECIEVERS.get(recieverID);
			if (reciever == null || nbt == null) return;

			ServerPlayer player = context.getSender();
			if (context.getDirection().getReceptionSide().isClient())
				reciever.onClientRecieved(commandID, nbt);
			else if (player != null)
				reciever.onServerRecieved(commandID, nbt, player);
		});
		context.setPacketHandled(true);
	}
}
