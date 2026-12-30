package net.mrbt0907.thetitans.util.client;

import net.minecraft.resources.ResourceLocation;
import net.mrbt0907.thetitans.util.interfaces.IBossBar;

/**Keeps track of the animations of a single boss bar*/
public class GuiBossBarEntry
{
	private static final int HURT_DURATION = 120;
	private static final int SHAKE_DURATION = 40;

	public int[] rgb;
	private final IBossBar entry;
	private double lastDamage;
	private double lastTotalDamage;
	private double prevHealth;
	private double healthIndicator;
	private double staminaIndicator;
	private int hurtTime;

	public GuiBossBarEntry(IBossBar entry)
	{
		this.entry = entry;
		rgb = entry.getBarColor();
		prevHealth = healthIndicator = getHealth();
		staminaIndicator = getStamina();
	}

	public void onUpdate()
	{
		rgb = entry.getBarColor();
		if (hurtTime > 0 && --hurtTime == 0)
			lastDamage = lastTotalDamage = 0.0D;

		double health = getHealth();
		if (health < prevHealth)
		{
			hurtTime = HURT_DURATION;
			lastDamage = prevHealth - health;
			lastTotalDamage += lastDamage;
		}
		prevHealth = health;

		healthIndicator = updateIndicator(healthIndicator, health, getMaxHealth(), 0.0015D);
		staminaIndicator = updateIndicator(staminaIndicator, getStamina(), getMaxStamina(), 0.005D);
	}

	private double updateIndicator(double indicator, double value, double max, double speed)
	{
		if (indicator > max || indicator < value) return value;
		return hurtTime <= 0 ? Math.max(indicator - max * speed, value) : indicator;
	}

	public double getLastDamage() {return lastDamage;}
	public double getLastTotalDamage() {return lastTotalDamage;}
	public double getHealthIndicator() {return healthIndicator;}
	public double getStaminaIndicator() {return staminaIndicator;}
	public double getHealth() {return entry.getBarHealth();}
	public double getMaxHealth() {return entry.getBarMaxHealth();}
	public double getStamina() {return entry.getBarStamina();}
	public double getMaxStamina() {return entry.getBarMaxStamina();}
	public int getHurtTime() {return hurtTime;}
	public boolean damaged() {return hurtTime > HURT_DURATION - SHAKE_DURATION;}
	public boolean canRender() {return entry.canRenderBar();}
	public ResourceLocation getTexture() {return entry.getBarTexture();}
	public IBossBar getEntry() {return entry;}
	public boolean isDead() {return entry.isBarDead();}
}
