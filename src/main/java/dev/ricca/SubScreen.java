package dev.ricca;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class SubScreen extends Screen {
    private static final String[] TITLES = {"Drop Protection", "Kill Effects", "Dropped Item Scale", "Totem Pop Size"};
    private final int page;

    public SubScreen(int page) {
        super(Text.literal(TITLES[page]));
        this.page = page;
    }

    private void button(String label, int row, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(width / 2 - 100, height / 2 - 40 + row * 24, 200, 20).build());
    }

    @Override
    protected void init() {
        Config cfg = Config.INSTANCE;
        if (page == 0) {
            button("Schutz: " + (cfg.dropProtection ? "AN" : "AUS"), 0, () -> {
                cfg.dropProtection = !cfg.dropProtection;
                clearAndInit();
            });
            ItemStack hand = client.player.getMainHandStack();
            if (!hand.isEmpty()) {
                String id = Config.id(hand);
                button((cfg.protectedItems.contains(id) ? "Freigeben: " : "Schützen: ") + hand.getName().getString(), 1, () -> {
                    if (!cfg.protectedItems.remove(id)) cfg.protectedItems.add(id);
                    clearAndInit();
                });
            }
            button("Alle freigeben", 2, () -> { cfg.protectedItems.clear(); clearAndInit(); });
        } else if (page == 1) {
            button("Effekt: " + Ricca.EFFECTS[Math.floorMod(cfg.killEffect, Ricca.EFFECTS.length)], 0, () -> {
                cfg.killEffect = (cfg.killEffect + 1) % Ricca.EFFECTS.length;
                clearAndInit();
            });
        } else {
            addDrawableChild(new ScaleSlider(width / 2 - 100, height / 2 - 40, page == 3));
            if (page == 3) button("Testen", 1, () -> {
                close0();
                client.gameRenderer.showFloatingItem(new ItemStack(Items.TOTEM_OF_UNDYING));
            });
        }
        button("Zurück", 4, this::close);
    }

    private void close0() {
        Config.INSTANCE.save();
        client.setScreen(null);
    }

    @Override
    public void close() {
        Config.INSTANCE.save();
        client.setScreen(new MenuScreen());
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        MenuScreen.box(c, width / 2 - 120, height / 2 - 75, 240, 160, MenuScreen.color(1));
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 60, MenuScreen.color(3));
        if (page == 0) c.drawCenteredTextWithShadow(textRenderer,
                "Geschützte Items: " + Config.INSTANCE.protectedItems.size(), width / 2, height / 2 + 38, 0xFFFFFFFF);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }

    // Bereich 25 % bis 300 %
    private static class ScaleSlider extends SliderWidget {
        private final boolean totem;

        ScaleSlider(int x, int y, boolean totem) {
            super(x, y, 200, 20, Text.empty(),
                    ((totem ? Config.INSTANCE.totemScale : Config.INSTANCE.dropScale) - 0.25) / 2.75);
            this.totem = totem;
            updateMessage();
        }

        private float scale() { return (float) (0.25 + value * 2.75); }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Größe: " + Math.round(scale() * 100) + " %"));
        }

        @Override
        protected void applyValue() {
            if (totem) Config.INSTANCE.totemScale = scale();
            else Config.INSTANCE.dropScale = scale();
        }
    }
}
