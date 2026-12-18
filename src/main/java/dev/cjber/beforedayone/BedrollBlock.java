package dev.cjber.beforedayone;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** A low bedroll that sets the respawn point where it lies. It does not skip the night. */
@SuppressWarnings("deprecation") // Overriding these AbstractBlock methods is the intended use.
public final class BedrollBlock extends HorizontalFacingBlock {
  private static final VoxelShape SHAPE = Block.createCuboidShape(1, 0, 1, 15, 4, 15);

  public BedrollBlock(Settings settings) {
    super(settings);
    setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));
  }

  @Override
  protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Override
  public BlockState getPlacementState(ItemPlacementContext context) {
    return getDefaultState().with(FACING, context.getHorizontalPlayerFacing());
  }

  @Override
  public VoxelShape getOutlineShape(
      BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
    return SHAPE;
  }

  @Override
  public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
    return world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos.down(), Direction.UP);
  }

  @Override
  public BlockState getStateForNeighborUpdate(
      BlockState state,
      Direction direction,
      BlockState neighborState,
      WorldAccess world,
      BlockPos pos,
      BlockPos neighborPos) {
    return direction == Direction.DOWN && !canPlaceAt(state, world, pos)
        ? Blocks.AIR.getDefaultState()
        : state;
  }

  @Override
  public ActionResult onUse(
      BlockState state,
      World world,
      BlockPos pos,
      PlayerEntity player,
      Hand hand,
      BlockHitResult hit) {
    if (player instanceof ServerPlayerEntity serverPlayer) {
      setRespawn(serverPlayer, pos);
      serverPlayer.sendMessage(Text.translatable("block.beforedayone.bedroll.set"), true);
    }
    return ActionResult.success(world.isClient);
  }

  /** Makes this bedroll the player's respawn point. */
  public static void setRespawn(ServerPlayerEntity player, BlockPos pos) {
    // A bedroll is not a bed, so only a forced spawn point survives the respawn check.
    player.setSpawnPoint(player.getServerWorld().getRegistryKey(), pos, 0.0f, true, false);
  }

  @Override
  public void onStateReplaced(
      BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
    if (!state.isOf(newState.getBlock()) && world instanceof ServerWorld serverWorld) {
      for (ServerPlayerEntity player : serverWorld.getServer().getPlayerManager().getPlayerList()) {
        if (serverWorld.getRegistryKey().equals(player.getSpawnPointDimension())
            && pos.equals(player.getSpawnPointPosition())) {
          player.setSpawnPoint(serverWorld.getRegistryKey(), null, 0.0f, false, false);
        }
      }
    }
    super.onStateReplaced(state, world, pos, newState, moved);
  }
}
