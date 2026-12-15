package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Behaviors;
import ivangeevo.btx.api.achievement.Blueprint;
import ivangeevo.btx.api.achievement.Cell;
import ivangeevo.btx.api.achievement.Fill;
import ivangeevo.btx.api.achievement.Liquids;
import ivangeevo.btx.api.achievement.Orientation;
import ivangeevo.btx.api.achievement.Phase;
import ivangeevo.btx.api.achievement.Placed;
import ivangeevo.btx.api.achievement.Pos;
import ivangeevo.btx.api.achievement.SceneBuilder;
import ivangeevo.btx.api.achievement.Stage;
import ivangeevo.btx.api.achievement.StrataPresets;
import ivangeevo.btx.api.achievement.TerrainOp;
import ivangeevo.btx.api.achievement.Timeline;
import ivangeevo.btx.api.achievement.Tunnels;
import ivangeevo.btx.block.BTXBlocks;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.monster.MobGhast;
import net.minecraft.core.entity.monster.MobZombiePig;
import net.minecraft.core.item.ItemStack;

import java.util.List;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageSoulsDiorama extends AchievementPageSouls {
	private static final String HELLFIRE_TEX = "btx:block/concentrated_hellfire_block";
	private static final String CEMENT_WET = "btx:block/cement/wet";
	private static final String CEMENT_DRYING = "btx:block/cement/drying";

	private static final Cell FILTER_HOPPER = Cell.air().model(BTXBlocks.HOPPER)
		.configure(o -> o.tooltip("btx.achievements.scene.soul_filter").highlights(SOUL_FILTER));

	private static final Cell TOPPLED_HOPPER = Cell.air().model(BTXBlocks.HOPPER, Orientation.raw(0.0F, 0.0F, 100.0F))
		.configure(o -> o.tooltip("btx.achievements.scene.soul_overload").highlights(SOUL_OVERLOAD));

	private static final Blueprint WORKS_RUNNING = Blueprint.of(
			"BBBBBBBBBBBBBBBBBBBBBBBBB",
			"B   G     G   B    G    B",
			"B  a   a                B",
			"B  H   H  ccc           B",
			"BBBBBBBBBBBBBBBBBBBBBBBBB")
		.back(
			".........................",
			".BBBBBBBBBBBBB.ZZZZZZZZZ.",
			".BBBBBBFBBBBBBBZZZZFZZZZ.",
			".BBBBBBBBBBBBBBZZZZZZZZZ.",
			".........................")
		.named("soul works")
		.key('B', Blocks.BRICK_NETHERRACK)
		.key('G', Blocks.GLOWSTONE)
		.key('Z', Blocks.SOULSCHIST)
		.key('F', HELLFIRE_TEX)
		.key('H', FILTER_HOPPER)
		.key('a', Cell.air())
		.key('c', Cell.air())
		.anchor('a')
		.anchor('c')
		.anchor('p', 16, 3);

	private static final Blueprint WORKS_BURST = Blueprint.of(
			"BBBBBBKKBBBBBBBBBBBBBBBBB",
			"B   G     G   B    G    B",
			"B  a   a                B",
			"B  H SSXS ccc           B",
			"BBBBBBBBBBBBBBBBBBBBBBBBB")
		.back(
			".........................",
			".BBBBBBBBBBBBB.ZZZZZZZZZ.",
			".BBBBBFFFBBBBBBZZZZFZZZZ.",
			".BBBBBBBBBBBBBBZZZZZZZZZ.",
			".........................")
		.named("soul works (overloaded)")
		.key('B', Blocks.BRICK_NETHERRACK)
		.key('K', Blocks.COBBLE_NETHERRACK)
		.key('G', Blocks.GLOWSTONE)
		.key('Z', Blocks.SOULSCHIST)
		.key('F', HELLFIRE_TEX)
		.key('S', Blocks.SOULSAND)
		.key('H', FILTER_HOPPER)
		.key('X', TOPPLED_HOPPER)
		.key('a', Cell.air())
		.key('c', Cell.air());

	public AchievementPageSoulsDiorama() {
		super();
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return null;
	}

	@Override
	protected void build(SceneBuilder s) {
		s.sky(0x000000);
		s.lineLocked(0x002233);
		s.lineCanUnlock(0xFF0000);

		Fill netherrack = Fill.of(Blocks.COBBLE_NETHERRACK).with(Blocks.ORE_NETHERCOAL_NETHERRACK, 12).with(Blocks.NETHERRACK, 44);
		Fill hellfireSpecks = Fill.of(Blocks.COBBLE_NETHERRACK).with(HELLFIRE_TEX, 3).with(Blocks.ORE_NETHERCOAL_NETHERRACK, 9).with(Blocks.NETHERRACK, 44);
		s.strata(StrataPresets.NETHER.edit(b -> b.band(3, netherrack).rest(hellfireSpecks)));

		int worksX = s.randomBetween(-10, -4);
		int worksY = s.randomBetween(-5, -3);
		int caveX = worksX - 6;
		int caveY = worksY + 11;

		s.tunnels(Tunnels.at(7).wobble(3).radius(2, 4).every(20).length(20));
		s.tunnels(Tunnels.at(-8).wobble(1).radius(0, 2).every(10).length(5));
		s.tunnels(Tunnels.at(-28).wobble(2).radius(1, 2).every(14).length(8));
		s.room(caveX, caveY, 36, 9);
		s.custom(chute(caveX + 7, caveY - 5, caveY + 1));
		s.custom(chute(caveX + 26, caveY - 4, caveY + 1));

		s.veins(Fill.of(HELLFIRE_TEX), 16, 7, caveY - 4, caveY + 12);
		s.blobs(Fill.of(Blocks.SOULSCHIST).with(Blocks.SOULSAND, 40), 6, 3, -12, -6);

		s.waterfall(caveX + 7, caveY - 5, Liquids.LAVA);
		s.waterfall(caveX + 26, caveY - 4, Liquids.LAVA);
		s.flood(caveY + 5, s.minX(), s.maxX(), Liquids.LAVA);

		Pos[] nuggets = {
			new Pos(caveX + 3, caveY + 2),
			new Pos(caveX + 13, caveY),
			new Pos(caveX + 22, caveY),
			new Pos(caveX + 33, caveY + 2)
		};
		for (int i = 0; i < nuggets.length; i++) {
			s.put(HELLFIRE_TEX, nuggets[i]);
			s.sprite(HELLFIRE_TEX)
				.at(nuggets[i])
				.lit(false)
				.with(Behaviors.pulse(0.12F, 1.6F + i * 0.3F))
				.tooltip("btx.achievements.scene.hellfire")
				.highlights(CONCENTRATED_HELLFIRE);
		}

		Placed works = s.progressive(Stage.of(WORKS_RUNNING), Stage.when(SOUL_OVERLOAD, WORKS_BURST)).at(worksX, worksY);

		List<Pos> feeds = works.anchors('a');
		for (int i = 0; i < feeds.size(); i++) {
			float loop = 2.4F + i * 0.5F;
			var feed = s.sprite(Blocks.SOULSAND)
				.at(feeds.get(i))
				.scale(0.5F)
				.lit(false)
				.when(SOUL_FILTER)
				.timeline(Timeline.loop(loop)
					.between(0.0F, 1.5F, (t, progress) -> {
						t.dy = -0.3F + progress * 0.9F;
						t.scale = 1.0F - progress * 0.6F;
					})
					.hide(1.5F, loop));
			if (i > 0) {
				feed.unless(SOUL_OVERLOAD);
			}
		}

		for (Pos slab : works.anchors('c')) {
			s.sprite(CEMENT_WET, CEMENT_DRYING)
				.at(slab)
				.lit(false)
				.with(Behaviors.flipbook(0.25F))
				.tooltip("btx.achievements.scene.cement")
				.highlights(CEMENT);
		}

		s.entity(MobZombiePig::new)
			.at(works.anchor('p'))
			.offset(0.0, 0.5)
			.rotate(0.0F, 90.0F, 0.0F)
			.with(Behaviors.walk(6.0F, 0.8F));

		s.entity(MobGhast::new)
			.at(caveX + 6, caveY + 3)
			.scale(0.5F)
			.rotate(0.0F, 90.0F, 0.0F)
			.with(Behaviors.bob(0.35F, 4.5F), Behaviors.walk(20.0F, 0.5F));
	}

	private static TerrainOp chute(int x, int fromY, int toY) {
		return TerrainOp.of(Phase.CAVES, (canvas, random) -> {
			for (int y = fromY; y <= toY; y++) {
				canvas.front(x, y, null);
			}
		});
	}
}