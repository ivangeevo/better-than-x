package ivangeevo.btx.api.achievement;

import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The baked result of a page's build, read by the renderer and the background. */
public final class CompiledScene {
	public record Marker(String label, Pos pos) {}

	public record Region(String label, int x, int y, int width, int height) {}

	private final SceneCanvas canvas;
	private final @Nullable Strata strata;
	private final long seed;
	private final SceneStyle style;
	private final List<SceneObject<?>> objects;
	private final List<Marker> markers;
	private final List<Region> regions;
	private final List<Heightmap> surfaces;

	public CompiledScene(SceneCanvas canvas, @Nullable Strata strata, long seed, SceneStyle style, List<SceneObject<?>> objects, List<Marker> markers, List<Region> regions, List<Heightmap> surfaces) {
		this.canvas = canvas;
		this.strata = strata;
		this.seed = seed;
		this.style = style;
		this.objects = List.copyOf(objects);
		this.markers = List.copyOf(markers);
		this.regions = List.copyOf(regions);
		this.surfaces = List.copyOf(surfaces);
	}

	public @Nullable IconCoordinate icon(int layer, int x, int y) {
		if (this.canvas.contains(x, y)) {
			Tile tile = layer == 0 ? this.canvas.front(x, y) : this.canvas.back(x, y);
			return tile == null ? null : tile.icon();
		}
		if (layer != 0 || this.strata == null) {
			return null;
		}
		Tile tile = this.strata.tileAt(x, y, this.seed);
		return tile == null ? null : tile.icon();
	}

	public SceneCanvas canvas() {
		return this.canvas;
	}

	public long seed() {
		return this.seed;
	}

	public SceneStyle style() {
		return this.style;
	}

	public List<SceneObject<?>> objects() {
		return this.objects;
	}

	public List<Marker> markers() {
		return this.markers;
	}

	public List<Region> regions() {
		return this.regions;
	}

	public List<Heightmap> surfaces() {
		return this.surfaces;
	}
}