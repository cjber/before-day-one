package dev.cjber.beforedayone;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

/** The blocks and items the starting camp is made of. */
public final class ModBlocks implements ModInitializer {
  public static final Block SUPPLY_CRATE =
      new SupplyCrateBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
  public static final Block BEDROLL =
      new BedrollBlock(
          AbstractBlock.Settings.copy(Blocks.WHITE_CARPET)
              .strength(0.2f)
              .sounds(BlockSoundGroup.WOOL));
  public static final BlockEntityType<SupplyCrateBlockEntity> SUPPLY_CRATE_ENTITY =
      BlockEntityType.Builder.create(SupplyCrateBlockEntity::new, SUPPLY_CRATE).build(null);
  public static final Item SUPPLY_CRATE_ITEM = new BlockItem(SUPPLY_CRATE, new Item.Settings());
  public static final Item BEDROLL_ITEM = new BlockItem(BEDROLL, new Item.Settings());

  @Override
  public void onInitialize() {
    register("supply_crate", SUPPLY_CRATE, SUPPLY_CRATE_ITEM);
    register("bedroll", BEDROLL, BEDROLL_ITEM);
    Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        new Identifier("beforedayone", "supply_crate"),
        SUPPLY_CRATE_ENTITY);
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
        .register(entries -> {
          entries.add(SUPPLY_CRATE_ITEM);
          entries.add(BEDROLL_ITEM);
        });
  }

  private static void register(String name, Block block, Item item) {
    Identifier id = new Identifier("beforedayone", name);
    Registry.register(Registries.BLOCK, id, block);
    Registry.register(Registries.ITEM, id, item);
  }
}
