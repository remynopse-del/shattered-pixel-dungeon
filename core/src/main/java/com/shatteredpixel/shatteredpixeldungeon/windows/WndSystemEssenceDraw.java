package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SystemCharacterCreation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;

/** One-time, seed-stable first Essence reveal for a new System character. */
public final class WndSystemEssenceDraw {

    private WndSystemEssenceDraw() {}

    public static void show(final SystemCharacterCreation.Creation creation) {
        if (creation == null) return;

        String message = "Your first Essence will be manifested before the expedition begins."
                + "\n\nThis is one draw for this character. There is no reroll."
                + "\n\nCurrent draw odds (original game-design values):"
                + "\n" + SystemCharacterCreation.rarityOddsText()
                + "\n\nThe books establish rarity descriptions, not these percentages. Rarity does not automatically mean greater power."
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
        String message = "ESSENCE MANIFESTED"
                + "\n\n" + creation.essenceName.toUpperCase(java.util.Locale.ROOT) + " ESSENCE"
                + "\nRarity: " + creation.rarity
                + "\n\nThis Essence will be saved to slot 1 when the expedition begins. Once absorbed, it cannot be replaced."
                + "\nSlots 2–4 remain empty."
                + "\n\nIts ability effects are not activated by this draw; they will be added only after their rules and source details are verified.";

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
