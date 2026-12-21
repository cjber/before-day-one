package dev.cjber.beforedayone;

import net.minecraft.resources.ResourceLocation;

/** Builds resource locations across the constructor and factory generations. */
public final class Ids {
  private Ids() {}

  public static ResourceLocation of(String namespace, String path) {
    //? if >=1.21 {
    return ResourceLocation.fromNamespaceAndPath(namespace, path);
    //?} else {
/*    return new ResourceLocation(namespace, path);
*///?}
  }

  public static ResourceLocation of(String path) {
    return of("beforedayone", path);
  }

  public static ResourceLocation parse(String id) {
    //? if >=1.21 {
    return ResourceLocation.parse(id);
    //?} else {
/*    return new ResourceLocation(id);
*///?}
  }
}
