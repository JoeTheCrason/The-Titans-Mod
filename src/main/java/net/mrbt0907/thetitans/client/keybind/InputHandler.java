package net.mrbt0907.thetitans.client.keybind;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.mrbt0907.thetitans.TheTitans;

/**Handles the ability keys. The abilities themselves are not implemented yet*/
public class InputHandler
{
	private static final int HOLD_TIME = 20;
	private static long abilityTicks;
	private static long altAbilityTicks;
	private static long specialAbilityTicks;

	@SubscribeEvent
	public static void onInputTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.START) return;
		while (Keybinds.KEY_ABILITY.consumeClick())
			abilityTicks = 1;
		while (Keybinds.KEY_ALT_ABILITY.consumeClick())
			altAbilityTicks = 1;
		while (Keybinds.KEY_SPECIAL_ABILITY.consumeClick())
			specialAbilityTicks = 1;

		// When both abilities share a key, holding the key uses the special ability instead
		if (Keybinds.KEY_ABILITY.getKey().equals(Keybinds.KEY_SPECIAL_ABILITY.getKey()))
		{
			if (specialAbilityTicks > 0)
			{
				if (Keybinds.KEY_ABILITY.isDown())
					specialAbilityTicks++;
				else if (specialAbilityTicks < HOLD_TIME)
				{
					specialAbilityTicks = 0;
					onAbilityPressed();
				}
				else
					onSpecialAbilityPressed();
			}
		}
		else
		{
			if (abilityTicks > 0 && !Keybinds.KEY_ABILITY.isDown())
				onAbilityPressed();
			if (specialAbilityTicks > 0 && !Keybinds.KEY_SPECIAL_ABILITY.isDown())
				onSpecialAbilityPressed();
		}

		if (altAbilityTicks > 0 && !Keybinds.KEY_ALT_ABILITY.isDown())
			onAltAbilityPressed();
	}

	public static void onAbilityPressed()
	{
		abilityTicks = 0;
		TheTitans.debug("Did Ability!");
	}

	public static void onAltAbilityPressed()
	{
		altAbilityTicks = 0;
		TheTitans.debug("Did Alt Ability!");
	}

	public static void onSpecialAbilityPressed()
	{
		specialAbilityTicks = 0;
		TheTitans.debug("Did Special Ability!");
	}
}
