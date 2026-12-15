package ivangeevo.btx.api.achievement;

import net.minecraft.core.achievement.Achievement;
import org.jetbrains.annotations.Nullable;

public record Stage(@Nullable Achievement requires, Blueprint blueprint) {
	/** A stage that is always shown. */
	public static Stage of(Blueprint blueprint) {
		return new Stage(null, blueprint);
	}

	/** A stage shown once the achievement is unlocked. */
	public static Stage when(Achievement requires, Blueprint blueprint) {
		return new Stage(requires, blueprint);
	}
}