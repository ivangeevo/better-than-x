package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Nodes;
import ivangeevo.btx.api.achievement.ScenePage;
import ivangeevo.btx.item.BTXItems;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.gui.achievements.pages.AchievementPageNether;
import net.minecraft.core.item.ItemStack;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageSouls extends ScenePage {
	public AchievementPageSouls() {
		super("gui.achievements.page.btx.souls", new ItemStack(BTXItems.HELLFIRE_DUST));
	}

	@Override
	protected void nodes(Nodes n) {
		n.root(GROUND_NETHERRACK, 0, 0)
			.add(SOUL_FILTER, 2, 0)
			.add(SOUL_OVERLOAD, 2, 2)
			.add(CEMENT, 0, 2)
			.add(HELLFIRE_DUST, 4, 0)
			.add(CONCENTRATED_HELLFIRE, 6, 0)
			.add(HELLFIRE_BLOCK, 8, 0)
			.add(COAL_DUST, 0, -2)
			.add(COOK_NETHERCOAL, 4, -2);
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return new AchievementPageNether(key, icon);
	}
}