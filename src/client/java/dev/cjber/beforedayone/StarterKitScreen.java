package dev.cjber.beforedayone;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

final class StarterKitScreen extends PanelScreen {
  private static final Identifier HOTBAR_TEXTURE = new Identifier("textures/gui/widgets.png");
  private static final int SLOT_SIZE = 20;
  private static final int HOTBAR_WIDTH = 182;
  private static final int HOTBAR_HEIGHT = 22;

  private final IntegratedServer server;
  private final Map<StarterKit, ButtonWidget> kitButtons = new EnumMap<>(StarterKit.class);
  private StarterKit selected;
  private List<ItemStack> preview;

  StarterKitScreen(Screen parent, IntegratedServer server) {
    super(Text.translatable("beforedayone.kit"), parent);
    this.server = server;
    this.selected = Preparation.of(server).kit();
    this.preview = StarterKitItems.stacks(selected);
  }

  @Override
  protected void addRows() {
    for (StarterKit kit : StarterKit.values()) {
      kitButtons.put(kit, button(Text.translatable(kit.translationKey()), () -> select(kit)));
    }
    buttonRow(12, kitButtons.get(StarterKit.NONE), kitButtons.get(StarterKit.TRAVELLER));
    buttonRow(4, kitButtons.get(StarterKit.BUILDER), kitButtons.get(StarterKit.FARMER));
    row(
        12,
        HOTBAR_HEIGHT,
        y -> addDrawable((context, mouseX, mouseY, delta) -> drawKit(context, y, mouseX, mouseY)));
    int tallestDescription =
        Stream.of(StarterKit.values())
            .mapToInt(kit -> textHeight(Text.translatable(kit.descriptionKey()), contentWidth()))
            .max()
            .orElseThrow();
    textRow(8, tallestDescription, () -> Text.translatable(selected.descriptionKey()), TEXT_COLOUR);
    doneRow();
  }

  private void select(StarterKit kit) {
    selected = kit;
    preview = StarterKitItems.stacks(selected);
    server.execute(() -> Preparation.of(server).setKit(kit));
  }

  private void drawKit(DrawContext context, int y, int mouseX, int mouseY) {
    int left = (width - HOTBAR_WIDTH) / 2;
    context.drawTexture(HOTBAR_TEXTURE, left, y, 0, 0, HOTBAR_WIDTH, HOTBAR_HEIGHT);
    for (int i = 0; i < preview.size(); i++) {
      ItemStack stack = preview.get(i);
      int x = left + 1 + i * SLOT_SIZE;
      context.drawItem(stack, x + 2, y + 3);
      context.drawItemInSlot(textRenderer, stack, x + 2, y + 3);
      if (mouseX >= x && mouseX < x + SLOT_SIZE && mouseY > y && mouseY <= y + SLOT_SIZE) {
        context.drawItemTooltip(textRenderer, stack, mouseX, mouseY);
      }
    }
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    super.render(context, mouseX, mouseY, delta);
    outline(context, kitButtons.get(selected));
  }
}
