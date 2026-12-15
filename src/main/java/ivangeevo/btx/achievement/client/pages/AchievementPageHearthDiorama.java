package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Behaviors;
import ivangeevo.btx.api.achievement.Blueprint;
import ivangeevo.btx.api.achievement.Cell;
import ivangeevo.btx.api.achievement.Heightmap;
import ivangeevo.btx.api.achievement.Liquids;
import ivangeevo.btx.api.achievement.Placed;
import ivangeevo.btx.api.achievement.Pos;
import ivangeevo.btx.api.achievement.SceneBuilder;
import ivangeevo.btx.api.achievement.SceneObject;
import ivangeevo.btx.api.achievement.Stage;
import ivangeevo.btx.api.achievement.StrataPresets;
import ivangeevo.btx.api.achievement.Surface;
import ivangeevo.btx.api.achievement.Tile;
import ivangeevo.btx.api.achievement.Transform;
import ivangeevo.btx.api.achievement.Tunnels;
import ivangeevo.btx.block.BTXBlocks;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DyeColor;

import java.util.List;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageHearthDiorama extends AchievementPageHearth {
	private static final String FIRE_0 = "btx:block/stoked_fire/stoked_fire_base_0";
	private static final String FIRE_1 = "btx:block/stoked_fire/stoked_fire_base_1";
	private static final String FIRE_TOP_0 = "btx:block/stoked_fire/stoked_fire_top_0";
	private static final String FIRE_TOP_1 = "btx:block/stoked_fire/stoked_fire_top_1";
	private static final String SCORCHED = "minecraft:block/log/scorched_side";
	private static final String KEY = "btx.achievements.scene.";

	private static final Cell CLAY_BRICK = Cell.of(Blocks.BRICK_CLAY);
	private static final Cell UNFIRED = Cell.of("btx:block/unfired_pottery");
	private static final Cell PLANKS = Cell.of(Blocks.PLANKS_OAK);
	private static final Cell INTERIOR = Cell.air().back(Blocks.PLANKS_OAK);
	private static final Cell SHELF = Cell.of(Tile.of("btx:block/pane/slats").seeThrough()).back(Blocks.PLANKS_OAK);
	private static final Cell POST = Cell.of("minecraft:block/log/oak_side");

	private static final String[] KILN_ROWS = {
		"..BBB..",
		".BB BB.",
		".Bu vB.",
		".B   B.",
		".BfffB.",
		"BBBBBBB"
	};
	private static final String[] KILN_BACK = {
		".......",
		"...B...",
		"..BBB..",
		"..BBB..",
		"..BBB..",
		"......."
	};

	private static final Blueprint KILN_COLD = Blueprint.of(KILN_ROWS)
		.back(KILN_BACK)
		.named("cold kiln")
		.key('B', CLAY_BRICK)
		.key('u', UNFIRED)
		.key('v', UNFIRED)
		.key('f', Cell.air())
		.anchor('u')
		.anchor('v')
		.anchor('f');

	private static final Blueprint KILN_LIT = Blueprint.of(KILN_ROWS)
		.back(KILN_BACK)
		.named("lit kiln")
		.key('B', CLAY_BRICK)
		.key('u', Cell.air())
		.key('v', Cell.air())
		.key('f', Cell.air())
		.anchor('u')
		.anchor('v')
		.anchor('f');

	private static final Blueprint CELLAR = Blueprint.of(
			"PPPPPPPPPPPPPPP",
			"P1_2_3___4_5_6P",
			"PSSSSSS_SSSSSSP",
			"P_____________P",
			"P______K______P",
			"P______F______P",
			"PPPPPPPPPPPPPPP")
		.named("pottery cellar")
		.key('P', PLANKS)
		.key('_', INTERIOR)
		.key('S', SHELF)
		.key('1', INTERIOR)
		.key('2', INTERIOR)
		.key('3', INTERIOR)
		.key('4', INTERIOR)
		.key('5', INTERIOR)
		.key('6', INTERIOR)
		.key('K', INTERIOR)
		.key('F', INTERIOR)
		.anchor('1')
		.anchor('2')
		.anchor('3')
		.anchor('4')
		.anchor('5')
		.anchor('6')
		.anchor('K')
		.anchor('F');

	private static final Blueprint TANNERY_RACK = Blueprint.of(
			"LPPPPL",
			"L1234L",
			"L....L",
			"L....L")
		.named("tannery rack")
		.key('L', POST)
		.key('P', PLANKS)
		.anchor('1')
		.anchor('2')
		.anchor('3')
		.anchor('4');

	public AchievementPageHearthDiorama() {
		super();
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return null;
	}

	@Override
	protected void build(SceneBuilder s) {
		s.sky(0xF2AE6E);
		s.strata(StrataPresets.CLAY_LOWLANDS);

		Heightmap ground = s.surface(Surface.keyframes(-14)
			.flat(-64, -8, -14)
			.valley(4, -11, 6)
			.hill(22, -20, 9)
			.flat(34, 96, -15)
			.roughness(1)
			.flatten(-13, 4));
		s.ground(ground).top(Tile.GRASS_SIDE).soil(Blocks.DIRT, 2);

		s.tunnels(Tunnels.at(6).wobble(3).radius(2, 4).every(20).length(20));

		pond(s, ground);
		kiln(s, ground);
		camp(s, ground);
		tanneryRack(s, ground);
		cellar(s);
	}

	private void pond(SceneBuilder s, Heightmap ground) {
		int level = -13;
		s.lake(ground, -2, 10, level, Liquids.WATER);
		for (int x = -2; x <= 10; x++) {
			if (ground.at(x) > level) {
				s.put(Blocks.SAND, x, ground.at(x));
			}
		}
	}

	private void kiln(SceneBuilder s, Heightmap ground) {
		Placed kiln = s.progressive(Stage.of(KILN_COLD), Stage.when(KILN, KILN_LIT))
			.onSurface(ground, -16)
			.foundation(Blocks.BRICK_CLAY);

		List<Pos> fires = kiln.anchors('f');
		for (int i = 0; i < fires.size(); i++) {
			SceneObject<Transform> fire = fire(s, fires.get(i), i * 0.37F).when(KILN);
			if (i == fires.size() / 2) {
				fire.tooltip(KEY + "kiln").highlights(KILN).hoverSize(5.0F, 5.0F);
			}
		}

		Pos crucible = kiln.anchor('u');
		s.block(BTXBlocks.CRUCIBLE).at(crucible).when(CRUCIBLE).tooltip(KEY + "crucible").highlights(CRUCIBLE);
		s.block(BTXBlocks.UNFIRED_CRUCIBLE).at(crucible).when(KILN).unless(CRUCIBLE);

		Pos vase = kiln.anchor('v');
		s.block(BTXBlocks.VASE).at(vase).when(VASE);
		s.block(BTXBlocks.UNFIRED_VASE).at(vase).when(KILN).unless(VASE);
	}

	private void camp(SceneBuilder s, Heightmap ground) {
		int[] spots = {17, 21, 25};
		for (int i = 0; i < spots.length; i++) {
			int x = spots[i];
			int y = ground.at(x);
			SceneObject<Transform> hibachi = s.block(BTXBlocks.HIBACHI).at(x, y - 1);
			SceneObject<Transform> fire = fire(s, new Pos(x, y - 2), i * 0.53F).with(Behaviors.sway(3.0F, 1.9F + i * 0.3F));
			if (i == 0) {
				hibachi.tooltip(KEY + "hibachi").highlights(HIBACHI);
			}
			if (i == 1) {
				fire.tooltip(KEY + "stoked_fire").highlights(STOKE_FIRE);
				s.sprite(FIRE_TOP_0, FIRE_TOP_1)
					.at(x, y - 3)
					.with(Behaviors.flipbook(3.0F), Behaviors.pulse(0.07F, 0.6F), Behaviors.sway(4.0F, 1.7F))
					.when(STOKE_FIRE)
					.tooltip(KEY + "stoked_fire")
					.highlights(STOKE_FIRE);
			}
		}
	}

	private void tanneryRack(SceneBuilder s, Heightmap ground) {
		Placed rack = s.blueprint(TANNERY_RACK).onSurface(ground, 9).foundation(Blocks.DIRT);
		hide(s, rack.anchor('1'), "minecraft:block/wool/white", 0.85F, 2.3F, SCOURED_LEATHER, "scoured_leather");
		hide(s, rack.anchor('2'), "minecraft:block/wool/brown", 0.85F, 2.7F, TANNED_LEATHER, "tanned_leather");
		hide(s, rack.anchor('3'), "minecraft:block/rope", 1.0F, 1.9F, STRAP, "strap");
		hide(s, rack.anchor('4'), "minecraft:block/wool/brown", 0.55F, 2.1F, BELT, "belt");
	}

	private void cellar(SceneBuilder s) {
		Placed cellar = s.blueprint(CELLAR).at(s.randomBetween(-19, -17), -6);

		shelfItem(s, cellar.anchor('1'), BTXBlocks.PLANTER, 0, PLANTER, "planter");
		shelfItem(s, cellar.anchor('2'), BTXBlocks.PLANTER_GRASS, 0, PLANTER, "planter");
		shelfItem(s, cellar.anchor('3'), BTXBlocks.VASE, 0, VASE, "vase");
		shelfItem(s, cellar.anchor('4'), BTXBlocks.VASE, 0, VASE, "vase");
		shelfItem(s, cellar.anchor('5'), BTXBlocks.VASE_PAINTED, DyeColor.RED.blockMeta, PAINTED_VASE, "painted_vase");
		shelfItem(s, cellar.anchor('6'), BTXBlocks.VASE_PAINTED, DyeColor.BLUE.blockMeta, PAINTED_VASE, "painted_vase");

		Pos pot = cellar.anchor('K');
		Pos hearth = cellar.anchor('F');
		boolean blown = s.isUnlocked(VESSEL_BOOM);

		s.block(BTXBlocks.CAULDRON)
			.at(pot)
			.with(Behaviors.bob(0.04F, 1.6F), Behaviors.pulse(0.02F, 0.8F))
			.unless(VESSEL_BOOM)
			.tooltip(KEY + "cauldron")
			.highlights(CAULDRON);
		fire(s, hearth, 0.2F).unless(VESSEL_BOOM);

		s.block(BTXBlocks.CAULDRON)
			.at(hearth)
			.offset(0.7, 0.15)
			.rotate(0.0F, 0.0F, -100.0F)
			.when(VESSEL_BOOM)
			.tooltip(KEY + "cauldron_blown")
			.highlights(VESSEL_BOOM);

		if (blown) {
			s.fill(Cell.keep().back(SCORCHED), pot.x() - 3, pot.y() - 2, pot.x() + 3, hearth.y());
			s.fill(Cell.of(SCORCHED), pot.x() - 2, hearth.y() + 1, pot.x() + 2, hearth.y() + 1);
		}
	}

	private static SceneObject<Transform> fire(SceneBuilder s, Pos pos, float phase) {
		return s.sprite(FIRE_0, FIRE_1)
			.at(pos)
			.with(Behaviors.flipbook(3.0F + phase), Behaviors.pulse(0.06F, 0.7F + phase));
	}

	private static void hide(SceneBuilder s, Pos hook, String texture, float scale, float period, Achievement achievement, String key) {
		s.sprite(texture)
			.at(hook)
			.offset(0.0, 0.2)
			.scale(scale)
			.with(Behaviors.sway(5.0F, period))
			.when(achievement)
			.tooltip(KEY + key)
			.highlights(achievement);
	}

	private static void shelfItem(SceneBuilder s, Pos spot, Block<?> block, int data, Achievement achievement, String key) {
		s.block(block)
			.at(spot)
			.data(data)
			.when(achievement)
			.tooltip(KEY + key)
			.highlights(achievement);
	}
}