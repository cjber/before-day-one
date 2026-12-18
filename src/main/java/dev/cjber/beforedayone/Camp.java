package dev.cjber.beforedayone;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;

/** Builds the camp beside the player: a Supply Crate holding the kit, a Bedroll and a campfire. */
public final class Camp {
  private static final int MAX_STEP = 2;

  private Camp() {}

  /**
   * Builds a camp around {@code origin} and returns the bedroll's position, or empty when the
   * ground around it has no three level spots.
   */
  public static Optional<BlockPos> build(ServerWorld world, BlockPos origin, List<ItemStack> kit) {
    List<BlockPos> spots = new ArrayList<>();
    for (int piece = 0; piece < 3; piece++) {
      Optional<BlockPos> spot = findSpot(world, origin, piece, spots);
      if (spot.isEmpty()) {
        return Optional.empty();
      }
      spots.add(spot.get());
    }
    BlockPos crate = spots.get(0);
    BlockPos bedroll = spots.get(1);
    BlockPos fire = spots.get(2);
    world.setBlockState(crate, ModBlocks.SUPPLY_CRATE.getDefaultState());
    BlockEntity entity = world.getBlockEntity(crate);
    if (entity instanceof Inventory contents) {
      for (ItemStack stack : kit) {
        contents.setStack(firstEmpty(contents), stack.copy());
      }
    }
    world.setBlockState(
        bedroll,
        ModBlocks.BEDROLL
            .getDefaultState()
            .with(HorizontalFacingBlock.FACING, facing(origin, bedroll)));
    world.setBlockState(fire, Blocks.CAMPFIRE.getDefaultState().with(CampfireBlock.LIT, true));
    return Optional.of(bedroll);
  }

  private static Direction facing(BlockPos from, BlockPos towards) {
    // The head of the bedroll points away from where the player stands.
    int east = towards.getX() - from.getX();
    int south = towards.getZ() - from.getZ();
    if (Math.abs(east) > Math.abs(south)) {
      return east > 0 ? Direction.EAST : Direction.WEST;
    }
    return south > 0 ? Direction.SOUTH : Direction.NORTH;
  }

  private static int firstEmpty(Inventory contents) {
    for (int slot = 0; slot < contents.size(); slot++) {
      if (contents.getStack(slot).isEmpty()) {
        return slot;
      }
    }
    throw new IllegalStateException("The crate is full");
  }

  private static Optional<BlockPos> findSpot(
      ServerWorld world, BlockPos origin, int piece, List<BlockPos> taken) {
    for (CampLayout.Offset offset : CampLayout.candidates(piece)) {
      int x = origin.getX() + offset.east();
      int z = origin.getZ() + offset.south();
      int top = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
      BlockPos pos = new BlockPos(x, top, z);
      if (Math.abs(top - origin.getY()) <= MAX_STEP
          && !taken.contains(pos)
          && isLevel(world, pos)) {
        return Optional.of(pos);
      }
    }
    return Optional.empty();
  }

  private static boolean isLevel(ServerWorld world, BlockPos pos) {
    BlockState ground = world.getBlockState(pos.down());
    BlockState here = world.getBlockState(pos);
    return ground.getFluidState().isEmpty()
        && ground.isSideSolidFullSquare(world, pos.down(), Direction.UP)
        && (here.isAir() || here.isReplaceable())
        && world.getBlockState(pos.up()).isAir();
  }
}
