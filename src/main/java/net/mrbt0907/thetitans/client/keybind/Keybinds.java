package net.mrbt0907.thetitans.client.keybind;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;

public class Keybinds
{
	public static final String CATEGORY = "key.categories.titans";
	public static final KeyMapping KEY_ABILITY = new KeyMapping("key.mrbt0907.ability", new KeyConflictOverlap(false, false), InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_RIGHT, CATEGORY);
	public static final KeyMapping KEY_ALT_ABILITY = new KeyMapping("key.mrbt0907.alt.ability", new KeyConflictOverlap(false, true), InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
	public static final KeyMapping KEY_SPECIAL_ABILITY = new KeyMapping("key.mrbt0907.special.ability", new KeyConflictOverlap(true, false), InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_RIGHT, CATEGORY);
	public static final IKeyConflictContext UNIVERSAL = new KeyConflictUniversal();

	/**Allows other key bindings to share a key with the abilities*/
	public static void updateConflicts()
	{
		for (KeyMapping keybind : Minecraft.getInstance().options.keyMappings)
			if (keybind.getKeyConflictContext() == KeyConflictContext.UNIVERSAL)
				keybind.setKeyConflictContext(UNIVERSAL);
	}

	public static class KeyConflictUniversal implements IKeyConflictContext
	{
		@Override
		public boolean isActive()
		{
			return true;
		}

		@Override
		public boolean conflicts(IKeyConflictContext other)
		{
			return !(other instanceof KeyConflictOverlap overlap) || overlap.noOverlapping;
		}
	}

	public static class KeyConflictOverlap implements IKeyConflictContext
	{
		public final boolean overlap;
		public final boolean noOverlapping;

		public KeyConflictOverlap(boolean overlap, boolean noOverlapping)
		{
			this.overlap = overlap;
			this.noOverlapping = noOverlapping;
		}

		@Override
		public boolean isActive()
		{
			return !KeyConflictContext.GUI.isActive();
		}

		@Override
		public boolean conflicts(IKeyConflictContext other)
		{
			if (!(other instanceof KeyConflictOverlap context)) return other == KeyConflictContext.IN_GAME;
			return noOverlapping || overlap && context.overlap;
		}
	}
}
