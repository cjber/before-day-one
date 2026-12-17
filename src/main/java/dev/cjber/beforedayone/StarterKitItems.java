package dev.cjber.beforedayone;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class StarterKitItems {
  private StarterKitItems() {}

  public static List<ItemStack> stacks(StarterKit kit) {
    List<ItemStack> stacks = new ArrayList<>();
    for (StarterKit.ItemSpec spec : kit.items()) {
      Item item = Registries.ITEM.get(new Identifier(spec.itemId()));
      if (item == Items.AIR) {
        throw new IllegalStateException("Unknown starter kit item: " + spec.itemId());
      }
      stacks.add(new ItemStack(item, spec.count()));
    }
    return stacks;
  }

  public static void give(ServerPlayerEntity player, StarterKit kit) {
    for (ItemStack stack : stacks(kit)) {
      if (!player.getInventory().insertStack(stack)) {
        player.dropItem(stack, false);
      }
    }
  }
}
