package ivangeevo.btx.achievement.client.pages;

import ivangeevo.btx.api.achievement.Animation;
import ivangeevo.btx.api.achievement.Blueprint;
import ivangeevo.btx.api.achievement.Cell;
import ivangeevo.btx.api.achievement.Heightmap;
import ivangeevo.btx.api.achievement.Liquids;
import ivangeevo.btx.api.achievement.Orientation;
import ivangeevo.btx.api.achievement.Placed;
import ivangeevo.btx.api.achievement.Pos;
import ivangeevo.btx.api.achievement.SceneBuilder;
import ivangeevo.btx.api.achievement.SceneObject;
import ivangeevo.btx.api.achievement.Stage;
import ivangeevo.btx.api.achievement.StrataPresets;
import ivangeevo.btx.api.achievement.Surface;
import ivangeevo.btx.api.achievement.Tile;
import ivangeevo.btx.api.achievement.Timeline;
import ivangeevo.btx.api.achievement.Transform;
import ivangeevo.btx.api.achievement.Tunnels;
import ivangeevo.btx.block.BTXBlocks;
import ivangeevo.btx.entity.entities.WaterWheelEntity;
import ivangeevo.btx.entity.entities.WindMillEntity;
import ivangeevo.btx.entity.entities.lift.MovingLiftEntity;
import net.minecraft.client.gui.achievements.data.AchievementPage;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Direction;

import java.util.Locale;

import static ivangeevo.btx.achievement.BTXAchievements.*;

public class AchievementPageMechanicalDiorama extends AchievementPageMechanical {
	private static final int GROUND_Y = -18;
	private static final int STREAM_X = 55;
	private static final int CLIFF_X = 70;
	private static final int SHAFT_Y = 14;
	private static final int SHAFT_START = -40;
	private static final int SHAFT_END = 52;
	private static final int STATION_SPACING = 12;
	private static final int LIFT_X = 30;
	private static final float LIFT_SPEED = (float) (MovingLiftEntity.MOVEMENT_SPEED * 20.0);
	private static final float LIFT_WAIT = 3.0F;
	private static final float ROPE_LOOP_TOP = 10.0F / 16.0F;
	private static final float SAW_LOOP = 3.0F;
	private static final float SAW_CUT = 2.2F;
	private static final float DISPENSER_LOOP = 4.0F;
	private static final float DISPENSER_PLACE = 1.0F;
	private static final float DISPENSER_INHALE = 3.0F;
	private static final float BELLOWS_LOOP = 3.0F;
	private static final float TURNTABLE_STEP = 2.0F;
	private static final String ROPE_SEGMENT = "btx:block/anchor/anchor_rope_segment";
	private static final String ROPE_SEGMENT_INNER = "btx:block/anchor/anchor_rope_segment_inner";

	private static final Blueprint MILL_FRAME = Blueprint.of(
			"...P...",
			"..P P..",
			".PP PP.",
			".C   C.",
			".C   C.",
			".C   C.",
			"CCCCCCC")
		.named("mill frame")
		.key('P', Blocks.PLANKS_OAK)
		.key('C', Blocks.COBBLE_STONE)
		.anchor('^', 3, -2);

	private static final Blueprint HEADFRAME = Blueprint.of(
			"PPPPP",
			"P...P",
			"P...P",
			"P   P")
		.named("lift headframe")
		.key('P', Blocks.PLANKS_OAK)
		.anchor('o', 2, 1);

	public AchievementPageMechanicalDiorama() {
		super();
	}

	@Override
	protected AchievementPage vanillaBackground(String key, ItemStack icon) {
		return null;
	}

	@Override
	protected void build(SceneBuilder s) {
		s.sky(0x76B6FF);
		s.strata(StrataPresets.OVERWORLD);

		Heightmap ground = s.surface(Surface.keyframes(GROUND_Y)
			.flat(-64, 40, GROUND_Y)
			.valley(STREAM_X, GROUND_Y + 7, 9)
			.flat(STREAM_X + 11, CLIFF_X - 1, GROUND_Y)
			.cliff(CLIFF_X, -6)
			.roughness(1)
		);
		s.ground(ground).top(Tile.GRASS_SIDE);

		s.tunnels(Tunnels.at(-9).wobble(2).radius(0, 2).every(10).length(5));

		hemp(s, ground);
		mill(s, ground);
		stream(s, ground);
		boolean lift = s.isUnlocked(PULLEY);
		shaft(s, lift);
		if (lift) {
			lift(s, ground);
		}
	}

	private static void hemp(SceneBuilder s, Heightmap ground) {
		String stage = !s.isUnlocked(HEMP_SEEDS) ? "btx:block/hemp/hemp_1" : !s.isUnlocked(HEMP) ? "btx:block/hemp/hemp_4" : "btx:block/hemp/hemp_7";
		s.scatter(Cell.of(stage).seeThrough())
			.on(ground)
			.between(-26, -15)
			.density(s.isUnlocked(HEMP_FIBERS) ? 0.85F : 0.67F)
			.stack(s.isUnlocked(HEMP) ? 2 : 1);
	}

	private static void mill(SceneBuilder s, Heightmap ground) {
		boolean turning = s.isUnlocked(WINDMILL);
		Placed mill = s.progressive(Stage.of(MILL_FRAME), Stage.when(MILLSTONE, millBlueprint(turning)))
			.onSurface(ground, s.randomBetween(2, 13))
			.foundation(Blocks.COBBLE_STONE);

		Pos hub = mill.anchor('^');

		axle(s, hub.x(), hub.y(), Axis.Z, turning);
		s.entity(WindMillEntity::new, windmill -> windmill.alignedToX = false)
			.at(hub)
			.animate((windmill, t) -> windmill.rotation = turning ? t * -2.4F : 0.0F)
			.tooltip("btx.achievements.scene.windmill")
			.highlights(WINDMILL)
			.hoverSize(5.0F, 5.0F);
	}

	private static Blueprint millBlueprint(boolean powered) {
		return Blueprint.of(
				"...P...",
				"..P|P..",
				".PP|PP.",
				".C G C.",
				".C | C.",
				".C M C.",
				"CCCCCCC")
			.back(
				".......",
				".......",
				".......",
				"..PPP..",
				"..PPP..",
				"..PPP..",
				".......")
			.named("mill")
			.key('P', Blocks.PLANKS_OAK)
			.key('C', Blocks.COBBLE_STONE)
			.key('M', "btx:block/millstone/millstone_side")
			.key('|', Cell.air().model(BTXBlocks.AXLE).configure(o -> o.variants(axleModel(Axis.Y, powered))))
			.key('G', Cell.air().model(BTXBlocks.GEARBOX))
			.anchor('^', 3, -2);
	}

	private static void stream(SceneBuilder s, Heightmap ground) {
		int gearX = STREAM_X - 11;
		int hubY = ground.at(gearX) - 1;
		boolean flowing = s.isUnlocked(WATERWHEEL);

		s.lake(ground, STREAM_X - 9, STREAM_X + 9, hubY + 2, Liquids.WATER);
		s.waterfall(CLIFF_X - 1, ground.at(CLIFF_X), Liquids.WATER);
		for (int x = STREAM_X + 8; x <= CLIFF_X + 8; x++) {
			s.put(Liquids.WATER, x, ground.at(x));
		}

		axle(s, STREAM_X, hubY, Axis.Z, flowing);
		s.entity(WaterWheelEntity::new, wheel -> wheel.alignedToX = false)
			.at(STREAM_X, hubY)
			.animate((wheel, t) -> wheel.rotation = flowing ? t * 6.0F : 0.0F)
			.tooltip("btx.achievements.scene.water_wheel")
			.highlights(WATERWHEEL)
			.hoverSize(5.0F, 5.0F);

		for (int x = gearX + 1; x < STREAM_X; x++) {
			axle(s, x, hubY, Axis.X, flowing);
		}
		s.block(BTXBlocks.GEARBOX).at(gearX, hubY)
			.tooltip("btx.achievements.scene.gearbox")
			.highlights(GEARBOX);
	}

	private static void shaft(SceneBuilder s, boolean lift) {
		boolean powered = s.isUnlocked(AXLE_NETWORK);

		s.fill(Cell.air().back(Blocks.PLANKS_OAK), SHAFT_START - 2, SHAFT_Y - 2, SHAFT_END + 2, SHAFT_Y + 1);

		for (int x = SHAFT_START; x <= SHAFT_END; x++) {
			int station = x - SHAFT_START;
			if (station % STATION_SPACING != 0) {
				if (!lift || Math.abs(x - LIFT_X) > 1) {
					axle(s, x, SHAFT_Y, Axis.X, powered);
				}
				continue;
			}

			s.block(BTXBlocks.GEARBOX).at(x, SHAFT_Y);

			switch ((station / STATION_SPACING) % 5) {
				case 0 -> millstone(s, x);
				case 1 -> saw(s, x, powered);
				case 2 -> bellows(s, x, powered);
				case 3 -> turntable(s, x, powered);
				default -> dispenser(s, x, powered);
			}
		}
	}

	private static void millstone(SceneBuilder s, int x) {
		s.block(BTXBlocks.MILLSTONE).at(x, SHAFT_Y + 1)
			.tooltip("btx.achievements.scene.millstone")
			.highlights(MILLSTONE);
	}

	private static void saw(SceneBuilder s, int x, boolean powered) {
		s.block(BTXBlocks.SAW).at(x, SHAFT_Y + 1)
			.variants(powered ? "btx:block/saw/saw_on" : "btx:block/saw/saw_off")
			.orient(Orientation.raw(0.0F, 0.0F, 90.0F))
			.tooltip("btx.achievements.scene.saw")
			.highlights(SAW);

		if (!powered) {
			return;
		}

		Pos log = new Pos(x - 1, SHAFT_Y + 1);
		s.block(Blocks.LOG_OAK).at(log)
			.timeline(Timeline.loop(SAW_LOOP).hide(0.0F, 0.6F).hide(SAW_CUT, SAW_LOOP));
		s.breakParticles(Blocks.LOG_OAK, log, SAW_LOOP, SAW_CUT);
	}

	private static void bellows(SceneBuilder s, int x, boolean powered) {
		s.block(BTXBlocks.BELLOWS).at(x, SHAFT_Y + 1)
			.variants("btx:block/bellows/bellows_off", "btx:block/bellows/bellows_on")
			.with((t, seconds) -> t.frame = powered && seconds % BELLOWS_LOOP < BELLOWS_LOOP / 2.0F ? 1 : 0)
			.tooltip("btx.achievements.scene.bellows")
			.highlights(BELLOWS);
	}

	private static void turntable(SceneBuilder s, int x, boolean powered) {
		s.block(BTXBlocks.TURNTABLE).at(x, SHAFT_Y - 1)
			.tooltip("btx.achievements.scene.turntable")
			.highlights(TURNTABLE);
		s.block(Blocks.PUMPKIN).at(x, SHAFT_Y - 2)
			.with((t, seconds) -> t.yaw += powered ? 90.0F * (int) (seconds / TURNTABLE_STEP) : 0.0F);
	}

	private static void dispenser(SceneBuilder s, int x, boolean powered) {
		s.block(BTXBlocks.BLOCK_DISPENSER).at(x, SHAFT_Y + 1)
			.facing(Direction.EAST)
			.tooltip("btx.achievements.scene.block_dispenser")
			.highlights(BLOCK_DISPENSER);

		if (!powered) {
			return;
		}

		Pos placed = new Pos(x + 1, SHAFT_Y + 1);
		s.block(Blocks.COBBLE_STONE).at(placed)
			.timeline(Timeline.loop(DISPENSER_LOOP).hide(0.0F, DISPENSER_PLACE).hide(DISPENSER_INHALE, DISPENSER_LOOP));
		s.breakParticles(Blocks.COBBLE_STONE, placed, DISPENSER_LOOP, DISPENSER_INHALE);
	}

	private static void lift(SceneBuilder s, Heightmap ground) {
		Placed frame = s.blueprint(HEADFRAME).onSurface(ground, LIFT_X - 2).foundation(Blocks.PLANKS_OAK);
		int top = frame.floorY();
		int distance = SHAFT_Y + 1 - top;
		boolean moving = s.isUnlocked(LIFT);
		Animation<Transform> ride = (t, seconds) -> t.dy += moving ? liftOffset(seconds, distance) : 0.0F;

		s.fill(Cell.air().back(Blocks.COBBLE_STONE), LIFT_X - 1, top, LIFT_X + 1, SHAFT_Y - 3);

		Pos pulley = frame.anchor('o');
		s.block(BTXBlocks.PULLEY).at(pulley)
			.tooltip("btx.achievements.scene.pulley")
			.highlights(PULLEY);

		for (int x = LIFT_X - 1; x <= LIFT_X + 1; x++) {
			SceneObject<Transform> platform = s.block(BTXBlocks.PLATFORM).at(x, top).with(ride);
			if (x == LIFT_X) {
				platform.tooltip("btx.achievements.scene.lift").highlights(LIFT);
			}
		}

		s.block(BTXBlocks.ANCHOR).at(LIFT_X, top - 1).data(1).with(ride)
			.tooltip("btx.achievements.scene.anchor")
			.highlights(ANCHOR);
		s.block(BTXBlocks.ANCHOR).at(LIFT_X, top - 1).offset(0.0, -ROPE_LOOP_TOP).variants(ROPE_SEGMENT_INNER).with(ride);
		s.block(BTXBlocks.ANCHOR).at(LIFT_X, top - 2).variants(ROPE_SEGMENT).with(ride);

		for (int y = pulley.y() + 1; y < top - 2 + distance; y++) {
			int row = y;
			s.block(BTXBlocks.ANCHOR).at(LIFT_X, y).variants(ROPE_SEGMENT)
				.with((t, seconds) -> t.visible &= row < top - 2 + (moving ? liftOffset(seconds, distance) : 0.0F));
		}
	}

	private static SceneObject<Transform> axle(SceneBuilder s, int x, int y, Axis axis, boolean powered) {
		return s.block(BTXBlocks.AXLE).at(x, y).variants(axleModel(axis, powered));
	}

	private static String axleModel(Axis axis, boolean powered) {
		return "btx:block/axle/axle_" + axis.name().toLowerCase(Locale.ROOT) + (powered ? "_on" : "_off");
	}

	private static float liftOffset(float seconds, int distance) {
		float travel = distance / LIFT_SPEED;
		float local = seconds % (2.0F * (LIFT_WAIT + travel));
		if (local < LIFT_WAIT) {
			return 0.0F;
		}
		local -= LIFT_WAIT;
		if (local < travel) {
			return local * LIFT_SPEED;
		}
		local -= travel;
		if (local < LIFT_WAIT) {
			return distance;
		}
		local -= LIFT_WAIT;
		return Math.max(0.0F, distance - local * LIFT_SPEED);
	}
}
