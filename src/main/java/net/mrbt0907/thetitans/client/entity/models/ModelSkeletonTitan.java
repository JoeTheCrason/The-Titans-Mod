package net.mrbt0907.thetitans.client.entity.models;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.mrbt0907.thetitans.entity.boss.EntityPreTitan;

public class ModelSkeletonTitan<T extends EntityPreTitan> extends HumanoidModel<T>
{
	public ModelSkeletonTitan(ModelPart root)
	{
		super(root);
	}

	@Override
	public void prepareMobModel(T titan, float limbSwing, float limbSwingAmount, float partialTick)
	{
		boolean isRightHanded = titan.getMainArm() == HumanoidArm.RIGHT;
		rightArmPose = isRightHanded ? ArmPose.BOW_AND_ARROW : ArmPose.EMPTY;
		leftArmPose = isRightHanded ? ArmPose.EMPTY : ArmPose.BOW_AND_ARROW;
		super.prepareMobModel(titan, limbSwing, limbSwingAmount, partialTick);
	}

	@Override
	public void translateToHand(HumanoidArm side, PoseStack stack)
	{
		float offset = side == HumanoidArm.RIGHT ? 1.0F : -1.0F;
		ModelPart arm = getArm(side);
		arm.x += offset;
		arm.translateAndRotate(stack);
		arm.x -= offset;
	}
}
