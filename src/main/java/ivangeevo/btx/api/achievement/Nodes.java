package ivangeevo.btx.api.achievement;

import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.core.achievement.Achievement;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class Nodes {
	private final AchievementPage page;
	private final String pageKey;
	private final Map<Pos, Achievement> taken = new HashMap<>();
	private @Nullable Achievement root;

	Nodes(AchievementPage page, String pageKey) {
		this.page = page;
		this.pageKey = pageKey;
	}

	/** The node the page opens centred on; exactly one per page. */
	public Nodes root(Achievement achievement, int x, int y) {
		if (this.root != null) {
			throw new SceneException(this.pageKey + ": root node set twice");
		}
		this.root = achievement;
		return add(achievement, x, y);
	}

	public Nodes add(Achievement achievement, int x, int y) {
		Achievement other = this.taken.put(new Pos(x, y), achievement);
		if (other != null) {
			throw new SceneException(this.pageKey + ": " + achievement.statId + " and " + other.statId + " are both at node " + x + ", " + y);
		}
		this.page.addAchievement(achievement, x, y);
		return this;
	}

	@Nullable Achievement root() {
		return this.root;
	}
}