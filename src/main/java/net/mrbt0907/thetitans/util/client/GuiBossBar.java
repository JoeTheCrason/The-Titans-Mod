package net.mrbt0907.thetitans.util.client;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.mrbt0907.thetitans.util.StringUtil;
import net.mrbt0907.thetitans.util.interfaces.IBossBar;
import net.mrbt0907.thetitans.util.math.Maths;

public class GuiBossBar
{
	private static final int TEXT_COLOR = 0xFFC0C0C0;
	private static final int DAMAGE_COLOR = 0xFFC02000;

	public static void renderNewBar(GuiGraphics graphics, int screenWidth, int offset, GuiBossBarEntry entry)
	{
		Font font = Minecraft.getInstance().font;
		IBossBar bar = entry.getEntry();
		ResourceLocation texture = entry.getTexture();
		int x = screenWidth / 2 - 104 + shake(entry);
		int y = offset * 30 + 5 + shake(entry);

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		graphics.blit(texture, x, y, 0, 0, 256, 51);

		if (entry.getHealthIndicator() > entry.getHealth())
			drawBar(graphics, texture, x, y, bar.getHealthBarStart(), 102, bar.getHealthBarLength(), entry.getHealthIndicator() / entry.getMaxHealth());

		if (entry.getHealth() > 0.0D)
		{
			if (bar.canColorHealth()) color(graphics, entry.rgb, 0);
			drawBar(graphics, texture, x, y, bar.getHealthBarStart(), 51, bar.getHealthBarLength(), entry.getHealth() / entry.getMaxHealth());
			graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		}

		if (bar.hasStamina())
		{
			if (entry.getStaminaIndicator() > entry.getStamina())
				drawMirroredBar(graphics, texture, x, y, bar.getStaminaBarStart(), 204, bar.getStaminaBarLength(), entry.getStaminaIndicator() / entry.getMaxStamina());

			if (entry.getStamina() > 0.0D)
			{
				if (bar.canColorStamina()) color(graphics, entry.rgb, 3);
				drawMirroredBar(graphics, texture, x, y, bar.getStaminaBarStart(), 153, bar.getStaminaBarLength(), entry.getStamina() / entry.getMaxStamina());
				graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
			}
		}

		int center = x + bar.getHealthBarLength() / 2;
		graphics.drawCenteredString(font, bar.getBarName(), center, y + bar.getNameBarStart(), TEXT_COLOR);
		graphics.drawCenteredString(font, StringUtil.parseDouble(entry.getHealth()), center, y + bar.getHealthNameStart(), TEXT_COLOR);

		double damage = entry.getLastTotalDamage();
		if (bar.canShowDamage() && damage > 0.0D)
		{
			String output = damage < entry.getMaxHealth() ? StringUtil.parseDouble(damage) : damage >= entry.getMaxHealth() * 1.5D ? "Overkill" : "Killed";
			graphics.drawString(font, output, x + 200 - font.width(output) / 2 + entry.getHurtTime() / 4, y + 4, DAMAGE_COLOR);
		}
		RenderSystem.disableBlend();
	}

	private static int shake(GuiBossBarEntry entry)
	{
		if (!entry.getEntry().canShowDamage() || !entry.damaged()) return 0;
		return (int) (Maths.random(-5, 5) * Mth.clamp(entry.getLastDamage() / (entry.getMaxHealth() / 100.0D), 0.1D, 1.0D));
	}

	/**Bars missing a color stay untinted*/
	private static void color(GuiGraphics graphics, int[] rgb, int start)
	{
		if (rgb.length >= start + 3)
			graphics.setColor(Mth.clamp(rgb[start] / 255.0F, 0.0F, 1.0F), Mth.clamp(rgb[start + 1] / 255.0F, 0.0F, 1.0F), Mth.clamp(rgb[start + 2] / 255.0F, 0.0F, 1.0F), 1.0F);
	}

	private static void drawBar(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v, int width, double amount)
	{
		graphics.blit(texture, x, y, u, v, (int) (width * Mth.clamp(amount, 0.0D, 1.0D)), 51);
	}

	private static void drawMirroredBar(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v, int width, double amount)
	{
		int length = (int) (width * Mth.clamp(amount, 0.0D, 1.0D));
		graphics.blit(texture, x + width - length, y, u + width - length, v, length, 51);
		graphics.blit(texture, x + width, y, width, v, length, 51);
	}
}
