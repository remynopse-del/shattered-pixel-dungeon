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
    public void knownNaturesResolveToNatureSpriteFamilies() {
        assertEquals(0, SystemCharacterCreation.natureSpriteRow("human"));
        assertEquals(1, SystemCharacterCreation.natureSpriteRow("elf"));
        assertEquals(3, SystemCharacterCreation.natureSpriteRow("draconian"));
        assertEquals(6, SystemCharacterCreation.natureSpriteRow("leonid"));
        assertEquals(7, SystemCharacterCreation.natureSpriteRow("celestine"));
        assertEquals(-1, SystemCharacterCreation.natureSpriteRow("not_a_nature"));
    }

    @Test
    public void animatedNatureFamiliesUseTheFourUploadedGifCharacters() {
        assertEquals(0, SystemCharacterCreation.natureAnimationIndex("human"));
        assertEquals(1, SystemCharacterCreation.natureAnimationIndex("elf"));
        assertEquals(2, SystemCharacterCreation.natureAnimationIndex("leonid"));
        assertEquals(3, SystemCharacterCreation.natureAnimationIndex("draconian"));
        assertEquals(-1, SystemCharacterCreation.natureAnimationIndex("celestine"));
    }

    @Test
    public void classMenuPreviewsUseNatureArt() {
        assertEquals(0, SystemCharacterCreation.classPreviewSpriteRow(HeroClass.WARRIOR));
        assertEquals(4, SystemCharacterCreation.classPreviewSpriteRow(HeroClass.MAGE));
        assertEquals(1, SystemCharacterCreation.classPreviewSpriteRow(HeroClass.ROGUE));
        assertEquals(6, SystemCharacterCreation.classPreviewSpriteRow(HeroClass.HUNTRESS));
        assertEquals(3, SystemCharacterCreation.classPreviewSpriteRow(HeroClass.DUELIST));
        assertEquals(7, SystemCharacterCreation.classPreviewSpriteRow(HeroClass.CLERIC));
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
