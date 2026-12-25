/*
 * Shattered System Dungeon
 * Terra refuge starting level.
 */
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Group;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;

import java.util.ArrayList;

/**
 * The first safe refuge area. The initial version is deliberately small and
 * deterministic; NPCs, crafting stations, and settlement upgrades are added
 * through TerraProgress in later milestones.
 */
public class TerraLevel extends Level {

    public static final int MAP_WIDTH = 48;
    public static final int MAP_HEIGHT = 36;
    public static final int START_X = 12;
    public static final int START_Y = 17;
    private static final int INITIAL_REVEAL_RADIUS = 7;

    @Override
    protected boolean build() {
        setSize(MAP_WIDTH, MAP_HEIGHT);

        // The map is an island: the water boundary is also blocked by the
        // standard Level edge rules in buildFlagMaps().
        for (int y = 0; y < height(); y++) {
            for (int x = 0; x < width(); x++) {
                int cell = cellAt(x, y);
                map[cell] = (x == 0 || y == 0 || x == width() - 1 || y == height() - 1)
                        ? Terrain.WATER : Terrain.GRASS;
            }
        }

        // A connected stream runs from the northern forest toward the lake.
        paintLine(20, 1, 20, 9, Terrain.WATER);
        paintLine(20, 9, 24, 15, Terrain.WATER);
        paintLine(24, 15, 29, 19, Terrain.WATER);
        paintLine(29, 19, 33, 24, Terrain.WATER);
        paintLake(34, 26, 4, 3);

        // The starting clearing and its worn paths lead toward the nearby
        // forest, western lookout, old road, and eastern coast.
        paintCircle(START_X, START_Y, 4, Terrain.EMPTY);
        paintLine(START_X, START_Y, 18, 7, Terrain.EMPTY);
        paintLine(START_X, START_Y, 4, 17, Terrain.EMPTY);
        paintLine(4, 17, 8, 28, Terrain.EMPTY);
        paintLine(START_X, START_Y, 39, 17, Terrain.EMPTY);
        paintLine(START_X, START_Y, 25, 31, Terrain.EMPTY);
        paintLine(25, 31, 30, 28, Terrain.EMPTY);

        // Timber footbridge across the stream on the eastern route.
        map[cellAt(26, 17)] = Terrain.EMPTY_DECO;
        map[cellAt(27, 17)] = Terrain.EMPTY_DECO;

        // Rocky high ground and old stonework are walkable placeholders until
        // the cliff, cave, and ruin prop layers are wired into the map renderer.
        paintCircle(37, 7, 5, Terrain.EMPTY_SP);
        paintCircle(8, 28, 3, Terrain.EMPTY_SP);
        paintCircle(25, 31, 2, Terrain.EMPTY_SP);
        paintCircle(4, 17, 2, Terrain.EMPTY_SP);

        int portalCell = cellAt(START_X, START_Y);
        map[portalCell] = Terrain.ENTRANCE;
        transitions = transitions == null ? new ArrayList<>() : transitions;
        transitions.add(new LevelTransition(this, portalCell,
                LevelTransition.Type.REGULAR_EXIT, 1, 0,
                LevelTransition.Type.REGULAR_ENTRANCE));

        // Reveal only the immediate refuge surroundings on first arrival.
        for (int y = 0; y < height(); y++) {
            for (int x = 0; x < width(); x++) {
                int dx = x - START_X;
                int dy = y - START_Y;
                if (dx * dx + dy * dy <= INITIAL_REVEAL_RADIUS * INITIAL_REVEAL_RADIUS) {
                    mapped[cellAt(x, y)] = true;
                }
            }
        }

        return true;
    }

    private int cellAt(int x, int y) {
        return pointToCell(new Point(x, y));
    }

    private void paintLine(int x0, int y0, int x1, int y1, int terrain) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= steps; i++) {
            float t = steps == 0 ? 0 : i / (float) steps;
            int x = Math.round(x0 + (x1 - x0) * t);
            int y = Math.round(y0 + (y1 - y0) * t);
            if (insideMap(cellAt(x, y))) map[cellAt(x, y)] = terrain;
        }
    }

    private void paintCircle(int centerX, int centerY, int radius, int terrain) {
        for (int y = centerY - radius; y <= centerY + radius; y++) {
            for (int x = centerX - radius; x <= centerX + radius; x++) {
                int dx = x - centerX;
                int dy = y - centerY;
                if (dx * dx + dy * dy <= radius * radius) {
                    int cell = cellAt(x, y);
                    if (insideMap(cell)) map[cell] = terrain;
                }
            }
        }
    }

    private void paintLake(int centerX, int centerY, int radiusX, int radiusY) {
        for (int y = centerY - radiusY; y <= centerY + radiusY; y++) {
            for (int x = centerX - radiusX; x <= centerX + radiusX; x++) {
                float dx = (x - centerX) / (float) radiusX;
                float dy = (y - centerY) / (float) radiusY;
                int cell = cellAt(x, y);
                if (dx * dx + dy * dy <= 1f && insideMap(cell)) map[cell] = Terrain.WATER;
            }
        }
    }

    @Override
    public Group addVisuals() {
        Group visuals = super.addVisuals();

        // Temporary, high-contrast portal beacon. The entrance currently uses
        // the same ground art as the footbridge, so keep this overlay until a
        // dedicated portal tile is added to the Terra atlas.
        float centerX = (START_X + 0.5f) * DungeonTilemap.SIZE;
        float centerY = (START_Y + 0.5f) * DungeonTilemap.SIZE;

        Flare outerBeacon = new Flare(16, 27).color(0xFF35E8FF, false);
        outerBeacon.point(new PointF(centerX, centerY));
        visuals.add(outerBeacon);

        Flare innerBeacon = new Flare(12, 17).color(0xFFFFD45A, false);
        innerBeacon.point(new PointF(centerX, centerY));
        visuals.add(innerBeacon);

        RenderedTextBlock portalLabel = new RenderedTextBlock("ENTER DUNGEON", 8);
        portalLabel.hardlight(0xFFFFE58A);
        portalLabel.align(RenderedTextBlock.CENTER_ALIGN);
        portalLabel.setPos(centerX - portalLabel.width() / 2f, centerY - 31);
        visuals.add(portalLabel);

        return visuals;
    }

    @Override
    public Actor addRespawner() {
        // Terra is a safe refuge and must never schedule dungeon monster spawns.
        return null;
    }

    @Override
    public boolean spawnMob(int disLimit) {
        return false;
    }

    @Override
    protected void createMobs() {
        // The refuge begins as a safe area. NPC routines are a later milestone.
    }

    @Override
    protected void createItems() {
        // No random dungeon loot is generated in the refuge.
    }

    @Override
    public String waterTex() {
        // GameScene creates a repeating water SkinnedBlock for every level.
        // Reuse the shipped sewers water texture until Terra has a dedicated one.
        return Assets.Environment.WATER_SEWERS;
    }

    @Override
    public String tilesTex() {
        return Assets.SystemWorld.TERRA_GROUND;
    }
}
