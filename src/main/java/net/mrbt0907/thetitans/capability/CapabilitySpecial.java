package net.mrbt0907.thetitans.capability;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

/**Tracks the special gauge of a titan weapon*/
public class CapabilitySpecial
{
	public static final Capability<CapabilitySpecial> INSTANCE = CapabilityManager.get(new CapabilityToken<>() {});

	public double maxGauge = 100.0D;
	public double gauge;

	public void onAttack() {}

	public static class Provider implements ICapabilitySerializable<CompoundTag>
	{
		private final CapabilitySpecial special = new CapabilitySpecial();
		private final LazyOptional<CapabilitySpecial> optional = LazyOptional.of(() -> special);

		@Override
		public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side)
		{
			return INSTANCE.orEmpty(capability, optional);
		}

		@Override
		public CompoundTag serializeNBT()
		{
			CompoundTag nbt = new CompoundTag();
			nbt.putDouble("gauge", special.gauge);
			nbt.putDouble("maxGauge", special.maxGauge);
			return nbt;
		}

		@Override
		public void deserializeNBT(CompoundTag nbt)
		{
			special.gauge = nbt.getDouble("gauge");
			special.maxGauge = nbt.getDouble("maxGauge");
		}
	}
}
