package dev.cjber.beforedayone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;

/** A 27-slot crate that drops its contents when broken. */
public final class SupplyCrateBlockEntity extends BlockEntity
    implements Container, MenuProvider {
  private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);

  public SupplyCrateBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlocks.supplyCrateEntity, pos, state);
  }

  @Override
  public int getContainerSize() {
    return items.size();
  }

  @Override
  public boolean isEmpty() {
    for (ItemStack stack : items) {
      if (!stack.isEmpty()) {
        return false;
      }
    }
    return true;
  }

  @Override
  public ItemStack getItem(int slot) {
    return items.get(slot);
  }

  @Override
  public ItemStack removeItem(int slot, int count) {
    ItemStack result = ContainerHelper.removeItem(items, slot, count);
    if (!result.isEmpty()) {
      setChanged();
    }
    return result;
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    return ContainerHelper.takeItem(items, slot);
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    items.set(slot, stack);
    if (stack.getCount() > getMaxStackSize()) {
      stack.setCount(getMaxStackSize());
    }
    setChanged();
  }

  @Override
  public boolean stillValid(Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    items.clear();
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable("container.beforedayone.supply_crate");
  }

  @Override
  public AbstractContainerMenu createMenu(int syncId, Inventory inventory, Player player) {
    return ChestMenu.threeRows(syncId, inventory, this);
  }

  //? if >=1.21.11 {
  /*@Override
  protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
    super.loadAdditional(input);
    items = NonNullList.withSize(27, ItemStack.EMPTY);
    ContainerHelper.loadAllItems(input, items);
  }

  @Override
  protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
    super.saveAdditional(output);
    ContainerHelper.saveAllItems(output, items);
  }
  *///?} elif >=1.21 {
  @Override
  protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    items = NonNullList.withSize(27, ItemStack.EMPTY);
    ContainerHelper.loadAllItems(tag, items, registries);
  }

  @Override
  protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    ContainerHelper.saveAllItems(tag, items, registries);
  }
  //?} else {
  /*@Override
  public void load(CompoundTag tag) {
    super.load(tag);
    items = NonNullList.withSize(27, ItemStack.EMPTY);
    ContainerHelper.loadAllItems(tag, items);
  }

  @Override
  protected void saveAdditional(CompoundTag tag) {
    super.saveAdditional(tag);
    ContainerHelper.saveAllItems(tag, items);
  }
  *///?}
}
