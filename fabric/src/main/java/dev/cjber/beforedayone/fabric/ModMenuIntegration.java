package dev.cjber.beforedayone.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.cjber.beforedayone.client.BeforeDayOneClient;

public final class ModMenuIntegration implements ModMenuApi {
  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return BeforeDayOneClient::configScreen;
  }
}
