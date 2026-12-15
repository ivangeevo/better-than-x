package ivangeevo.btx.api.achievement;

import org.jetbrains.annotations.Nullable;

import java.util.Random;

public final class Scatter implements TerrainOp {
	private final Cell cell;
	private @Nullable Heightmap surface;
	private int x1 = Integer.MIN_VALUE;
	private int x2 = Integer.MAX_VALUE;
	private float density = 1.0F;
	private int stack = 1;

	Scatter(Cell cell) {
		this.cell = cell;
	}

	public Scatter on(Heightmap surface) {
		this.surface = surface;
		return this;
	}

	public Scatter between(int x1, int x2) {
		this.x1 = Math.min(x1, x2);
		this.x2 = Math.max(x1, x2);
		return this;
	}

	/** Chance per column from 0 to 1. */
	public Scatter density(float density) {
		this.density = density;
		return this;
	}

	/** How many tiles tall each spot grows. */
	public Scatter stack(int stack) {
		this.stack = stack;
		return this;
	}

	@Override
	public Phase phase() {
		return Phase.VEGETATION;
	}

	@Override
	public void apply(SceneCanvas canvas, Random random) {
		if (this.surface == null) {
			throw new SceneException("scatter(...) needs .on(surface)");
		}
		for (int x = Math.max(this.x1, canvas.minX()); x <= Math.min(this.x2, canvas.maxX()); x++) {
			if (random.nextFloat() >= this.density) {
				continue;
			}
			int y = this.surface.at(x);
			for (int s = 1; s <= this.stack; s++) {
				canvas.apply(this.cell, x, y - s);
			}
		}
	}
}