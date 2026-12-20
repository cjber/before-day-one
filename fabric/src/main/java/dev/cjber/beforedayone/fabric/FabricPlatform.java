package dev.cjber.beforedayone.fabric;

import dev.cjber.beforedayone.Platform;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class FabricPlatform implements Platform {
  private final List<Supplier<Item>> tabItems = new ArrayList<>();

  public FabricPlatform() {
    //? if >=26.4.1 {
    /*net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(
            CreativeModeTabs.FUNCTIONAL_BLOCKS)
        .register(
            output -> {
              for (Supplier<Item> item : tabItems) {
                output.accept(
                    new ItemStack(item.get()),
                    net.minecraft.world.item.CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
              }
            });
    *///?} else {
    net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(
            CreativeModeTabs.FUNCTIONAL_BLOCKS)
        .register(
            entries -> {
              for (Supplier<Item> item : tabItems) {
                entries.accept(item.get());
              }
            });
    //?}
  }

  @Override
  public Path configDir() {
    return FabricLoader.getInstance().getConfigDir();
  }

  @Override
  public void registerBlock(ResourceLocation id, Supplier<Block> block) {
    Registry.register(BuiltInRegistries.BLOCK, id, block.get());
  }

  @Override
  public void registerItem(ResourceLocation id, Supplier<Item> item) {
    Registry.register(BuiltInRegistries.ITEM, id, item.get());
  }

  @Override
  public void registerBlockEntityType(
      ResourceLocation id, Supplier<BlockEntityType<?>> type) {
    Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type.get());
  }

  @Override
  @SuppressWarnings("deprecation")
  public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
      BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
    return net.fabricmc.fabric.api.object.builder.v1.block.entity
        .FabricBlockEntityTypeBuilder.create(factory::apply, blocks).build();
  }

  @Override
  public void addToFunctionalTab(Supplier<Item> item) {
    tabItems.add(item);
  }

  @Override
  public void registerClientHandlers() {}
}
