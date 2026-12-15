package ivangeevo.btx.api.achievement;

import net.minecraft.core.achievement.Achievement;
import org.jetbrains.annotations.Nullable;

public final class Placement {
	private final SceneBuilder builder;
	private final Blueprint layout;
	private final @Nullable Blueprint drawn;

	Placement(SceneBuilder builder, Blueprint layout, @Nullable Blueprint drawn) {
		this.builder = builder;
		this.layout = layout;
		this.drawn = drawn;
		layout.validate();
		if (drawn != null) {
			drawn.validate();
		}
	}

	/** Places the top-left corner at x, y. */
	public Placed at(int x, int y) {
		return place(new Pos(x, y), null);
	}

	public Placed at(Pos topLeft) {
		return place(topLeft, null);
	}

	/** Places the bottom-left corner at the given tile. */
	public Placed standingOn(Pos bottomLeft) {
		return place(bottomLeft.up(this.layout.height() - 1), null);
	}

	/** Places the top-left corner at an offset from a node. */
	public Placed near(Achievement node, int dx, int dy) {
		return place(this.builder.node(node).offset(dx, dy), null);
	}

	/** Stands the bottom row on the highest ground under it, left column at x. */
	public Placed onSurface(Heightmap ground, int x) {
		int floorY = ground.highest(x, x + this.layout.width() - 1);
		return place(new Pos(x, floorY - this.layout.height() + 1), ground);
	}

	/** Like {@link #onSurface} but centred on centerX. */
	public Placed onSurfaceCentered(Heightmap ground, int centerX) {
		return onSurface(ground, centerX - this.layout.width() / 2);
	}

	private Placed place(Pos origin, @Nullable Heightmap ground) {
		this.builder.checkInside(this.layout.name(), origin.x(), origin.y(), this.layout.width(), this.layout.height());
		Blueprint blueprint = this.drawn;
		if (blueprint != null) {
			this.builder.custom(TerrainOp.of(Phase.STRUCTURES, (canvas, random) -> blueprint.paint(canvas, origin.x(), origin.y())));
		}
		this.builder.region(this.layout.name(), origin.x(), origin.y(), this.layout.width(), this.layout.height());
		return new Placed(this.builder, this.layout, origin, ground, blueprint != null);
	}
}