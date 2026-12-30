package net.mrbt0907.thetitans.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.client.entity.models.ModelCreeperTitanNuclear;
import net.mrbt0907.thetitans.client.entity.models.ModelWitherzilla;
import net.mrbt0907.thetitans.client.entity.renders.*;
import net.mrbt0907.thetitans.client.keybind.InputHandler;
import net.mrbt0907.thetitans.client.keybind.Keybinds;
import net.mrbt0907.thetitans.registries.EntityRegistry;
import net.mrbt0907.thetitans.util.client.BossBarManager;
import net.mrbt0907.thetitans.util.client.CameraHandler;

@Mod.EventBusSubscriber(modid = TheTitans.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup
{
	@SubscribeEvent
	public static void onSetup(FMLClientSetupEvent event)
	{
		MinecraftForge.EVENT_BUS.register(ClientEventHandler.class);
		MinecraftForge.EVENT_BUS.register(InputHandler.class);
		MinecraftForge.EVENT_BUS.register(CameraHandler.class);
		MinecraftForge.EVENT_BUS.register(BossBarManager.class);
		event.enqueueWork(Keybinds::updateConflicts);
	}

	@SubscribeEvent
	public static void registerKeybinds(RegisterKeyMappingsEvent event)
	{
		event.register(Keybinds.KEY_ABILITY);
		event.register(Keybinds.KEY_ALT_ABILITY);
		event.register(Keybinds.KEY_SPECIAL_ABILITY);
	}

	@SubscribeEvent
	public static void registerOverlays(RegisterGuiOverlaysEvent event)
	{
		event.registerAboveAll("boss_bars", BossBarManager::render);
	}

	@SubscribeEvent
	public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event)
	{
		event.register(TheTitans.DIMENSION_VOID.location(), new VoidEffects());
	}

	@SubscribeEvent
	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event)
	{
		event.registerLayerDefinition(ModelWitherzilla.LAYER, ModelWitherzilla::createBodyLayer);
		event.registerLayerDefinition(ModelCreeperTitanNuclear.LAYER, ModelCreeperTitanNuclear::createBodyLayer);
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)
	{
		event.registerEntityRenderer(EntityRegistry.SILVERFISH_TITAN_PROTO.get(), RenderSilverfishTitanProto::new);
		event.registerEntityRenderer(EntityRegistry.CAVE_SPIDER_TITAN_PROTO.get(), RenderCaveSpiderTitanProto::new);
		event.registerEntityRenderer(EntityRegistry.SPIDER_TITAN_PROTO.get(), RenderSpiderTitanProto::new);
		event.registerEntityRenderer(EntityRegistry.SKELETON_TITAN_PROTO.get(), RenderSkeletonTitanProto::new);
		event.registerEntityRenderer(EntityRegistry.ZOMBIE_TITAN_PROTO.get(), RenderZombieTitanProto::new);
		event.registerEntityRenderer(EntityRegistry.HUSK_TITAN_PROTO.get(), RenderHuskTitanProto::new);
		event.registerEntityRenderer(EntityRegistry.PIGZOMBIE_TITAN_PROTO.get(), RenderPigZombieTitanProto::new);
		event.registerEntityRenderer(EntityRegistry.WITHERZILLA.get(), RenderWitherzilla::new);
		event.registerEntityRenderer(EntityRegistry.GAMMA_LIGHTNING.get(), RenderGammaLightning::new);
		event.registerEntityRenderer(EntityRegistry.UR_LIGHTNING.get(), RenderUrLightning::new);
	}
}
