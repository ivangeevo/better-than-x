package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Behaviors;
import ivangeevo.btx.api.achievement.Blueprint;
import ivangeevo.btx.api.achievement.Cell;
import ivangeevo.btx.api.achievement.Fill;
import ivangeevo.btx.api.achievement.Liquids;
import ivangeevo.btx.api.achievement.Phase;
import ivangeevo.btx.api.achievement.Placed;
import ivangeevo.btx.api.achievement.Pos;
import ivangeevo.btx.api.achievement.SceneBuilder;
import ivangeevo.btx.api.achievement.Stage;
import ivangeevo.btx.api.achievement.StrataPresets;
import ivangeevo.btx.api.achievement.TerrainOp;
import ivangeevo.btx.api.achievement.Tunnels;
import ivangeevo.btx.block.BTXBlocks;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Axis;

import java.util.List;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageSoulforgeDiorama extends AchievementPageSoulforge {
	private static final String HELLFIRE_TEX = "btx:block/concentrated_hellfire_block";
	private static final String STEEL_TEX = "btx:block/soulforged_steel_block/soulforged_steel_block";
	private static final String FIRE_0 = "btx:block/stoked_fire/stoked_fire_base_0";
	private static final String FIRE_1 = "btx:block/stoked_fire/stoked_fire_base_1";

	private static final Blueprint HALL_COLD = Blueprint.of(
			"SSSSSSSSSSSSS",
			"SK   w     KS",
			"SK        wKS",
			"SK         KS",
			"SK   I  r  KS",
			"BBBBBBBBBBBBB")
		.back(
			".............",
			"..PPPKPPKPP..",
			"..PP.PPPPPP..",
			"..PPPPPP.PP..",
			"..PPPPPPPPP..",
			".............")
		.named("forge hall (cold)")
		.key('S', Blocks.BRICK_STEEL)
		.key('B', Blocks.BRICK_BASALT)
		.key('P', Blocks.BASALT_POLISHED)
		.key('K', Blocks.COBBLE_BASALT)
		.key('w', Cell.of(Blocks.COBWEB).seeThrough())
		.key('I', "btx:block/hibachi/hibachi")
		.key('r', Blocks.COBBLE_BASALT)
		.anchor('f', 5, 3)
		.anchor('h', 5, 1)
		.anchor('j', 8, 1);

	private static final Blueprint HALL_LIT = Blueprint.of(
			"SSSSSSSSSSSSS",
			"SX         XS",
			"SX   C     XS",
			"SX         XS",
			"SX   I  M  XS",
			"BBBBBBBBBBBBB")
		.back(
			".............",
			"..PPPHPPHPP..",
			"..PPPPPPPPP..",
			"..PPPPPPPPP..",
			"..PPPPPPPPP..",
			".............")
		.named("forge hall (lit)")
		.key('S', Blocks.BRICK_STEEL)
		.key('B', Blocks.BRICK_BASALT)
		.key('P', Blocks.BASALT_POLISHED)
		.key('X', STEEL_TEX)
		.key('H', HELLFIRE_TEX)
		.key('C', Cell.air().model(BTXBlocks.CRUCIBLE))
		.key('I', Cell.air().model(BTXBlocks.HIBACHI))
		.key('M', Cell.air().model(BTXBlocks.SOULFORGE)
			.configure(o -> o.tooltip("btx.achievements.scene.soulforge").highlights(SOULFORGE)));

	private static final Blueprint ARMORY = Blueprint.of(
			"SSSSSSSSSSSSSSSSS",
			"S               S",
			"S a a a a a a a S",
			"S D D D D D D D S",
			"BBBBBBBBBBBBBBBBB")
		.back(
			".................",
			".PPPPPPPPPPPPPPP.",
			".PWPWPWPWPWPWPWP.",
			".PPPPPPPPPPPPPPP.",
			".................")
		.named("armory")
		.key('S', Blocks.BRICK_STEEL)
		.key('B', Blocks.BRICK_BASALT)
		.key('P', Blocks.BASALT_POLISHED)
		.key('W', Blocks.PLANKS_OAK)
		.key('D', Blocks.BLOCK_STEEL)
		.key('a', Cell.air())
		.anchor('a');

	private record Display(Achievement achievement, Block<?> block, String tooltip) {}

	private static final Display[] DISPLAYS = {
		new Display(SF_PICKAXE, Blocks.ORE_DIAMOND_BASALT, "btx.achievements.scene.sf_pickaxe"),
		new Display(SF_SHOVEL, Blocks.GRAVEL, "btx.achievements.scene.sf_shovel"),
		new Display(MATTOCK, Blocks.OBSIDIAN, "btx.achievements.scene.mattock"),
		new Display(SF_AXE, Blocks.LOG_OAK, "btx.achievements.scene.sf_axe"),
		new Display(BATTLEAXE, Blocks.BLOCK_STEEL, "btx.achievements.scene.battleaxe"),
		new Display(SF_SWORD, Blocks.BLOCK_STEEL, "btx.achievements.scene.sf_sword"),
		new Display(SF_HOE, Blocks.FARMLAND_DIRT, "btx.achievements.scene.sf_hoe")
	};

	public AchievementPageSoulforgeDiorama() {
		super();
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return null;
	}

	@Override
	protected void build(SceneBuilder s) {
		s.sky(0x1A0E0A);
		s.lineCanUnlock(0xFFAA00);
		s.strata(StrataPresets.DEEP_BASALT);

		s.tunnels(Tunnels.at(8).wobble(3).radius(2, 4).every(20).length(20));
		s.tunnels(Tunnels.at(-7).wobble(2).radius(0, 2).every(12).length(6));
		s.room(16, 2, 30, 10);
		s.custom(chute(22, -4, 3));
		s.custom(chute(38, -3, 3));

		s.veins(Fill.of(HELLFIRE_TEX), 10, 6, 0, 14);
		s.blobs(Fill.of(Blocks.OBSIDIAN), 8, 2, 9, 15);

		s.waterfall(22, -4, Liquids.LAVA);
		s.waterfall(38, -3, Liquids.LAVA);
		s.flood(8, s.minX(), s.maxX(), Liquids.LAVA);

		Pos[] nuggets = {new Pos(18, 4), new Pos(30, 2), new Pos(42, 4)};
		for (int i = 0; i < nuggets.length; i++) {
			s.put(HELLFIRE_TEX, nuggets[i]);
			s.sprite(HELLFIRE_TEX).at(nuggets[i]).lit(false).with(Behaviors.pulse(0.12F, 1.7F + i * 0.4F));
		}

		Placed hall = s.progressive(Stage.of(HALL_COLD), Stage.when(SOULFORGE, HALL_LIT))
			.at(s.randomBetween(-36, -33), s.randomBetween(-21, -19));

		s.sprite(FIRE_0, FIRE_1)
			.at(hall.anchor('f'))
			.lit(false)
			.with(Behaviors.flipbook(6.0F), Behaviors.sway(3.0F, 0.9F))
			.when(SOULFORGE);
		s.sprite(HELLFIRE_TEX).at(hall.anchor('h')).lit(false).with(Behaviors.pulse(0.1F, 1.9F)).when(SOULFORGE);
		s.sprite(HELLFIRE_TEX).at(hall.anchor('j')).lit(false).with(Behaviors.pulse(0.1F, 2.3F)).when(SOULFORGE);

		Placed armory = s.blueprint(ARMORY).at(s.randomBetween(-8, -4), s.randomBetween(-21, -19));
		List<Pos> slots = armory.anchors('a');
		for (int i = 0; i < DISPLAYS.length && i < slots.size(); i++) {
			Display display = DISPLAYS[i];
			s.block(display.block())
				.at(slots.get(i))
				.scale(0.5F)
				.with(Behaviors.spin(Axis.Y, 10.0F), Behaviors.bob(0.06F, 3.0F + i * 0.2F))
				.when(display.achievement())
				.tooltip(display.tooltip())
				.highlights(display.achievement());
		}
	}

	private static TerrainOp chute(int x, int fromY, int toY) {
		return TerrainOp.of(Phase.CAVES, (canvas, random) -> {
			for (int y = fromY; y <= toY; y++) {
				canvas.front(x, y, null);
			}
		});
	}
}