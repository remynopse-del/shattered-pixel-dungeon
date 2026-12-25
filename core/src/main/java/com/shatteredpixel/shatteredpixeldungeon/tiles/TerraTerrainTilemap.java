/*
 * Shattered System Dungeon
 * Tile mapping for the Terra ground atlas.
 */
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/**
 * The Terra ground atlas is a compact 8x4 sheet, not the standard dungeon
 * 16x16 tile sheet. Keep its visual indices local to this renderer.
 */
public class TerraTerrainTilemap extends DungeonTerrainTilemap {

    private static final int GRASS = 0;
    private static final int DIRT = 1;
    private static final int WATER = 2;
    private static final int WOOD = 3;
    private static final int ROCK = 4;

    @Override
    protected int getTileVisual(int pos, int tile, boolean flat) {
        switch (tile) {
            case Terrain.GRASS:
                return GRASS;
            case Terrain.EMPTY:
                return DIRT;
            case Terrain.WATER:
                return WATER;
            case Terrain.ENTRANCE:
            case Terrain.EXIT:
            case Terrain.EMPTY_DECO:
                return WOOD;
            case Terrain.EMPTY_SP:
                return ROCK;
            default:
                return GRASS;
        }
    }
}
