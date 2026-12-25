package com.shatteredpixel.shatteredpixeldungeon.world.terra;

import com.watabou.utils.Bundle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TerraProgressTest {

    @Test
    public void progressRoundTripsThroughBundle() {
        TerraProgress progress = new TerraProgress();
        progress.discoverPOI("north_forest");
        progress.rescueNPC("camp_guard");
        progress.unlockRecipe("field_kit");
        progress.completeQuest("first_supply_run");
        progress.depositResource("wood", 12);
        progress.depositResource("stone", 4);
        assertTrue(progress.advanceStage(TerraProgress.SettlementStage.SAFE_CAMP));

        Bundle bundle = new Bundle();
        progress.storeInBundle(bundle);
        TerraProgress restored = new TerraProgress();
        restored.restoreFromBundle(bundle);

        assertEquals(TerraProgress.SettlementStage.SAFE_CAMP, restored.stage());
        assertTrue(restored.hasDiscoveredPOI("north_forest"));
        assertTrue(restored.hasRescuedNPC("camp_guard"));
        assertTrue(restored.hasUnlockedRecipe("field_kit"));
        assertTrue(restored.hasCompletedQuest("first_supply_run"));
        assertEquals(12, restored.depositedResourceCount("wood"));
        assertEquals(4, restored.depositedResourceCount("stone"));
    }

    @Test
    public void settlementStageCannotMoveBackwards() {
        TerraProgress progress = new TerraProgress();
        assertTrue(progress.advanceStage(TerraProgress.SettlementStage.WORK_YARD));
        assertFalse(progress.advanceStage(TerraProgress.SettlementStage.SAFE_CAMP));
        assertFalse(progress.advanceStage(TerraProgress.SettlementStage.WORK_YARD));
    }

    @Test
    public void duplicateAndInvalidProgressIsIgnored() {
        TerraProgress progress = new TerraProgress();
        assertTrue(progress.discoverPOI(" north_forest "));
        assertFalse(progress.discoverPOI("north_forest"));
        assertFalse(progress.discoverPOI(" "));
        progress.depositResource("wood", 5);
        progress.depositResource("wood", -2);
        progress.depositResource("", 8);
        assertEquals(5, progress.depositedResourceCount("wood"));
    }

    @Test
    public void missingBundleFieldsRestoreAsFreshCamp() {
        TerraProgress progress = new TerraProgress();
        progress.advanceStage(TerraProgress.SettlementStage.ESTABLISHED_REFUGE);
        progress.restoreFromBundle(new Bundle());
        assertEquals(TerraProgress.SettlementStage.CAMP, progress.stage());
        assertTrue(progress.discoveredPOIs().isEmpty());
    }
}
