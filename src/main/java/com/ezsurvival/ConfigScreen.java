package com.ezsurvival;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.text.Text;
import java.util.function.Consumer;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Pengaturan ez Survival"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        box(0, "ESP Ore (nyala)", c.esp, v -> c.esp = v);
        box(1, "Perintah /emerald", c.emeraldCommand, v -> c.emeraldCommand = v);
        box(2, "Trade Piglin", c.piglinTrade, v -> c.piglinTrade = v);
        box(3, "Batu bara", c.coal, v -> c.coal = v);
        box(4, "Besi", c.iron, v -> c.iron = v);
        box(5, "Tembaga", c.copper, v -> c.copper = v);
        box(6, "Emas", c.gold, v -> c.gold = v);
        box(7, "Redstone", c.redstone, v -> c.redstone = v);
        box(8, "Lapis", c.lapis, v -> c.lapis = v);
        box(9, "Diamond", c.diamond, v -> c.diamond = v);
        box(10, "Emerald", c.emerald, v -> c.emerald = v);
        box(11, "Quartz", c.quartz, v -> c.quartz = v);
        box(12, "Ancient Debris", c.debris, v -> c.debris = v);

        addDrawableChild(ButtonWidget.builder(radiusText(), b -> {
            c.radius = c.radius >= 64 ? 16 : c.radius + 16;
            b.setMessage(radiusText());
        }).dimensions(width / 2 - 100, 178, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Selesai"), b -> close())
                .dimensions(width / 2 - 100, 202, 200, 20).build());
    }

    private Text radiusText() {
        return Text.literal("Jarak ESP: " + Config.INSTANCE.radius + " blok");
    }

    private void box(int index, String label, boolean value, Consumer<Boolean> setter) {
        int x = width / 2 + (index % 2 == 0 ? -140 : 20);
        int y = 28 + (index / 2) * 21;
        addDrawableChild(CheckboxWidget.builder(Text.literal(label), textRenderer)
                .pos(x, y).checked(value).callback((box, checked) -> setter.accept(checked)).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
