package ivangeevo.btx.api.achievement;

import net.minecraft.core.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The two tile layers custom terrain steps paint on. Front is drawn bright, back darker behind it. */
public final class SceneCanvas {
	private final int minX;
	private final int minY;
	private final int width;
	private final int height;
	private final Tile[] front;
	private final Tile[] back;
	private final List<SceneObject<?>> spawned = new ArrayList<>();

	public SceneCanvas(int minX, int minY, int maxX, int maxY) {
		this.minX = minX;
		this.minY = minY;
		this.width = maxX - minX + 1;
		this.height = maxY - minY + 1;
		this.front = new Tile[this.width * this.height];
		this.back = new Tile[this.width * this.height];
	}

	public int minX() {
		return this.minX;
	}

	public int minY() {
		return this.minY;
	}

	public int maxX() {
		return this.minX + this.width - 1;
	}

	public int maxY() {
		return this.minY + this.height - 1;
	}

	public boolean contains(int x, int y) {
		return x >= this.minX && y >= this.minY && x <= maxX() && y <= maxY();
	}

	private int index(int x, int y) {
		return (x - this.minX) + (y - this.minY) * this.width;
	}

	public @Nullable Tile front(int x, int y) {
		return contains(x, y) ? this.front[index(x, y)] : null;
	}

	public @Nullable Tile back(int x, int y) {
		return contains(x, y) ? this.back[index(x, y)] : null;
	}

	public void front(int x, int y, @Nullable Object tile) {
		if (contains(x, y)) {
			this.front[index(x, y)] = Tile.ofNullable(tile);
		}
	}

	public void back(int x, int y, @Nullable Object tile) {
		if (contains(x, y)) {
			this.back[index(x, y)] = Tile.ofNullable(tile);
		}
	}

	public void both(int x, int y, @Nullable Object tile) {
		Tile resolved = Tile.ofNullable(tile);
		front(x, y, resolved);
		back(x, y, resolved);
	}

	public boolean isSolid(int x, int y) {
		return front(x, y) != null;
	}

	/** Front is empty, e.g. a cave or the sky. */
	public boolean isOpen(int x, int y) {
		return contains(x, y) && front(x, y) == null;
	}

	/** Both layers are empty. */
	public boolean isSky(int x, int y) {
		return contains(x, y) && front(x, y) == null && back(x, y) == null;
	}

	public void clear(int x, int y) {
		both(x, y, null);
	}

	/** Clears both layers from fromY up to the top of the canvas. */
	public void clearAbove(int x, int fromY) {
		for (int y = Math.min(fromY, maxY()); y >= this.minY; y--) {
			clear(x, y);
		}
	}

	/** Clears a circle in the front layer, leaving the back as a cave wall. */
	public void carve(int centerX, int centerY, int radius) {
		for (int x = centerX - radius; x <= centerX + radius; x++) {
			for (int y = centerY - radius; y < centerY + radius; y++) {
				double dx = x + 0.5D - centerX;
				double dy = y + 0.5D - centerY;
				if (dx * dx + dy * dy < radius * radius) {
					front(x, y, null);
				}
			}
		}
	}

	/** Paints a cell and spawns its model or entity. */
	public void apply(Cell cell, int x, int y) {
		switch (cell.frontMode()) {
			case SET -> front(x, y, cell.frontTile());
			case CLEAR -> front(x, y, null);
			default -> {
			}
		}
		switch (cell.backMode()) {
			case SET -> back(x, y, cell.backTile());
			case CLEAR -> back(x, y, null);
			default -> {
			}
		}
		spawn(cell, x, y);
	}

	public void spawn(Cell cell, int x, int y) {
		if (cell.model() != null) {
			SceneObject<?> object = SceneObject.block(cell.model()).orient(cell.orientation()).data(cell.modelData()).at(x, y);
			if (cell.configurer() != null) {
				cell.configurer().accept(object);
			}
			this.spawned.add(object);
		}
		if (cell.entity() != null) {
			SceneObject<?> object = SceneObject.<Entity>entity(cell.entity(), null).at(x, y);
			if (cell.configurer() != null) {
				cell.configurer().accept(object);
			}
			this.spawned.add(object);
		}
	}

	public List<SceneObject<?>> spawned() {
		return Collections.unmodifiableList(this.spawned);
	}

	/** Hides back tiles behind solid front tiles; called by the compiler. */
	public void finish() {
		for (int i = 0; i < this.front.length; i++) {
			if (this.front[i] != null && !this.front[i].isSeeThrough()) {
				this.back[i] = null;
			}
		}
	}

	public Tile[] frontData() {
		return this.front;
	}

	public Tile[] backData() {
		return this.back;
	}
}