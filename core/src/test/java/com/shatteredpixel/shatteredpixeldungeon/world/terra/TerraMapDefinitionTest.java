package com.shatteredpixel.shatteredpixeldungeon.world.terra;

import org.junit.Test;
import static org.junit.Assert.*;

public class TerraMapDefinitionTest {

    private static final String VALID =
            "{\"version\":1,\"name\":\"Terra — First Refuge\",\"tile_size\":16," +
            "\"map_size_cells\":[48,36],\"start\":[12,17],\"initial_reveal_radius\":7," +
            "\"settlement_stage\":\"camp\",\"pois\":[" +
            "{\"id\":\"starter_camp\",\"cell\":[12,17],\"state\":\"discovered\"}," +
            "{\"id\":\"north_forest\",\"cell\":[18,7],\"state\":\"hidden\"}]}";

    @Test
    public void parsesMapDimensionsStartAndPoiStates() {
        TerraMapDefinition map = TerraMapDefinition.parse(VALID);
        assertEquals(48, map.width);
        assertEquals(36, map.height);
        assertEquals(16, map.tileSize);
        assertEquals(12, map.start.x);
        assertEquals(17, map.start.y);
        assertTrue(map.poi("starter_camp").discovered);
        assertFalse(map.poi("north_forest").discovered);
        assertEquals(2, map.pois().size());
    }

    @Test
    public void rejectsOutOfBoundsPoi() {
        String invalid = VALID.replace("\"cell\":[18,7]", "\"cell\":[48,7]");
        try {
            TerraMapDefinition.parse(invalid);
            fail("Expected out-of-bounds POI to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("outside"));
        }
    }

    @Test
    public void rejectsDuplicatePoiIds() {
        String invalid = VALID.replace(
                "\"id\":\"north_forest\",\"cell\":[18,7]",
                "\"id\":\"starter_camp\",\"cell\":[18,7]");
        try {
            TerraMapDefinition.parse(invalid);
            fail("Expected duplicate POI id to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Duplicate"));
        }
    }

    @Test
    public void rejectsUnsupportedMapVersion() {
        try {
            TerraMapDefinition.parse(VALID.replace("\"version\":1", "\"version\":2"));
            fail("Expected unsupported version to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("version"));
        }
    }
}
