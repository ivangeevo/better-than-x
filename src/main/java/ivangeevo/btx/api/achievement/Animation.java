package ivangeevo.btx.api.achievement;

@FunctionalInterface
public interface Animation<T> {
	/** Seconds is a running clock, so use it directly for looping motion. */
	void apply(T target, float seconds);
}