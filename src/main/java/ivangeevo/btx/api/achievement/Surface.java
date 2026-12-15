package ivangeevo.btx.api.achievement;

import net.minecraft.core.util.helper.MathHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** The shape of the ground line. Pass it to {@link SceneBuilder#surface} to get a {@link Heightmap}. */
public abstract class Surface {
	private final List<Edit> edits = new ArrayList<>();

	public static Flat flat(int y) {
		return new Flat(y);
	}

	/** Random rolling ground around baseY. */
	public static Noise noise(int baseY) {
		return new Noise(baseY);
	}

	/** Ground shaped by points, hills, valleys and cliffs you place. */
	public static Keyframes keyframes() {
		return new Keyframes(0);
	}

	public static Keyframes keyframes(int baseY) {
		return new Keyframes(baseY);
	}

	/** Ground drawn as text: each column's height is its first '#', stretched over the page width. */
	public static Skyline skyline(String... rows) {
		return new Skyline(rows);
	}

	protected abstract int[] generate(Random random, int minX, int maxX);

	public final Heightmap resolve(Random random, int minX, int maxX) {
		if (maxX < minX) {
			throw new SceneException("Surface range is empty: " + minX + ".." + maxX);
		}
		int[] heights = generate(random, minX, maxX);
		for (Edit edit : this.edits) {
			edit.apply(heights, minX);
		}
		return new Heightmap(minX, heights);
	}

	/** Levels the ground to the height at centerX, blending the edges; good under buildings. */
	public Surface flatten(int centerX, int halfWidth) {
		this.edits.add((heights, minX) -> flattenTo(heights, minX, centerX, halfWidth, heights[index(heights, minX, centerX)]));
		return this;
	}

	public Surface flatten(int centerX, int halfWidth, int y) {
		this.edits.add((heights, minX) -> flattenTo(heights, minX, centerX, halfWidth, y));
		return this;
	}

	/** Moves the ground up by dy tiles between x1 and x2. */
	public Surface raise(int x1, int x2, int dy) {
		this.edits.add((heights, minX) -> shift(heights, minX, x1, x2, -dy));
		return this;
	}

	/** Moves the ground down by dy tiles between x1 and x2. */
	public Surface lower(int x1, int x2, int dy) {
		this.edits.add((heights, minX) -> shift(heights, minX, x1, x2, dy));
		return this;
	}

	/** Keeps the ground between these heights. */
	public Surface clamp(int minY, int maxY) {
		int low = Math.min(minY, maxY);
		int high = Math.max(minY, maxY);
		this.edits.add((heights, minX) -> {
			for (int i = 0; i < heights.length; i++) {
				heights[i] = MathHelper.clamp(heights[i], low, high);
			}
		});
		return this;
	}

	private static int index(int[] heights, int minX, int x) {
		return MathHelper.clamp(x - minX, 0, heights.length - 1);
	}

	private static void flattenTo(int[] heights, int minX, int centerX, int halfWidth, int y) {
		int blend = 3;
		for (int x = centerX - halfWidth - blend; x <= centerX + halfWidth + blend; x++) {
			int i = x - minX;
			if (i < 0 || i >= heights.length) {
				continue;
			}
			int distance = Math.abs(x - centerX);
			if (distance <= halfWidth) {
				heights[i] = y;
			} else {
				double t = (distance - halfWidth) / (double) (blend + 1);
				heights[i] = (int) Math.round(y + (heights[i] - y) * t);
			}
		}
	}

	private static void shift(int[] heights, int minX, int x1, int x2, int dy) {
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			int i = x - minX;
			if (i >= 0 && i < heights.length) {
				heights[i] += dy;
			}
		}
	}

	private static double smooth(double t) {
		return t * t * (3.0 - 2.0 * t);
	}

	@FunctionalInterface
	private interface Edit {
		void apply(int[] heights, int minX);
	}

	public static final class Flat extends Surface {
		private final int y;

		private Flat(int y) {
			this.y = y;
		}

		@Override
		protected int[] generate(Random random, int minX, int maxX) {
			int[] heights = new int[maxX - minX + 1];
			Arrays.fill(heights, this.y);
			return heights;
		}
	}

	public static final class Noise extends Surface {
		private final int baseY;
		private int roughness = 3;
		private int hilliness = 2;
		private Integer topY;
		private Integer bottomY;

		private Noise(int baseY) {
			this.baseY = baseY;
		}

		/** How steep a single step can get. Defaults to 3. */
		public Noise roughness(int roughness) {
			this.roughness = Math.max(0, roughness);
			return this;
		}

		/** How far the ground may stray from baseY. Defaults to 2. */
		public Noise hilliness(int hilliness) {
			this.hilliness = Math.max(0, hilliness);
			return this;
		}

		/** Explicit bounds instead of baseY plus or minus hilliness. */
		public Noise between(int topY, int bottomY) {
			this.topY = Math.min(topY, bottomY);
			this.bottomY = Math.max(topY, bottomY);
			return this;
		}

		@Override
		protected int[] generate(Random random, int minX, int maxX) {
			int top = this.topY != null ? this.topY : this.baseY - this.hilliness;
			int bottom = this.bottomY != null ? this.bottomY : this.baseY + this.hilliness;
			int[] heights = new int[maxX - minX + 1];
			int y = (top + bottom) / 2;
			int delta = 0;
			for (int x = minX; x <= maxX; x++) {
				if (this.roughness > 0) {
					delta = MathHelper.clamp(delta + random.nextInt(2) - random.nextInt(2), -this.roughness, this.roughness);
				}
				int d = Math.abs(delta);
				if (d != 0) {
					y += (int) Math.signum(delta) * random.nextInt(d);
				}
				if (y > top) {
					delta--;
				}
				if (y < bottom) {
					delta++;
				}
				y = MathHelper.clamp(y, top - 2, bottom + 2);
				heights[x - minX] = y;
			}
			return heights;
		}
	}

	public static final class Keyframes extends Surface {
		private final int baseY;
		private final List<int[]> points = new ArrayList<>();
		private final List<int[]> bumps = new ArrayList<>();
		private final List<int[]> cliffs = new ArrayList<>();
		private int roughness;

		private Keyframes(int baseY) {
			this.baseY = baseY;
		}

		/** Keeps the ground at y between x1 and x2; the curve eases between keyframes. */
		public Keyframes flat(int x1, int x2, int y) {
			this.points.add(new int[]{Math.min(x1, x2), y});
			this.points.add(new int[]{Math.max(x1, x2), y});
			return this;
		}

		/** Makes the curve pass through this point. */
		public Keyframes point(int x, int y) {
			this.points.add(new int[]{x, y});
			return this;
		}

		/** A rounded bump peaking at peakY. */
		public Keyframes hill(int x, int peakY, int halfWidth) {
			this.bumps.add(new int[]{x, peakY, Math.max(1, halfWidth)});
			return this;
		}

		/** A rounded dip bottoming at bottomY. */
		public Keyframes valley(int x, int bottomY, int halfWidth) {
			this.bumps.add(new int[]{x, bottomY, Math.max(1, halfWidth)});
			return this;
		}

		/** From x onward the ground steps down by drop tiles (negative steps up). */
		public Keyframes cliff(int x, int drop) {
			this.cliffs.add(new int[]{x, drop});
			return this;
		}

		/** Random wobble added on top of the curve. */
		public Keyframes roughness(int roughness) {
			this.roughness = Math.max(0, roughness);
			return this;
		}

		@Override
		protected int[] generate(Random random, int minX, int maxX) {
			int width = maxX - minX + 1;
			double[] curve = new double[width];
			List<int[]> sorted = new ArrayList<>(this.points);
			sorted.sort((a, b) -> Integer.compare(a[0], b[0]));
			for (int i = 0; i < width; i++) {
				curve[i] = interpolate(sorted, minX + i);
			}
			for (int[] cliff : this.cliffs) {
				for (int i = Math.max(0, cliff[0] - minX); i < width; i++) {
					curve[i] += cliff[1];
				}
			}
			for (int[] bump : this.bumps) {
				int center = bump[0] - minX;
				double offset = bump[1] - curve[MathHelper.clamp(center, 0, width - 1)];
				for (int i = Math.max(0, center - bump[2]); i <= Math.min(width - 1, center + bump[2]); i++) {
					double distance = Math.abs(i - center) / (double) bump[2];
					curve[i] += offset * 0.5 * (1.0 + Math.cos(Math.PI * distance));
				}
			}
			if (this.roughness > 0) {
				int step = 4;
				double[] knots = new double[width / step + 2];
				for (int k = 0; k < knots.length; k++) {
					knots[k] = (random.nextDouble() * 2.0 - 1.0) * this.roughness;
				}
				for (int i = 0; i < width; i++) {
					int k = i / step;
					double t = smooth((i % step) / (double) step);
					curve[i] += knots[k] + (knots[k + 1] - knots[k]) * t;
				}
			}
			int[] heights = new int[width];
			for (int i = 0; i < width; i++) {
				heights[i] = (int) Math.round(curve[i]);
			}
			return heights;
		}

		private double interpolate(List<int[]> sorted, int x) {
			if (sorted.isEmpty()) {
				return this.baseY;
			}
			if (x <= sorted.get(0)[0]) {
				return sorted.get(0)[1];
			}
			for (int i = 0; i < sorted.size() - 1; i++) {
				int[] a = sorted.get(i);
				int[] b = sorted.get(i + 1);
				if (x <= b[0]) {
					if (b[0] == a[0]) {
						return b[1];
					}
					double t = smooth((x - a[0]) / (double) (b[0] - a[0]));
					return a[1] + (b[1] - a[1]) * t;
				}
			}
			return sorted.get(sorted.size() - 1)[1];
		}
	}

	public static final class Skyline extends Surface {
		private final int[] columns;
		private int topY = -8;
		private Integer spanX1;
		private Integer spanX2;

		private Skyline(String... rows) {
			if (rows.length == 0) {
				throw new SceneException("Skyline needs at least one row");
			}
			int width = 0;
			for (String row : rows) {
				width = Math.max(width, row.length());
			}
			if (width == 0) {
				throw new SceneException("Skyline rows are all empty");
			}
			this.columns = new int[width];
			for (int c = 0; c < width; c++) {
				this.columns[c] = rows.length;
				for (int r = 0; r < rows.length; r++) {
					if (c < rows[r].length() && rows[r].charAt(c) == '#') {
						this.columns[c] = r;
						break;
					}
				}
			}
		}

		/** The scene y of the first row. Defaults to -8. */
		public Skyline top(int y) {
			this.topY = y;
			return this;
		}

		/** Stretches the drawing over this range instead of the whole page. */
		public Skyline span(int x1, int x2) {
			this.spanX1 = Math.min(x1, x2);
			this.spanX2 = Math.max(x1, x2);
			return this;
		}

		@Override
		protected int[] generate(Random random, int minX, int maxX) {
			int x1 = this.spanX1 != null ? this.spanX1 : minX;
			int x2 = this.spanX2 != null ? this.spanX2 : maxX;
			int[] heights = new int[maxX - minX + 1];
			for (int x = minX; x <= maxX; x++) {
				int column;
				if (x < x1) {
					column = 0;
				} else if (x > x2) {
					column = this.columns.length - 1;
				} else {
					column = MathHelper.clamp((int) ((long) (x - x1) * this.columns.length / (x2 - x1 + 1)), 0, this.columns.length - 1);
				}
				heights[x - minX] = this.topY + this.columns[column];
			}
			return heights;
		}
	}
}