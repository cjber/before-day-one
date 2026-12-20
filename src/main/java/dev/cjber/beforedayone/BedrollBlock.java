package dev.cjber.beforedayone;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A low bedroll that sets the respawn point where it lies. It does not skip the night. */
@SuppressWarnings("deprecation") // Overriding these AbstractBlock methods is the intended use.
public final class BedrollBlock extends HorizontalDirectionalBlock {
  private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 4, 15);

  //? if >=1.21 && <26.4 {
  public static final MapCodec<BedrollBlock> CODEC = simpleCodec(BedrollBlock::new);

  @Override
  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }
  //?}

  public BedrollBlock(Properties properties) {
    super(properties);
    registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
  }

  @Override
  public VoxelShape getShape(
      BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
    return world.getBlockState(pos.below())
        .isFaceSturdy(world, pos.below(), Direction.UP);
  }

  //? if >=1.21.11 {
  /*@Override
  protected BlockState updateShape(
      BlockState state,
      LevelReader world,
      net.minecraft.world.level.ScheduledTickAccess scheduled,
      BlockPos pos,
      Direction direction,
      BlockPos neighborPos,
      BlockState neighborState,
      net.minecraft.util.RandomSource random) {
    return direction == Direction.DOWN && !canSurvive(state, world, pos)
        ? Blocks.AIR.defaultBlockState()
        : state;
  }
  *///?} else {
  @Override
  public BlockState updateShape(
      BlockState state,
      Direction direction,
      BlockState neighborState,
      LevelAccessor world,
      BlockPos pos,
      BlockPos neighborPos) {
    return direction == Direction.DOWN && !canSurvive(state, world, pos)
        ? Blocks.AIR.defaultBlockState()
        : state;
  }
  //?}

  //? if >=1.21 {
  @Override
  protected InteractionResult useWithoutItem(
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      BlockHitResult hit) {
    if (player instanceof ServerPlayer serverPlayer) {
      setRespawn(serverPlayer, pos);
      Compat.sendOverlay(
          serverPlayer, Component.translatable("block.beforedayone.bedroll.set"));
    }
    return Compat.sidedSuccess(world.isClientSide());
  }
  //?} else {
  /*@Override
  public InteractionResult use(
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    if (player instanceof ServerPlayer serverPlayer) {
      setRespawn(serverPlayer, pos);
      Compat.sendOverlay(
          serverPlayer, Component.translatable("block.beforedayone.bedroll.set"));
    }
    return Compat.sidedSuccess(world.isClientSide());
  }
  *///?}

  /** Makes this bedroll the player's respawn point. */
  public static void setRespawn(ServerPlayer player, BlockPos pos) {
    Compat.setRespawn(player, pos);
  }

  //? if >=1.21.11 {
  /*@Override
  protected void affectNeighborsAfterRemoval(
      BlockState state, ServerLevel world, BlockPos pos, boolean moved) {
    for (ServerPlayer player : world.getServer().getPlayerList().getPlayers()) {
      Compat.clearRespawnAt(player, world, pos);
    }
    super.affectNeighborsAfterRemoval(state, world, pos, moved);
  }
  *///?} else {
  @Override
  public void onRemove(
      BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
    if (!state.is(newState.getBlock()) && world instanceof ServerLevel serverWorld) {
      for (ServerPlayer player : serverWorld.getServer().getPlayerList().getPlayers()) {
        Compat.clearRespawnAt(player, serverWorld, pos);
      }
    }
    super.onRemove(state, world, pos, newState, moved);
  }
  //?}
}
