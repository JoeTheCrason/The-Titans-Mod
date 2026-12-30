package net.mrbt0907.thetitans.client.entity.renders;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.mrbt0907.thetitans.client.entity.models.ModelZombieTitan;
import net.mrbt0907.thetitans.entity.boss.EntityPreTitan;

public abstract class AbstractRenderZombieTitan<T extends EntityPreTitan> extends RenderPreTitan<T, HumanoidModel<T>>
{
	protected AbstractRenderZombieTitan(EntityRendererProvider.Context context, ModelLayerLocation body, ModelLayerLocation innerArmor, ModelLayerLocation outerArmor, String texture)
	{
		super(context, new ModelZombieTitan<>(context.bakeLayer(body)), 0.5F, texture);
		addLayer(new ElytraLayer<>(this, context.getModelSet()));
		addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
		addLayer(new HumanoidArmorLayer<>(this, new ModelZombieTitan<>(context.bakeLayer(innerArmor)), new ModelZombieTitan<>(context.bakeLayer(outerArmor)), context.getModelManager()));
	}
}
