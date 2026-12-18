package dev.cjber.beforedayone;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

public final class SupplyCrateBlockEntity extends LootableContainerBlockEntity {
  private DefaultedList<ItemStack> inventory = DefaultedList.ofSize(27, ItemStack.EMPTY);

  public SupplyCrateBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlocks.SUPPLY_CRATE_ENTITY, pos, state);
  }

  @Override
  public int size() {
    return inventory.size();
  }

  @Override
  protected DefaultedList<ItemStack> getInvStackList() {
    return inventory;
  }

  @Override
  protected void setInvStackList(DefaultedList<ItemStack> list) {
    inventory = list;
  }

  @Override
  protected Text getContainerName() {
    return Text.translatable("container.beforedayone.supply_crate");
  }

  @Override
  protected ScreenHandler createScreenHandler(int syncId, PlayerInventory playerInventory) {
    return GenericContainerScreenHandler.createGeneric9x3(syncId, playerInventory, this);
  }

  @Override
  protected void writeNbt(NbtCompound nbt) {
    super.writeNbt(nbt);
    if (!serializeLootTable(nbt)) {
      Inventories.writeNbt(nbt, inventory);
    }
  }

  @Override
  public void readNbt(NbtCompound nbt) {
    super.readNbt(nbt);
    inventory = DefaultedList.ofSize(size(), ItemStack.EMPTY);
    if (!deserializeLootTable(nbt)) {
      Inventories.readNbt(nbt, inventory);
    }
  }
}
