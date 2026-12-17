package dev.cjber.beforedayone;

import java.util.List;
import java.util.regex.Pattern;

public enum StarterKit {
  NONE("none"),
  TRAVELLER(
      "traveller",
      new ItemSpec("minecraft:bread", 4),
      new ItemSpec("minecraft:torch", 8),
      new ItemSpec("minecraft:oak_planks", 16),
      new ItemSpec("minecraft:compass", 1)),
  BUILDER(
      "builder",
      new ItemSpec("minecraft:oak_planks", 32),
      new ItemSpec("minecraft:cobblestone", 32),
      new ItemSpec("minecraft:stone_pickaxe", 1),
      new ItemSpec("minecraft:stone_axe", 1),
      new ItemSpec("minecraft:crafting_table", 1),
      new ItemSpec("minecraft:torch", 8)),
  FARMER(
      "farmer",
      new ItemSpec("minecraft:wheat_seeds", 12),
      new ItemSpec("minecraft:bone_meal", 8),
      new ItemSpec("minecraft:wooden_hoe", 1),
      new ItemSpec("minecraft:bread", 2),
      new ItemSpec("minecraft:water_bucket", 1));

  private final String id;
  private final List<ItemSpec> items;

  StarterKit(String id, ItemSpec... items) {
    this.id = id;
    this.items = List.of(items);
  }

  public String id() {
    return id;
  }

  public List<ItemSpec> items() {
    return items;
  }

  public String translationKey() {
    return "beforedayone.kit." + id;
  }

  public String descriptionKey() {
    return translationKey() + ".desc";
  }

  public StarterKit next() {
    StarterKit[] values = values();
    return values[(ordinal() + 1) % values.length];
  }

  public static StarterKit fromStored(String value) {
    for (StarterKit kit : values()) {
      if (kit.id.equals(value)) {
        return kit;
      }
    }
    return NONE;
  }

  public record ItemSpec(String itemId, int count) {
    private static final Pattern ITEM_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    public ItemSpec {
      if (itemId == null || !ITEM_ID.matcher(itemId).matches()) {
        throw new IllegalArgumentException("Invalid item id: " + itemId);
      }
      if (count <= 0 || count > 64) {
        throw new IllegalArgumentException("Item count out of range: " + count);
      }
    }
  }
}
