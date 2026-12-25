package com.deng.chunkloadingblock;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Radius configuration screen opened by right-clicking a Chunk Loading Block.
 * Saving sends a small server command; the server updates the block-state
 * radius and reconciles the forced chunks.
 */
public final class ChunkLoaderConfigScreen extends Screen {
    private final BlockPos pos;
    private EditBox radiusBox;
    private String status = "";
    private int labelY;
    private int hintY;
    private int statusY;

    public ChunkLoaderConfigScreen(BlockPos pos, int currentRadius) {
        super(Component.translatable("screen.chunkloadingblock.title"));
        this.pos = pos;
        this.currentRadius = currentRadius;
    }

    private int currentRadius;

    @Override
    protected void init() {
        super.init();
        int left = this.width / 2 - 120;
        int y = Math.max(40, this.height / 2 - 70);
        this.labelY = y;
        this.radiusBox = new EditBox(this.font, left, y + 14, 240, 20, Component.empty());
        this.radiusBox.setMaxLength(4);
        this.radiusBox.setValue(Integer.toString(this.currentRadius));
        this.addRenderableWidget(this.radiusBox);
        this.hintY = y + 40;
        y += 68;
        this.addRenderableWidget(Button.builder(Component.translatable("screen.chunkloadingblock.save"),
                button -> this.saveAndClose()).bounds(left, y, 115, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.chunkloadingblock.cancel"),
                button -> this.onClose()).bounds(left + 125, y, 115, 20).build());
        this.statusY = y + 28;
    }

    private void saveAndClose() {
        int value;
        try {
            value = Integer.parseInt(this.radiusBox.getValue().trim());
        } catch (NumberFormatException e) {
            this.status = Component.translatable("screen.chunkloadingblock.invalid").getString();
            return;
        }
        if (value < 0 || value > ChunkLoaderConstants.MAX_RADIUS) {
            this.status = Component.translatable("screen.chunkloadingblock.invalid").getString();
            return;
        }
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.connection.sendCommand(
                    ChunkLoaderConstants.COMMAND_NAME + " set "
                            + this.pos.getX() + " " + this.pos.getY() + " " + this.pos.getZ() + " " + value);
        }
        this.onClose();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        int left = this.width / 2 - 120;
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        guiGraphics.drawString(this.font, Component.translatable("screen.chunkloadingblock.radius"),
                left, this.labelY, 0xA0A0A0);
        guiGraphics.drawString(this.font, Component.translatable("screen.chunkloadingblock.hint"),
                left, this.hintY, 0xA0A0A0);
        guiGraphics.drawString(this.font,
                Component.translatable("screen.chunkloadingblock.position",
                        this.pos.getX(), this.pos.getY(), this.pos.getZ()),
                left, this.hintY + 12, 0x808080);
        if (!this.status.isEmpty()) {
            guiGraphics.drawString(this.font, Component.literal(this.status), left, this.statusY, 0xFF5555);
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
