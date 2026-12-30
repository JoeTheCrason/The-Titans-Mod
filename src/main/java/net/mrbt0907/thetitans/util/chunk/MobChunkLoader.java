package net.mrbt0907.thetitans.util.chunk;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.mrbt0907.thetitans.TheTitans;

/**Keeps the chunks around titans loaded*/
public class MobChunkLoader
{
	private static final int RADIUS = 2;
	private static final Map<UUID, LoadedArea> LOADED = new HashMap<>();

	private record LoadedArea(ServerLevel level, ChunkPos center, Set<ChunkPos> chunks) {}

	public static void init()
	{
		// Tickets are recreated by the titans themselves, so anything that was saved is stale
		ForgeChunkManager.setForcedChunkLoadingCallback(TheTitans.MODID, (level, helper) -> List.copyOf(helper.getEntityTickets().keySet()).forEach(helper::removeAllTickets));
	}

	public static void updateLoaded(Entity mob)
	{
		if (!(mob.level() instanceof ServerLevel level)) return;
		ChunkPos center = new ChunkPos(SectionPos.blockToSectionCoord(mob.getX()), SectionPos.blockToSectionCoord(mob.getZ()));
		LoadedArea old = LOADED.get(mob.getUUID());
		if (old != null && old.level == level && old.center.equals(center)) return;

		Set<ChunkPos> chunks = new HashSet<>();
		for (int x = center.x - RADIUS; x <= center.x + RADIUS; x++)
			for (int z = center.z - RADIUS; z <= center.z + RADIUS; z++)
			{
				chunks.add(new ChunkPos(x, z));
				ForgeChunkManager.forceChunk(level, TheTitans.MODID, mob, x, z, true, true);
			}

		if (old != null)
			for (ChunkPos pos : old.chunks)
				if (old.level != level || !chunks.contains(pos))
					ForgeChunkManager.forceChunk(old.level, TheTitans.MODID, mob, pos.x, pos.z, false, true);

		LOADED.put(mob.getUUID(), new LoadedArea(level, center, chunks));
	}

	public static void stopLoading(Entity mob)
	{
		if (mob.level().isClientSide) return;
		LoadedArea area = LOADED.remove(mob.getUUID());
		if (area != null)
			for (ChunkPos pos : area.chunks)
				ForgeChunkManager.forceChunk(area.level, TheTitans.MODID, mob, pos.x, pos.z, false, true);
	}

	/**Forgets everything that was loaded. Used when the server stops*/
	public static void reset()
	{
		LOADED.clear();
	}
}
