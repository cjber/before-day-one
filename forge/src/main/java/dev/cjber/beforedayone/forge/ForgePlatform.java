package dev.cjber.beforedayone.forge;

import dev.cjber.beforedayone.BeforeDayOne;
import dev.cjber.beforedayone.Platform;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ForgePlatform implements Platform {
  private final DeferredRegister<Block> blocks;
  private final DeferredRegister<Item> items;
  private final DeferredRegister<BlockEntityType<?>> blockEntities;
  private final List<Supplier<Item>> tabItems = new ArrayList<>();

  public ForgePlatform(IEventBus modBus) {
    blocks = DeferredRegister.create(ForgeRegistries.BLOCKS, BeforeDayOne.MOD_ID);
    items = DeferredRegister.create(ForgeRegistries.ITEMS, BeforeDayOne.MOD_ID);
    blockEntities =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BeforeDayOne.MOD_ID);
    blocks.register(modBus);
    items.register(modBus);
    blockEntities.register(modBus);
    modBus.addListener(this::addCreativeTabItems);
  }

  private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
    if (!event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
      return;
    }
    for (Supplier<Item> item : tabItems) {
      event.accept(new ItemStack(item.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }
  }

  @Override
  public Path configDir() {
    return FMLPaths.CONFIGDIR.get();
  }

  @Override
  public void registerBlock(ResourceLocation id, Supplier<Block> block) {
    blocks.register(id.getPath(), block);
  }

  @Override
  public void registerItem(ResourceLocation id, Supplier<Item> item) {
    items.register(id.getPath(), item);
  }

  @Override
  public void registerBlockEntityType(ResourceLocation id, Supplier<BlockEntityType<?>> type) {
    blockEntities.register(id.getPath(), type);
  }

  @Override
  public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
      BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
    return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
  }

  @Override
  public void addToFunctionalTab(Supplier<Item> item) {
    tabItems.add(item);
  }

  @Override
  public void registerClientHandlers() {}
}
