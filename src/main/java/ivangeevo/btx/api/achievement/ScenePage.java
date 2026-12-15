package ivangeevo.btx.api.achievement;

import ivangeevo.btx.impl.achievement.SceneCompiler;
import net.minecraft.client.gui.achievements.ScreenAchievements;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Random;
import java.util.function.Predicate;

/** An achievement page whose background is described once in {@link #build}; extend this to make a page. */
public abstract class ScenePage extends AchievementPage {
	/** Absolute background tile of node (0, 0); scene coordinates are absolute tiles minus this. */
	public static final int ORIGIN = 18;
	/** How many tiles of scene are generated around the outermost nodes. */
	public static final int MARGIN = 64;
	private static final SceneStyle DEFAULT_STYLE = new SceneStyle();

	private final String key;
	private final ItemStack icon;
	private final Achievement root;
	private final @Nullable AchievementPage vanilla;
	private @Nullable CompiledScene scene;
	private long seedOffset;
	private int unlockedSignature = -1;

	/** The key is also the lang prefix: {@code <key>.name} and {@code <key>.desc}. */
	protected ScenePage(String key, ItemStack icon) {
		this.key = key;
		this.icon = icon;
		Nodes nodes = new Nodes(this, key);
		nodes(nodes);
		this.root = Objects.requireNonNull(nodes.root(), key + ": nodes() must call root(...)");
		this.vanilla = vanillaBackground(key, icon);
		if (this.vanilla != null) {
			for (AchievementEntry entry : getAchievementEntries()) {
				this.vanilla.addAchievement(entry.achievement, entry.x, entry.y);
			}
		}
	}

	/** Lay out the achievement nodes. Runs inside the constructor, so don't read instance fields here. */
	protected abstract void nodes(Nodes nodes);

	/** Describe the whole scene. Call order only matters within one phase, see {@link Phase}. */
	protected void build(SceneBuilder scene) {
	}

	/** Return a vanilla page, e.g. {@code new AchievementPageOverworld(key, icon)}, to draw its background and colours instead of a scene. Runs inside the constructor. */
	protected @Nullable AchievementPage vanillaBackground(String key, ItemStack icon) {
		return null;
	}

	/** False when the page draws a vanilla background instead of its scene. */
	public final boolean hasScene() {
		return this.vanilla == null;
	}

	public final String key() {
		return this.key;
	}

	/** Fixed per page so the scene looks the same every time it opens. */
	public final long seed() {
		return this.key.hashCode() * 0x9E3779B97F4A7C15L + this.seedOffset;
	}

	/** Shifts the seed to preview another variation; used by the debug key. */
	public final void reseed() {
		this.seedOffset++;
	}

	/** The scene tile under the centre of a node. */
	public final Pos nodeTile(Achievement achievement) {
		AchievementEntry entry = getEntry(achievement);
		if (entry == null) {
			throw new SceneException(this.key + ": " + achievement.statId + " is not a node on this page");
		}
		return new Pos(Math.floorDiv(entry.x * 24 + 12, 16), Math.floorDiv(entry.y * 24 + 12, 16));
	}

	public final CompiledScene compile() {
		return compile(SceneProgress::isUnlocked);
	}

	/** Runs {@link #build} and bakes the result; the runtime calls this when the page opens or progress changes. */
	public final CompiledScene compile(Predicate<Achievement> unlocked) {
		int minX = Integer.MAX_VALUE;
		int minY = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE;
		int maxY = Integer.MIN_VALUE;
		for (AchievementEntry entry : getAchievementEntries()) {
			Pos pos = nodeTile(entry.achievement);
			minX = Math.min(minX, pos.x());
			minY = Math.min(minY, pos.y());
			maxX = Math.max(maxX, pos.x());
			maxY = Math.max(maxY, pos.y());
		}
		SceneBuilder builder = new SceneBuilder(this, seed(), minX - MARGIN, minY - MARGIN, maxX + MARGIN, maxY + MARGIN, unlocked);
		try {
			build(builder);
			this.scene = SceneCompiler.compile(builder);
		} catch (SceneException e) {
			throw new SceneException(this.key + ": " + e.getMessage());
		}
		this.unlockedSignature = SceneProgress.unlockedCount(this);
		return this.scene;
	}

	/** True when the page has not been compiled yet or achievements were unlocked since. */
	public final boolean isStale() {
		return this.scene == null || this.unlockedSignature != SceneProgress.unlockedCount(this);
	}

	public final @Nullable CompiledScene scene() {
		return this.scene;
	}

	private SceneStyle style() {
		return this.scene == null ? DEFAULT_STYLE : this.scene.style();
	}

	@Override
	public final IconCoordinate getBackgroundTile(ScreenAchievements screen, int layer, Random random, int tileX, int tileY) {
		if (this.vanilla != null) {
			return this.vanilla.getBackgroundTile(screen, layer, random, tileX, tileY);
		}
		CompiledScene compiled = this.scene == null ? compile() : this.scene;
		return compiled.icon(layer, tileX - ORIGIN, tileY - ORIGIN);
	}

	@Override
	public final void postProcessBackground(ScreenAchievements screen, Random random, ScreenAchievements.BGLayer layer, int orgX, int orgY) {
		if (this.vanilla != null) {
			this.vanilla.postProcessBackground(screen, random, layer, orgX, orgY);
		}
	}

	@NotNull
	@Override
	public String getName() {
		return I18n.getInstance().translateKey(this.key + ".name");
	}

	@NotNull
	@Override
	public String getDescription() {
		return I18n.getInstance().translateKey(this.key + ".desc");
	}

	@NotNull
	@Override
	public ItemStack getIcon() {
		return this.icon;
	}

	@NotNull
	@Override
	public AchievementEntry onOpenAchievement() {
		return Objects.requireNonNull(getEntry(this.root));
	}

	@Override
	public int backgroundLayers() {
		return this.vanilla != null ? this.vanilla.backgroundLayers() : 2;
	}

	@Override
	public int backgroundColor() {
		return this.vanilla != null ? this.vanilla.backgroundColor() : style().sky;
	}

	@Override
	public IconCoordinate getAchievementIcon(Achievement achievement) {
		return this.vanilla != null ? this.vanilla.getAchievementIcon(achievement) : TextureRegistry.getTexture(achievement.getType().texture());
	}

	@Override
	public int lineColorLocked(boolean isHovered) {
		return this.vanilla != null ? this.vanilla.lineColorLocked(isHovered) : style().lineLocked;
	}

	@Override
	public int lineColorUnlocked(boolean isHovered) {
		return this.vanilla != null ? this.vanilla.lineColorUnlocked(isHovered) : style().lineUnlocked;
	}

	@Override
	public int lineColorCanUnlock(boolean isHovered) {
		return this.vanilla != null ? this.vanilla.lineColorCanUnlock(isHovered) : style().lineCanUnlock;
	}
}