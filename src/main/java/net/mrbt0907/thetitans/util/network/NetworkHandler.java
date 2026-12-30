package net.mrbt0907.thetitans.util.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.util.interfaces.INetworkReciever;

public class NetworkHandler
{
	private static final String PROTOCOL = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(TheTitans.MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

	public static void init()
	{
		CHANNEL.registerMessage(0, PacketNBT.class, PacketNBT::toBytes, PacketNBT::new, PacketNBT::onMessage);
	}

	public static void register(INetworkReciever reciever)
	{
		PacketNBT.register(reciever);
	}

	public static void sendToClients(String recieverID, int commandID, CompoundTag nbt, Level level)
	{
		CHANNEL.send(PacketDistributor.DIMENSION.with(level::dimension), new PacketNBT(recieverID, commandID, nbt));
	}

	public static void sendToServer(String recieverID, int commandID, CompoundTag nbt)
	{
		CHANNEL.sendToServer(new PacketNBT(recieverID, commandID, nbt));
	}
}
