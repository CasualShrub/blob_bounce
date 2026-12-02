package com.bouncefish.entities.spawndata;

import com.bouncefish.entities.Creature;
import com.bouncefish.entities.Turtle;
import com.bouncefish.utils.GameConstants;

import java.util.function.Consumer;

public class TurtleSpawnData extends CreatureSpawnData<Turtle> {

    public TurtleSpawnData(float spawnTime, float spawnX){
        super(spawnTime, spawnX, GameConstants.WATER_LEVEL, 1, Turtle::normalMovement);
    }

    public TurtleSpawnData(float spawnTime, float spawnX, float speedMultiplier){
        super(spawnTime, spawnX, GameConstants.WATER_LEVEL, speedMultiplier, Turtle::normalMovement);
    }

    public TurtleSpawnData(float spawnTime, float spawnX, Consumer<Creature> movementFunction){
        super(spawnTime, spawnX, GameConstants.WATER_LEVEL, 1, movementFunction);
    }

    public TurtleSpawnData(float spawnTime, float spawnX, float spawnY, float speedMultiplier, Consumer<Creature> movementFunction) {
        super(spawnTime, spawnX, spawnY, speedMultiplier, movementFunction);
    }

    @Override
    public Turtle createInstance() {
        return new Turtle(this.spawnTime,
            this.spawnX,
            this.spawnY,
            this.speedMultiplier,
            this.movementFunction
        );
    }
}
