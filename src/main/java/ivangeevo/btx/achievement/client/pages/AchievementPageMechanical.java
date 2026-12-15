package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Nodes;
import ivangeevo.btx.api.achievement.ScenePage;
import ivangeevo.btx.item.BTXItems;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.client.gui.achievements.pages.AchievementPageOverworld;
import net.minecraft.core.item.ItemStack;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageMechanical extends ScenePage {
	public AchievementPageMechanical() {
		super("gui.achievements.page.btx.mechanical", new ItemStack(BTXItems.GEAR));
	}

	@Override
	protected void nodes(Nodes n) {
		n.root(GEAR, 0, 0)
			.add(HEMP_SEEDS, 0, -5)
			.add(HEMP, 2, -5)
			.add(MILLSTONE, 2, -3)
			.add(FLOUR, 4, -1)
			.add(HEMP_FIBERS, 4, -3)
			.add(FABRIC, 6, -3)
			.add(SAIL, 8, -3)
			.add(WINDMILL, 10, -3)
			.add(WINDMILL_STORM, 12, -4)
			.add(WATERWHEEL, 2, 1)
			.add(HAND_CRANK, 0, 3)
			.add(CRANK_OVERPOWER, 0, 5)
			.add(GEARBOX, 4, 1)
			.add(AXLE_NETWORK, 4, 3)
			.add(AXLE_SNAP, 4, 5)
			.add(SAW, 6, 1)
			.add(SAW_CUT, 8, -1)
			.add(SAW_BREAK, 8, 1)
			.add(SAW_HURT, 8, 3)
			.add(TURNTABLE, 6, 4)
			.add(TURNTABLE_SPIN, 8, 5)
			.add(BELLOWS, 6, 6)
			.add(HOPPER, 10, 1)
			.add(BLOCK_DISPENSER, 12, 1)
			.add(DETECTOR_BLOCK, 14, 1)
			.add(LENS, 16, 1)
			.add(LIGHT_BULB, 14, 3)
			.add(BUDDY_BLOCK, 16, 3)
			.add(ANCHOR, 10, 4)
			.add(PULLEY, 12, 4)
			.add(PLATFORM, 12, 6)
			.add(LIFT, 14, 6);
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return new AchievementPageOverworld(key, icon);
	}
}