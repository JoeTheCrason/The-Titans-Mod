package net.mrbt0907.thetitans.client;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.mrbt0907.thetitans.entity.god.EntityWitherzilla;

/**The void has no sky or clouds. The fog turns white while Witherzilla is around*/
public class VoidEffects extends DimensionSpecialEffects
{
	private static final Vec3 WHITE = new Vec3(1.0D, 1.0D, 1.0D);
	private static final Vec3 DARK = new Vec3(0.09D, 0.09D, 0.09D);

	public VoidEffects()
	{
		super(Float.NaN, true, SkyType.NONE, false, false);
	}

	@Override
	public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness)
	{
		ClientLevel level = Minecraft.getInstance().level;
		if (level != null)
			for (Entity entity : level.entitiesForRendering())
				if (entity instanceof EntityWitherzilla)
					return WHITE;
		return DARK;
	}

	@Override
	public boolean isFoggyAt(int x, int z)
	{
		return false;
	}

	@Nullable
	@Override
	public float[] getSunriseColor(float timeOfDay, float partialTicks)
	{
		return null;
	}
}
