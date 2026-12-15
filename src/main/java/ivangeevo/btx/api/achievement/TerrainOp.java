package ivangeevo.btx.api.achievement;

import java.util.Random;
import java.util.function.BiConsumer;

/** A terrain step. Steps run grouped by {@link Phase}, in call order within a phase. */
public interface TerrainOp {
	Phase phase();

	void apply(SceneCanvas canvas, Random random);

	static TerrainOp of(Phase phase, BiConsumer<SceneCanvas, Random> action) {
		return new TerrainOp() {
			@Override
			public Phase phase() {
				return phase;
			}

			@Override
			public void apply(SceneCanvas canvas, Random random) {
				action.accept(canvas, random);
			}
		};
	}
}