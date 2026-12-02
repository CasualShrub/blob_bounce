package com.bouncefish.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Rectangle;
import com.bouncefish.utils.GameConstants;

public class MenuScreen {

    private Texture title;
    private Texture fieldTex;          // light field background for the name input
    private Texture btnTex;            // flat orange button art
    private NinePatch btnPatch;        // nine-patch for the large Play / Leaderboard buttons

    private BitmapFont buttonFont;     // large button labels
    private BitmapFont smallFont;      // name field + SAVE
    private GlyphLayout layout;

    private Rectangle playBounds;
    private Rectangle leaderboardBounds;
    private Rectangle nameFieldBounds;
    private Rectangle saveBounds;

    private String playerName;
    private boolean nameSaved;
    private float saveButtonFlashDuration;

    public MenuScreen() {
        title = new Texture("Menuscreen/Bouncefish_title.png");

        fieldTex = loadLinear("ui/btn_secondary.png");
        btnTex = loadLinear("ui/btn_primary.png");
        btnPatch = new NinePatch(btnTex, 56, 56, 50, 58);

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Roboto-Medium.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.minFilter = Texture.TextureFilter.Linear;
        params.magFilter = Texture.TextureFilter.Linear;
        int h = Gdx.graphics.getHeight();
        params.size = Math.max(20, (int) (h * 0.05f));
        buttonFont = generator.generateFont(params);
        buttonFont.setUseIntegerPositions(false);
        params.size = Math.max(14, (int) (h * 0.032f));
        smallFont = generator.generateFont(params);
        smallFont.setUseIntegerPositions(false);
        generator.dispose();
        layout = new GlyphLayout();

        playBounds = new Rectangle();
        leaderboardBounds = new Rectangle();
        nameFieldBounds = new Rectangle();
        saveBounds = new Rectangle();

        Preferences prefs = Gdx.app.getPreferences(GameConstants.PREFS_NAME);
        playerName = prefs.getString(GameConstants.PREF_PLAYER_NAME, "");
        nameSaved = !playerName.isEmpty();
    }

    public void render(SpriteBatch batch) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        float titleHeight = screenHeight * 0.22f;
        float titleWidth = titleHeight * (title.getWidth() / (float) title.getHeight());
        if (titleWidth > screenWidth * 0.8f) {
            titleWidth = screenWidth * 0.8f;
            titleHeight = titleWidth * (title.getHeight() / (float) title.getWidth());
        }

        float btnHeight = screenHeight * 0.14f;
        float btnWidth = Math.min(btnHeight * 3.4f, screenWidth * 0.7f);

        float rowHeight = btnHeight * 0.42f;
        float saveBtnWidth = btnWidth * 0.26f;
        float rowGap = btnWidth * 0.03f;
        float nameFieldWidth = btnWidth - saveBtnWidth - rowGap;

        float titleSpacing = btnHeight * 0.14f;
        float nameRowSpacing = btnHeight * 0.22f;
        float btnSpacing = btnHeight * 0.14f;
        float totalHeight = titleHeight + titleSpacing + rowHeight + nameRowSpacing
            + btnHeight + btnSpacing + btnHeight;
        float startY = (screenHeight + totalHeight) / 2f;

        batch.begin();

        // Title
        float currentY = startY - titleHeight;
        float titleX = (screenWidth - titleWidth) / 2f;
        float shadowOffset = titleHeight * 0.04f;
        batch.setColor(0, 0, 0, 0.4f);
        batch.draw(title, titleX + shadowOffset, currentY - shadowOffset, titleWidth, titleHeight);
        batch.setColor(1, 1, 1, 1f);
        batch.draw(title, titleX, currentY, titleWidth, titleHeight);

        // Name row: field + SAVE
        float btnX = (screenWidth - btnWidth) / 2f;
        currentY -= (titleSpacing + rowHeight);
        float rowX = btnX;
        float saveBtnX = rowX + nameFieldWidth + rowGap;

        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(fieldTex, rowX, currentY, nameFieldWidth, rowHeight);

        saveButtonFlashDuration -= Gdx.graphics.getDeltaTime();
        boolean isFlashing = saveButtonFlashDuration > 0;
        if (isFlashing) batch.setColor(0.33f, 0.78f, 0.45f, 1f);
        batch.draw(btnTex, saveBtnX, currentY, saveBtnWidth, rowHeight);
        batch.setColor(1f, 1f, 1f, 1f);

        float rowTextY = currentY + (rowHeight + smallFont.getCapHeight()) / 2f;
        boolean empty = playerName.isEmpty();
        if (empty) smallFont.setColor(0.45f, 0.50f, 0.55f, 1f);
        else smallFont.setColor(0.08f, 0.20f, 0.26f, 1f);
        smallFont.draw(batch, empty ? "Enter a name to play..." : playerName, rowX + rowHeight * 0.3f, rowTextY);
        drawCentered(batch, smallFont, "SAVE", saveBtnX + saveBtnWidth / 2f, rowTextY, 1f, 1f, 1f, 1f);

        nameFieldBounds.set(rowX, currentY, nameFieldWidth, rowHeight);
        saveBounds.set(saveBtnX, currentY, saveBtnWidth, rowHeight);

        // Play button (greyed until a name is saved)
        currentY -= (nameRowSpacing + btnHeight);
        if (!nameSaved) btnPatch.setColor(new Color(0.62f, 0.62f, 0.62f, 1f));
        btnPatch.draw(batch, btnX, currentY, btnWidth, btnHeight);
        btnPatch.setColor(Color.WHITE);
        drawCentered(batch, buttonFont, "PLAY", btnX + btnWidth / 2f,
            currentY + (btnHeight + buttonFont.getCapHeight()) / 2f, 1f, 1f, 1f, nameSaved ? 1f : 0.85f);
        playBounds.set(btnX, currentY, btnWidth, btnHeight);

        // Leaderboard button
        currentY -= (btnSpacing + btnHeight);
        btnPatch.draw(batch, btnX, currentY, btnWidth, btnHeight);
        drawCentered(batch, buttonFont, "LEADERBOARD", btnX + btnWidth / 2f,
            currentY + (btnHeight + buttonFont.getCapHeight()) / 2f, 1f, 1f, 1f, 1f);
        leaderboardBounds.set(btnX, currentY, btnWidth, btnHeight);

        batch.end();
    }

    private void drawCentered(SpriteBatch batch, BitmapFont f, String text, float cx, float y,
                               float r, float g, float b, float a) {
        layout.setText(f, text);
        float x = cx - layout.width / 2f;
        f.setColor(0f, 0f, 0f, a * 0.18f);
        f.draw(batch, text, x + 1.4f, y - 1.4f);
        f.setColor(r, g, b, a);
        f.draw(batch, text, x, y);
    }

    public int getButtonPressed() {
        if (Gdx.input.justTouched()) {
            float x = Gdx.input.getX();
            float y = Gdx.graphics.getHeight() - Gdx.input.getY();

            if (nameSaved && playBounds.contains(x, y)) return 1;
            if (leaderboardBounds.contains(x, y)) return 2;

            if (nameFieldBounds.contains(x, y)) {
                Gdx.input.getTextInput(new Input.TextInputListener() {
                    @Override
                    public void input(String text) {
                        playerName = text.trim();
                    }
                    @Override
                    public void canceled() {}
                }, "Enter your name", playerName, "");
            }

            if (saveBounds.contains(x, y)) {
                Preferences prefs = Gdx.app.getPreferences(GameConstants.PREFS_NAME);
                prefs.putString(GameConstants.PREF_PLAYER_NAME, playerName);
                prefs.flush();
                saveButtonFlashDuration = 0.35f;
                nameSaved = !playerName.isEmpty();
            }
        }
        return 0;
    }

    public String getPlayerName() {
        return playerName;
    }

    private Texture loadLinear(String path) {
        Texture t = new Texture(Gdx.files.internal(path));
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return t;
    }

    public void dispose() {
        title.dispose();
        fieldTex.dispose();
        btnTex.dispose();
        buttonFont.dispose();
        smallFont.dispose();
    }
}
