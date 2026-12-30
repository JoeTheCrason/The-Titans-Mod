package net.mrbt0907.thetitans.util.client;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.mrbt0907.thetitans.util.interfaces.IBossBar;

/**Tracks and renders the boss bars of every nearby titan*/
public class BossBarManager
{
	private static final Map<IBossBar, GuiBossBarEntry> ENTRIES = new LinkedHashMap<>();
	private static long ticks;

	@SubscribeEvent
	public static void tick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
		{
			ENTRIES.clear();
			return;
		}
		if (mc.isPaused()) return;

		if (ticks++ % 10L == 0L)
		{
			ENTRIES.values().removeIf(entry -> entry.isDead() || ((Entity) entry.getEntry()).level() != mc.level);
			for (Entity entity : mc.level.entitiesForRendering())
				if (entity instanceof IBossBar candidate && !candidate.isBarDead())
					ENTRIES.computeIfAbsent(candidate, GuiBossBarEntry::new);
		}

		ENTRIES.values().forEach(GuiBossBarEntry::onUpdate);
	}

	public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight)
	{
		if (Minecraft.getInstance().options.hideGui) return;
		int slots = screenHeight / 65;
		int index = 0;
		for (GuiBossBarEntry entry : ENTRIES.values())
		{
			if (index >= slots) break;
			if (entry.canRender())
				GuiBossBar.renderNewBar(graphics, screenWidth, index++, entry);
		}
	}
}
