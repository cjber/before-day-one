package dev.cjber.beforedayone.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Screen access that moved from Minecraft to Gui in 26.4. */
final class ClientCompat {
  private ClientCompat() {}

  static Screen screen(Minecraft minecraft) {
    //? if >=26.4.1 {
    /*return minecraft.gui.screen();
    *///?} else {
    return minecraft.screen;
    //?}
  }

  static void setScreen(Minecraft minecraft, Screen screen) {
    //? if >=26.4.1 {
    /*minecraft.gui.setScreen(screen);
    *///?} else {
    minecraft.setScreen(screen);
    //?}
  }
}
