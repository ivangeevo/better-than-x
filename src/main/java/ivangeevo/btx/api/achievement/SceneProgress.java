package ivangeevo.btx.api.achievement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.core.achievement.Achievement;

public final class SceneProgress {
	private SceneProgress() {}

	public static boolean isUnlocked(Achievement achievement) {
		Minecraft mc = Minecraft.getMinecraft();
		return mc != null && mc.statsCounter != null && mc.statsCounter.isUnlocked(achievement);
	}

	/** How many of the page's achievements are unlocked; used to detect progress changes. */
	public static int unlockedCount(AchievementPage page) {
		int count = 0;
		for (AchievementPage.AchievementEntry entry : page.getAchievementEntries()) {
			if (isUnlocked(entry.achievement)) {
				count++;
			}
		}
		return count;
	}
}