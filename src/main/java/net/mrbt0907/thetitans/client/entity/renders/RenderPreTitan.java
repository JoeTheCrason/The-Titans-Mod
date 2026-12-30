package net.mrbt0907.thetitans.client.entity.renders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.mrbt0907.thetitans.entity.boss.EntityPreTitan;

public abstract class RenderPreTitan<T extends EntityPreTitan, M extends EntityModel<T>> extends MobRenderer<T, M>
{
	private final ResourceLocation texture;

	protected RenderPreTitan(EntityRendererProvider.Context context, M model, float shadowSize, String texture)
	{
		super(context, model, shadowSize);
		this.texture = new ResourceLocation(texture);
	}

	@Override
	public ResourceLocation getTextureLocation(T titan)
	{
		return texture;
	}

	@Override
	public boolean shouldRender(T titan, Frustum frustum, double camX, double camY, double camZ)
	{
		return true;
	}

	/**Insects flip onto their back instead of falling over*/
	protected boolean flipsOnDeath()
	{
		return false;
	}

	@Override
	protected float getFlipDegrees(T titan)
	{
		return flipsOnDeath() ? 180.0F : 90.0F;
	}

	@Override
	public void render(T titan, float yaw, float partialTick, PoseStack stack, MultiBufferSource buffers, int light)
	{
		shadowRadius = titan.getBaseWidth() * titan.getSizeMultiplier() * 0.8F;
		super.render(titan, yaw, partialTick, stack, buffers, light);
	}

	@Override
	protected void scale(T titan, PoseStack stack, float partialTick)
	{
		float size = titan.getSizeMultiplier();
		stack.scale(size, size, size);
		if (flipsOnDeath())
			stack.translate(0.0F, titan.deathTime * 0.015F, 0.0F);
	}

	@Override
	protected void setupRotations(T titan, PoseStack stack, float ageInTicks, float yaw, float partialTick)
	{
		stack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
		if (!titan.isAlive())
		{
			float fall = getProgress(titan.deathTime, partialTick) * getFlipDegrees(titan);
			if (flipsOnDeath())
				stack.mulPose(Axis.ZP.rotationDegrees(fall));
			else
			{
				stack.translate(0.0F, 0.0F, getProgress(titan.deathTicks, partialTick) * titan.getSizeMultiplier());
				stack.mulPose(Axis.XN.rotationDegrees(fall));
			}
		}
		else if (isEntityUpsideDown(titan))
		{
			stack.translate(0.0F, titan.getBbHeight() + 0.1F, 0.0F);
			stack.mulPose(Axis.ZP.rotationDegrees(180.0F));
		}

		// Sways the entire body with every step
		if (!flipsOnDeath() && titan.walkAnimation.speed() >= 0.01F)
		{
			float step = titan.walkAnimation.position(partialTick) + 6.0F;
			float sway = (Math.abs(step % 13.0F - 6.5F) - 3.25F) / 3.25F;
			stack.mulPose(Axis.ZP.rotationDegrees(0.15F * titan.getSizeMultiplier() * sway));
		}
	}

	private static float getProgress(int ticks, float partialTick)
	{
		return Math.min(Mth.sqrt(Math.max((ticks + partialTick - 1.0F) / 40.0F, 0.0F)), 1.0F);
	}
}
