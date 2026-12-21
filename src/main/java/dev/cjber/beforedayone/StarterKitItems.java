package dev.cjber.beforedayone;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class StarterKitItems {
  private StarterKitItems() {}

  public static List<ItemStack> stacks(StarterKit kit) {
    List<ItemStack> stacks = new ArrayList<>();
    for (StarterKit.ItemSpec spec : kit.items()) {
      Item item = Compat.item(spec.itemId());
      if (item == null || item == Items.AIR) {
        throw new IllegalStateException("Unknown starter kit item: " + spec.itemId());
      }
      stacks.add(new ItemStack(item, spec.count()));
    }
    return stacks;
  }

  public static void give(ServerPlayer player, StarterKit kit) {
    for (ItemStack stack : stacks(kit)) {
      if (!player.getInventory().add(stack)) {
        net.minecraft.world.Containers.dropItemStack(
            player.level(), player.getX(), player.getY(), player.getZ(), stack);
      }
    }
  }
}
