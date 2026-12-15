package dev.cjber.beforedayone;

import com.terraformersmc.modmenu.gui.ModsScreen;
import net.minecraft.client.gui.screen.Screen;

final class ModMenuIntegration {
    private ModMenuIntegration() {}

    static Screen screen(Screen parent) {
        return new ModsScreen(parent);
    }
}
