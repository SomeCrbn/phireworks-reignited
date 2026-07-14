package net.crbn.phireworksreignited.block;

import com.mojang.serialization.MapCodec;
import net.crbn.phireworksreignited.blockentity.LauncherBlockEntity;
import net.crbn.phireworksreignited.config.LaunchMode;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

public final class LauncherBlock extends BaseEntityBlock {
    public static final MapCodec<LauncherBlock> CODEC = simpleCodec(LauncherBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public LauncherBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LauncherBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof LauncherBlockEntity launcher) {
            serverPlayer.openMenu(launcher, buffer -> buffer.writeBlockPos(pos));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof LauncherBlockEntity launcher) {
            Containers.dropContents(level, pos, launcher);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }

        boolean hasPower = hasPower(level, pos);
        boolean wasPowered = state.getValue(POWERED);
        if (hasPower && !wasPowered) {
            level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_CLIENTS);
            if (level instanceof ServerLevel serverLevel) {
                activate(serverLevel, pos);
            }
        } else if (!hasPower && wasPowered) {
            level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED) || !hasPower(level, pos)) {
            if (state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_CLIENTS);
            }
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof LauncherBlockEntity launcher
                && launcher.configuration().launchMode() == LaunchMode.CONTINUOUS
                && launcher.isLaunchDue(level.getGameTime())) {
            launcher.launch(level, getSignalStrength(level, pos));
            launcher.scheduleNextLaunch(level);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    private void activate(ServerLevel level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof LauncherBlockEntity launcher)) {
            return;
        }

        launcher.launch(level, getSignalStrength(level, pos));
        if (launcher.configuration().launchMode() == LaunchMode.CONTINUOUS) {
            launcher.scheduleNextLaunch(level);
        }
    }

    private static boolean hasPower(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
    }

    public static int getSignalStrength(Level level, BlockPos pos) {
        return Math.max(level.getBestNeighborSignal(pos), level.getBestNeighborSignal(pos.above()));
    }
}
