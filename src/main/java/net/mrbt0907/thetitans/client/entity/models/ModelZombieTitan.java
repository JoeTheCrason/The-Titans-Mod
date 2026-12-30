package net.mrbt0907.thetitans.client.entity.models;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.mrbt0907.thetitans.entity.boss.EntityPreTitan;

public class ModelZombieTitan<T extends EntityPreTitan> extends HumanoidModel<T>
{
	public ModelZombieTitan(ModelPart root)
	{
		super(root);
	}

	@Override
	public void setupAnim(T titan, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch)
	{
		super.setupAnim(titan, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch);
		AnimationUtils.animateZombieArms(leftArm, rightArm, false, attackTime, ageInTicks);
	}
}
