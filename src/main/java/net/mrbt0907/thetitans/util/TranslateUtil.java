package net.mrbt0907.thetitans.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.server.ServerLifecycleHooks;

public class TranslateUtil
{
	public static void sendChat(Player player, String key, Object... values)
	{
		player.sendSystemMessage(translate(key, values));
	}

	public static void sendChatAll(String key, Object... values)
	{
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server != null)
			server.getPlayerList().getPlayers().forEach(player -> sendChat(player, key, values));
	}

	/**Creates a component that is translated on the client. This is safe to use on a dedicated server*/
	public static MutableComponent translate(String key, Object... values)
	{
		return Component.translatable(key, values);
	}
}
