package org.dx.show_my_maps.client.gui;

//? if >=26 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.dx.show_my_maps.client.MapArtOptimizerQuality;
import org.dx.show_my_maps.client.MapArtOptimizerState;
import org.dx.show_my_maps.client.MapArtSource;
import org.dx.show_my_maps.client.MapDataCache;
import org.dx.show_my_maps.client.ShowMyMapsConfig;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Vanilla widgets only, so no config library. Saves on close. */
public class ShowMyMapsConfigScreen extends Screen {
    private static final int ROW_HEIGHT = 24;
    private static final int WIDGET_WIDTH = 310;

    private final @Nullable Screen parent;

    public ShowMyMapsConfigScreen(@Nullable Screen parent) {
        super(Component.translatable("screen.show_my_maps.config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ShowMyMapsConfig config = ShowMyMapsConfig.get();
        int columnWidth = (WIDGET_WIDTH - 4) / 2;
        int leftColumn = this.width / 2 - WIDGET_WIDTH / 2;
        int rightColumn = leftColumn + columnWidth + 4;
        int top = 36;

        addRenderableWidget(CycleButton.onOffBuilder(config.slotPreview)
            .create(leftColumn, top, columnWidth, 20, Component.translatable("option.show_my_maps.slot_preview"),
                (button, value) -> config.slotPreview = value));
        addRenderableWidget(new IntSlider(rightColumn, top, columnWidth, "option.show_my_maps.slot_preview_size", 8, 16,
            () -> config.slotPreviewSize, value -> config.slotPreviewSize = value));

        addRenderableWidget(CycleButton.onOffBuilder(config.tooltipEnabled)
            .create(leftColumn, top + ROW_HEIGHT, columnWidth, 20, Component.translatable("option.show_my_maps.tooltip"),
                (button, value) -> config.tooltipEnabled = value));
        addRenderableWidget(new IntSlider(rightColumn, top + ROW_HEIGHT, columnWidth, "option.show_my_maps.tooltip_size",
            ShowMyMapsConfig.MIN_SIZE, ShowMyMapsConfig.MAX_SIZE, () -> config.tooltipSize, value -> config.tooltipSize = value));

        addRenderableWidget(CycleButton.onOffBuilder(config.containerTooltip)
            .create(leftColumn, top + ROW_HEIGHT * 2, columnWidth, 20, Component.translatable("option.show_my_maps.container_tooltip"),
                (button, value) -> config.containerTooltip = value));
        addRenderableWidget(CycleButton.onOffBuilder(config.cacheMapData)
            .create(rightColumn, top + ROW_HEIGHT * 2, columnWidth, 20, Component.translatable("option.show_my_maps.cache"),
                (button, value) -> config.cacheMapData = value));

        addRenderableWidget(CycleButton.onOffBuilder(config.serverNotice)
            .create(leftColumn, top + ROW_HEIGHT * 3, columnWidth, 20, Component.translatable("option.show_my_maps.server_notice"),
                (button, value) -> config.serverNotice = value));
        addRenderableWidget(CycleButton.onOffBuilder(config.harvestNotice)
            .create(rightColumn, top + ROW_HEIGHT * 3, columnWidth, 20, Component.translatable("option.show_my_maps.harvest"),
                (button, value) -> config.harvestNotice = value));

        addRenderableWidget(CycleButton.onOffBuilder(config.harvestDebug)
            .create(leftColumn, top + ROW_HEIGHT * 4, columnWidth, 20, Component.translatable("option.show_my_maps.harvest_debug"),
                (button, value) -> config.harvestDebug = value));
        addRenderableWidget(CycleButton.onOffBuilder(config.strictPreviews)
            .create(rightColumn, top + ROW_HEIGHT * 4, columnWidth, 20, Component.translatable("option.show_my_maps.strict"),
                (button, value) -> config.strictPreviews = value));

        addRenderableWidget(CycleButton.onOffBuilder(config.externalArt)
            .create(leftColumn, top + ROW_HEIGHT * 5, columnWidth, 20, Component.translatable("option.show_my_maps.external_art"),
                (button, value) -> config.externalArt = value));

//? if >=26 {
/*        addRenderableWidget(CycleButton.onOffBuilder(config.connectedSlotPreview)
            .create(leftColumn, top + ROW_HEIGHT * 6, columnWidth, 20, Component.translatable("option.show_my_maps.connected_slot_preview"),
                (button, value) -> config.connectedSlotPreview = value));
        addRenderableWidget(CycleButton.onOffBuilder(config.connectedSlotHighlight)
            .create(rightColumn, top + ROW_HEIGHT * 6, columnWidth, 20, Component.translatable("option.show_my_maps.connected_highlight"),
                (button, value) -> config.connectedSlotHighlight = value));

        addRenderableWidget(CycleButton.onOffBuilder(config.mapArtEnabled)
            .create(leftColumn, top + ROW_HEIGHT * 7, columnWidth, 20, Component.translatable("option.show_my_maps.map_art_enabled"),
                (button, value) -> config.mapArtEnabled = value));
        addRenderableWidget(CycleButton.<MapArtOptimizerQuality>builder(
                quality -> Component.translatable("option.show_my_maps.map_art_quality." + quality.name().toLowerCase()),
                MapArtOptimizerState::quality)
            .withValues(MapArtOptimizerQuality.values())
            .create(rightColumn, top + ROW_HEIGHT * 7, columnWidth, 20,
                Component.translatable("option.show_my_maps.map_art_quality"),
                (button, quality) -> config.mapArtQuality = quality));

        addRenderableWidget(CycleButton.onOffBuilder(config.mapArtLimitRenderDistance)
            .create(leftColumn, top + ROW_HEIGHT * 8, columnWidth, 20, Component.translatable("option.show_my_maps.map_art_limit_distance"),
                (button, value) -> config.mapArtLimitRenderDistance = value));
        addRenderableWidget(new IntSlider(rightColumn, top + ROW_HEIGHT * 8, columnWidth, "option.show_my_maps.map_art_max_distance",
            ShowMyMapsConfig.MIN_MAP_ART_DISTANCE, ShowMyMapsConfig.MAX_MAP_ART_DISTANCE, () -> config.mapArtMaxRenderDistance, value -> config.mapArtMaxRenderDistance = value));
        addRenderableWidget(CycleButton.onOffBuilder(config.mapArtHideDecorations)
            .create(leftColumn, top + ROW_HEIGHT * 9, columnWidth, 20, Component.translatable("option.show_my_maps.map_art_hide_decorations"),
                (button, value) -> config.mapArtHideDecorations = value));
*///?}
        // The address belongs to one server, so it can only be set while on one.
        // From the title screen there is nothing to key it by.

        String server = this.minecraft != null && this.minecraft.level != null ? MapDataCache.serverKey() : null;
        EditBox address = new EditBox(this.font, rightColumn, top + ROW_HEIGHT * 5, columnWidth, 20,
            Component.translatable("option.show_my_maps.art_source"));
        address.setMaxLength(512);
        address.setHint(Component.translatable(server == null
            ? "option.show_my_maps.art_source_offline"
            : "option.show_my_maps.art_source_hint"));

        if (server != null) {
            address.setValue(config.artSources.getOrDefault(server, ""));
            address.setResponder(value -> {
                if (value.isBlank()) {
                    config.artSources.remove(server);
                } else {
                    config.artSources.put(server, value.trim());
                }
            });
        } else {
            address.active = false;
        }

        addRenderableWidget(address);

//? if >=26 {
/*        int doneRow = 10;
*///?} else {
        int doneRow = 7;
//?}

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
            .bounds(leftColumn, Math.min(top + ROW_HEIGHT * doneRow + 8, this.height - 28), WIDGET_WIDTH, 20)
            .build());
    }

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 16, -1);
    }
    *///?} elif >=26 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 16, -1);
    }
    *///?} else {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, -1);
    }
    //?}

    @Override
    public void onClose() {
        ShowMyMapsConfig.get().save();

        if (this.minecraft != null && this.minecraft.level != null) {
            // the address may have changed; give a source switched off for lying a fresh start
            MapArtSource.beginSession();
        }

        if (this.minecraft != null) {
            //? if >=26.2 {
            /*this.minecraft.setScreenAndShow(this.parent);
            *///?} else {
            this.minecraft.setScreen(this.parent);
            //?}
        }
    }

    private static class IntSlider extends AbstractSliderButton {
        private final String key;
        private final int min;
        private final int max;
        private final IntConsumer setter;

        IntSlider(int x, int y, int width, String key, int min, int max, IntSupplier getter, IntConsumer setter) {
            super(x, y, width, 20, Component.empty(), (getter.getAsInt() - min) / (double) (max - min));
            this.key = key;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        private int currentValue() {
            return Math.max(this.min, Math.min(this.max, (int) Math.round(this.min + this.value * (this.max - this.min))));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(this.key).append(": ").append(String.valueOf(currentValue())));
        }

        @Override
        protected void applyValue() {
            this.setter.accept(currentValue());
        }
    }
}
