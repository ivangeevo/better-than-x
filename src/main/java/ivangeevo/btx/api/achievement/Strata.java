package ivangeevo.btx.api.achievement;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.Consumer;

/** The underground layers, from top to bottom. Band edges wobble by the edge jitter. */
public final class Strata {
	private final int[] untilYs;
	private final Fill[] fills;
	private final @Nullable Fill rest;
	private final @Nullable Tile floor;
	private final int floorY;
	private final int edgeJitter;

	private Strata(Builder builder) {
		this.untilYs = new int[builder.bands.size()];
		this.fills = new Fill[builder.bands.size()];
		int i = 0;
		for (Map.Entry<Integer, Fill> band : builder.bands.entrySet()) {
			this.untilYs[i] = band.getKey();
			this.fills[i] = band.getValue();
			i++;
		}
		this.rest = builder.rest;
		this.floor = builder.floor;
		this.floorY = builder.floorY;
		this.edgeJitter = builder.edgeJitter;
	}

	public static Builder builder() {
		return new Builder();
	}

	/** A copy with changes, e.g. {@code OVERWORLD.edit(b -> b.band(9, Blocks.BASALT))}. */
	public Strata edit(Consumer<Builder> edits) {
		Builder builder = new Builder();
		for (int i = 0; i < this.untilYs.length; i++) {
			builder.bands.put(this.untilYs[i], this.fills[i]);
		}
		builder.rest = this.rest;
		builder.floor = this.floor;
		builder.floorY = this.floorY;
		builder.edgeJitter = this.edgeJitter;
		edits.accept(builder);
		return builder.build();
	}

	/** Always gives the same tile for the same cell and seed. */
	public @Nullable Tile tileAt(int x, int y, long seed) {
		Random random = new Random(seed ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL);
		int jitteredY = y + random.nextInt(this.edgeJitter + 1) - random.nextInt(this.edgeJitter + 1);
		int roll = random.nextInt(100);
		if (this.floor != null && jitteredY >= this.floorY) {
			return this.floor;
		}
		for (int i = 0; i < this.untilYs.length; i++) {
			if (jitteredY <= this.untilYs[i]) {
				return this.fills[i].pick(roll);
			}
		}
		if (this.rest != null) {
			return this.rest.pick(roll);
		}
		return this.fills.length == 0 ? null : this.fills[this.fills.length - 1].pick(roll);
	}

	public static final class Builder {
		private final TreeMap<Integer, Fill> bands = new TreeMap<>();
		private @Nullable Fill rest;
		private @Nullable Tile floor;
		private int floorY;
		private int edgeJitter = 2;

		private Builder() {
		}

		/** Covers everything below the previous band down to untilY; reusing an untilY replaces that band. */
		public Builder band(int untilY, Fill fill) {
			this.bands.put(untilY, fill);
			return this;
		}

		public Builder band(int untilY, Object tile) {
			return band(untilY, Fill.of(tile));
		}

		public Builder removeBand(int untilY) {
			this.bands.remove(untilY);
			return this;
		}

		/** Everything below the last band. */
		public Builder rest(Fill fill) {
			this.rest = fill;
			return this;
		}

		public Builder rest(Object tile) {
			return rest(Fill.of(tile));
		}

		/** A solid floor such as bedrock from fromY down, overriding the bands. */
		public Builder floor(Object tile, int fromY) {
			this.floor = Tile.of(tile);
			this.floorY = fromY;
			return this;
		}

		public Builder noFloor() {
			this.floor = null;
			return this;
		}

		/** How many tiles band edges wobble up and down. Defaults to 2. */
		public Builder edgeJitter(int jitter) {
			if (jitter < 0) {
				throw new SceneException("Strata edgeJitter must not be negative, got " + jitter);
			}
			this.edgeJitter = jitter;
			return this;
		}

		public Strata build() {
			if (this.bands.isEmpty() && this.rest == null) {
				throw new SceneException("Strata needs at least one band or a rest fill");
			}
			return new Strata(this);
		}
	}
}