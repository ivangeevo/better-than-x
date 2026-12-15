package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Nodes;
import ivangeevo.btx.api.achievement.ScenePage;
import ivangeevo.btx.block.BTXBlocks;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.gui.achievements.pages.AchievementPageOverworld;
import net.minecraft.core.item.ItemStack;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageOddities extends ScenePage {
	public AchievementPageOddities() {
		super("gui.achievements.page.btx.oddities", new ItemStack(BTXBlocks.COMPANION_CUBE));
	}

	@Override
	protected void nodes(Nodes n) {
		n.root(WOLF_FED, 0, 0)
			.add(KIBBLE, 2, -2)
			.add(DUNG, 2, 0)
			.add(DUNG_DYE, 4, 0)
			.add(COMPANION_CUBE, 2, 2)
			.add(COMPANION_SLAB, 4, 2)
			.add(COMPANION_GRIND, 4, 4)
			.add(WOLF_CHOP, 0, -4)
			.add(WOLF_BETRAYAL, 2, -4);
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return new AchievementPageOverworld(key, icon);
	}
}