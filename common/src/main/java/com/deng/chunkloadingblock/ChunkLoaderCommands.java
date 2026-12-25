package com.deng.chunkloadingblock;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Internal command used by the config screen to apply a radius on the server.
 *
 * <p>Vanilla commands such as /setblock require permission level 2, which
 * survival players usually do not have; this command intentionally has no
 * permission gate because it only edits the radius of an existing loader block
 * (the same action as using the block).</p>
 */
public final class ChunkLoaderCommands {
    private ChunkLoaderCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(ChunkLoaderConstants.COMMAND_NAME)
                .then(Commands.literal("set")
                        .then(Commands.argument("x", IntegerArgumentType.integer())
                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                                .then(Commands.argument("radius",
                                                                IntegerArgumentType.integer(0, ChunkLoaderConstants.MAX_RADIUS))
                                                        .executes(context -> setRadius(
                                                                context.getSource(),
                                                                IntegerArgumentType.getInteger(context, "x"),
                                                                IntegerArgumentType.getInteger(context, "y"),
                                                                IntegerArgumentType.getInteger(context, "z"),
                                                                IntegerArgumentType.getInteger(context, "radius")))))))));
    }

    private static int setRadius(CommandSourceStack source, int x, int y, int z, int radius) {
        ServerLevel level = source.getLevel();
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (!BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(ChunkLoaderConstants.BLOCK_ID)) {
            source.sendFailure(Component.translatable("command.chunkloadingblock.not_loader"));
            return 0;
        }
        int clamped = ChunkLoaderRules.clampRadius(radius);
        if (!level.isLoaded(pos)) {
            source.sendFailure(Component.translatable("command.chunkloadingblock.unloaded"));
            return 0;
        }
        level.setBlock(pos, state.setValue(ChunkLoaderBlockProperties.RADIUS, clamped), 3);
        // onPlace/onRemove normally update the manager; call record as well so
        // setting the same radius on a stale record still repairs it.
        ChunkLoaderManager.get(level).record(level, pos, clamped);
        return 1;
    }
}
