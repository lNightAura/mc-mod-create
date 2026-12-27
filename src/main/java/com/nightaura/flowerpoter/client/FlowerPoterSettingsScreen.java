package com.nightaura.flowerpoter.client;

import com.nightaura.flowerpoter.config.FlowerPoterConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FlowerPoterSettingsScreen extends Screen {
    private final Screen parent;

    public FlowerPoterSettingsScreen(Screen parent) {
        super(Component.literal("Flower poter Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        addRenderableWidget(Button.builder(placeText(), button -> {
            FlowerPoterConfig.setRailPlaceCooldown((FlowerPoterConfig.railPlaceCooldown() + 1) % 21);
            button.setMessage(placeText());
            FlowerPoterConfig.save();
        }).bounds(center - 145, height / 2 - 28, 290, 22).build());

        addRenderableWidget(Button.builder(refillText(), button -> {
            FlowerPoterConfig.setMiddleClickCooldown((FlowerPoterConfig.middleClickCooldown() + 1) % 21);
            button.setMessage(refillText());
            FlowerPoterConfig.save();
        }).bounds(center - 145, height / 2 + 2, 290, 22).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(center - 100, height / 2 + 42, 200, 20).build());
    }

    private Component placeText() {
        return Component.literal("Auto-place delay: " + FlowerPoterConfig.railPlaceCooldown() + " ticks");
    }

    private Component refillText() {
        return Component.literal("Auto reselect delay: " + FlowerPoterConfig.middleClickCooldown() + " ticks");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 76, 0xE7A6FF);
        graphics.drawCenteredString(font, "0 = instant, 20 = slow", width / 2, height / 2 - 54, 0xCFC6D8);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        FlowerPoterConfig.save();
        if (minecraft != null) minecraft.setScreen(parent);
    }
}
