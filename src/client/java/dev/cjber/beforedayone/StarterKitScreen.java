package dev.cjber.beforedayone;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;

final class StarterKitScreen extends Screen {
  private final Screen parent;
  private final IntegratedServer server;
  private final Map<StarterKit, ButtonWidget> kitButtons = new EnumMap<>(StarterKit.class);
  private StarterKit selected;
  private List<ItemStack> preview;

  StarterKitScreen(Screen parent, IntegratedServer server) {
    super(Text.translatable("beforedayone.kit"));
    this.parent = parent;
    this.server = server;
    this.selected = Preparation.of(server).kit();
    this.preview = StarterKitItems.stacks(selected);
  }

  @Override
  protected void init() {
    kitButtons.clear();
    preview = StarterKitItems.stacks(selected);
    int center = width / 2;
    int top = height / 2 - 78;
    int buttonWidth = 96;
    int gap = 4;
    int kitCount = StarterKit.values().length;
    int startX = center - (kitCount * buttonWidth + (kitCount - 1) * gap) / 2;
    int index = 0;
    for (StarterKit kit : StarterKit.values()) {
      ButtonWidget button =
          addDrawableChild(
              ButtonWidget.builder(Text.translatable(kit.translationKey()), b -> select(kit))
                  .dimensions(startX + index * (buttonWidth + gap), top, buttonWidth, 20)
                  .build());
      kitButtons.put(kit, button);
      index++;
    }
    addDrawableChild(
        ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
            .dimensions(center - 100, top + 138, 200, 20)
            .build());
  }

  private void select(StarterKit kit) {
    selected = kit;
    preview = StarterKitItems.stacks(selected);
    server.execute(() -> Preparation.of(server).setKit(kit));
  }

  @Override
  public void close() {
    client.setScreen(parent);
  }

  @Override
  public boolean shouldPause() {
    return false;
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    Backdrop.render(context, width, height);
    int center = width / 2;
    int top = height / 2 - 78;
    context.drawCenteredTextWithShadow(textRenderer, title, center, top - 22, 0xffffff);
    context.drawCenteredTextWithShadow(
        textRenderer, Text.translatable(selected.descriptionKey()), center, top + 30, 0xcbded9);
    int boxWidth = 340;
    int boxHeight = 78;
    int boxX = center - boxWidth / 2;
    int boxY = top + 44;
    context.fill(boxX, boxY, boxX + boxWidth, boxY + boxHeight, 0x60000000);
    context.drawBorder(boxX, boxY, boxWidth, boxHeight, 0xff808080);
    if (selected == StarterKit.NONE) {
      context.drawCenteredTextWithShadow(
          textRenderer,
          Text.translatable("beforedayone.kit.none.preview"),
          center,
          boxY + boxHeight / 2 - 4,
          0xaaaaaa);
    } else {
      int slotSize = 22;
      int startX = center - preview.size() * slotSize / 2;
      int iconY = boxY + 12;
      for (int i = 0; i < preview.size(); i++) {
        int x = startX + i * slotSize;
        context.fill(x, iconY - 2, x + 18, iconY + 18, 0x40000000);
        context.drawItem(preview.get(i), x + 1, iconY);
        context.drawItemInSlot(textRenderer, preview.get(i), x + 1, iconY);
      }
      String names =
          preview.stream()
              .map(stack -> stack.getName().getString() + " x" + stack.getCount())
              .collect(Collectors.joining(", "));
      context.drawTextWrapped(
          textRenderer, Text.literal(names), boxX + 12, boxY + 44, boxWidth - 24, 0xffffff);
    }
    super.render(context, mouseX, mouseY, delta);
    ButtonWidget selectedButton = kitButtons.get(selected);
    if (selectedButton != null) {
      context.drawBorder(
          selectedButton.getX() - 1,
          selectedButton.getY() - 1,
          selectedButton.getWidth() + 2,
          selectedButton.getHeight() + 2,
          0xffffffff);
    }
  }
}
