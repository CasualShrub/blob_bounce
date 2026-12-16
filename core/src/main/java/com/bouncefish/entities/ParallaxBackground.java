package com.bouncefish.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Layered ocean backdrop that matches the artist's mockup.
 *
 * Draw order (back to front):
 *   1. bg1          - static sky gradient + distant sea + horizon
 *   2. clouds       - slow horizontal drift across the sky, wrapping seamlessly
 *   3. island       - a "background popup" resting on the horizon, bobbing gently
 *                     (optional: only drawn if island.png is present)
 *   4. bg2..bg6     - five seamless wave strips, each bobbing up and down AND
 *                     scrolling sideways at its own speed for an endless swell
 *
 * The wave strips are authored to tile horizontally, so each one is drawn as
 * full-width copies that slide left-to-right and wrap forever. Everything is
 * sized from the current screen dimensions each frame so it stays correct on
 * resize.
 */
public class ParallaxBackground {

    /** Drop a seamless island/palm PNG here to bring the island popup back. */
    private static final String ISLAND_PATH = "game_background/island.png";

    private final Texture _sky;
    private final Texture _clouds;
    private final Texture _island; // may be null if the asset isn't present yet

    // Wave strips, ordered back (highest crest) to front (lowest crest).
    private final Texture[] _waves;
    private final float[] _waveAmp;    // vertical bob amplitude, pixels (on a 1080-tall reference)
    private final float[] _waveSpeed;  // radians per second
    private final float[] _wavePhase;  // phase offset so layers don't bob in sync
    private final float[] _waveScroll; // horizontal drift, screen-widths per second (front faster)

    // Native aspect ratio (height / width) of the clouds art.
    private static final float CLOUDS_RATIO = 548f / 2083f;

    // How far up the screen to lift bg1 so its painted horizon sits higher (more
    // sea, less sky). The gap this leaves at the bottom is always covered by the
    // wave strips. Fraction of screen height.
    private static final float HORIZON_LIFT_FRAC = 0.07f;

    private float _time = 0f;

    public ParallaxBackground() {
        _sky = load("game_background/bg1.png");
        _clouds = load("game_background/clouds.png");
        // Island is optional so the game still runs before the asset is re-added.
        _island = Gdx.files.internal(ISLAND_PATH).exists() ? load(ISLAND_PATH) : null;

        _waves = new Texture[]{
                load("game_background/bg2.png"),
                load("game_background/bg3.png"),
                load("game_background/bg4.png"),
                load("game_background/bg5.png"),
                load("game_background/bg6.png"),
        };
        // Back layers bob a little and slowly; front layers bob more and faster.
        _waveAmp   = new float[]{ 6f,  8f,  10f, 13f, 16f };
        _waveSpeed = new float[]{ 0.50f, 0.62f, 0.74f, 0.88f, 1.05f };
        _wavePhase = new float[]{ 0.0f, 1.1f, 2.2f, 3.3f, 4.4f };
        // Back layers drift slowly, front layers faster -> parallax depth.
        _waveScroll = new float[]{ 0.006f, 0.010f, 0.016f, 0.024f, 0.034f };
    }

    private static Texture load(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return t;
    }

    public void update(float delta) {
        _time += delta;
    }

    /**
     * Renders the whole backdrop. Expects to be called between batch.begin()/end().
     */
    public void render(SpriteBatch batch, float screenW, float screenH) {
        batch.setColor(1f, 1f, 1f, 1f);

        // 1. Sky + distant sea base, lifted so the horizon sits higher. The strip
        //    this exposes at the bottom is always covered by the wave layers below.
        batch.draw(_sky, 0, screenH * HORIZON_LIFT_FRAC, screenW, screenH);

        // 2. Drifting clouds across the upper sky.
        float cloudH = screenH * 0.33f;
        float cloudW = cloudH / CLOUDS_RATIO;
        float cloudY = screenH - cloudH - screenH * 0.02f;
        float driftSpeed = screenW * 0.006f; // slow leftward drift, scaled to screen
        float startX = -((_time * driftSpeed) % cloudW);
        for (float x = startX; x < screenW; x += cloudW) {
            batch.draw(_clouds, x, cloudY, cloudW, cloudH);
        }

        // 3. Island popup resting near the horizon, bobbing gently (if present).
        if (_island != null) {
            float islandW = screenW * 0.22f;
            float islandH = islandW * (_island.getHeight() / (float) _island.getWidth());
            float islandX = screenW * 0.58f;
            float islandBob = (float) Math.sin(_time * 0.45f) * (screenH / 1080f) * 7f;
            // Rest its shore down in the wave band so the front strips lap its base.
            float islandBaseY = screenH * 0.34f + islandBob;
            batch.draw(_island, islandX, islandBaseY, islandW, islandH);
        }

        // 4. Parallax wave strips, back to front. Each one bobs up/down AND scrolls
        //    sideways at its own speed, giving an endless rolling-wave effect.
        float scale = screenH / 1080f; // amplitudes are authored against a 1080-tall screen
        for (int i = 0; i < _waves.length; i++) {
            float amp = _waveAmp[i] * scale;
            float bob = (float) Math.sin(_time * _waveSpeed[i] + _wavePhase[i]) * amp;
            // Extend the draw below the screen by (amp + margin) so the solid lower
            // part of the strip always covers the bottom edge, even bobbed upward.
            float pad = amp + 30f * scale;
            float drawY = bob - pad;
            float drawH = screenH + pad;

            // Tile full-width copies and slide them left-to-right, wrapping forever.
            float period = screenW;
            float scroll = (_time * _waveScroll[i] * screenW) % period;
            for (float x = scroll - period; x < screenW; x += period) {
                batch.draw(_waves[i], x, drawY, screenW, drawH);
            }
        }

        batch.setColor(1f, 1f, 1f, 1f);
    }

    public void dispose() {
        _sky.dispose();
        _clouds.dispose();
        if (_island != null) {
            _island.dispose();
        }
        for (Texture wave : _waves) {
            wave.dispose();
        }
    }
}
