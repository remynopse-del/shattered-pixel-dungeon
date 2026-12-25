package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SystemCharacterCreation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.noosa.Image;

/** Player-driven nature/background selection before a new expedition begins. */
public final class WndSystemCharacterCreation {
    private WndSystemCharacterCreation() {}

    public static void show() { showNaturePage(0); }

    public static void show(String natureId) {
        SystemCharacterCreation.natureName(natureId);
        showBackground(natureId);
    }

    private static void showNaturePage(final int page) {
        final String[] ids = SystemCharacterCreation.natureIds();
        final String[] names = SystemCharacterCreation.natureNames();
        final int start = page * 4;
        final int count = Math.min(4, ids.length - start);
        int extra = (page > 0 ? 1 : 0) + (start + count < ids.length ? 1 : 0) + 1;
        String[] options = new String[count + extra];
        for (int i = 0; i < count; i++) options[i] = names[start + i];
        int cursor = count;
        if (page > 0) options[cursor++] = "Previous";
        if (start + count < ids.length) options[cursor++] = "More natures";
        options[cursor] = "Cancel";

        ShatteredPixelDungeon.scene().addToFront(new WndOptions(
                "SYSTEM // NATURE SELECTION",
                "[IDENTITY CONFIGURATION]\nChoose your character's nature. These candidates come from a community-maintained HWFWM index; no unverified nature abilities are active.",
                options) {
            @Override
            protected boolean hasIcon(int index) {
                return index < count;
            }

            @Override
            protected Image getIcon(int index) {
                int row = SystemCharacterCreation.spriteRow(ids[start + index]);
                return new Image(Assets.Sprites.SYSTEM_NATURES, 0, row * 16, 12, 16);
            }

            @Override
            protected void onSelect(int index) {
                if (index < count) { showBackground(ids[start + index]); return; }
                int option = count;
                if (page > 0) {
                    if (index == option) { showNaturePage(page - 1); return; }
                    option++;
                }
                if (start + count < ids.length && index == option) showNaturePage(page + 1);
            }
        });
    }

    private static void showBackground(final String natureId) {
        final String[] ids = SystemCharacterCreation.backgroundIds();
        String[] names = SystemCharacterCreation.backgroundNames();
        String[] options = new String[names.length + 1];
        System.arraycopy(names, 0, options, 0, names.length);
        options[names.length] = "Back to natures";
        ShatteredPixelDungeon.scene().addToFront(new WndOptions(
                "SYSTEM // BACKGROUND SELECTION",
                "[ORIGIN PROFILE]\nChoose a background to preview its provisional starting-attribute allocation. Nature does not change these starting values.",
                options) {
            @Override
            protected void onSelect(int index) {
                if (index < ids.length) showConfirmation(natureId, ids[index]);
                else showNaturePage(0);
            }
        });
    }

    private static void showConfirmation(final String natureId, final String backgroundId) {
        int[] a = SystemCharacterCreation.previewAttributes(backgroundId);
        String message = "[PLAYER IDENTITY]"
                + "\nNature: " + SystemCharacterCreation.natureName(natureId)
                + "\nBackground: " + SystemCharacterCreation.backgroundName(backgroundId)
                + "\n\n[ATTRIBUTE ALLOCATION — PROVISIONAL GAME DESIGN]"
                + "\nPower: " + a[0]
                + "\nSpeed: " + a[1]
                + "\nSpirit: " + a[2]
                + "\nRecovery: " + a[3]
                + "\nTotal: " + (a[0] + a[1] + a[2] + a[3]) + " / 44"
                + "\n\nAfter confirmation, the System presents a one-time first-Essence draw. The result is permanent for this character."
                + "\nThe displayed rarity chances are provisional game-design values; the books do not give universal percentages.";
        ShatteredPixelDungeon.scene().addToFront(new WndOptions(
                "SYSTEM // CONFIRM REGISTRATION", message,
                "Confirm registration", "Change background", "Change nature") {
            @Override
            protected void onSelect(int index) {
                if (index == 0) HeroSelectScene.startWithSystemCharacter(natureId, backgroundId);
                else if (index == 1) showBackground(natureId);
                else if (index == 2) showNaturePage(0);
            }
        });
    }
}
