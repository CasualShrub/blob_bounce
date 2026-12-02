package com.bouncefish.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.math.Rectangle;
import com.bouncefish.leaderboard.LeaderboardData;
import com.bouncefish.leaderboard.LeaderboardService;
import com.bouncefish.utils.ColorHelper;
import com.bouncefish.utils.GameConstants;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardScreen {

    private static final int MAX_ROWS = 10;

    private Texture defaultPixmapTexture;
    private Texture panelTex, backTex;   // new UI art
    private NinePatch panelPatch;
    private BitmapFont titleFont;
    private BitmapFont rowFont;
    private GlyphLayout glyphLayout; // we need to use to measure string width bc we can't rly know how long the string is without also font information
    private Rectangle backButtonBounds;

    private List<LeaderboardData> leaderboardScoreList;
    private boolean isLoading;

    public LeaderboardScreen() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888); // this is a default pixmap for drawing basic shapes
        pixmap.setColor(1, 1, 1, 1);
        pixmap.fill();
        this.defaultPixmapTexture = new Texture(pixmap);
        pixmap.dispose(); // we can dispose the pixmap now that it's been loaded into a texture

        this.panelTex = loadLinear("ui/dialog_panel.png");
        this.panelPatch = new NinePatch(panelTex, 70, 70, 70, 84);
        this.backTex = loadLinear("ui/btn_primary.png");

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Roboto-Medium.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.minFilter = Texture.TextureFilter.Linear;
        params.magFilter = Texture.TextureFilter.Linear;

        params.size = Math.max(20, (int)(Gdx.graphics.getHeight() / 25f));
        this.titleFont = generator.generateFont(params);
        this.titleFont.setUseIntegerPositions(false);

        params.size = Math.max(12, (int)(Gdx.graphics.getHeight() / 40f));
        this.rowFont = generator.generateFont(params);
        this.rowFont.setUseIntegerPositions(false);

        generator.dispose();
        this.glyphLayout = new GlyphLayout();
        this.backButtonBounds = new Rectangle();
        this.leaderboardScoreList = new ArrayList<>();
    }

    public void refresh(LeaderboardService service) {
        if (service == null) {
            return;
        }
        this.isLoading = true;
        this.leaderboardScoreList.clear();
        service.fetchTopScores(new LeaderboardService.Callback() {
            @Override
            public void onDataRetrieved(final List<LeaderboardData> scores) {
                Gdx.app.postRunnable(new Runnable() {
                    @Override
                    public void run() {
                        leaderboardScoreList = (scores != null) ? scores : new ArrayList<LeaderboardData>();
                        isLoading = false;
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                Gdx.app.postRunnable(new Runnable() {
                    @Override
                    public void run() {
                        isLoading = false;
                    }
                });
            }
        });
    }

    public void render(SpriteBatch batch) {
        float screenWidth = GameConstants.Game_Width;
        float screenHeight = GameConstants.Screen_Height;

        float panelWidth = screenWidth * 0.6f;
        float rowHeight = screenHeight * 0.07f;
        float titleAreaHeight = screenHeight * 0.1f;
        float backBtnHeight = rowHeight * 0.85f;
        float backBtnWidth = panelWidth * 0.3f;
        float padding = screenHeight * 0.03f;

        float panelHeight = padding + titleAreaHeight + (rowHeight * MAX_ROWS) + padding + backBtnHeight + padding;
        float panelX = (screenWidth - panelWidth) / 2f;
        float panelY = (screenHeight - panelHeight) / 2f;

        batch.begin();

        // First render the white dialog panel
        batch.setColor(1f, 1f, 1f, 1f);
        panelPatch.draw(batch, panelX, panelY, panelWidth, panelHeight);

        // Title
        this.glyphLayout.setText(titleFont, "LEADERBOARD");
        this.titleFont.setColor(0.12f, 0.49f, 0.62f, 1f);
        this.titleFont.draw(batch, "LEADERBOARD",
            panelX + (panelWidth - glyphLayout.width) / 2f,
            panelY + panelHeight - padding);

        // Rows
        float rowsStartY = panelY + panelHeight - padding - titleAreaHeight;
        float rowPadX = panelX + padding;
        float rowContentWidth = panelWidth - padding * 2;

        for (int i = 0; i < MAX_ROWS; i++) {
            float rowTop = rowsStartY - i * rowHeight;

            // Alternating row background (light, on the white panel)
            if (i % 2 == 0){
                batch.setColor(1f, 1f, 1f, 0f); // even rows: let the panel show through
            }
            else {
                batch.setColor(0.60f, 0.78f, 0.90f, 0.22f); // odd rows: faint blue band
            }
            batch.draw(defaultPixmapTexture, rowPadX, rowTop - rowHeight, rowContentWidth, rowHeight);

            // Gold / silver / bronze for top 3, dark slate otherwise (readable on white)
            if (i == 0) {
                rowFont.setColor(0.80f, 0.56f, 0.05f, 1f);
            }
            else if (i == 1) {
                rowFont.setColor(0.45f, 0.52f, 0.60f, 1f);
            }
            else if (i == 2) {
                rowFont.setColor(0.66f, 0.42f, 0.20f, 1f);
            }
            else {
                rowFont.setColor(0.12f, 0.24f, 0.31f, 1f);
            }

            float textY = rowTop - (rowHeight - rowFont.getCapHeight()) / 2f;

            String rankIndex = (i + 1) + ".";
            String name;
            String score;

            // Render loading if still fetching from firebase
            if (isLoading) {
                name = i == 0 ? "Loading..." : "";
                score = "";
            } else if (i < leaderboardScoreList.size()) {
                LeaderboardData entry = leaderboardScoreList.get(i);
                if (entry == null) {
                    name = "Missing Name";
                    score = "0";
                } else {
                    name  = entry.name != null ? entry.name : "Missing Name";
                    score = String.valueOf(entry.score);
                }
            } else {
                name = "---";
                score = "---";
            }

            glyphLayout.setText(rowFont, rankIndex);
            rowFont.draw(batch, rankIndex, rowPadX, textY);

            float nameX = rowPadX + glyphLayout.width + padding * 0.5f;
            rowFont.draw(batch, name, nameX, textY);

            glyphLayout.setText(rowFont, score);
            rowFont.draw(batch, score, rowPadX + rowContentWidth - glyphLayout.width, textY);
        }

        // Back button
        float backBtnX = panelX + (panelWidth - backBtnWidth) / 2f;
        float backBtnY = panelY + padding;
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(backTex, backBtnX, backBtnY, backBtnWidth, backBtnHeight);

        this.glyphLayout.setText(rowFont, "BACK");
        this.rowFont.setColor(1f, 1f, 1f, 1f);
        this.rowFont.draw(batch, "BACK",
            backBtnX + (backBtnWidth - this.glyphLayout.width) / 2f,
            backBtnY + (backBtnHeight + this.rowFont.getCapHeight()) / 2f);

        this.backButtonBounds.set(backBtnX, backBtnY, backBtnWidth, backBtnHeight);

        batch.end();
    }

    public boolean isBackPressed() {
        if (Gdx.input.justTouched()) {
            float x = Gdx.input.getX();
            float y = Gdx.graphics.getHeight() - Gdx.input.getY();
            return backButtonBounds.contains(x, y);
        }
        return false;
    }

    private Texture loadLinear(String path) {
        Texture t = new Texture(Gdx.files.internal(path));
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return t;
    }

    public void dispose() {
        defaultPixmapTexture.dispose();
        panelTex.dispose();
        backTex.dispose();
        titleFont.dispose();
        rowFont.dispose();
    }
}
