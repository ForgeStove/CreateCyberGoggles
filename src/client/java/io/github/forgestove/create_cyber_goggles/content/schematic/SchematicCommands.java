package io.github.forgestove.create_cyber_goggles.content.schematic;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicRenderSettings.Builder;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicRenderSettings.Orientation;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.world.phys.Vec2;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.util.concurrent.CompletableFuture;
public class SchematicCommands {
	public static void register(RegisterClientCommandsEvent event) {
		event.getDispatcher()
			.register(Commands.literal("ccg")
				.then(Commands.literal("schematic")
					.then(Commands.literal("export")
						.then(Commands.argument("fileName", StringArgumentType.string())
							.suggests((ctx, builder) -> suggestSchematics(builder))
							.executes(ctx -> dispatch(ctx, SchematicRenderSettings.builder()))
							.then(Commands.argument(
									"width",
									IntegerArgumentType.integer(SchematicRenderSettings.MIN_WIDTH, SchematicRenderSettings.MAX_WIDTH)
								)
								.executes(ctx -> dispatch(
									ctx,
									SchematicRenderSettings.builder().imageWidth(IntegerArgumentType.getInteger(ctx, "width"))
								))
								.then(Commands.argument("rotation", RotationArgument.rotation())
									.executes(ctx -> dispatch(ctx, withWidth(ctx).orientation(getOrientation(ctx))))
									.then(Commands.argument(
											"antialiasingFactor",
											IntegerArgumentType.integer(1, SchematicRenderSettings.MAX_ANTIALIASING)
										)
										.executes(ctx -> dispatch(
											ctx,
											withWidth(ctx).orientation(getOrientation(ctx))
												.antialiasingFactor(IntegerArgumentType.getInteger(ctx, "antialiasingFactor"))
										)))))))));
	}
	private static CompletableFuture<Suggestions> suggestSchematics(SuggestionsBuilder builder) {
		SchematicImageUtil.getAllSchematicNames().forEach(builder::suggest);
		return builder.buildFuture();
	}
	private static int dispatch(CommandContext<CommandSourceStack> ctx, Builder settingsBuilder) {
		String fileName = StringArgumentType.getString(ctx, "fileName");
		new SchematicImageHandler(fileName, ctx.getSource(), settingsBuilder).export();
		return Command.SINGLE_SUCCESS;
	}
	private static Builder withWidth(CommandContext<CommandSourceStack> ctx) {
		return SchematicRenderSettings.builder().imageWidth(IntegerArgumentType.getInteger(ctx, "width"));
	}
	private static Orientation getOrientation(CommandContext<CommandSourceStack> ctx) {
		Vec2 rotation = RotationArgument.getRotation(ctx, "rotation").getRotation(ctx.getSource());
		return new Orientation(rotation.y, rotation.x);
	}
}
