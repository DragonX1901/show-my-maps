package org.dx.show_my_maps.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.dx.show_my_maps.client.MapDataAccess;
import org.dx.show_my_maps.client.MapDataCache;
import org.dx.show_my_maps.client.ShowMyMapsConfig;

/** Art already on disk must survive packets that carry no colours, small patches and dimension changes. */
public class CacheGuardTest implements FabricClientGameTest {
    private static final int ORIGINAL = 61337;
    private static final int MARKERS_ONLY = 61338;
    private static final int SMALL_PATCH = 61339;
    private static final int TRAVELLED = 61340;
    private static final int EMPTY = 61341;

    private static final byte COLOUR = 76;
    private static final byte PAINT = 40;

    @Override
    public void runTest(ClientGameTestContext context) {
        TestSetup.mute(context);

        try (TestSingleplayerContext singleplayer = TestSetup.createWorld(context)) {
            singleplayer.getClientWorld().waitForChunksRender();

            context.runOnClient(minecraft -> {
                ShowMyMapsConfig config = ShowMyMapsConfig.get();
                config.cacheMapData = true;
                config.strictPreviews = false;

                // the file as an earlier session left it, for ids this level has never heard of
                packet(minecraft, ORIGINAL, patch(0, 0, 128, COLOUR));
                MapDataCache.flush(minecraft.level);
                copyFile(ORIGINAL, MARKERS_ONLY);
                copyFile(ORIGINAL, SMALL_PATCH);

                packet(minecraft, MARKERS_ONLY, null);
                MapDataCache.flush(minecraft.level);
                check(colourAt(MARKERS_ONLY, 0) == COLOUR, "a packet without colours blanked a cached map");
                check(cachedColour(MARKERS_ONLY) == COLOUR, "a packet without colours overwrote the cache file");

                packet(minecraft, SMALL_PATCH, patch(0, 0, 1, PAINT));
                MapDataCache.flush(minecraft.level);
                check(colourAt(SMALL_PATCH, 0) == PAINT, "the patch was not applied");
                check(colourAt(SMALL_PATCH, 5000) == COLOUR, "a small patch wiped the rest of a cached map");

                // vanilla stamps a received map with whatever dimension the player is standing in
                travel(minecraft, Level.NETHER);
                travel(minecraft, Level.OVERWORLD);
                check(!MapDataCache.isContested(new MapId(TRAVELLED)),
                    "the same map seen from two dimensions was taken for two maps");

                packet(minecraft, EMPTY, null);
                check(MapDataAccess.find(new MapId(EMPTY)) == null, "a map without colours should count as not received");
            });

            System.out.println("SHOW_MY_MAPS_CACHE_GUARD ok");
        }
    }

    private static void travel(net.minecraft.client.Minecraft minecraft, net.minecraft.resources.ResourceKey<Level> dimension) {
        MapItemSavedData data = MapItemSavedData.createForClient((byte) 0, true, dimension);
        Arrays.fill(data.colors, COLOUR);
        MapDataAccess.put(minecraft.level, new MapId(TRAVELLED), data);
        MapDataCache.markDirty(new MapId(TRAVELLED));
        MapDataCache.flush(minecraft.level);
    }

    private static void packet(net.minecraft.client.Minecraft minecraft, int id, MapItemSavedData.MapPatch patch) {
        minecraft.getConnection().handleMapItemData(
            new ClientboundMapItemDataPacket(new MapId(id), (byte) 0, true, List.of(), patch));
    }

    private static MapItemSavedData.MapPatch patch(int x, int y, int size, byte colour) {
        byte[] colours = new byte[size * size];
        Arrays.fill(colours, colour);
        return new MapItemSavedData.MapPatch(x, y, size, size, colours);
    }

    private static byte colourAt(int id, int index) {
        MapItemSavedData data = MapDataAccess.find(new MapId(id));
        return data == null ? 0 : data.colors[index];
    }

    private static byte cachedColour(int id) {
        try {
            byte[] file = Files.readAllBytes(MapDataCache.cacheFile(new MapId(id)));
            return file[file.length - 1];
        } catch (IOException e) {
            throw new AssertionError("could not read the cache file of map " + id, e);
        }
    }

    private static void copyFile(int from, int to) {
        Path target = MapDataCache.cacheFile(new MapId(to));

        try {
            Files.write(target, Files.readAllBytes(MapDataCache.cacheFile(new MapId(from))));
        } catch (IOException e) {
            throw new AssertionError("could not write " + target, e);
        }

        MapDataCache.forget(new MapId(to));
    }

    private static void check(boolean passed, String failure) {
        if (!passed) {
            throw new AssertionError(failure);
        }
    }
}
