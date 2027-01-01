package io.github.forgestove.create_cyber_goggles.content.wrench;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
public class WrenchMenuUtil {
	public static final List<Property<?>> PROPERTIES_BLACKLIST = List.of(
		BlockStateProperties.EYE,
		BlockStateProperties.VAULT_STATE,
		BlockStateProperties.DISTANCE,
		BlockStateProperties.SNOWY,
		BlockStateProperties.HAS_BOOK,
		BlockStateProperties.HAS_RECORD,
		BlockStateProperties.LEVEL_CAULDRON,
		BlockStateProperties.LEVEL_COMPOSTER,
		BlockStateProperties.LEVEL_FLOWING,
		BlockStateProperties.LEVEL_HONEY,
		BlockStateProperties.LEVEL,
		BlockStateProperties.LAYERS,
		BlockStateProperties.BITES,
		BlockStateProperties.CANDLES,
		BlockStateProperties.EGGS,
		BlockStateProperties.STAGE,
		BlockStateProperties.PICKLES,
		BlockStateProperties.MOISTURE,
		BlockStateProperties.FLOWER_AMOUNT,
		BlockStateProperties.BED_PART,
		BlockStateProperties.AGE_1,
		BlockStateProperties.AGE_2,
		BlockStateProperties.AGE_3,
		BlockStateProperties.AGE_4,
		BlockStateProperties.AGE_5,
		BlockStateProperties.AGE_7,
		BlockStateProperties.AGE_15,
		BlockStateProperties.AGE_25,
		BlockStateProperties.NOTEBLOCK_INSTRUMENT,
		BlockStateProperties.SIGNAL_FIRE,
		BlockStateProperties.SLAB_TYPE,
		BlockStateProperties.BERRIES,
		BlazeBurnerBlock.HEAT_LEVEL
	);
}
