package ivangeevo.btx.api.achievement;

import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/** A 3D block, entity or sprite drawn over the tiles. T is the entity for entities, otherwise the {@link Transform}. */
public final class SceneObject<T> {
	public enum Kind {
		BLOCK,
		ENTITY,
		SPRITE
	}

	private final Kind kind;
	private final @Nullable Block<?> block;
	private final @Nullable Function<World, ? extends T> factory;
	private final @Nullable Consumer<? super T> setup;
	private final Tile[] frames;
	private final List<Animation<Transform>> behaviors = new ArrayList<>();
	private final List<Animation<T>> animations = new ArrayList<>();
	private final Transform transform = new Transform();
	private double x;
	private double y;
	private Orientation orientation = Orientation.NONE;
	private float scale = 1.0F;
	private int data;
	private boolean lit = true;
	private @Nullable Achievement when;
	private @Nullable Achievement unless;
	private @Nullable String tooltip;
	private @Nullable Achievement highlight;
	private float hoverWidth = 1.0F;
	private float hoverHeight = 1.0F;
	private String[] variants = new String[0];
	private float cropU;
	private float cropV;
	private float cropSize = 1.0F;
	private @Nullable T target;

	private SceneObject(Kind kind, @Nullable Block<?> block, @Nullable Function<World, ? extends T> factory, @Nullable Consumer<? super T> setup, Tile[] frames) {
		this.kind = kind;
		this.block = block;
		this.factory = factory;
		this.setup = setup;
		this.frames = frames;
	}

	public static SceneObject<Transform> block(Block<?> block) {
		return new SceneObject<>(Kind.BLOCK, block, null, null, new Tile[0]);
	}

	public static <E> SceneObject<E> entity(Function<World, ? extends E> factory, @Nullable Consumer<? super E> setup) {
		return new SceneObject<>(Kind.ENTITY, null, factory, setup, new Tile[0]);
	}

	public static SceneObject<Transform> sprite(Object... frames) {
		if (frames.length == 0) {
			throw new SceneException("A sprite needs at least one texture frame");
		}
		Tile[] tiles = new Tile[frames.length];
		for (int i = 0; i < frames.length; i++) {
			tiles[i] = Tile.of(frames[i]);
		}
		return new SceneObject<>(Kind.SPRITE, null, null, null, tiles);
	}

	public SceneObject<T> at(Pos pos) {
		return at(pos.x(), pos.y());
	}

	/** Scene tile the object is centred in. */
	public SceneObject<T> at(double x, double y) {
		this.x = x;
		this.y = y;
		return this;
	}

	public SceneObject<T> offset(double dx, double dy) {
		this.x += dx;
		this.y += dy;
		return this;
	}

	public SceneObject<T> axis(Axis axis) {
		this.orientation = Orientation.of(axis);
		return this;
	}

	public SceneObject<T> facing(Direction facing) {
		this.orientation = Orientation.of(facing);
		return this;
	}

	public SceneObject<T> orient(Orientation orientation) {
		this.orientation = orientation;
		return this;
	}

	/** Adds raw degrees on top of the current orientation. */
	public SceneObject<T> rotate(float pitch, float yaw, float roll) {
		this.orientation = this.orientation.then(Orientation.raw(pitch, yaw, roll));
		return this;
	}

	public SceneObject<T> scale(float scale) {
		this.scale = scale;
		return this;
	}

	public SceneObject<T> data(int data) {
		this.data = data;
		return this;
	}

	public SceneObject<T> lit(boolean lit) {
		this.lit = lit;
		return this;
	}

	/** Adds motions from {@link Behaviors} or your own. */
	@SafeVarargs
	public final SceneObject<T> with(Animation<Transform>... behaviors) {
		Collections.addAll(this.behaviors, behaviors);
		return this;
	}

	public SceneObject<T> timeline(Timeline timeline) {
		this.behaviors.add(timeline);
		return this;
	}

	/** Runs every frame on the entity (or transform), e.g. {@code (mill, t) -> mill.rotation = t * -2.4F}. */
	public SceneObject<T> animate(Animation<T> animation) {
		this.animations.add(animation);
		return this;
	}

	/** Only shown once the achievement is unlocked. */
	public SceneObject<T> when(Achievement achievement) {
		this.when = achievement;
		return this;
	}

	/** Hidden once the achievement is unlocked. */
	public SceneObject<T> unless(Achievement achievement) {
		this.unless = achievement;
		return this;
	}

	/** Lang key shown when hovering the object. */
	public SceneObject<T> tooltip(String langKey) {
		this.tooltip = langKey;
		return this;
	}

	/** Makes that node glow while the object is hovered. */
	public SceneObject<T> highlights(Achievement achievement) {
		this.highlight = achievement;
		return this;
	}

	/** Hover box in tiles, centred on the object. Defaults to 1 by 1. */
	public SceneObject<T> hoverSize(float width, float height) {
		this.hoverWidth = width;
		this.hoverHeight = height;
		return this;
	}

	/** Draws these block model files (e.g. {@code "btx:block/axle/axle_x_on"}) instead of the block's default look; the transform's frame picks which one. */
	public SceneObject<T> variants(String... modelPaths) {
		this.variants = modelPaths;
		return this;
	}

	/** Sprites only: draws just part of the texture, in fractions of its size, like a break particle. */
	public SceneObject<T> crop(float u, float v, float size) {
		this.cropU = u;
		this.cropV = v;
		this.cropSize = size;
		return this;
	}

	public String[] variants() {
		return this.variants;
	}

	public float cropU() {
		return this.cropU;
	}

	public float cropV() {
		return this.cropV;
	}

	public float cropSize() {
		return this.cropSize;
	}

	public Kind kind() {
		return this.kind;
	}

	public @Nullable Block<?> block() {
		return this.block;
	}

	public Tile[] frames() {
		return this.frames;
	}

	public double x() {
		return this.x;
	}

	public double y() {
		return this.y;
	}

	public Orientation orientation() {
		return this.orientation;
	}

	public float scale() {
		return this.scale;
	}

	public int data() {
		return this.data;
	}

	public boolean isLit() {
		return this.lit;
	}

	public @Nullable Achievement when() {
		return this.when;
	}

	public @Nullable Achievement unless() {
		return this.unless;
	}

	public @Nullable String tooltip() {
		return this.tooltip;
	}

	public @Nullable Achievement highlight() {
		return this.highlight;
	}

	public boolean isHoverable() {
		return this.tooltip != null || this.highlight != null;
	}

	public float hoverWidth() {
		return this.hoverWidth;
	}

	public float hoverHeight() {
		return this.hoverHeight;
	}

	public Transform transform() {
		return this.transform;
	}

	/** The methods below are used by the renderer. */
	public boolean isActive(Predicate<Achievement> unlocked) {
		return (this.when == null || unlocked.test(this.when)) && (this.unless == null || !unlocked.test(this.unless));
	}

	@SuppressWarnings("unchecked")
	public T target(World world) {
		if (this.kind != Kind.ENTITY) {
			return (T) this.transform;
		}
		if (this.target == null) {
			this.target = this.factory.apply(world);
			if (this.setup != null) {
				this.setup.accept(this.target);
			}
		}
		return this.target;
	}

	public void update(World world, float seconds) {
		this.transform.reset();
		for (Animation<Transform> behavior : this.behaviors) {
			behavior.apply(this.transform, seconds);
		}
		T resolved = target(world);
		for (Animation<T> animation : this.animations) {
			animation.apply(resolved, seconds);
		}
	}
}