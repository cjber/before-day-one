package dev.cjber.beforedayone;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The blocks and items the starting camp is made of. */
public final class ModBlocks {
  public static Block supplyCrate;
  public static Block bedroll;
  public static BlockEntityType<SupplyCrateBlockEntity> supplyCrateEntity;
  public static Item supplyCrateItem;
  public static Item bedrollItem;

  private ModBlocks() {}

  public static void register(Platform platform) {
    ResourceLocation crateId = Ids.of("supply_crate");
    ResourceLocation bedrollId = Ids.of("bedroll");
    platform.registerBlock(
        crateId,
        () ->
            supplyCrate =
                new SupplyCrateBlock(
                    Compat.blockProperties(
                        Compat.copyProperties(Blocks.BARREL), crateId)));
    platform.registerBlock(
        bedrollId,
        () ->
            bedroll =
                new BedrollBlock(
                    Compat.blockProperties(
                        Compat.woolSound(
                            //? if >=26.4.1 {
                            /*Compat.copyProperties(
                                    Blocks.CARPET.pick(net.minecraft.world.item.DyeColor.WHITE))
                                .strength(0.2f)),
                            *///?} else {
                            Compat.copyProperties(Blocks.WHITE_CARPET).strength(0.2f)),
                            //?}
                        bedrollId)));
    platform.registerBlockEntityType(
        crateId,
        () ->
            supplyCrateEntity =
                platform.createBlockEntityType(SupplyCrateBlockEntity::new, supplyCrate));
    platform.registerItem(
        crateId,
        () ->
            supplyCrateItem =
                new BlockItem(supplyCrate, Compat.itemProperties(new Item.Properties(), crateId)));
    platform.registerItem(
        bedrollId,
        () ->
            bedrollItem =
                new BlockItem(bedroll, Compat.itemProperties(new Item.Properties(), bedrollId)));
    platform.addToFunctionalTab(() -> supplyCrateItem);
    platform.addToFunctionalTab(() -> bedrollItem);
  }
}
