package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SystemCharacterCreation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;

/** One-time, seed-stable first Essence reveal for a new System character. */
public final class WndSystemEssenceDraw {

    private WndSystemEssenceDraw() {}

    public static void show(final SystemCharacterCreation.Creation creation) {
        if (creation == null) return;

        String message = "[SYSTEM NOTICE] Your first Essence will be manifested before the expedition begins."
                + "\n\n[DRAW PROTOCOL] One draw is assigned to this character. There is no reroll."
                + "\n\n[CURRENT DRAW ODDS — ORIGINAL GAME DESIGN]"
                + "\n" + SystemCharacterCreation.rarityOddsText()
                + "\n\n[SOURCE NOTE] The books establish rarity descriptions, not these percentages. Rarity does not automatically mean greater power."
                + "\nThe candidate Essence pool uses a community index; not every entry is individually publisher-verified.";

        ShatteredPixelDungeon.scene().addToFront(new WndOptions(
                "SYSTEM // FIRST ESSENCE",
                message,
                "Draw Essence",
                "Back") {
            @Override
            protected void onSelect(int index) {
                if (index == 0) {
                    showResult(creation);
                } else if (index == 1) {
                    SystemCharacterCreation.cancelPending();
                    WndSystemCharacterCreation.show(creation.natureId);
                }
            }
        });
    }

    private static void showResult(final SystemCharacterCreation.Creation creation) {
        String message = "[SYSTEM RESULT] ESSENCE MANIFESTED"
                + "\n\n" + creation.essenceName.toUpperCase(java.util.Locale.ROOT) + " ESSENCE"
                + "\nRarity: " + creation.rarity
                + "\n\n[PLAYER CONFIGURATION] This Essence will be saved to slot 1 when the expedition begins. Once absorbed, it cannot be replaced."
                + "\nSlots 2–4 remain empty."
                + "\n\n[ABILITY DATA] Effects are not activated by this draw; they will be added only after their rules and source details are verified.";

        ShatteredPixelDungeon.scene().addToFront(new WndOptions(
                "ESSENCE ACQUIRED",
                message,
                "Begin Expedition") {
            @Override
            protected void onSelect(int index) {
                HeroSelectScene.beginSystemCharacterExpedition();
            }
        });
    }
}
