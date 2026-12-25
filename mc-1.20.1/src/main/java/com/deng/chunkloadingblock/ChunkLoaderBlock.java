package com.deng.chunkloadingblock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Minecraft 1.20.1 block implementation: inherited dirt properties, stone sound,
 * right-click opens the radius screen, and placement/removal maintain the
 * chunk-loading records.
 */
public class ChunkLoaderBlock extends Block {
    public ChunkLoaderBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ChunkLoaderBlockProperties.RADIUS, ChunkLoaderConstants.DEFAULT_RADIUS));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ChunkLoaderBlockProperties.RADIUS);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            ChunkLoaderClient.openConfigScreen(pos, state.getValue(ChunkLoaderBlockProperties.RADIUS));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel serverLevel) {
            int radius = state.getValue(ChunkLoaderBlockProperties.RADIUS);
            if (!oldState.is(this) || oldState.getValue(ChunkLoaderBlockProperties.RADIUS) != radius) {
                ChunkLoaderManager.get(serverLevel).record(serverLevel, pos, radius);
            }
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (level instanceof ServerLevel serverLevel && !newState.is(this)) {
            ChunkLoaderManager.get(serverLevel).remove(serverLevel, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
