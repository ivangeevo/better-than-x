package ivangeevo.btx.api.achievement;

import ivangeevo.btx.impl.achievement.terrain.TerrainOps;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/** Everything a page can put in its scene. Coordinates are scene tiles: +x right, +y down, (0, 0) under node (0, 0). */
public final class SceneBuilder {
	private final ScenePage page;
	private final long seed;
	private final Random random;
	private final int minX;
	private final int minY;
	private final int maxX;
	private final int maxY;
	private final Predicate<Achievement> unlocked;
	private final SceneStyle style = new SceneStyle();
	private final List<TerrainOp> ops = new ArrayList<>();
	private final List<SceneObject<?>> objects = new ArrayList<>();
	private final List<CompiledScene.Marker> markers = new ArrayList<>();
	private final List<CompiledScene.Region> regions = new ArrayList<>();
	private final List<Heightmap> surfaces = new ArrayList<>();
	private @Nullable Strata strata;

	SceneBuilder(ScenePage page, long seed, int minX, int minY, int maxX, int maxY, Predicate<Achievement> unlocked) {
		this.page = page;
		this.seed = seed;
		this.random = new Random(seed);
		this.minX = minX;
		this.minY = minY;
		this.maxX = maxX;
		this.maxY = maxY;
		this.unlocked = unlocked;
	}

	/** Background colour shown wherever both tile layers are empty. */
	public SceneBuilder sky(int rgb) {
		this.style.sky = rgb;
		return this;
	}

	/** Colours of the lines between nodes. */
	public SceneBuilder lines(int locked, int unlocked, int canUnlock) {
		this.style.lineLocked = locked;
		this.style.lineUnlocked = unlocked;
		this.style.lineCanUnlock = canUnlock;
		return this;
	}

	public SceneBuilder lineCanUnlock(int rgb) {
		this.style.lineCanUnlock = rgb;
		return this;
	}

	public SceneBuilder lineLocked(int rgb) {
		this.style.lineLocked = rgb;
		return this;
	}

	/** Seeded per page, so the same rolls happen every time the page opens. */
	public Random random() {
		return this.random;
	}

	/** Random int from min to max, both inclusive. */
	public int randomBetween(int min, int max) {
		return min + this.random.nextInt(max - min + 1);
	}

	/** The scene tile under a node, for placing things relative to achievements. */
	public Pos node(Achievement achievement) {
		return this.page.nodeTile(achievement);
	}

	/** Checked at build time; the scene rebuilds automatically when progress changes. */
	public boolean isUnlocked(Achievement achievement) {
		return this.unlocked.test(achievement);
	}

	public int minX() {
		return this.minX;
	}

	public int minY() {
		return this.minY;
	}

	public int maxX() {
		return this.maxX;
	}

	public int maxY() {
		return this.maxY;
	}

	public SceneBuilder strata(Strata strata) {
		this.strata = strata;
		return this;
	}

	/** Generates the surface right away so its heights can be used for placement. */
	public Heightmap surface(Surface surface) {
		Heightmap heightmap = surface.resolve(new Random(this.seed * 31L + this.surfaces.size() + 1), this.minX, this.maxX);
		this.surfaces.add(heightmap);
		return heightmap;
	}

	/** Clears everything above the surface to sky and lets you set the top and soil tiles. */
	public Ground ground(Heightmap surface) {
		Ground ground = new Ground(surface);
		this.ops.add(ground);
		return ground;
	}

	/** Wandering ore veins that only replace solid tiles between yMin and yMax. */
	public SceneBuilder veins(Fill fill, int count, int length, int yMin, int yMax) {
		return custom(TerrainOps.veins(fill, count, length, yMin, yMax));
	}

	/** Round patches that only replace solid tiles between yMin and yMax. */
	public SceneBuilder blobs(Fill fill, int count, int radius, int yMin, int yMax) {
		return custom(TerrainOps.blobs(fill, count, radius, yMin, yMax));
	}

	public SceneBuilder tunnels(Tunnels tunnels) {
		return custom(tunnels);
	}

	/** A tapering cut from the surface down, width at the top and depth in tiles. */
	public SceneBuilder ravine(Heightmap ground, int x, int width, int depth) {
		return custom(TerrainOps.ravine(ground, x, width, depth));
	}

	/** A rounded cave room; x and y are the top-left corner. */
	public SceneBuilder room(int x, int y, int width, int height) {
		return custom(TerrainOps.room(x, y, width, height));
	}

	/** Fills open cells from level down to the ground between x1 and x2. */
	public SceneBuilder lake(Heightmap ground, int x1, int x2, int level, Object liquid) {
		return custom(TerrainOps.lake(ground, x1, x2, level, Tile.of(liquid)));
	}

	/** Fills carved cave air at or below level between x1 and x2. */
	public SceneBuilder flood(int level, int x1, int x2, Object liquid) {
		return custom(TerrainOps.flood(level, x1, x2, Tile.of(liquid)));
	}

	/** A liquid column from fromY falling until it hits something solid. */
	public SceneBuilder waterfall(int x, int fromY, Object liquid) {
		return custom(TerrainOps.waterfall(x, fromY, Tile.of(liquid)));
	}

	/** Sprinkles a tile or cell along a surface; configure it with the returned {@link Scatter}. */
	public Scatter scatter(Object cellOrTile) {
		Scatter scatter = new Scatter(cellOrTile instanceof Cell cell ? cell : Cell.of(cellOrTile));
		this.ops.add(scatter);
		return scatter;
	}

	/** Places count copies of a blueprint on the surface at random spots between x1 and x2. */
	public List<Placed> trees(Blueprint tree, Heightmap ground, int x1, int x2, int count) {
		List<Placed> placed = new ArrayList<>();
		int span = Math.max(1, Math.abs(x2 - x1) + 1);
		for (int i = 0; i < count; i++) {
			int x = Math.min(x1, x2) + this.random.nextInt(span);
			placed.add(blueprint(tree).onSurfaceCentered(ground, x));
		}
		return placed;
	}

	/** Carves the front layer around a node so its icon stays readable. */
	public SceneBuilder keepClear(Achievement node, int radius) {
		Pos center = node(node);
		return custom(TerrainOp.of(Phase.FINISH, (canvas, random) -> canvas.carve(center.x(), center.y(), radius)));
	}

	/** Adds your own terrain step; it runs in the phase it reports. */
	public SceneBuilder custom(TerrainOp op) {
		this.ops.add(op);
		return this;
	}

	/** Paints one cell or tile in the structures phase. */
	public SceneBuilder put(Object cellOrTile, int x, int y) {
		Cell cell = cellOrTile instanceof Cell c ? c : Cell.of(cellOrTile);
		return custom(TerrainOp.of(Phase.STRUCTURES, (canvas, random) -> canvas.apply(cell, x, y)));
	}

	public SceneBuilder put(Object cellOrTile, Pos pos) {
		return put(cellOrTile, pos.x(), pos.y());
	}

	/** Paints a rectangle of cells or tiles in the structures phase, corners inclusive. */
	public SceneBuilder fill(Object cellOrTile, int x1, int y1, int x2, int y2) {
		Cell cell = cellOrTile instanceof Cell c ? c : Cell.of(cellOrTile);
		return custom(TerrainOp.of(Phase.STRUCTURES, (canvas, random) -> {
			for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
				for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
					canvas.apply(cell, x, y);
				}
			}
		}));
	}

	/** Start placing a blueprint; finish with one of the {@link Placement} methods. */
	public Placement blueprint(Blueprint blueprint) {
		return new Placement(this, blueprint, blueprint);
	}

	/** Places the latest stage whose achievement is unlocked; positions come from the first stage. */
	public Placement progressive(Stage... stages) {
		if (stages.length == 0) {
			throw new SceneException("progressive(...) needs at least one stage");
		}
		Blueprint drawn = null;
		for (Stage stage : stages) {
			if (stage.requires() == null || isUnlocked(stage.requires())) {
				drawn = stage.blueprint();
			}
		}
		return new Placement(this, stages[0].blueprint(), drawn);
	}

	/** A 3D block model drawn over the tiles. */
	public SceneObject<Transform> block(Block<?> block) {
		return add(SceneObject.block(block));
	}

	public <E extends Entity> SceneObject<E> entity(Function<World, E> factory) {
		return add(SceneObject.entity(factory, null));
	}

	/** A rendered entity; setup runs once after it is created. */
	public <E extends Entity> SceneObject<E> entity(Function<World, E> factory, Consumer<E> setup) {
		return add(SceneObject.entity(factory, setup));
	}

	/** A flat textured quad; animate the frames with {@link Behaviors#flipbook}. */
	public SceneObject<Transform> sprite(Object... frames) {
		return add(SceneObject.sprite(frames));
	}

	/** Block-break particles of a tile bursting from pos at {@code at} seconds into every {@code loop}-second loop. */
	public List<SceneObject<Transform>> breakParticles(Object tile, Pos pos, float loop, float at) {
		List<SceneObject<Transform>> particles = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			float startX = (this.random.nextFloat() - 0.5F) * 0.7F;
			float startY = (this.random.nextFloat() - 0.5F) * 0.7F;
			float speedX = (this.random.nextFloat() - 0.5F) * 2.4F;
			float speedY = -0.8F - this.random.nextFloat() * 2.0F;
			float life = 0.5F + this.random.nextFloat() * 0.5F;
			particles.add(sprite(tile)
				.at(pos)
				.scale(0.18F)
				.crop(this.random.nextFloat() * 0.75F, this.random.nextFloat() * 0.75F, 0.25F)
				.with((t, seconds) -> {
					float age = seconds % loop - at;
					if (age < 0.0F || age > life) {
						t.visible = false;
						return;
					}
					t.dx += startX + speedX * age;
					t.dy += startY + speedY * age + 8.0F * age * age;
				}));
		}
		return particles;
	}

	/** Only shows in the debug overlay; handy for checking positions. */
	public SceneBuilder marker(String label, Pos pos) {
		this.markers.add(new CompiledScene.Marker(label, pos));
		return this;
	}

	private <T> SceneObject<T> add(SceneObject<T> object) {
		this.objects.add(object);
		return object;
	}

	void region(String label, int x, int y, int width, int height) {
		this.regions.add(new CompiledScene.Region(label, x, y, width, height));
	}

	void checkInside(String what, int x, int y, int width, int height) {
		if (x < this.minX || y < this.minY || x + width - 1 > this.maxX || y + height - 1 > this.maxY) {
			throw new SceneException(what + " at " + x + ", " + y + " (" + width + "x" + height + ") is outside the page bounds " + this.minX + ", " + this.minY + " .. " + this.maxX + ", " + this.maxY);
		}
	}

	public ScenePage page() {
		return this.page;
	}

	public long seed() {
		return this.seed;
	}

	/** The getters below are read by the compiler. */
	public @Nullable Strata strataSpec() {
		return this.strata;
	}

	public SceneStyle style() {
		return this.style;
	}

	public List<TerrainOp> ops() {
		return Collections.unmodifiableList(this.ops);
	}

	public List<SceneObject<?>> objects() {
		return Collections.unmodifiableList(this.objects);
	}

	public List<CompiledScene.Marker> markers() {
		return Collections.unmodifiableList(this.markers);
	}

	public List<CompiledScene.Region> regions() {
		return Collections.unmodifiableList(this.regions);
	}

	public List<Heightmap> surfaces() {
		return Collections.unmodifiableList(this.surfaces);
	}

	public Bounds bounds() {
		return new Bounds(this.minX, this.minY, this.maxX, this.maxY);
	}

	public record Bounds(int minX, int minY, int maxX, int maxY) {}
}