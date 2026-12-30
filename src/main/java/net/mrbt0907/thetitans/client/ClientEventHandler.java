package net.mrbt0907.thetitans.client;

import java.util.HashSet;
import java.util.Set;

import com.mojang.blaze3d.shaders.FogShape;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.entity.titan.EntityTitan;
import net.mrbt0907.thetitans.util.client.CameraHandler;

public class ClientEventHandler
{
	private static final float FOG_DISTANCE = 10000.0F;
	private static final Set<Integer> RENDERED_TITANS = new HashSet<>();

	/**Moves the fog away so titans can be seen from far away*/
	@SubscribeEvent
	public static void onFogRender(ViewportEvent.RenderFog event)
	{
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || event.getType() != FogType.NONE) return;
		if (mc.level.dimension() != Level.OVERWORLD && mc.level.dimension() != TheTitans.DIMENSION_VOID) return;
		if (event.getCamera().getEntity() instanceof LivingEntity viewer && (viewer.hasEffect(MobEffects.BLINDNESS) || viewer.hasEffect(MobEffects.DARKNESS))) return;

		event.setNearPlaneDistance(FOG_DISTANCE * 0.75F);
		event.setFarPlaneDistance(FOG_DISTANCE);
		event.setFogShape(FogShape.CYLINDER);
		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onEntityRendered(RenderLivingEvent.Pre<?, ?> event)
	{
		if (event.getEntity() instanceof EntityTitan titan)
			RENDERED_TITANS.add(titan.getId());
	}

	/**The world does not render entities that are in chunks that are not visible, so any titan that was skipped is rendered here*/
	@SubscribeEvent
	public static void onWorldRender(RenderLevelStageEvent event)
	{
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;

		EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
		MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
		Vec3 camera = event.getCamera().getPosition();
		float partialTick = event.getPartialTick();
		boolean rendered = false;
		for (Entity entity : mc.level.entitiesForRendering())
			if (entity instanceof EntityTitan && !RENDERED_TITANS.contains(entity.getId()))
			{
				Vec3 pos = entity.getPosition(partialTick).subtract(camera);
				dispatcher.render(entity, pos.x, pos.y, pos.z, Mth.lerp(partialTick, entity.yRotO, entity.getYRot()), partialTick, event.getPoseStack(), buffers, dispatcher.getPackedLightCoords(entity, partialTick));
				rendered = true;
			}

		if (rendered)
			buffers.endBatch();
		RENDERED_TITANS.clear();
	}

	@SubscribeEvent
	public static void onProjectileImpact(ProjectileImpactEvent event)
	{
		if (event.getEntity().level().isClientSide && event.getRayTraceResult() instanceof EntityHitResult)
			CameraHandler.shakeCamera(1.0F, true);
	}
}
