package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Nodes;
import ivangeevo.btx.api.achievement.ScenePage;
import ivangeevo.btx.block.BTXBlocks;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.gui.achievements.pages.AchievementPageOverworld;
import net.minecraft.core.item.ItemStack;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageHearth extends ScenePage {
	public AchievementPageHearth() {
		super("gui.achievements.page.btx.hearth", new ItemStack(BTXBlocks.CAULDRON));
	}

	@Override
	protected void nodes(Nodes n) {
		n.root(CAULDRON, 0, 0)
			.add(SCOURED_LEATHER, 2, -1)
			.add(TANNED_LEATHER, 4, -1)
			.add(STRAP, 6, -1)
			.add(BELT, 8, -1)
			.add(GLUE, 2, 1)
			.add(VESSEL_BOOM, 0, 2)
			.add(DONUT, 2, 3)
			.add(FOUL_FOOD, 0, 5)
			.add(HIBACHI, 0, -4)
			.add(STOKE_FIRE, 2, -4)
			.add(KILN, 4, -4)
			.add(CRUCIBLE, 6, -4)
			.add(RECLAIM, 8, -5)
			.add(INCINERATE, 8, -3)
			.add(PLANTER, 4, -6)
			.add(VASE, 6, -7)
			.add(PAINTED_VASE, 8, -7);
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return new AchievementPageOverworld(key, icon);
	}
}