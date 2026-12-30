package net.mrbt0907.thetitans.network;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.entity.god.EntityWitherzilla;

public class PacketTargeting
{
	public static void sendTargets(Level level, EntityWitherzilla witherzilla, List<LivingEntity> targets)
	{
		CompoundTag nbt = new CompoundTag();
		CompoundTag nbtTargets = new CompoundTag();
		nbt.putInt("id", witherzilla.getId());
		for (LivingEntity target : targets)
			nbtTargets.putInt("entity_" + target.getId(), target.getId());
		nbt.put("targets", nbtTargets);
		TheTitans.NETWORK.sendToClients(NetworkReciever.TARGETS, nbt, level);
	}
}
