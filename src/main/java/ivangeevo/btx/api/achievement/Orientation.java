package ivangeevo.btx.api.achievement;

import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Direction;

public record Orientation(float pitch, float yaw, float roll) {
	public static final Orientation NONE = new Orientation(0.0F, 0.0F, 0.0F);

	/** Assumes the model's long side lies along X, like the standalone axle. */
	public static Orientation of(Axis axis) {
		return switch (axis) {
			case Y -> new Orientation(0.0F, 0.0F, 90.0F);
			case Z -> new Orientation(0.0F, 90.0F, 0.0F);
			default -> NONE;
		};
	}

	public static Orientation of(Direction facing) {
		return switch (facing) {
			case NORTH -> new Orientation(0.0F, 180.0F, 0.0F);
			case EAST -> new Orientation(0.0F, 90.0F, 0.0F);
			case WEST -> new Orientation(0.0F, -90.0F, 0.0F);
			case UP -> new Orientation(-90.0F, 0.0F, 0.0F);
			case DOWN -> new Orientation(90.0F, 0.0F, 0.0F);
			default -> NONE;
		};
	}

	/** Degrees, applied roll first, then yaw, then pitch. */
	public static Orientation raw(float pitch, float yaw, float roll) {
		return new Orientation(pitch, yaw, roll);
	}

	/** Adds the other rotation's angles on top. */
	public Orientation then(Orientation other) {
		return new Orientation(this.pitch + other.pitch, this.yaw + other.yaw, this.roll + other.roll);
	}
}