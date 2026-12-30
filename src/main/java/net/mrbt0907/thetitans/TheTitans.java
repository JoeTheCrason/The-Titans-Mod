package net.mrbt0907.thetitans;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.mrbt0907.thetitans.capability.CapabilityHandler;
import net.mrbt0907.thetitans.config.ConfigMain;
import net.mrbt0907.thetitans.event.GameEventHandler;
import net.mrbt0907.thetitans.event.InternalEventHandler;
import net.mrbt0907.thetitans.network.NetworkReciever;
import net.mrbt0907.thetitans.registries.BlockRegistry;
import net.mrbt0907.thetitans.registries.EntityRegistry;
import net.mrbt0907.thetitans.registries.ItemRegistry;
import net.mrbt0907.thetitans.registries.SoundRegistry;
import net.mrbt0907.thetitans.registries.WorldRegistry;
import net.mrbt0907.thetitans.util.chunk.MobChunkLoader;
import net.mrbt0907.thetitans.util.network.NetworkHandler;

@Mod(TheTitans.MODID)
public class TheTitans
{
	public static final String MODID = "thetitans";
	public static final String MODNAME = "The Titans Mod";
	public static final ResourceKey<net.minecraft.world.level.Level> DIMENSION_VOID = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(MODID, "void"));
	public static final NetworkReciever NETWORK = new NetworkReciever();
	private static final Logger LOGGER = LogManager.getLogger(MODNAME);

	public TheTitans()
	{
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		// Blocks and entities add their own items, so they have to load before the item registry is used
		SoundRegistry.SOUNDS.register(modBus);
		BlockRegistry.BLOCKS.register(modBus);
		EntityRegistry.ATTRIBUTES.register(modBus);
		EntityRegistry.ENTITIES.register(modBus);
		ItemRegistry.ITEMS.register(modBus);
		ItemRegistry.TABS.register(modBus);
		WorldRegistry.FEATURES.register(modBus);
		WorldRegistry.DENSITY_FUNCTIONS.register(modBus);
		modBus.addListener(EntityRegistry::registerAttributes);
		modBus.addListener(CapabilityHandler::register);
		modBus.addListener(TheTitans::setup);

		MinecraftForge.EVENT_BUS.register(GameEventHandler.class);
		MinecraftForge.EVENT_BUS.register(InternalEventHandler.class);
		MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.item.ItemStack.class, CapabilityHandler::attach);

		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ConfigMain.SPEC);
		NetworkHandler.init();
		NetworkHandler.register(NETWORK);
	}

	private static void setup(FMLCommonSetupEvent event)
	{
		event.enqueueWork(() ->
		{
			MobChunkLoader.init();
			// Titans have far more health and damage than vanilla allows
			removeLimit(Attributes.MAX_HEALTH);
			removeLimit(Attributes.ATTACK_DAMAGE);
			// Bedrock can be mined with void tools or better
			Blocks.BEDROCK.getStateDefinition().getPossibleStates().forEach(state ->
			{
				state.destroySpeed = 10000.0F;
				state.requiresCorrectToolForDrops = true;
			});
		});
	}

	private static void removeLimit(Attribute attribute)
	{
		if (attribute instanceof RangedAttribute ranged)
			ranged.maxValue = Math.max(ranged.maxValue, Float.MAX_VALUE);
	}

	public static void debug(Object message)
	{
		if (ConfigMain.isDebugMode())
			log(Level.INFO, "[DEBUG] " + message);
	}

	public static void info(Object message)
	{
		log(Level.INFO, message);
	}

	public static void warn(Object message)
	{
		log(Level.WARN, message);
	}

	public static void error(Object message)
	{
		log(Level.ERROR, message);
	}

	private static void log(Level level, Object message)
	{
		if (message instanceof Throwable error)
			LOGGER.log(level, error.getMessage(), error);
		else
			LOGGER.log(level, message);
	}
}
