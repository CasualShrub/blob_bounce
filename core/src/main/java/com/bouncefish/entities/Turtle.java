package com.bouncefish.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.bouncefish.utils.GameConstants;

import java.util.function.Consumer;

// The turtle crosses the screen like the crab, but instead of a constant horizontal
// speed it swims in bursts: it paddles forward with a strong thrust, then glides and
// slows down before the next stroke. The paddle animation is synced to the burst so the
// forward lunge lines up with the stroke.
public class Turtle extends Creature {
    private static final int FRAME_COUNT = 4;
    private static Animation<TextureRegion> turtleAnimation;

    // Average forward speed carrier. The instantaneous velocity is this value modulated
    // by the stroke profile, so the peak of a paddle is noticeably faster than this.
    private static final float BASE_SPEED = 900;

    // One full paddle-and-glide cycle. Frames loop exactly once per stroke so the visible
    // paddle matches the forward burst.
    private static final float STROKE_PERIOD = 0.9f;
    // Portion of the cycle spent in the power stroke (the thrust); the rest is the glide.
    private static final float STROKE_FRACTION = 0.45f;
    // Residual drift speed (as a fraction of BASE_SPEED) while gliding between strokes.
    private static final float GLIDE_FRACTION = 0.15f;

    private float lastStateTime;

    public Turtle(float spawnTime, float spawnX, float spawnY, float speedMultiplier, Consumer<Creature> movementFunction) {
        this(spawnTime, spawnX, movementFunction);
        this.yPosition = GameConstants.WATER_LEVEL + spawnY;
        this.movementSpeedMultiplier = speedMultiplier;
        this.movementSpeed = BASE_SPEED * movementSpeedMultiplier;
        this.movingLeft = shouldMoveLeft(spawnX);
        this.movementSpeed = movingLeft ? -this.movementSpeed : this.movementSpeed;
    }

    // Default turtle (spawn y of 0, speedMultiplier of 1)
    public Turtle(float spawnTime, float spawnX, Consumer<Creature> movementFunction) {
        this.creatureId = 7;
        this.width = 200;
        this.height = 200;
        this.boundOffsetY = getHeight() * 0.25f;
        this.xPosition = spawnX;
        this.yPosition = GameConstants.WATER_LEVEL;

        this.xVelocity = 700;
        this.yVelocity = 0;
        this.movementSpeedMultiplier = 1;
        this.movementSpeed = BASE_SPEED * movementSpeedMultiplier;
        this.movingLeft = shouldMoveLeft(spawnX);
        this.movementSpeed = movingLeft ? -this.movementSpeed : this.movementSpeed;
        this.movementFunction = movementFunction;
        this.spawnTime = spawnTime;

        setBounds();
    }

    @Override
    protected void setBounds(){
        this.bounds = new Rectangle(getX(), getY() + this.boundOffsetY, getWidth(), getHeight() * 0.5f);
    }

    // Shaped speed profile over a single stroke cycle: a smooth thrust during the power
    // stroke, then a decaying glide. Always non-negative; the direction lives on movementSpeed.
    private static float strokeProfile(float stateTime){
        float phase = (stateTime % STROKE_PERIOD) / STROKE_PERIOD;
        if (phase < STROKE_FRACTION) {
            float p = phase / STROKE_FRACTION; // 0 -> 1 across the power stroke
            return (float) Math.sin(Math.PI * p); // ramps up to peak thrust then eases off
        }
        float g = (phase - STROKE_FRACTION) / (1f - STROKE_FRACTION); // 0 -> 1 across the glide
        return GLIDE_FRACTION * (1f - g); // gentle drift, slowing before the next paddle
    }

    public static void normalMovement(Creature creature){
        float burst = strokeProfile(creature.stateTime);
        creature.xPosition += creature.movementSpeed * burst * Gdx.graphics.getDeltaTime();
    }

    @Override
    public void handleBouncedOn() {
        isBouncedOn = true;
        isBouncable = false;
        float newXVelocity = movingLeft ? -10 : 10;
        setXVelocity(newXVelocity);
        setYVelocity(-800);
        setMovementFunction(Turtle::bouncedOnMovement);
        lastStateTime = stateTime;
    }

    public static void bouncedOnMovement(Creature creature){
        creature.xPosition += creature.xVelocity * creature.movementSpeedMultiplier * Gdx.graphics.getDeltaTime();
        creature.yPosition += creature.yVelocity * creature.movementSpeedMultiplier * Gdx.graphics.getDeltaTime();
        if(!creature.inWater && creature.yPosition <= GameConstants.WATER_LEVEL){
            creature.inWater = true;
            Water.playSplash(creature.xPosition);
        }
    }

    @Override
    public TextureRegion getAnimeFrame(){
        if (isBouncedOn){
            return turtleAnimation.getKeyFrame(lastStateTime, false); // freeze on the frame it was hit
        }
        return turtleAnimation.getKeyFrame(stateTime, true);
    }

    public static void initAnime(){
        TextureRegion[] frames = new TextureRegion[FRAME_COUNT];
        for(int i = 0; i < FRAME_COUNT; i++){
            frames[i] = new TextureRegion(new Texture("creatures/turtle/turtle" + (i + 1) + ".png"));
        }
        // Loop the paddle once per stroke so the animation stays in step with the burst.
        turtleAnimation = new Animation<>(STROKE_PERIOD / FRAME_COUNT, frames);
    }
}
