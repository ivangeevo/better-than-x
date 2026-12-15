package ivangeevo.btx.impl.achievement.terrain;

import ivangeevo.btx.api.achievement.Fill;
import ivangeevo.btx.api.achievement.Heightmap;
import ivangeevo.btx.api.achievement.Phase;
import ivangeevo.btx.api.achievement.SceneCanvas;
import ivangeevo.btx.api.achievement.TerrainOp;
import ivangeevo.btx.api.achievement.Tile;

import java.util.Random;

public final class TerrainOps {
	private TerrainOps() {
	}

	public static TerrainOp veins(Fill fill, int count, int length, int yMin, int yMax) {
		int top = Math.min(yMin, yMax);
		int bottom = Math.max(yMin, yMax);
		return TerrainOp.of(Phase.DEPOSITS, (canvas, random) -> {
			for (int i = 0; i < count; i++) {
				double x = canvas.minX() + random.nextInt(canvas.maxX() - canvas.minX() + 1);
				double y = top + random.nextInt(bottom - top + 1);
				double angle = random.nextDouble() * Math.PI * 2.0;
				for (int step = 0; step < length; step++) {
					replaceSolid(canvas, (int) Math.floor(x), (int) Math.floor(y), fill, random);
					angle += (random.nextDouble() - 0.5) * 0.8;
					x += Math.cos(angle);
					y = Math.max(top, Math.min(bottom, y + Math.sin(angle) * 0.6));
				}
			}
		});
	}

	public static TerrainOp blobs(Fill fill, int count, int radius, int yMin, int yMax) {
		int top = Math.min(yMin, yMax);
		int bottom = Math.max(yMin, yMax);
		return TerrainOp.of(Phase.DEPOSITS, (canvas, random) -> {
			for (int i = 0; i < count; i++) {
				int centerX = canvas.minX() + random.nextInt(canvas.maxX() - canvas.minX() + 1);
				int centerY = top + random.nextInt(bottom - top + 1);
				for (int x = centerX - radius - 1; x <= centerX + radius + 1; x++) {
					for (int y = centerY - radius - 1; y <= centerY + radius + 1; y++) {
						double dx = x + 0.5 - centerX;
						double dy = y + 0.5 - centerY;
						double edge = radius + random.nextDouble() * 0.8 - 0.4;
						if (dx * dx + dy * dy < edge * edge) {
							replaceSolid(canvas, x, y, fill, random);
						}
					}
				}
			}
		});
	}

	public static TerrainOp ravine(Heightmap ground, int x, int width, int depth) {
		return TerrainOp.of(Phase.CAVES, (canvas, random) -> {
			int top = ground.at(x);
			int centerX = x;
			for (int d = 0; d <= depth; d++) {
				if (d > 0 && random.nextInt(3) == 0) {
					centerX += random.nextInt(3) - 1;
				}
				int halfWidth = (int) Math.round(width / 2.0 * (1.0 - d / (double) (depth + 1)));
				for (int cx = centerX - halfWidth; cx <= centerX + halfWidth; cx++) {
					canvas.front(cx, top + d, null);
				}
			}
		});
	}

	public static TerrainOp room(int x, int y, int width, int height) {
		return TerrainOp.of(Phase.CAVES, (canvas, random) -> {
			double a = width / 2.0;
			double b = height / 2.0;
			double centerX = x + a;
			double centerY = y + b;
			for (int cx = x; cx < x + width; cx++) {
				for (int cy = y; cy < y + height; cy++) {
					double nx = (cx + 0.5 - centerX) / a;
					double ny = (cy + 0.5 - centerY) / b;
					if (nx * nx * nx * nx + ny * ny * ny * ny <= 1.0) {
						canvas.front(cx, cy, null);
					}
				}
			}
		});
	}

	public static TerrainOp lake(Heightmap ground, int x1, int x2, int level, Tile liquid) {
		return TerrainOp.of(Phase.LIQUIDS, (canvas, random) -> {
			for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
				for (int y = level; y <= canvas.maxY(); y++) {
					if (!canvas.contains(x, y) || canvas.isSolid(x, y)) {
						break;
					}
					canvas.front(x, y, liquid);
				}
			}
		});
	}

	public static TerrainOp flood(int level, int x1, int x2, Tile liquid) {
		return TerrainOp.of(Phase.LIQUIDS, (canvas, random) -> {
			int from = Math.max(Math.min(x1, x2), canvas.minX());
			int to = Math.min(Math.max(x1, x2), canvas.maxX());
			for (int x = from; x <= to; x++) {
				for (int y = Math.max(level, canvas.minY()); y <= canvas.maxY(); y++) {
					if (canvas.front(x, y) == null && canvas.back(x, y) != null) {
						canvas.front(x, y, liquid);
					}
				}
			}
		});
	}

	public static TerrainOp waterfall(int x, int fromY, Tile liquid) {
		return TerrainOp.of(Phase.LIQUIDS, (canvas, random) -> {
			for (int y = fromY; canvas.contains(x, y) && !canvas.isSolid(x, y); y++) {
				canvas.front(x, y, liquid);
			}
		});
	}

	private static void replaceSolid(SceneCanvas canvas, int x, int y, Fill fill, Random random) {
		if (!canvas.isSolid(x, y)) {
			return;
		}
		Tile tile = fill.pick(random.nextInt(100));
		canvas.front(x, y, tile);
		if (canvas.back(x, y) != null) {
			canvas.back(x, y, tile);
		}
	}
}