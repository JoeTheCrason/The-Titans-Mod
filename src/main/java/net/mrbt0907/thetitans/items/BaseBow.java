package net.mrbt0907.thetitans.items;

public class BaseBow extends AbstractTitanBow
{
	public BaseBow(int durability, Properties properties)
	{
		this(durability, 1.0F, 1, properties);
	}

	public BaseBow(int durability, float velocity, int arrows, Properties properties)
	{
		super(null, 1, properties.durability(durability));
		setArrowVelocity(3.0F + velocity);
		setArrowAmount(Math.max(arrows, 1));
	}
}
