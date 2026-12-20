package dev.cjber.beforedayone;

import java.nio.file.Path;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The small loader surface every cell implements. Shared code never imports loader types. */
public interface Platform {
  static Platform get() {
    if (Holder.INSTANCE == null) {
      throw new IllegalStateException("Before Day One platform has not been installed");
    }
    return Holder.INSTANCE;
  }

  static void set(Platform platform) {
    Holder.INSTANCE = platform;
  }

  final class Holder {
    private static Platform INSTANCE;
  }

  Path configDir();

  void registerBlock(ResourceLocation id, Supplier<Block> block);

  void registerItem(ResourceLocation id, Supplier<Item> item);

  void registerBlockEntityType(ResourceLocation id, Supplier<BlockEntityType<?>> type);

  <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
      BiFunction<BlockPos, BlockState, T> factory, Block... blocks);

  void addToFunctionalTab(Supplier<Item> item);

  void registerClientHandlers();
}
