package net.mrbt0907.thetitans.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class TitanOptions
{
	public static class Witherzilla
	{
		public final ForgeConfigSpec.DoubleValue health;
		public final ForgeConfigSpec.DoubleValue armor;
		public final ForgeConfigSpec.DoubleValue attack_damage;
		public final ForgeConfigSpec.DoubleValue movement_speed;
		public final ForgeConfigSpec.IntValue experience;
		public final ForgeConfigSpec.DoubleValue scale;
		public final ForgeConfigSpec.DoubleValue true_scale;

		Witherzilla(ForgeConfigSpec.Builder builder)
		{
			builder.push("witherzilla");
			health = builder.comment("The maximum amount of health this titan will have.").defineInRange("max_health", 10000000.0D, 0.01D, Double.MAX_VALUE);
			armor = builder.comment("The maximum amount of passive armor this titan will have.").defineInRange("max_armor", 100000.0D, 0.0D, Double.MAX_VALUE);
			attack_damage = builder.comment("The amount of base damage this titan will deal. This value will vary depending on the move used.").defineInRange("base_attack_damage", 1000000.0D, 0.0D, Double.MAX_VALUE);
			movement_speed = builder.comment("How fast this titan will move.").defineInRange("movement_speed", 0.5D, 0.0D, Double.MAX_VALUE);
			experience = builder.comment("The amount of experience this titan will drop when defeated.").defineInRange("experience_dropped", 5000000, 0, Integer.MAX_VALUE);
			scale = builder.comment("The amount that the titan's size will be scaled to based on it's vanilla counterpart.").defineInRange("base_form_scale", 512.0D, 0.01D, Float.MAX_VALUE);
			true_scale = builder.comment("The amount that the titan's size will be scaled to based on it's vanilla counterpart when in it's true state.").defineInRange("true_form_scale", 1024.0D, 0.01D, Float.MAX_VALUE);
			builder.pop();
		}
	}
}
