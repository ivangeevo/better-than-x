package ivangeevo.btx.api.achievement;

import net.minecraft.core.util.helper.MathHelper;

/** Ground height per column. Smaller y is higher up. */
public final class Heightmap {
	private final int minX;
	private final int[] heights;

	public Heightmap(int minX, int[] heights) {
		if (heights.length == 0) {
			throw new SceneException("Heightmap needs at least one column");
		}
		this.minX = minX;
		this.heights = heights;
	}

	public int minX() {
		return this.minX;
	}

	public int maxX() {
		return this.minX + this.heights.length - 1;
	}

	/** The y of the surface tile; columns past the ends repeat the edge. */
	public int at(int x) {
		return this.heights[MathHelper.clamp(x, minX(), maxX()) - this.minX];
	}

	/** The topmost surface y in the range (the smallest y). */
	public int highest(int x1, int x2) {
		int top = Integer.MAX_VALUE;
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			top = Math.min(top, at(x));
		}
		return top;
	}

	/** The bottommost surface y in the range (the largest y). */
	public int lowest(int x1, int x2) {
		int bottom = Integer.MIN_VALUE;
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			bottom = Math.max(bottom, at(x));
		}
		return bottom;
	}

	public Pos top(int x) {
		return new Pos(x, at(x));
	}
}