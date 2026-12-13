package org.dx.show_my_maps.client;

import java.util.Map;

// From 26.4 slots draw themselves as widgets, inside the screen's extractContents.
// The screen publishes its joined-map layout for that call and clears it after.
public final class JoinedMapTiles {
    private static Map<Integer, TileLayout.Tile> tiles = Map.of();

    private JoinedMapTiles() {
    }

    public static void publish(Map<Integer, TileLayout.Tile> layout) {
        tiles = layout;
    }

    public static void clear() {
        tiles = Map.of();
    }

    public static TileLayout.Tile get(int slotIndex) {
        return tiles.get(slotIndex);
    }
}
