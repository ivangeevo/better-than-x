package ivangeevo.btx.api.achievement;

import net.minecraft.core.util.helper.Axis;

/** Ready-made motions for {@link SceneObject#with}. */
public final class Behaviors {
	private static final float TAU = (float) (Math.PI * 2.0);

	private Behaviors() {}

	public static Animation<Transform> spin(Axis axis, float rpm) {
		return (t, seconds) -> {
			float angle = seconds * rpm * 6.0F;
			switch (axis) {
				case X -> t.pitch += angle;
				case Y -> t.yaw += angle;
				default -> t.roll += angle;
			}
		};
	}

	/** Moves up and down by amplitude tiles once per period seconds. */
	public static Animation<Transform> bob(float amplitude, float period) {
		return (t, seconds) -> t.dy += (float) Math.sin(seconds / period * TAU) * amplitude;
	}

	/** Rocks side to side by degrees once per period seconds. */
	public static Animation<Transform> sway(float degrees, float period) {
		return (t, seconds) -> t.roll += (float) Math.sin(seconds / period * TAU) * degrees;
	}

	/** Grows and shrinks by a fraction of its size, e.g. 0.1 for 10%. */
	public static Animation<Transform> pulse(float amount, float period) {
		return (t, seconds) -> t.scale *= 1.0F + (float) Math.sin(seconds / period * TAU) * amount;
	}

	/** Walks distance tiles right and back at speed tiles per second, turning around at each end. */
	public static Animation<Transform> walk(float distance, float speed) {
		return (t, seconds) -> {
			float lap = distance * 2.0F;
			float travelled = (seconds * speed) % lap;
			boolean returning = travelled > distance;
			t.dx += returning ? lap - travelled : travelled;
			t.yaw += returning ? 180.0F : 0.0F;
		};
	}

	/** Steps through a sprite's frames at fps. */
	public static Animation<Transform> flipbook(float fps) {
		return (t, seconds) -> t.frame = (int) (seconds * fps);
	}

	/** Visible for onSeconds, hidden for offSeconds, repeating. */
	public static Animation<Transform> blink(float onSeconds, float offSeconds) {
		return (t, seconds) -> t.visible &= seconds % (onSeconds + offSeconds) < onSeconds;
	}
}