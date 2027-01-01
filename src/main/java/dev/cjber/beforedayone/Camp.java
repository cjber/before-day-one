package dev.cjber.beforedayone;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Builds the camp beside the player: a Supply Crate holding the kit, a Bedroll and a campfire. */
public final class Camp {
  private static final int MAX_STEP = 2;

  private Camp() {}

  /**
   * Builds a camp around {@code origin} and returns the bedroll's position, or empty when the
   * ground around it has no three level spots.
   */
  public static Optional<BlockPos> build(ServerLevel world, BlockPos origin, List<ItemStack> kit) {
    int ground = groundY(world, origin);
    List<BlockPos> spots = new ArrayList<>();
    for (int piece = 0; piece < 3; piece++) {
      Optional<BlockPos> spot = findSpot(world, origin, ground, piece, spots);
      if (spot.isEmpty()) {
        return Optional.empty();
      }
      spots.add(spot.get());
    }
    BlockPos crate = spots.get(0);
    BlockPos bedroll = spots.get(1);
    BlockPos fire = spots.get(2);
    world.setBlock(crate, ModBlocks.supplyCrate.defaultBlockState(), 3);
    if (world.getBlockEntity(crate) instanceof Container contents) {
      for (ItemStack stack : kit) {
        contents.setItem(firstEmpty(contents), stack.copy());
      }
    }
    world.setBlock(
        bedroll,
        ModBlocks.bedroll
            .defaultBlockState()
            .setValue(HorizontalDirectionalBlock.FACING, facing(origin, bedroll)),
        3);
    world.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true), 3);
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

  private static int firstEmpty(Container contents) {
    for (int slot = 0; slot < contents.getContainerSize(); slot++) {
      if (contents.getItem(slot).isEmpty()) {
        return slot;
      }
    }
    throw new IllegalStateException("The crate is full");
  }

  static boolean isOnTree(ServerLevel world, BlockPos origin) {
    BlockState below = world.getBlockState(origin.below());
    return below.is(BlockTags.LEAVES) || below.is(BlockTags.LOGS);
  }

  private static int groundY(ServerLevel world, BlockPos origin) {
    if (!isOnTree(world, origin)) {
      return origin.getY();
    }
    int minY = Compat.minY(world);
    for (int y = origin.getY() - 1; y >= minY; y--) {
      BlockState state = world.getBlockState(new BlockPos(origin.getX(), y, origin.getZ()));
      boolean passable =
          state.is(BlockTags.LEAVES)
              || state.is(BlockTags.LOGS)
              || state.isAir()
              || (state.canBeReplaced() && state.getFluidState().isEmpty());
      if (!passable) {
        return y + 1;
      }
    }
    return origin.getY();
  }

  private static Optional<BlockPos> findSpot(
      ServerLevel world, BlockPos origin, int ground, int piece, List<BlockPos> taken) {
    for (CampLayout.Offset offset : CampLayout.candidates(piece)) {
      int x = origin.getX() + offset.east();
      int z = origin.getZ() + offset.south();
      int top = Compat.topY(world, x, z);
      BlockPos pos = new BlockPos(x, top, z);
      if (Math.abs(top - ground) <= MAX_STEP && !taken.contains(pos) && isLevel(world, pos)) {
        return Optional.of(pos);
      }
    }
    return Optional.empty();
  }

  private static boolean isLevel(ServerLevel world, BlockPos pos) {
    var ground = world.getBlockState(pos.below());
    var here = world.getBlockState(pos);
    return ground.getFluidState().isEmpty()
        && ground.isFaceSturdy(world, pos.below(), Direction.UP)
        && (here.isAir() || here.canBeReplaced())
        && world.getBlockState(pos.above()).isAir();
  }
}
