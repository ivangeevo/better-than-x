package ivangeevo.btx.api.achievement;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class Placed {
	private final SceneBuilder builder;
	private final Blueprint blueprint;
	private final Pos origin;
	private final @Nullable Heightmap ground;
	private final boolean drawn;

	Placed(SceneBuilder builder, Blueprint blueprint, Pos origin, @Nullable Heightmap ground, boolean drawn) {
		this.builder = builder;
		this.blueprint = blueprint;
		this.origin = origin;
		this.ground = ground;
		this.drawn = drawn;
	}

	public Pos origin() {
		return this.origin;
	}

	public int width() {
		return this.blueprint.width();
	}

	public int height() {
		return this.blueprint.height();
	}

	/** The y of the bottom row. */
	public int floorY() {
		return this.origin.y() + height() - 1;
	}

	public Pos bottomLeft() {
		return new Pos(this.origin.x(), floorY());
	}

	public Pos center() {
		return this.origin.offset(width() / 2, height() / 2);
	}

	/** False when a progressive structure has no unlocked stage yet. */
	public boolean isDrawn() {
		return this.drawn;
	}

	/** Scene position of an anchor declared on the blueprint. */
	public Pos anchor(char c) {
		Pos offset = this.blueprint.anchorOffsets(c).get(0);
		return this.origin.offset(offset.x(), offset.y());
	}

	public List<Pos> anchors(char c) {
		return this.blueprint.anchorOffsets(c).stream().map(p -> this.origin.offset(p.x(), p.y())).toList();
	}

	/** Fills the gap between the bottom row and uneven ground below it. */
	public Placed foundation(Object tile) {
		if (this.ground == null) {
			throw new SceneException(this.blueprint.name() + ": foundation() only works on a blueprint placed with onSurface()");
		}
		if (!this.drawn) {
			return this;
		}
		Tile resolved = Tile.of(tile);
		Heightmap surface = this.ground;
		int floor = floorY();
		this.builder.custom(TerrainOp.of(Phase.STRUCTURES, (canvas, random) -> {
			for (int x = this.origin.x(); x < this.origin.x() + width(); x++) {
				for (int y = floor + 1; y <= surface.at(x); y++) {
					canvas.front(x, y, resolved);
				}
			}
		}));
		return this;
	}
}