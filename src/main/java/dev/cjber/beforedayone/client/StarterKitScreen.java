package dev.cjber.beforedayone.client;

import dev.cjber.beforedayone.Ids;
import dev.cjber.beforedayone.Preparation;
import dev.cjber.beforedayone.StarterKit;
import dev.cjber.beforedayone.StarterKitItems;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

final class StarterKitScreen extends PanelScreen {
  private static final ResourceLocation HOTBAR_TEXTURE =
      //? if >=1.21 {
      Ids.of("minecraft", "textures/gui/sprites/hud/hotbar.png");
      //?} else {
      /*Ids.of("minecraft", "textures/gui/widgets.png");
      *///?}
  private static final int SLOT_SIZE = 20;
  private static final int HOTBAR_WIDTH = 182;
  private static final int HOTBAR_HEIGHT = 22;

  private final IntegratedServer server;
  private final Map<StarterKit, Button> kitButtons = new EnumMap<>(StarterKit.class);
  private StarterKit selected;
  private List<ItemStack> preview;

  StarterKitScreen(Screen parent, IntegratedServer server) {
    super(Component.translatable("beforedayone.kit"), parent);
    this.server = server;
    this.selected = Preparation.of(server).kit();
    this.preview = StarterKitItems.stacks(selected);
  }

  @Override
  protected void addRows() {
    for (StarterKit kit : StarterKit.values()) {
      kitButtons.put(kit, button(Component.translatable(kit.translationKey()), () -> select(kit)));
    }
    buttonRow(12, kitButtons.get(StarterKit.NONE), kitButtons.get(StarterKit.TRAVELLER));
    buttonRow(4, kitButtons.get(StarterKit.BUILDER), kitButtons.get(StarterKit.FARMER));
    row(12, HOTBAR_HEIGHT, y -> {}, (canvas, y) -> drawKit(canvas, y));
    int tallestDescription =
        Stream.of(StarterKit.values())
            .mapToInt(
                kit -> textHeight(Component.translatable(kit.descriptionKey()), contentWidth()))
            .max()
            .orElseThrow();
    textRow(
        8,
        tallestDescription,
        () -> Component.translatable(selected.descriptionKey()),
        TEXT_COLOUR);
    doneRow();
  }

  private void select(StarterKit kit) {
    selected = kit;
    preview = StarterKitItems.stacks(selected);
    server.execute(() -> Preparation.of(server).setKit(kit));
  }

  private void drawKit(UiCanvas canvas, int y) {
    int left = (width - HOTBAR_WIDTH) / 2;
    //? if >=1.21 {
    canvas.texture(
        HOTBAR_TEXTURE, left, y, 0, 0, HOTBAR_WIDTH, HOTBAR_HEIGHT, HOTBAR_WIDTH, HOTBAR_HEIGHT);
    //?} else {
    /*canvas.texture(HOTBAR_TEXTURE, left, y, 0, 0, HOTBAR_WIDTH, HOTBAR_HEIGHT, 256, 256);
    *///?}
    int mouseX = canvas.mouseX();
    int mouseY = canvas.mouseY();
    for (int i = 0; i < preview.size(); i++) {
      ItemStack stack = preview.get(i);
      int x = left + 1 + i * SLOT_SIZE;
      canvas.item(stack, x + 2, y + 3);
      canvas.itemDecorations(font, stack, x + 2, y + 3);
      if (mouseX >= x && mouseX < x + SLOT_SIZE && mouseY > y && mouseY <= y + SLOT_SIZE) {
        canvas.itemTooltip(font, stack, mouseX, mouseY);
      }
    }
  }

  @Override
  protected void paintOverlay(UiCanvas canvas) {
    outline(canvas, kitButtons.get(selected));
  }
}
