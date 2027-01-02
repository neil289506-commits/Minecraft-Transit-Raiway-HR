package org.mtr.mapping.holder;

import org.mtr.mapping.tool.HolderBase;

public final class SoundEvent extends HolderBase<net.minecraft.sounds.SoundEvent> {

	public SoundEvent(net.minecraft.sounds.SoundEvent data) {
		super(data);
	}

	public static SoundEvent cast(HolderBase<?> data) {
		return new SoundEvent((net.minecraft.sounds.SoundEvent) data.data);
	}

	public static boolean isInstance(HolderBase<?> data) {
		return data != null && data.data instanceof net.minecraft.sounds.SoundEvent;
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof HolderBase<?> holder && data.equals(holder.data);
	}

	public Identifier getId() {
		return new Identifier(data.location());
	}
}
