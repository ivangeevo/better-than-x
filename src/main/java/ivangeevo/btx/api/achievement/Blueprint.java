package ivangeevo.btx.api.achievement;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** An ASCII structure: each character is looked up in the legend, '.' keeps the tile and ' ' clears the front. */
public final class Blueprint {
	public static final char KEEP = '.';
	public static final char AIR = ' ';

	private final String[] rows;
	private final Map<Character, Cell> legend = new HashMap<>();
	private final Set<Character> anchorChars = new HashSet<>();
	private final Map<Character, Pos> anchorOffsets = new HashMap<>();
	private @Nullable String[] backRows;
	private String name = "blueprint";

	private Blueprint(String[] rows) {
		this.rows = rows;
	}

	public static Blueprint of(String... rows) {
		if (rows.length == 0) {
			throw new SceneException("A blueprint needs at least one row");
		}
		checkWidths("Blueprint", rows, rows[0].length());
		return new Blueprint(rows);
	}

	private static void checkWidths(String what, String[] rows, int width) {
		for (int row = 0; row < rows.length; row++) {
			if (rows[row].length() != width) {
				throw new SceneException(what + " row " + row + " is " + rows[row].length() + " wide, expected " + width + ": \"" + rows[row] + "\"");
			}
		}
	}

	/** Shown in error messages and the debug overlay. */
	public Blueprint named(String name) {
		this.name = name;
		return this;
	}

	public Blueprint key(char c, Cell cell) {
		if (c == KEEP || c == AIR) {
			throw new SceneException(this.name + ": '" + c + "' is reserved ('.' keeps the tile, ' ' clears the front)");
		}
		this.legend.put(c, cell);
		return this;
	}

	/** Shortcut for a front-only tile. */
	public Blueprint key(char c, Object tile) {
		return key(c, tile instanceof Cell cell ? cell : Cell.of(tile));
	}

	/** Optional separate back-layer grid with the same size, using the same legend. */
	public Blueprint back(String... backRows) {
		if (backRows.length != this.rows.length) {
			throw new SceneException(this.name + ": back grid has " + backRows.length + " rows, front has " + this.rows.length);
		}
		checkWidths(this.name + " back", backRows, width());
		this.backRows = backRows;
		return this;
	}

	/** Every cell with this character becomes an anchor, read back with {@link Placed#anchor}. */
	public Blueprint anchor(char c) {
		this.anchorChars.add(c);
		return this;
	}

	/** An anchor at an offset from the top-left corner; may lie outside the grid. */
	public Blueprint anchor(char c, int dx, int dy) {
		this.anchorOffsets.put(c, new Pos(dx, dy));
		return this;
	}

	public String name() {
		return this.name;
	}

	public int width() {
		return this.rows[0].length();
	}

	public int height() {
		return this.rows.length;
	}

	public List<Pos> anchorOffsets(char c) {
		List<Pos> found = new ArrayList<>();
		Pos explicit = this.anchorOffsets.get(c);
		if (explicit != null) {
			found.add(explicit);
		}
		if (this.anchorChars.contains(c)) {
			for (int row = 0; row < this.rows.length; row++) {
				for (int col = 0; col < width(); col++) {
					if (this.rows[row].charAt(col) == c) {
						found.add(new Pos(col, row));
					}
				}
			}
		}
		if (found.isEmpty()) {
			throw new SceneException(this.name + ": no anchor '" + c + "', declare it with anchor('" + c + "') or anchor('" + c + "', dx, dy)");
		}
		return found;
	}

	/** Called on placement; throws if a character has no legend entry. */
	public void validate() {
		validateGrid("front", this.rows);
		if (this.backRows != null) {
			validateGrid("back", this.backRows);
		}
	}

	private void validateGrid(String grid, String[] gridRows) {
		for (int row = 0; row < gridRows.length; row++) {
			for (int col = 0; col < gridRows[row].length(); col++) {
				char c = gridRows[row].charAt(col);
				if (c != KEEP && c != AIR && !this.legend.containsKey(c) && !this.anchorChars.contains(c)) {
					throw new SceneException(this.name + " " + grid + " row " + row + " col " + col + ": no legend entry for '" + c + "'");
				}
			}
		}
	}

	public void paint(SceneCanvas canvas, int x, int y) {
		for (int row = 0; row < this.rows.length; row++) {
			for (int col = 0; col < width(); col++) {
				char c = this.rows[row].charAt(col);
				if (c == AIR) {
					canvas.front(x + col, y + row, null);
				} else if (c != KEEP) {
					Cell cell = this.legend.get(c);
					if (cell != null) {
						canvas.apply(cell, x + col, y + row);
					}
				}
			}
		}
		if (this.backRows == null) {
			return;
		}
		for (int row = 0; row < this.backRows.length; row++) {
			for (int col = 0; col < width(); col++) {
				char c = this.backRows[row].charAt(col);
				if (c == AIR) {
					canvas.back(x + col, y + row, null);
				} else if (c != KEEP) {
					Cell cell = this.legend.get(c);
					if (cell != null) {
						canvas.back(x + col, y + row, cell.frontTile() != null ? cell.frontTile() : cell.backTile());
					}
				}
			}
		}
	}
}