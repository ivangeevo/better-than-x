package ivangeevo.btx.achievement.client;

import ivangeevo.btx.achievement.client.pages.AchievementPageHearth;
import ivangeevo.btx.achievement.client.pages.AchievementPageHearthDiorama;
import ivangeevo.btx.achievement.client.pages.AchievementPageMechanical;
import ivangeevo.btx.achievement.client.pages.AchievementPageMechanicalDiorama;
import ivangeevo.btx.achievement.client.pages.AchievementPageOddities;
import ivangeevo.btx.achievement.client.pages.AchievementPageOdditiesDiorama;
import ivangeevo.btx.achievement.client.pages.AchievementPageSoulforge;
import ivangeevo.btx.achievement.client.pages.AchievementPageSoulforgeDiorama;
import ivangeevo.btx.achievement.client.pages.AchievementPageSouls;
import ivangeevo.btx.achievement.client.pages.AchievementPageSoulsDiorama;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.gui.achievements.data.AchievementPages;

public final class BTXAchievementPages {
	public static final boolean DIORAMA_PAGES = false;

	public static AchievementPage mechanicalPage;
	public static AchievementPage hearthPage;
	public static AchievementPage soulsPage;
	public static AchievementPage soulforgePage;
	public static AchievementPage odditiesPage;

	private BTXAchievementPages() {}

	public static void init() {
		mechanicalPage = AchievementPages.register(DIORAMA_PAGES ? new AchievementPageMechanicalDiorama() : new AchievementPageMechanical());
		hearthPage = AchievementPages.register(DIORAMA_PAGES ? new AchievementPageHearthDiorama() : new AchievementPageHearth());
		soulsPage = AchievementPages.register(DIORAMA_PAGES ? new AchievementPageSoulsDiorama() : new AchievementPageSouls());
		soulforgePage = AchievementPages.register(DIORAMA_PAGES ? new AchievementPageSoulforgeDiorama() : new AchievementPageSoulforge());
		odditiesPage = AchievementPages.register(DIORAMA_PAGES ? new AchievementPageOdditiesDiorama() : new AchievementPageOddities());
	}
}