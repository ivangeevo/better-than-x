package ivangeevo.btx.api.achievement;

import org.jetbrains.annotations.Nullable;

import java.util.Random;

public final class Ground implements TerrainOp {
	private final Heightmap surface;
	private @Nullable Tile top;
	private @Nullable Tile soil;
	private int soilDepth;
	private int x1 = Integer.MIN_VALUE;
	private int x2 = Integer.MAX_VALUE;

	Ground(Heightmap surface) {
		this.surface = surface;
	}

	public Ground top(Object tile) {
		this.top = Tile.of(tile);
		return this;
	}

	/** A layer of depth tiles under the top tile, e.g. dirt. */
	public Ground soil(Object tile, int depth) {
		this.soil = Tile.of(tile);
		this.soilDepth = depth;
		return this;
	}

	public Ground between(int x1, int x2) {
		this.x1 = Math.min(x1, x2);
		this.x2 = Math.max(x1, x2);
		return this;
	}

	@Override
	public Phase phase() {
		return Phase.GROUND;
	}

	@Override
	public void apply(SceneCanvas canvas, Random random) {
		for (int x = Math.max(this.x1, canvas.minX()); x <= Math.min(this.x2, canvas.maxX()); x++) {
			int y = this.surface.at(x);
			canvas.clearAbove(x, y - 1);
			if (this.top != null) {
				canvas.front(x, y, this.top);
			}
			for (int d = 1; d <= this.soilDepth; d++) {
				canvas.both(x, y + d, this.soil);
			}
		}
	}
}