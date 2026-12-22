package org.dx.show_my_maps.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.dx.show_my_maps.client.MapDataCache;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Saves the colours a map packet brings, and keeps one that brings none from blanking a cached map. */
@Mixin(ClientPacketListener.class)
public class MapDataReceivedMixin {
    @Inject(method = "handleMapItemData", at = @At("HEAD"))
    private void show_my_maps$startFromCache(ClientboundMapItemDataPacket packet, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();

        // HEAD also runs on the network thread, before vanilla hands the packet over
        if (!minecraft.isSameThread() || minecraft.level == null
            || show_my_maps$coversMap(show_my_maps$patch(packet))) {
            return;
        }

        //? if >=1.20.5 {
        MapDataCache.prepareForUpdate(minecraft.level, packet.mapId(), packet.scale());
        //?} else {
        /*MapDataCache.prepareForUpdate(minecraft.level, new MapId(packet.getMapId()), packet.getScale());
        *///?}
    }

    @Inject(method = "handleMapItemData", at = @At("TAIL"))
    private void show_my_maps$cacheMap(ClientboundMapItemDataPacket packet, CallbackInfo ci) {
        if (show_my_maps$patch(packet) == null) {
            // markers only
            return;
        }

        //? if >=1.20.5 {
        MapDataCache.markDirty(packet.mapId());
        //?} else {
        /*MapDataCache.markDirty(new MapId(packet.getMapId()));
        *///?}
    }

    @Unique
    private static MapItemSavedData.@Nullable MapPatch show_my_maps$patch(ClientboundMapItemDataPacket packet) {
        //? if >=1.20.5 {
        return ((MapItemDataPacketAccessor) (Object) packet).show_my_maps$colorPatch().orElse(null);
        //?} else {
        /*return ((MapItemDataPacketAccessor) packet).show_my_maps$colorPatch();
        *///?}
    }

    @Unique
    private static boolean show_my_maps$coversMap(MapItemSavedData.@Nullable MapPatch patch) {
        //? if >=1.20.5 {
        return patch != null && patch.width() == 128 && patch.height() == 128;
        //?} else {
        /*return patch != null && patch.width == 128 && patch.height == 128;
        *///?}
    }
}
