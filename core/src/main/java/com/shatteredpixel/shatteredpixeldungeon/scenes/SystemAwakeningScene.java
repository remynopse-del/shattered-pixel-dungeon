/*
 * Shattered System Dungeon
 *
 * First-run world-awakening sequence. The story text is original game narrative;
 * this scene does not alter character creation, Essence rolls, or game rules.
 */

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.utils.RectF;

/**
 * A skippable, first-run System transmission shown before nature selection.
 *
 * The sequence uses original pixel-style scene artwork beneath a restrained
 * System transmission layer. It remains skippable and never changes game rules.
 */
public class SystemAwakeningScene extends PixelScene {

    private static final String[] HEADERS = {
            "WORLD IDENTIFIED: EARTH",
            "INITIALIZATION: SCOFOX",
            "PORTAL NETWORK ESTABLISHED",
            "HUMANITY OF EARTH",
            "PLAYER REGISTRATION COMPLETE",
            "ESSENCE CONFIGURATION PENDING",
            "DUNGEON LABYRINTH DETECTED"
    };

    private static final String[] MESSAGES = {
            "Planetary scan complete. Human civilization detected.",
            "System registration has begun. Earth's local reality is being indexed.",
            "Gates are opening across the planet. All eligible inhabitants: attend.",
            "Enter the gate to register as a Player. The world beyond is changing; the System will record each entrant.",
            "Registration complete. Some entrants retain their human form. Others emerge with a different racial form.",
            "Your first Essence draw will follow character configuration. Your nature and path will shape the beginning of your journey.",
            "Defeat the Dungeon Labyrinth. Failure will result in Earth's integration and destruction. Preserve Earth."
    };

    private static final float[] BEAT_SECONDS = {6f, 7f, 8f, 8f, 8f, 8f, 10f};

    private int beat = 0;
    private float beatTime = 0f;
    private float scanTime = 0f;

    private RectF insets;
    private ColorBlock scanLine;
    private Image cinematicArt;
    private ColorBlock panel;
    private ColorBlock panelAccent;
    private ColorBlock[] progressSegments;
    private RenderedTextBlock systemLabel;
    private RenderedTextBlock headline;
    private RenderedTextBlock message;
    private StyledButton continueButton;
    private StyledButton skipButton;

    /**
     * Called by both the title-screen new-game path and an empty save slot.
     * Existing characters never see the first-run sequence again.
     */
    public static void beginNewGame() {
        if (SPDSettings.systemIntroSeen()) {
            ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
        } else {
            ShatteredPixelDungeon.switchScene(SystemAwakeningScene.class);
        }
    }

    @Override
    public void create() {
        super.create();

        int screenW = Camera.main.width;
        int screenH = Camera.main.height;
        insets = getCommonInsets();

        float usableW = screenW - insets.left - insets.right;
        float usableH = screenH - insets.top - insets.bottom;

        cinematicArt = new Image(Assets.Sprites.SYSTEM_AWAKENING, 0, 0, 40, 60);
        cinematicArt.scale.set(screenW / 40f, screenH / 60f);
        add(cinematicArt);
        add(new ColorBlock(screenW, screenH, 0x66030914));

        // Fine System grid, kept deliberately subtle behind the text.
        for (int i = 1; i < 8; i++) {
            ColorBlock gridLine = new ColorBlock(1, usableH, 0x223CC6D2);
            gridLine.x = insets.left + usableW * i / 8f;
            gridLine.y = insets.top;
            add(gridLine);
        }
        for (int i = 1; i < 6; i++) {
            ColorBlock gridLine = new ColorBlock(usableW, 1, 0x223CC6D2);
            gridLine.x = insets.left;
            gridLine.y = insets.top + usableH * i / 6f;
            add(gridLine);
        }

        scanLine = new ColorBlock(usableW, 1, 0x883BC9D5);
        scanLine.x = insets.left;
        scanLine.y = insets.top;
        add(scanLine);

        float panelW = Math.min(usableW - 12, 280);
        float panelH = Math.min(usableH * 0.56f, 160);
        float panelX = insets.left + (usableW - panelW) / 2f;
        float panelY = insets.top + (usableH - panelH) / 2f - 3;

        panel = new ColorBlock(panelW, panelH, 0xD0101E2A);
        panel.x = panelX;
        panel.y = panelY;
        add(panel);

        panelAccent = new ColorBlock(panelW, 2, 0xFF39C6D3);
        panelAccent.x = panelX;
        panelAccent.y = panelY;
        add(panelAccent);

        progressSegments = new ColorBlock[HEADERS.length];
        float segmentGap = 2f;
        float segmentWidth = (panelW - 20f - segmentGap * (HEADERS.length - 1)) / HEADERS.length;
        for (int i = 0; i < progressSegments.length; i++) {
            progressSegments[i] = new ColorBlock(segmentWidth, 2, 0x665B7A86);
            progressSegments[i].x = panelX + 10 + i * (segmentWidth + segmentGap);
            progressSegments[i].y = panelY + panelH - 7;
            add(progressSegments[i]);
        }

        systemLabel = PixelScene.renderTextBlock(7);
        systemLabel.text("SCOFOX SYSTEM TRANSMISSION");
        systemLabel.hardlight(0xFF66DCE5);
        systemLabel.align(RenderedTextBlock.CENTER_ALIGN);
        add(systemLabel);
        systemLabel.setPos(insets.left, insets.top + 7);
        systemLabel.maxWidth((int) usableW);
        systemLabel.setPos(insets.left + (usableW - systemLabel.width()) / 2f, insets.top + 7);
        align(systemLabel);

        headline = PixelScene.renderTextBlock(12);
        headline.hardlight(Window.TITLE_COLOR);
        headline.align(RenderedTextBlock.CENTER_ALIGN);
        add(headline);

        message = PixelScene.renderTextBlock(8);
        message.hardlight(0xFFE2EDF2);
        message.align(RenderedTextBlock.CENTER_ALIGN);
        add(message);

        continueButton = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "CONTINUE", 8) {
            @Override
            protected void onClick() {
                super.onClick();
                nextBeat();
            }
        };
        add(continueButton);

        skipButton = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "SKIP", 7) {
            @Override
            protected void onClick() {
                super.onClick();
                finishSequence();
            }
        };
        add(skipButton);

        continueButton.setRect(
                insets.left + (usableW - 76) / 2f,
                insets.top + usableH - 23,
                76, 19);
        skipButton.setRect(
                insets.left + usableW - 48,
                insets.top + 2,
                46, 17);

        showBeat();
    }

    @Override
    public void update() {
        super.update();

        float usableH = Camera.main.height - insets.top - insets.bottom;
        scanTime += Game.elapsed;
        scanLine.y = insets.top + ((scanTime * 13f) % Math.max(1f, usableH));

        beatTime += Game.elapsed;
        if (beatTime >= BEAT_SECONDS[beat]) {
            nextBeat();
        }
    }

    private void showBeat() {
        int frame = beat <= 1 ? 0 : (beat <= 3 ? 1 : (beat <= 5 ? 2 : 3));
        int frameX = (frame % 2) * 40;
        int frameY = (frame / 2) * 60;
        cinematicArt.copy(new Image(Assets.Sprites.SYSTEM_AWAKENING, frameX, frameY, 40, 60));
        cinematicArt.scale.set(Camera.main.width / 40f, Camera.main.height / 60f);
        cinematicArt.x = 0;
        cinematicArt.y = 0;

        headline.text(HEADERS[beat]);
        headline.maxWidth((int) Math.min(Camera.main.width - insets.left - insets.right - 28, 260));
        headline.setPos(
                panel.x + (panel.width() - headline.width()) / 2f,
                panel.y + 13);
        align(headline);

        message.text(MESSAGES[beat], (int) Math.max(60, panel.width() - 20));
        message.setPos(
                panel.x + (panel.width() - message.width()) / 2f,
                panel.y + panel.height() * 0.43f);
        align(message);

        continueButton.text(beat == HEADERS.length - 1 ? "ENTER" : "CONTINUE");
        for (int i = 0; i < progressSegments.length; i++) {
            progressSegments[i].color( i <= beat ? 0xFF54D1D9 : 0x665B7A86 );
        }
    }

    private void nextBeat() {
        beatTime = 0f;
        if (beat + 1 >= HEADERS.length) {
            finishSequence();
            return;
        }
        beat++;
        showBeat();
    }

    private void finishSequence() {
        SPDSettings.systemIntroSeen(true);
        GamesInProgress.selectedClass = null;
        ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
    }

    @Override
    protected void onBackPressed() {
        finishSequence();
    }
}
