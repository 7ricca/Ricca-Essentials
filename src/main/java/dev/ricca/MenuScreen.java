package dev.ricca;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    // Name, Panel, Kachel, Rand, Zacken
    private static final Object[][] THEMES = {
        {"Frost", 0xD0182848, 0xE0202050, 0xFF8FD0FF, 0xFFDDF2FF},
        {"Nether", 0xD02A0808, 0xE0451010, 0xFFFF6A2A, 0xFFFFB347},
        {"End", 0xD0140A24, 0xE0281445, 0xFFC77DFF, 0xFFE8C8FF},
        {"Gold", 0xD0221A05, 0xE03A2C08, 0xFFFFD23F, 0xFFFFF0A8},
        {"Neon", 0xD0050505, 0xE0101018, 0xFF39FF88, 0xFFFF3DCB},
        {"Sakura", 0xD02B1020, 0xE0451A32, 0xFFFF9EC4, 0xFFFFE0EC}
    };
    private static final String[][] TILES = {
        {"Drop Protection", "Items schützen"}, {"Kill Effects", "Effekt beim Kill"},
        {"Dropped Item Scale", "Größe am Boden"}, {"Totem Pop Size", "Animation"}
    };
    private static final Item[] ICONS = {Items.SHIELD, Items.NETHERITE_SWORD, Items.ELYTRA, Items.TOTEM_OF_UNDYING};

    public MenuScreen() { super(Text.literal("Ricca Essentials")); }

    static int color(int i) {
        return (Integer) THEMES[Math.floorMod(Config.INSTANCE.theme, THEMES.length)][i];
    }

    private static String themeName() {
        return (String) THEMES[Math.floorMod(Config.INSTANCE.theme, THEMES.length)][0];
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Theme: " + themeName()), b -> {
            Config.INSTANCE.theme = (Math.floorMod(Config.INSTANCE.theme, THEMES.length) + 1) % THEMES.length;
            Config.INSTANCE.save();
            clearAndInit();
        }).dimensions(width / 2 - 60, height / 2 - 70, 120, 20).build());
    }

    private int tileX(int i) { return width / 2 - 145 + (i % 2) * 150; }
    private int tileY(int i) { return height / 2 - 42 + (i / 2) * 68; }

    static void box(DrawContext c, int x, int y, int w, int h, int fill) {
        c.fill(x, y, x + w, y + h, fill);
        int edge = color(3);
        c.fill(x, y, x + w, y + 2, edge);
        c.fill(x, y + h - 2, x + w, y + h, edge);
        c.fill(x, y, x + 2, y + h, edge);
        c.fill(x + w - 2, y, x + w, y + h, edge);
        for (int i = 4; i < w - 8; i += 9) { // Eiszapfen
            int len = 3 + (i * 7) % 6;
            c.fill(x + i, y + 2, x + i + 5, y + 2 + len / 2, color(4));
            c.fill(x + i + 2, y + 2 + len / 2, x + i + 3, y + 2 + len, color(4));
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        box(c, width / 2 - 155, height / 2 - 105, 310, 205, color(1));
        c.drawCenteredTextWithShadow(textRenderer, "Ricca Essentials", width / 2, height / 2 - 88, color(3));
        for (int i = 0; i < 4; i++) {
            int x = tileX(i), y = tileY(i);
            boolean hover = mouseX >= x && mouseX < x + 140 && mouseY >= y && mouseY < y + 62;
            box(c, x, y, 140, 62, hover ? (color(3) & 0x00FFFFFF) | 0x60000000 : color(2));
            c.drawItem(new ItemStack(ICONS[i]), x + 62, y + 13);
            c.drawCenteredTextWithShadow(textRenderer, TILES[i][0], x + 70, y + 35, 0xFFFFFFFF);
            c.drawCenteredTextWithShadow(textRenderer, TILES[i][1], x + 70, y + 47, 0xFFBBBBBB);
        }
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (int i = 0; i < 4; i++) {
            if (click.x() >= tileX(i) && click.x() < tileX(i) + 140 && click.y() >= tileY(i) && click.y() < tileY(i) + 62) {
                client.setScreen(new SubScreen(i));
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() { return false; }
}
