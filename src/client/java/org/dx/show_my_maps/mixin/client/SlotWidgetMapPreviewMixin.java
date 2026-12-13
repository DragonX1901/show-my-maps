package org.dx.show_my_maps.mixin.client;

//? if >=26.4 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.dx.show_my_maps.client.ConnectedMapPreview;
import org.dx.show_my_maps.client.JoinedMapTiles;
import org.dx.show_my_maps.client.MapDataAccess;
import org.dx.show_my_maps.client.ShowMyMapsConfig;
import org.dx.show_my_maps.client.TileLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Draws a slot's piece of a joined map picture laid out by ContainerMapPreviewMixin.
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMapPreviewMixin {
    @Shadow
    public abstract Slot slot();

    @Unique
    private TileLayout.Tile show_my_maps$tile() {
        return JoinedMapTiles.get(this.slot().index);
    }

    @WrapOperation(
        method = "extractWidgetRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"
        )
    )
    private void show_my_maps$drawJoinedTile(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y,
            int seed, Operation<Void> original) {
        TileLayout.Tile tile = this.show_my_maps$tile();
        MapId mapId = tile == null || !stack.is(Items.FILLED_MAP) ? null : stack.get(DataComponents.MAP_ID);
        MapItemSavedData data = mapId == null ? null : MapDataAccess.find(mapId);

        if (data == null) {
            original.call(graphics, stack, x, y, seed);
            return;
        }

        // tiles are in menu coordinates; the widget draws in screen coordinates
        Slot slot = this.slot();
        graphics.pose().pushMatrix();

        try {
            graphics.pose().translate(x - slot.x, y - slot.y);
            ConnectedMapPreview.draw(graphics, mapId, data, tile);
        } finally {
            graphics.pose().popMatrix();
        }
    }

    @Inject(method = "extractSlotHighlight", at = @At("HEAD"), cancellable = true)
    private void show_my_maps$hideHoverBox(GuiGraphicsExtractor graphics, Identifier sprite, CallbackInfo ci) {
        if (!ShowMyMapsConfig.get().connectedSlotHighlight
            && ((AbstractWidget) (Object) this).isHovered()
            && this.show_my_maps$tile() != null) {
            ci.cancel();
        }
    }
}
*///?} else {
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

// listed in the mixin config for every version, so it must exist even where it does nothing
@Mixin(Minecraft.class)
public abstract class SlotWidgetMapPreviewMixin {
}
//?}
