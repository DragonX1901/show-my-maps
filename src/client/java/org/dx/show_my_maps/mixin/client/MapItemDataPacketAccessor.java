package org.dx.show_my_maps.mixin.client;

//? if >=1.20.5 {
import java.util.Optional;
//?}
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The colours a map packet carries. Private with no getter before 1.20.5. */
@Mixin(ClientboundMapItemDataPacket.class)
public interface MapItemDataPacketAccessor {
    //? if >=1.20.5 {
    @Accessor("colorPatch")
    Optional<MapItemSavedData.MapPatch> show_my_maps$colorPatch();
    //?} else {
    /*@Accessor("colorPatch")
    MapItemSavedData.MapPatch show_my_maps$colorPatch();
    *///?}
}
