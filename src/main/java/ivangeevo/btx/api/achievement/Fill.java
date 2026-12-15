package ivangeevo.btx.api.achievement;

import java.util.ArrayList;
import java.util.List;

public final class Fill {
	private final Tile base;
	private final List<Tile> extras;
	private final List<Integer> percents;

	private Fill(Tile base, List<Tile> extras, List<Integer> percents) {
		this.base = base;
		this.extras = extras;
		this.percents = percents;
	}

	public static Fill of(Object tile) {
		if (tile instanceof Fill fill) {
			return fill;
		}
		return new Fill(Tile.of(tile), List.of(), List.of());
	}

	/** Mixes in a tile at the given chance; whatever is left over is the base tile. */
	public Fill with(Object tile, int percent) {
		if (percent < 0) {
			throw new SceneException("Fill percent must not be negative, got " + percent + " for " + tile);
		}
		List<Tile> extras = new ArrayList<>(this.extras);
		List<Integer> percents = new ArrayList<>(this.percents);
		extras.add(Tile.of(tile));
		percents.add(percent);
		int total = percents.stream().mapToInt(Integer::intValue).sum();
		if (total > 100) {
			throw new SceneException("Fill percents add up to " + total + ", more than 100");
		}
		return new Fill(this.base, List.copyOf(extras), List.copyOf(percents));
	}

	/** Roll from 0 to 99. */
	public Tile pick(int roll) {
		int threshold = 0;
		for (int i = 0; i < this.extras.size(); i++) {
			threshold += this.percents.get(i);
			if (roll < threshold) {
				return this.extras.get(i);
			}
		}
		return this.base;
	}

	public Tile base() {
		return this.base;
	}
}