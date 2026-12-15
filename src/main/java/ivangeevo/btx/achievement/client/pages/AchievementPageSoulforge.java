package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Nodes;
import ivangeevo.btx.api.achievement.ScenePage;
import ivangeevo.btx.item.BTXItems;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.gui.achievements.pages.AchievementPageNether;
import net.minecraft.core.item.ItemStack;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageSoulforge extends ScenePage {
	public AchievementPageSoulforge() {
		super("gui.achievements.page.btx.soulforge", new ItemStack(BTXItems.SOULFORGED_STEEL_INGOT));
	}

	@Override
	protected void nodes(Nodes n) {
		n.root(SFS_INGOT, 0, 0)
			.add(SOULFORGE, 2, 0)
			.add(SF_REPAIR, 2, -2)
			.add(HAFT, 4, 0)
			.add(SF_PICKAXE, 6, -3)
			.add(AREA_MINE, 8, -4)
			.add(AREA_TOGGLE, 8, -2)
			.add(SF_SHOVEL, 6, -1)
			.add(MATTOCK, 8, 0)
			.add(SF_AXE, 6, 1)
			.add(BATTLEAXE, 8, 2)
			.add(SF_SWORD, 6, 3)
			.add(SF_HOE, 6, 5)
			.add(ARMOR_PLATE, 2, 3)
			.add(SF_ARMOR, 2, 5)
			.add(SF_FULL_SET, 4, 6);
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return new AchievementPageNether(key, icon);
	}
}