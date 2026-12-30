package net.mrbt0907.thetitans.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ConfigMain
{
	public static final ForgeConfigSpec SPEC;
	private static final ForgeConfigSpec.BooleanValue DEBUG_MODE;
	public static final Mobs tab_mobs;
	public static final Titans tab_titans;
	public static final Other tab_other;

	static
	{
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		DEBUG_MODE = builder.comment("Enabling this option will set the mod into debug mode, allowing it to print useful information into the console for debugging purposes.").define("enable_debug_mode", false);
		builder.comment("Change various settings of each mob in the titans mod.").push("mob_settings");
		tab_mobs = new Mobs(builder);
		builder.pop().comment("Change various settings of each titan in the titans mod.").push("titan_settings");
		tab_titans = new Titans(builder);
		builder.pop().comment("A list of settings that do not fit in any other category.").push("other_settings");
		tab_other = new Other(builder);
		builder.pop();
		SPEC = builder.build();
	}

	/**Safe to call before the config has loaded*/
	public static boolean isDebugMode()
	{
		return SPEC.isLoaded() && DEBUG_MODE.get();
	}

	public static class Mobs
	{
		public final ForgeConfigSpec.BooleanValue scale_stats;

		private Mobs(ForgeConfigSpec.Builder builder)
		{
			scale_stats = builder.comment("When enabled, the health, damage and speed of proto titans grow with their variant and size. When disabled, proto titans keep the base attributes of a vanilla mob.").define("scale_proto_titan_stats", true);
		}
	}

	public static class Titans
	{
		public final TitanOptions.Witherzilla tab_witherzilla;

		private Titans(ForgeConfigSpec.Builder builder)
		{
			tab_witherzilla = new TitanOptions.Witherzilla(builder);
		}
	}

	public static class Other
	{
		public final ForgeConfigSpec.BooleanValue enable_nightmare_mode;

		private Other(ForgeConfigSpec.Builder builder)
		{
			enable_nightmare_mode = builder.comment("Enabling this feature will grant all the titans complete control over the configs. Do not enable!").define("the_forbidden_option", false);
		}
	}
}
