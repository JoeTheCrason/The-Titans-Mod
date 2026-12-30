package net.mrbt0907.thetitans.world.gen;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.mrbt0907.thetitans.entity.god.EntityWitherzilla;
import net.mrbt0907.thetitans.registries.EntityRegistry;

/**Spawns Witherzilla above the center of the void when it is generated*/
public class WitherzillaSpawnFeature extends Feature<NoneFeatureConfiguration>
{
	public WitherzillaSpawnFeature()
	{
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context)
	{
		if (!new ChunkPos(context.origin()).equals(ChunkPos.ZERO)) return false;

		EntityWitherzilla witherzilla = EntityRegistry.WITHERZILLA.get().create(context.level().getLevel());
		if (witherzilla == null) return false;
		witherzilla.moveTo(0.0D, 200.0D, 0.0D, context.random().nextFloat() * 360.0F, 0.0F);
		return context.level().addFreshEntity(witherzilla);
	}
}
