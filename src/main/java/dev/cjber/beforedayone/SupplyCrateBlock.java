package dev.cjber.beforedayone;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A wooden crate with 27 slots that drops its contents when broken. */
@SuppressWarnings("deprecation") // Overriding these AbstractBlock methods is the intended use.
public final class SupplyCrateBlock extends Block implements EntityBlock {
  //? if >=1.21 && <26.4 {
  public static final MapCodec<SupplyCrateBlock> CODEC = simpleCodec(SupplyCrateBlock::new);

  @Override
  protected MapCodec<? extends Block> codec() {
    return CODEC;
  }
  //?}

  public SupplyCrateBlock(Properties properties) {
    super(properties);
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new SupplyCrateBlockEntity(pos, state);
  }

  //? if >=1.21 {
  @Override
  protected InteractionResult useWithoutItem(
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      BlockHitResult hit) {
    if (!world.isClientSide() && world.getBlockEntity(pos) instanceof MenuProvider crate) {
      player.openMenu(crate);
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
    if (!world.isClientSide() && world.getBlockEntity(pos) instanceof MenuProvider crate) {
      player.openMenu(crate);
    }
    return Compat.sidedSuccess(world.isClientSide());
  }
  *///?}

  //? if >=1.21.11 {
  /*@Override
  protected void affectNeighborsAfterRemoval(
      BlockState state, ServerLevel world, BlockPos pos, boolean moved) {
    if (world.getBlockEntity(pos) instanceof Container contents) {
      net.minecraft.world.Containers.dropContents(world, pos, contents);
      world.updateNeighbourForOutputSignal(pos, this);
    }
    super.affectNeighborsAfterRemoval(state, world, pos, moved);
  }
  *///?} else {
  @Override
  public void onRemove(
      BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
    if (!state.is(newState.getBlock())
        && world.getBlockEntity(pos) instanceof Container contents) {
      net.minecraft.world.Containers.dropContents(world, pos, contents);
      world.updateNeighbourForOutputSignal(pos, this);
    }
    super.onRemove(state, world, pos, newState, moved);
  }
  //?}
}
