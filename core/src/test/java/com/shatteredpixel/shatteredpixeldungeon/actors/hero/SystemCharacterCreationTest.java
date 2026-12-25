package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import org.junit.Test;
import static org.junit.Assert.*;

public class SystemCharacterCreationTest {

    @Test
    public void everyBackgroundPreservesTheFortyFourPointBudget() {
        for (String background : SystemCharacterCreation.backgroundIds()) {
            int[] attributes = SystemCharacterCreation.previewAttributes(background);
            assertEquals(44, attributes[0] + attributes[1] + attributes[2] + attributes[3]);
        }
    }

    @Test
    public void backgroundPackagesMatchTheApprovedAllocations() {
        assertArrayEquals(new int[]{13, 10, 10, 11}, SystemCharacterCreation.previewAttributes("guard"));
        assertArrayEquals(new int[]{10, 13, 11, 10}, SystemCharacterCreation.previewAttributes("scout"));
        assertArrayEquals(new int[]{10, 11, 13, 10}, SystemCharacterCreation.previewAttributes("scholar"));
        assertArrayEquals(new int[]{10, 11, 10, 13}, SystemCharacterCreation.previewAttributes("survivor"));
        assertArrayEquals(new int[]{12, 10, 12, 10}, SystemCharacterCreation.previewAttributes("artisan"));
        assertArrayEquals(new int[]{10, 10, 11, 13}, SystemCharacterCreation.previewAttributes("field_medic"));
    }

    @Test
    public void sameSeedAndChoicesProduceTheSameEssence() {
        SystemCharacterCreation.Creation first = SystemCharacterCreation.create("human", "guard", 20261225L);
        SystemCharacterCreation.Creation second = SystemCharacterCreation.create("human", "guard", 20261225L);
        assertEquals(first.essenceId, second.essenceId);
        assertEquals(first.essenceName, second.essenceName);
        assertEquals(first.rarity, second.rarity);
        assertEquals(first.seed, second.seed);
        assertEquals(10000, first.totalWeight);
    }

    @Test
    public void firstEssenceOddsAreExplicitAndTotalOneHundredPercent() {
        String odds = SystemCharacterCreation.rarityOddsText();
        assertTrue(odds.contains("Common: 75.0%"));
        assertTrue(odds.contains("Uncommon: 18.0%"));
        assertTrue(odds.contains("Rare: 5.0%"));
        assertTrue(odds.contains("Epic: 1.5%"));
        assertTrue(odds.contains("Legendary: 0.5%"));
    }

    @Test
    public void pendingFirstEssenceIsStableUntilCancelledOrApplied() {
        SystemCharacterCreation.Creation first =
                SystemCharacterCreation.setPending("human", "guard", 20261225L);
        assertTrue(SystemCharacterCreation.hasPendingFor("human", "guard"));
        assertSame(first, SystemCharacterCreation.pendingCreation());
        assertSame(first, SystemCharacterCreation.pendingCreation());

        SystemCharacterCreation.cancelPending();
        assertNull(SystemCharacterCreation.pendingCreation());
        assertFalse(SystemCharacterCreation.hasPendingFor("human", "guard"));
    }

    @Test
    public void applyingNewCharacterDataFillsOnlyTheFirstEssenceSlot() {
        Hero hero = new Hero();
        SystemCharacterCreation.setPending("human", "scout", 20261225L);
        SystemCharacterCreation.applyPending(hero);
        assertEquals(1, hero.systemCreationVersion);
        assertEquals("human", hero.systemNatureId);
        assertEquals("scout", hero.systemBackgroundId);
        assertEquals(10, hero.systemPower);
        assertEquals(13, hero.systemSpeed);
        assertEquals(11, hero.systemSpirit);
        assertEquals(10, hero.systemRecovery);
        assertNotEquals("", hero.systemEssenceSlot1);
        assertEquals("", hero.systemEssenceSlot2);
        assertEquals("", hero.systemEssenceSlot3);
        assertEquals("", hero.systemEssenceSlot4);
    }

    @Test
    public void everyNatureHasAValidVisualRow() {
        for (String nature : SystemCharacterCreation.natureIds()) {
            int row = SystemCharacterCreation.spriteRow(nature);
            assertTrue(row >= 0 && row < 8);
        }
    }

    @Test
    public void natureVisualFamiliesUseTheExpectedRows() {
        assertEquals(0, SystemCharacterCreation.spriteRow("human"));
        assertEquals(1, SystemCharacterCreation.spriteRow("elf"));
        assertEquals(3, SystemCharacterCreation.spriteRow("smoulder"));
        assertEquals(6, SystemCharacterCreation.spriteRow("leonid"));
        assertEquals(7, SystemCharacterCreation.spriteRow("celestine"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownNatureIsRejected() {
        SystemCharacterCreation.create("unknown", "guard", 1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownBackgroundIsRejected() {
        SystemCharacterCreation.create("human", "unknown", 1L);
    }
}
