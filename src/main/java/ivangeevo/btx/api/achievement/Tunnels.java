package ivangeevo.btx.api.achievement;

import java.util.Random;

/** Horizontal cave tunnels winding along a height. */
public final class Tunnels implements TerrainOp {
	private final int y;
	private int wobble = 2;
	private int minRadius = 0;
	private int maxRadius = 2;
	private int chance = 10;
	private int length = 5;
	private Integer spanX1;
	private Integer spanX2;

	private Tunnels(int y) {
		this.y = y;
	}

	public static Tunnels at(int y) {
		return new Tunnels(y);
	}

	/** How far the tunnel strays up and down from its height. */
	public Tunnels wobble(int wobble) {
		this.wobble = Math.max(0, wobble);
		return this;
	}

	public Tunnels radius(int min, int max) {
		if (max < min || min < 0) {
			throw new SceneException("Tunnels radius needs 0 <= min <= max, got " + min + ".." + max);
		}
		this.minRadius = min;
		this.maxRadius = max;
		return this;
	}

	/** A 1 in chance roll per column to start a new tunnel. */
	public Tunnels every(int chance) {
		this.chance = Math.max(1, chance);
		return this;
	}

	/** Roughly how many columns each tunnel runs. */
	public Tunnels length(int length) {
		this.length = Math.max(1, length);
		return this;
	}

	/** Limits tunnels to this range instead of the whole page. */
	public Tunnels span(int x1, int x2) {
		this.spanX1 = Math.min(x1, x2);
		this.spanX2 = Math.max(x1, x2);
		return this;
	}

	@Override
	public Phase phase() {
		return Phase.CAVES;
	}

	@Override
	public void apply(SceneCanvas canvas, Random random) {
		int x1 = this.spanX1 != null ? Math.max(this.spanX1, canvas.minX()) : canvas.minX();
		int x2 = this.spanX2 != null ? Math.min(this.spanX2, canvas.maxX()) : canvas.maxX();
		int cave = -1;
		for (int x = x1; x <= x2; x++) {
			if (random.nextInt(this.chance) == 0 && cave <= 0) {
				cave = this.length + random.nextInt(5) - random.nextInt(5);
			}
			if (cave > 0) {
				int caveY = this.y + random.nextInt(this.wobble + 1) - random.nextInt(this.wobble + 1);
				canvas.carve(x, caveY, this.minRadius + random.nextInt(this.maxRadius - this.minRadius + 1));
			}
			cave--;
		}
	}
}