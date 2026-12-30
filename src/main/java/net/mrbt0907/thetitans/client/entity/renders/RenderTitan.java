package net.mrbt0907.thetitans.client.entity.renders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.mrbt0907.thetitans.entity.titan.EntityTitan;

public abstract class RenderTitan<T extends EntityTitan, M extends EntityModel<T>> extends MobRenderer<T, M>
{
	protected RenderTitan(EntityRendererProvider.Context context, M model)
	{
		super(context, model, 0.0F);
	}

	@Override
	public boolean shouldRender(T titan, Frustum frustum, double camX, double camY, double camZ)
	{
		return true;
	}

	@Override
	protected void scale(T titan, PoseStack stack, float partialTick)
	{
		float size = titan.getSizeMultiplier();
		stack.scale(size, size, size);
		stack.mulPose(Axis.XP.rotationDegrees(45.0F));
		stack.translate(0.0F, 0.75F, 0.325F);
	}
}
