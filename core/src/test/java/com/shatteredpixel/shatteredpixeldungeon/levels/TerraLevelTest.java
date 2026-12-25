package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Point;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class TerraLevelTest {

    @Test
    public void buildsStableIslandMapAndPortal() {
        int previousDepth = Dungeon.depth;
        boolean previousTerraEnabled = Dungeon.terraEnabled;
        try {
            Dungeon.depth = 0;
            Dungeon.terraEnabled = true;

            TerraLevel level = new TerraLevel();
            level.transitions = new ArrayList<>();

            assertTrue(level.build());
            assertNotNull(level.waterTex());
            assertEquals(com.shatteredpixel.shatteredpixeldungeon.Assets.Environment.WATER_SEWERS, level.waterTex());
            assertEquals(TerraLevel.MAP_WIDTH, level.width());
            assertEquals(TerraLevel.MAP_HEIGHT, level.height());

            LevelTransition portal = level.getTransition(LevelTransition.Type.REGULAR_EXIT);
            assertNotNull(portal);
            assertEquals(1, portal.destDepth);
            assertEquals(0, portal.destBranch);
            assertEquals(LevelTransition.Type.REGULAR_ENTRANCE, portal.destType);
            assertEquals(Terrain.ENTRANCE, level.map[portal.cell()]);
            assertEquals(Terrain.EMPTY_DECO, level.map[level.pointToCell(new Point(26, 17))]);
            assertTrue(level.mapped[portal.cell()]);
            assertFalse(level.mapped[level.pointToCell(new Point(40, 30))]);
            assertNull(level.addRespawner());
            assertFalse(level.spawnMob(0));
        } finally {
            Dungeon.depth = previousDepth;
            Dungeon.terraEnabled = previousTerraEnabled;
        }
    }
}
