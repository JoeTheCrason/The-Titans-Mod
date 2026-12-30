package net.mrbt0907.thetitans.registries;

import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.world.VoidIslandDensity;
import net.mrbt0907.thetitans.world.gen.WitherzillaSpawnFeature;

/**World generation code that is used by the data files in data/thetitans/worldgen*/
public class WorldRegistry
{
	public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, TheTitans.MODID);
	public static final DeferredRegister<Codec<? extends DensityFunction>> DENSITY_FUNCTIONS = DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, TheTitans.MODID);

	public static final RegistryObject<WitherzillaSpawnFeature> WITHERZILLA_SPAWN = FEATURES.register("witherzilla_spawn", WitherzillaSpawnFeature::new);
	public static final RegistryObject<Codec<VoidIslandDensity>> VOID_ISLAND = DENSITY_FUNCTIONS.register("void_island", () -> VoidIslandDensity.CODEC.codec());
}
