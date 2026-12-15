package ivangeevo.btx.api.achievement;

import net.minecraft.core.block.Block;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Function;

/** What one blueprint character paints: a front tile, a back tile, and optionally a 3D model or entity. */
public final class Cell {
	public enum Mode {
		KEEP,
		CLEAR,
		SET
	}

	public static final Cell KEEP = new Cell(Mode.KEEP, null, Mode.KEEP, null, null, Orientation.NONE, 0, null, null);

	private final Mode frontMode;
	private final @Nullable Tile frontTile;
	private final Mode backMode;
	private final @Nullable Tile backTile;
	private final @Nullable Block<?> model;
	private final Orientation orientation;
	private final int data;
	private final @Nullable Function<World, ? extends Entity> entity;
	private final @Nullable Consumer<SceneObject<?>> configure;

	private Cell(Mode frontMode, @Nullable Tile frontTile, Mode backMode, @Nullable Tile backTile, @Nullable Block<?> model, Orientation orientation, int data, @Nullable Function<World, ? extends Entity> entity, @Nullable Consumer<SceneObject<?>> configure) {
		this.frontMode = frontMode;
		this.frontTile = frontTile;
		this.backMode = backMode;
		this.backTile = backTile;
		this.model = model;
		this.orientation = orientation;
		this.data = data;
		this.entity = entity;
		this.configure = configure;
	}

	/** Sets the front tile and leaves the back as it is. */
	public static Cell of(Object tile) {
		return KEEP.front(tile);
	}

	/** Changes nothing; a starting point for {@code keep().model(...)}. */
	public static Cell keep() {
		return KEEP;
	}

	/** Clears the front but keeps the back, so it reads as a hollow interior. */
	public static Cell air() {
		return new Cell(Mode.CLEAR, null, Mode.KEEP, null, null, Orientation.NONE, 0, null, null);
	}

	/** Clears both layers, so the sky shows through. */
	public static Cell empty() {
		return new Cell(Mode.CLEAR, null, Mode.CLEAR, null, null, Orientation.NONE, 0, null, null);
	}

	public Cell front(Object tile) {
		return new Cell(Mode.SET, Tile.of(tile), this.backMode, this.backTile, this.model, this.orientation, this.data, this.entity, this.configure);
	}

	public Cell back(Object tile) {
		return new Cell(this.frontMode, this.frontTile, Mode.SET, Tile.of(tile), this.model, this.orientation, this.data, this.entity, this.configure);
	}

	public Cell clearFront() {
		return new Cell(Mode.CLEAR, null, this.backMode, this.backTile, this.model, this.orientation, this.data, this.entity, this.configure);
	}

	public Cell clearBack() {
		return new Cell(this.frontMode, this.frontTile, Mode.CLEAR, null, this.model, this.orientation, this.data, this.entity, this.configure);
	}

	public Cell model(Block<?> block) {
		return model(block, Orientation.NONE);
	}

	/** Axis assumes the model's long side lies along X, like the standalone axle. */
	public Cell model(Block<?> block, Axis axis) {
		return model(block, Orientation.of(axis));
	}

	public Cell model(Block<?> block, Direction facing) {
		return model(block, Orientation.of(facing));
	}

	public Cell model(Block<?> block, Orientation orientation) {
		if (block == null) {
			throw new SceneException("Cell.model(...) got a null block, the block is probably not registered yet when this blueprint is created");
		}
		return new Cell(this.frontMode, this.frontTile, this.backMode, this.backTile, block, orientation, this.data, this.entity, this.configure);
	}

	/** Block metadata passed to the model renderer. */
	public Cell data(int data) {
		return new Cell(this.frontMode, this.frontTile, this.backMode, this.backTile, this.model, this.orientation, data, this.entity, this.configure);
	}

	public Cell entity(Function<World, ? extends Entity> factory) {
		return new Cell(this.frontMode, this.frontTile, this.backMode, this.backTile, this.model, this.orientation, this.data, factory, this.configure);
	}

	/** Tweak the spawned model or entity, e.g. {@code o -> o.when(ACH).tooltip("...")}. */
	public Cell configure(Consumer<SceneObject<?>> configure) {
		return new Cell(this.frontMode, this.frontTile, this.backMode, this.backTile, this.model, this.orientation, this.data, this.entity, configure);
	}

	/** Lets the back layer show behind the front tile, for plants, fire and glass. */
	public Cell seeThrough() {
		if (this.frontTile == null) {
			throw new SceneException("seeThrough() needs a front tile on the cell first");
		}
		return new Cell(this.frontMode, this.frontTile.seeThrough(), this.backMode, this.backTile, this.model, this.orientation, this.data, this.entity, this.configure);
	}

	public Mode frontMode() {
		return this.frontMode;
	}

	public @Nullable Tile frontTile() {
		return this.frontTile;
	}

	public Mode backMode() {
		return this.backMode;
	}

	public @Nullable Tile backTile() {
		return this.backTile;
	}

	public @Nullable Block<?> model() {
		return this.model;
	}

	public Orientation orientation() {
		return this.orientation;
	}

	public int modelData() {
		return this.data;
	}

	public @Nullable Function<World, ? extends Entity> entity() {
		return this.entity;
	}

	public @Nullable Consumer<SceneObject<?>> configurer() {
		return this.configure;
	}

	public boolean hasObject() {
		return this.model != null || this.entity != null;
	}
}