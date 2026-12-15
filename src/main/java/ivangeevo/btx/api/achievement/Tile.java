package ivangeevo.btx.api.achievement;

import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import org.jetbrains.annotations.Nullable;

public final class Tile {
	public static final Tile GRASS_SIDE = of("minecraft:block/grass/side_colored_achievement");

	private final Object source;
	private final boolean seeThrough;
	private IconCoordinate icon;

	private Tile(Object source, boolean seeThrough) {
		this.source = source;
		this.seeThrough = seeThrough;
	}

	/** Accepts a Block, a texture path like {@code "btx:block/saw/saw_front"}, or an IconCoordinate. */
	public static Tile of(Object source) {
		if (source instanceof Tile tile) {
			return tile;
		}
		if (source instanceof Block<?> || source instanceof String || source instanceof IconCoordinate) {
			return new Tile(source, false);
		}
		throw new SceneException("Unsupported tile source " + source + ": use a Block, a texture path String, an IconCoordinate or a Tile");
	}

	public static @Nullable Tile ofNullable(@Nullable Object source) {
		return source == null ? null : of(source);
	}

	/** Lets the back layer show behind this tile, for plants, fire and glass. */
	public Tile seeThrough() {
		return this.seeThrough ? this : new Tile(this.source, true);
	}

	public boolean isSeeThrough() {
		return this.seeThrough;
	}

	public Object source() {
		return this.source;
	}

	public IconCoordinate icon() {
		if (this.icon == null) {
			if (this.source instanceof Block<?> block) {
				this.icon = AchievementPage.getTextureFromBlock(block);
			} else if (this.source instanceof String path) {
				this.icon = TextureRegistry.getTexture(path);
			} else {
				this.icon = (IconCoordinate) this.source;
			}
		}
		return this.icon;
	}

	@Override
	public String toString() {
		return "Tile[" + this.source + (this.seeThrough ? ", see-through" : "") + "]";
	}
}