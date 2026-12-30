package dev.cpvpboost;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class BoostScreen extends Screen {
    private final Screen parent;

    public BoostScreen(Screen parent) {
        super(Text.literal("CPvP Boost"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(label(), button -> {
            CpvpBoost.setLevel(CpvpBoost.level % 6 + 1);
            button.setMessage(label());
        }).dimensions(width / 2 - 100, height / 2 - 20, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(width / 2 - 100, height / 2 + 10, 200, 20).build());
    }

    private static Text label() {
        int level = CpvpBoost.level;
        return Text.literal("Speed: " + (level == 1 ? "Normal" : level + "x (" + level * 5 + "/sec)"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 45, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
