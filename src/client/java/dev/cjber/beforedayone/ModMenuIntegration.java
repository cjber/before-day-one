package dev.cjber.beforedayone;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.gui.ModsScreen;
import net.minecraft.client.gui.screen.Screen;

public final class ModMenuIntegration implements ModMenuApi {
  static Screen screen(Screen parent) {
    return new ModsScreen(parent);
  }

  public static Screen configScreen(Screen parent) {
    return new ConfigScreen(parent);
  }

  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return ModMenuIntegration::configScreen;
  }
}
