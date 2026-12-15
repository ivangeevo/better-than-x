package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Behaviors;
import ivangeevo.btx.api.achievement.Blueprint;
import ivangeevo.btx.api.achievement.Cell;
import ivangeevo.btx.api.achievement.Heightmap;
import ivangeevo.btx.api.achievement.Placed;
import ivangeevo.btx.api.achievement.Pos;
import ivangeevo.btx.api.achievement.SceneBuilder;
import ivangeevo.btx.api.achievement.SceneObject;
import ivangeevo.btx.api.achievement.StrataPresets;
import ivangeevo.btx.api.achievement.Surface;
import ivangeevo.btx.api.achievement.Tile;
import ivangeevo.btx.api.achievement.Timeline;
import ivangeevo.btx.api.achievement.Tunnels;
import ivangeevo.btx.block.BTXBlocks;
import ivangeevo.btx.item.BTXItems;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Direction;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageOdditiesDiorama extends AchievementPageOddities {
	private static final float FEET = 0.5F;
	private static final float ITEM_REST = 0.35F;

	// cherry leaves instead of oak: oak leaf textures are biome-tinted and would likely render grey as flat tiles
	private static final Blueprint TREE = Blueprint.of(
			".LLL.",
			"LLLLL",
			"LLTLL",
			"..T..",
			"..T..",
			".....")
		.named("cherry tree")
		.key('L', Cell.of("minecraft:block/leaves/cherry").seeThrough())
		.key('T', "minecraft:block/log/cherry_side");

	private static final Blueprint CHAMBER = Blueprint.of(
			"QQQQQQQQQQQQQQQQQ",
			"Q         Q  |  Q",
			"Q D     U Q  |  Q",
			"Q         Q  |  Q",
			"Q  C   S  Q  M  Q",
			"QQQQQQQQQQQQQQQQQ")
		.back(
			".................",
			".WWWWWWWWW.GGGGG.",
			".WWWWWWWWW.GGGGG.",
			".WWWWWWWWW.GGGGG.",
			".WWWWWWWWW.GGGGG.",
			".................")
		.named("test chamber")
		.key('Q', Blocks.BRICK_MARBLE)
		.key('W', Blocks.BLOCK_QUARTZ)
		.key('G', Blocks.COBBLE_STONE_MOSSY)
		.key('C', Cell.air().model(BTXBlocks.COMPANION_CUBE)
			.configure(o -> o.tooltip("btx.achievements.scene.companion_cube").highlights(COMPANION_CUBE)))
		.key('S', Cell.air().model(BTXBlocks.COMPANION_SLAB)
			.configure(o -> o.when(COMPANION_SLAB).tooltip("btx.achievements.scene.companion_slab").highlights(COMPANION_SLAB)))
		.key('D', Cell.air().model(BTXBlocks.DETECTOR_BLOCK, Direction.EAST))
		.key('U', Cell.air().model(BTXBlocks.BUDDY_BLOCK))
		.key('|', Cell.air().model(BTXBlocks.AXLE, Axis.Y)
			.configure(o -> o.when(COMPANION_GRIND)))
		.key('M', Cell.air().model(BTXBlocks.MILLSTONE)
			.configure(o -> o.when(COMPANION_GRIND)
				.with(Behaviors.spin(Axis.Y, 12.0F))
				.tooltip("btx.achievements.scene.companion_grind")
				.highlights(COMPANION_GRIND)))
		.anchor('L', 6, 1)
		.anchor('g', 15, 4);

	public AchievementPageOdditiesDiorama() {
		super();
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return null;
	}

	private static Blueprint den(boolean dyed) {
		return Blueprint.of(
				"             ",
				"             ",
				"             ",
				"   W         ",
				"DDDDDDDDDDDDD")
			.named("wolf den")
			.key('D', Blocks.PATH_DIRT)
			.key('W', dyed ? "minecraft:block/wool/brown" : Blocks.WOOL)
			.anchor('k', 2, 3)
			.anchor('b', 3, 3)
			.anchor('w', 5, 3)
			.anchor('d', 9, 3)
			.anchor('c', 11, 3);
	}

	@Override
	protected void build(SceneBuilder s) {
		s.sky(0x9FB4FF);
		s.strata(StrataPresets.MOSSY_CAVERNS);

		Heightmap ground = s.surface(Surface.keyframes(-21)
			.point(-80, -22)
			.hill(-48, -26, 10)
			.flat(-25, 12, -21)
			.hill(32, -25, 9)
			.point(80, -22)
			.roughness(1));
		s.ground(ground).top(Tile.GRASS_SIDE);

		s.scatter(Cell.keep().model(Blocks.PUMPKIN)).on(ground).between(-30, 15).density(0.16F);
		s.scatter(Cell.of(Blocks.FLOWER_RED).seeThrough()).on(ground).between(-36, 20).density(0.12F);
		s.scatter(Cell.of(Blocks.FLOWER_YELLOW).seeThrough()).on(ground).between(-36, 20).density(0.1F);
		s.trees(TREE, ground, -60, -38, 3);
		s.trees(TREE, ground, 22, 45, 2);

		s.tunnels(Tunnels.at(-8).wobble(2).radius(0, 2).every(10).length(5));

		buildDen(s);
		buildChamber(s);
	}

	private void buildDen(SceneBuilder s) {
		Placed den = s.blueprint(den(s.isUnlocked(DUNG_DYE))).at(s.randomBetween(-36, -31), s.randomBetween(-13, -11));
		boolean tamed = s.isUnlocked(WOLF_FED);

		s.entity(MobWolf::new, wolf -> wolf.setWolfTamed(tamed))
			.at(den.anchor('w'))
			.offset(0.0, FEET)
			.facing(Direction.EAST)
			.with(Behaviors.walk(4.0F, 0.8F))
			.tooltip("btx.achievements.scene.wolf_pacing")
			.highlights(WOLF_FED);

		s.entity(MobWolf::new, wolf -> {
				wolf.setWolfTamed(tamed);
				wolf.setWolfSitting(true);
			})
			.at(den.anchor('b'))
			.offset(0.0, FEET)
			.unless(WOLF_BETRAYAL)
			.tooltip("btx.achievements.scene.wolf_napping")
			.highlights(KIBBLE);

		s.entity(MobWolf::new, wolf -> wolf.setWolfAngry(true))
			.at(den.anchor('b'))
			.offset(0.0, FEET)
			.facing(Direction.EAST)
			.when(WOLF_BETRAYAL)
			.tooltip("btx.achievements.scene.wolf_angry")
			.highlights(WOLF_BETRAYAL);

		item(s, BTXItems.KIBBLE, den.anchor('k'))
			.when(KIBBLE)
			.tooltip("btx.achievements.scene.kibble")
			.highlights(KIBBLE);

		item(s, BTXItems.DUNG, den.anchor('d'))
			.when(DUNG)
			.tooltip("btx.achievements.scene.dung")
			.highlights(DUNG);

		Pos chop = den.anchor('c');
		s.block(Blocks.LOG_OAK)
			.at(chop)
			.when(WOLF_CHOP)
			.tooltip("btx.achievements.scene.chopping_block")
			.highlights(WOLF_CHOP);
		item(s, BTXItems.FOOD_WOLF_CHOP_RAW, chop.up(1))
			.when(WOLF_CHOP);

		item(s, BTXItems.FOOD_WOLF_CHOP_COOKED, den.anchor('b').offset(1, 0))
			.when(WOLF_BETRAYAL);
	}

	private void buildChamber(SceneBuilder s) {
		Placed chamber = s.blueprint(CHAMBER).at(s.randomBetween(-20, -16), s.randomBetween(-2, 1));
		Pos bulb = chamber.anchor('L');

		if (s.isUnlocked(COMPANION_CUBE)) {
			s.block(BTXBlocks.LIGHT_BULB_ON).at(bulb).timeline(Timeline.loop(2.0F).hide(1.0F, 2.0F));
			s.block(BTXBlocks.LIGHT_BULB).at(bulb).timeline(Timeline.loop(2.0F).hide(0.0F, 1.0F));
		} else {
			s.block(BTXBlocks.LIGHT_BULB).at(bulb);
		}

		s.sprite("btx:block/companion_cube/companion_cube_guts")
			.at(chamber.anchor('g'))
			.with(Behaviors.bob(0.08F, 1.5F))
			.when(COMPANION_GRIND);
	}

	private static SceneObject<EntityItem> item(SceneBuilder s, Item item, Pos pos) {
		return s.entity(world -> new EntityItem(world, 0.0, 0.0, 0.0, new ItemStack(item)))
			.at(pos)
			.offset(0.0, ITEM_REST);
	}
}