package ivangeevo.btx.api.achievement;

import net.minecraft.core.block.Blocks;

public final class StrataPresets {
	public static final Strata OVERWORLD = Strata.builder()
		.band(-15, Blocks.DIRT)
		.band(-12, Fill.of(Blocks.STONE).with(Blocks.GRAVEL, 25))
		.band(8, Fill.of(Blocks.STONE).with(Blocks.ORE_IRON_STONE, 7).with(Blocks.ORE_COAL_STONE, 5))
		.rest(Fill.of(Blocks.BASALT).with(Blocks.ORE_IRON_BASALT, 6))
		.floor(Blocks.BEDROCK, 17)
		.build();

	public static final Strata CLAY_LOWLANDS = Strata.builder()
		.band(-17, Blocks.DIRT)
		.band(-11, Fill.of(Blocks.BLOCK_CLAY).with(Blocks.DIRT, 20))
		.band(-7, Fill.of(Blocks.SAND).with(Blocks.GRAVEL, 50))
		.band(9, Fill.of(Blocks.LIMESTONE).with(Blocks.ORE_COAL_LIMESTONE, 10))
		.rest(Fill.of(Blocks.GRANITE).with(Blocks.ORE_COAL_GRANITE, 8))
		.floor(Blocks.BEDROCK, 17)
		.build();

	private static final Fill NETHERRACK_MIX = Fill.of(Blocks.COBBLE_NETHERRACK).with(Blocks.ORE_NETHERCOAL_NETHERRACK, 12).with(Blocks.NETHERRACK, 44);

	public static final Strata NETHER = Strata.builder()
		.band(-30, Fill.of(Blocks.COBBLE_NETHERRACK).with(Blocks.GLOWSTONE, 18).with(Blocks.NETHERRACK, 38))
		.band(-16, NETHERRACK_MIX)
		.band(-10, Fill.of(Blocks.COBBLE_NETHERRACK).with(Blocks.SOULSAND, 60).with(Blocks.SOULSCHIST, 12))
		.rest(NETHERRACK_MIX)
		.floor(Blocks.BEDROCK, 17)
		.build();

	private static final Fill BASALT_MIX = Fill.of(Blocks.BASALT).with(Blocks.ORE_IRON_BASALT, 5).with(Blocks.ORE_GOLD_BASALT, 2).with(Blocks.ORE_DIAMOND_BASALT, 1);

	public static final Strata DEEP_BASALT = Strata.builder()
		.band(-33, BASALT_MIX)
		.band(-26, Blocks.SLATE)
		.band(3, BASALT_MIX)
		.rest(Fill.of(Blocks.BASALT).with(Blocks.OBSIDIAN, 30))
		.floor(Blocks.BEDROCK, 17)
		.build();

	public static final Strata MOSSY_CAVERNS = Strata.builder()
		.band(-16, Blocks.DIRT)
		.band(7, Fill.of(Blocks.STONE).with(Blocks.COBBLE_STONE_MOSSY, 10).with(Blocks.ORE_COAL_STONE, 5))
		.rest(Fill.of(Blocks.GRANITE).with(Blocks.ORE_REDSTONE_STONE, 6))
		.floor(Blocks.BEDROCK, 17)
		.build();

	private StrataPresets() {
	}
}