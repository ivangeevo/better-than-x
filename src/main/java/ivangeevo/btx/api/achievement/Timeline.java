package ivangeevo.btx.api.achievement;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** A looping script of timed changes, e.g. a lift that rises, waits and falls. */
public final class Timeline implements Animation<Transform> {
	@FunctionalInterface
	public interface Tween {
		void apply(Transform transform, float progress);
	}

	private record Segment(float from, float to, boolean holds, Tween tween) {}

	private final float length;
	private final List<Segment> segments = new ArrayList<>();

	private Timeline(float length) {
		if (length <= 0.0F) {
			throw new SceneException("A timeline loop must be longer than 0 seconds");
		}
		this.length = length;
	}

	public static Timeline loop(float seconds) {
		return new Timeline(seconds);
	}

	/** Runs the tween from 0 to 1 progress over the window, then holds the end state until the loop restarts. */
	public Timeline between(float from, float to, Tween tween) {
		this.segments.add(new Segment(from, to, true, tween));
		return this;
	}

	/** Applies the action from this time until the loop restarts. */
	public Timeline at(float time, Consumer<Transform> action) {
		this.segments.add(new Segment(time, time, true, (t, p) -> action.accept(t)));
		return this;
	}

	/** Like {@link #between} but only active inside the window. */
	public Timeline during(float from, float to, Tween tween) {
		this.segments.add(new Segment(from, to, false, tween));
		return this;
	}

	public Timeline hide(float from, float to) {
		return during(from, to, (t, p) -> t.visible = false);
	}

	@Override
	public void apply(Transform transform, float seconds) {
		float local = seconds % this.length;
		for (Segment segment : this.segments) {
			if (local < segment.from || (!segment.holds && local > segment.to)) {
				continue;
			}
			float span = segment.to - segment.from;
			float progress = span <= 0.0F ? 1.0F : Math.min(1.0F, (local - segment.from) / span);
			segment.tween.apply(transform, progress);
		}
	}
}