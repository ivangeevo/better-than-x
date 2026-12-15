package ivangeevo.btx.impl.achievement;

import ivangeevo.btx.api.achievement.CompiledScene;
import ivangeevo.btx.api.achievement.SceneBuilder;
import ivangeevo.btx.api.achievement.SceneCanvas;
import ivangeevo.btx.api.achievement.SceneObject;
import ivangeevo.btx.api.achievement.Strata;
import ivangeevo.btx.api.achievement.TerrainOp;
import ivangeevo.btx.api.achievement.Tile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public final class SceneCompiler {
	private SceneCompiler() {}

	public static CompiledScene compile(SceneBuilder builder) {
		SceneBuilder.Bounds bounds = builder.bounds();
		SceneCanvas canvas = new SceneCanvas(bounds.minX(), bounds.minY(), bounds.maxX(), bounds.maxY());
		Strata strata = builder.strataSpec();
		long seed = builder.seed();

		if (strata != null) {
			for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
				for (int y = bounds.minY(); y <= bounds.maxY(); y++) {
					Tile tile = strata.tileAt(x, y, seed);
					canvas.both(x, y, tile);
				}
			}
		}

		List<TerrainOp> ops = new ArrayList<>(builder.ops());
		List<Integer> order = new ArrayList<>();
		for (int i = 0; i < ops.size(); i++) {
			order.add(i);
		}
		order.sort(Comparator.comparingInt((Integer i) -> ops.get(i).phase().ordinal()).thenComparingInt(i -> i));

		for (int index : order) {
			ops.get(index).apply(canvas, new Random(seed ^ (index + 1L) * 0x2545F4914F6CDD1DL));
		}

		canvas.finish();

		List<SceneObject<?>> objects = new ArrayList<>(canvas.spawned());
		objects.addAll(builder.objects());

		return new CompiledScene(canvas, strata, seed, builder.style(), objects, builder.markers(), builder.regions(), builder.surfaces());
	}
}