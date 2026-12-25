package com.shatteredpixel.shatteredpixeldungeon.world.terra;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Validated, immutable view of the authored Terra start-map JSON.
 *
 * This parser intentionally does not create a Level or mutate Dungeon state.
 * Runtime scene/transition integration is a separate step.
 */
public final class TerraMapDefinition {

    public static final class Point {
        public final int x;
        public final int y;

        private Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public static final class Poi {
        public final String id;
        public final Point cell;
        public final boolean discovered;

        private Poi(String id, Point cell, boolean discovered) {
            this.id = id;
            this.cell = cell;
            this.discovered = discovered;
        }
    }

    public final int version;
    public final String name;
    public final int tileSize;
    public final int width;
    public final int height;
    public final Point start;
    public final int initialRevealRadius;
    public final String settlementStage;
    private final List<Poi> pois;

    private TerraMapDefinition(int version, String name, int tileSize, int width, int height,
                               Point start, int initialRevealRadius, String settlementStage,
                               List<Poi> pois) {
        this.version = version;
        this.name = name;
        this.tileSize = tileSize;
        this.width = width;
        this.height = height;
        this.start = start;
        this.initialRevealRadius = initialRevealRadius;
        this.settlementStage = settlementStage;
        this.pois = Collections.unmodifiableList(new ArrayList<>(pois));
    }

    public List<Poi> pois() {
        return pois;
    }

    public Poi poi(String id) {
        if (id == null) return null;
        for (Poi poi : pois) {
            if (poi.id.equals(id)) return poi;
        }
        return null;
    }

    public static TerraMapDefinition parse(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Terra map JSON is empty");
        }

        try {
            JSONObject root = new JSONObject(source);
            int version = root.getInt("version");
            if (version != 1) {
                throw new IllegalArgumentException("Unsupported Terra map version: " + version);
            }

            String name = requiredText(root, "name");
            int tileSize = root.getInt("tile_size");
            if (tileSize <= 0 || tileSize > 128) {
                throw new IllegalArgumentException("Invalid Terra tile_size: " + tileSize);
            }

            JSONArray mapSize = root.getJSONArray("map_size_cells");
            if (mapSize.length() != 2) {
                throw new IllegalArgumentException("map_size_cells must contain width and height");
            }
            int width = mapSize.getInt(0);
            int height = mapSize.getInt(1);
            if (width < 3 || height < 3 || width > 256 || height > 256) {
                throw new IllegalArgumentException("Terra map dimensions are outside supported bounds");
            }

            Point start = point(root.getJSONArray("start"), width, height, "start");
            int revealRadius = root.getInt("initial_reveal_radius");
            if (revealRadius < 0 || revealRadius > Math.max(width, height)) {
                throw new IllegalArgumentException("Invalid initial_reveal_radius");
            }
            String stage = requiredText(root, "settlement_stage");

            JSONArray sourcePois = root.getJSONArray("pois");
            List<Poi> pois = new ArrayList<>();
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < sourcePois.length(); i++) {
                JSONObject item = sourcePois.getJSONObject(i);
                String id = requiredText(item, "id");
                if (!ids.add(id)) {
                    throw new IllegalArgumentException("Duplicate Terra POI id: " + id);
                }
                Point cell = point(item.getJSONArray("cell"), width, height, "POI " + id);
                String state = requiredText(item, "state");
                if (!"hidden".equals(state) && !"discovered".equals(state)) {
                    throw new IllegalArgumentException("Invalid state for Terra POI " + id);
                }
                pois.add(new Poi(id, cell, "discovered".equals(state)));
            }

            return new TerraMapDefinition(version, name, tileSize, width, height, start,
                    revealRadius, stage, pois);
        } catch (JSONException e) {
            throw new IllegalArgumentException("Invalid Terra map JSON: " + e.getMessage(), e);
        }
    }

    private static Point point(JSONArray value, int width, int height, String label)
            throws JSONException {
        if (value.length() != 2) {
            throw new IllegalArgumentException(label + " must contain x and y");
        }
        int x = value.getInt(0);
        int y = value.getInt(1);
        if (x < 0 || y < 0 || x >= width || y >= height) {
            throw new IllegalArgumentException(label + " is outside the Terra map");
        }
        return new Point(x, y);
    }

    private static String requiredText(JSONObject object, String key) throws JSONException {
        String value = object.getString(key).trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Terra map field '" + key + "' is empty");
        }
        return value;
    }
}
