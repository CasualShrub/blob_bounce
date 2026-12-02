package com.bouncefish.gameplay;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.JsonReader;
import com.bouncefish.entities.Crab;
import com.bouncefish.entities.JellyFish;
import com.bouncefish.entities.Mackerel;
import com.bouncefish.entities.Marlin;
import com.bouncefish.entities.OceanSunfish;
import com.bouncefish.entities.OrdinaryFish;
import com.bouncefish.entities.Shark;
import com.bouncefish.entities.Turtle;
import com.bouncefish.entities.spawndata.*;
import com.bouncefish.utils.GameConstants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// This class holds all the data of enemies that will spawn in the game
public class WaveRegistry {
    private static final float LEFT_SPAWN_X = -200;
    private static float RIGHT_SPAWN_X = GameConstants.Game_Width;

    // Key: Round to spawn waves. 0 based
    // Value: Wave Data
    private static Map<Integer, Wave> activeWaveList = new HashMap<>();

    // Key: Wave Difficulty (Scales with points/time). 0 based
    // Values: ArrayList of wave data that the spawner can randomly choose from
    private static Map<Integer, ArrayList<Wave>> waveData = new HashMap<>();

    // This is where we define all wave data
//    public static void prepareInitialWaves(){
//        // Generate all waves??
//        // TODO: consider batching them
//        for (int i = 0; i < GameConstants.MAXIMUM_HARDCODED_WAVES; i++){
//            activeWaveList.put(i, getRandomWaveForRound(i));
//        }
//    }
    public static void prepareInitialWaves(){
        // We preload 30 waves first
        for (int i = 0; i < GameConstants.ENDLESS_START_WAVE; i++){
            activeWaveList.put(i, getRandomWaveForRound(i));
        }
    }

    // It is important to know the round before choosing from the pool
    private static Wave getRandomWaveForRound(int currentRound){
        int difficulty = getDifficultyForRound(currentRound);
        ArrayList<Wave> wavePool = waveData.get(difficulty); // Get the current difficulty waves
        int waveIndex = MathUtils.random((wavePool.size() - 1)); // -1 Because GDX random is right-inclusive
        return wavePool.remove(waveIndex);
    }

    public static void resetWaveRegistry(){
        activeWaveList.clear();
        waveData.clear();
    }

//    public static void generateWaves(){
//        ArrayList<Wave> easyWaves = new ArrayList<>();
//
//        // Java and LibGDX are code-centric, so we can't quite make visual ScriptableObjects like in Unity
//        // Which means we manually define all wave data here!
//
//        Wave wave1 = new Wave(9f);
//        wave1.add(new OceanSunfishSpawnData(0f,RIGHT_SPAWN_X,GameConstants.Screen_Height/2,1 ,OceanSunfish::normalMovement));
//        wave1.add(new OceanSunfishSpawnData(0f,LEFT_SPAWN_X,GameConstants.Screen_Height/2,1 ,OceanSunfish::normalMovement));
//        wave1.add(new MackerelSpawnData(0f,GameConstants.Game_Width - 50F,GameConstants.Game_Width/2 -100, 1, OrdinaryFish::parabolicMotion));
//        wave1.add(new MackerelSpawnData(0f,50F,GameConstants.Game_Width/2 + 100, 1, OrdinaryFish::parabolicMotion));
//        wave1.add(new CrabSpawnData(1f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave1.add(new CrabSpawnData(2.5f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave1.add(new CrabSpawnData(4f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave1.add(new CrabSpawnData(5.8f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave1.add(new CrabSpawnData(7f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave1.add(new CrabSpawnData(8f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave1.add(new CrabSpawnData(8.2f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave1.add(new CrabSpawnData(9f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave1.add(new SharkSpawnData(1F,RIGHT_SPAWN_X,true, 1, Shark::swim));
//        wave1.add(new JellyfishSpawnData(1f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));
//        wave1.add(new JellyfishSpawnData(1.5f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        wave1.add(new JellyfishSpawnData(2f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        wave1.add(new JellyfishSpawnData(2.5f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        wave1.add(new CrabSpawnData(12f, RIGHT_SPAWN_X, 0, 1.5f, Crab::normalMovement));
//        wave1.add(new MarlinSpawnData(1f, LEFT_SPAWN_X, Marlin::normalMovement));
//        easyWaves.add(wave1);
//
//        Wave wave2 = new Wave(6f);
//        wave2.add(new CrabSpawnData(0f, LEFT_SPAWN_X, 0, 1.5f, Crab::normalMovement));
//        wave2.add(new CrabSpawnData(1.3f, RIGHT_SPAWN_X, 0, 1.5f, Crab::normalMovement));
//        wave2.add(new CrabSpawnData(3f, LEFT_SPAWN_X, 0, 1.5f, Crab::normalMovement));
//        wave2.add(new CrabSpawnData(3.3f, RIGHT_SPAWN_X, 0, 1.7f, Crab::normalMovement));
//        wave2.add(new CrabSpawnData(5.7f, LEFT_SPAWN_X, 0, 1.5f, Crab::normalMovement));
//        wave2.add(new CrabSpawnData(5f, RIGHT_SPAWN_X, 0, 1.3f, Crab::normalMovement));
//        wave2.add(new CrabSpawnData(7f, LEFT_SPAWN_X, 0, 1.2f, Crab::normalMovement));
//        wave2.add(new CrabSpawnData(6f, RIGHT_SPAWN_X, 0, 1.5f, Crab::normalMovement));
//        wave2.add(new JellyfishSpawnData(1f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));
//        wave2.add(new JellyfishSpawnData(1.5f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        wave2.add(new JellyfishSpawnData(2f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        wave2.add(new JellyfishSpawnData(2.5f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        easyWaves.add(wave2);
//
//        Wave wave3 = new Wave(6f);
//        wave3.add(new MackerelSpawnData(0f,LEFT_SPAWN_X, RIGHT_SPAWN_X, 1, OrdinaryFish::parabolicMotion));
//        wave3.add(new MackerelSpawnData(1f,LEFT_SPAWN_X, RIGHT_SPAWN_X, 1, OrdinaryFish::parabolicMotion));
//        wave3.add(new MackerelSpawnData(2f,LEFT_SPAWN_X, RIGHT_SPAWN_X, 1, OrdinaryFish::parabolicMotion));
//        wave3.add(new MackerelSpawnData(3f,LEFT_SPAWN_X, RIGHT_SPAWN_X, 1, OrdinaryFish::parabolicMotion));
//        wave3.add(new MackerelSpawnData(4f,LEFT_SPAWN_X, RIGHT_SPAWN_X, 1, OrdinaryFish::parabolicMotion));
//        wave3.add(new MackerelSpawnData(5f,LEFT_SPAWN_X, RIGHT_SPAWN_X, 1, OrdinaryFish::parabolicMotion));
//        wave3.add(new JellyfishSpawnData(1f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));
//        wave3.add(new JellyfishSpawnData(1.5f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        wave3.add(new JellyfishSpawnData(2f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        wave3.add(new JellyfishSpawnData(2.5f, LEFT_SPAWN_X, 300, 1.2f, JellyFish::jellyFishLeftToRightMovement));//for testing
//        wave3.add(new CrabSpawnData(6f, LEFT_SPAWN_X, 0, 1.2f, Crab::normalMovement));
//        easyWaves.add(wave3);
//
//        // Crab parade: crabs march in from alternating sides at a steady 1.5s cadence
//        Wave wave4 = new Wave(8.5f);
//        wave4.add(new CrabSpawnData(0f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave4.add(new CrabSpawnData(2.5f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave4.add(new CrabSpawnData(4f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave4.add(new CrabSpawnData(5.5f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave4.add(new CrabSpawnData(7f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave4.add(new CrabSpawnData(8.5f, RIGHT_SPAWN_X, Crab::normalMovement));
//        easyWaves.add(wave4);
//
//        Wave wave5 = new Wave(7f);
//        wave5.add(new MackerelSpawnData(0f, LEFT_SPAWN_X, RIGHT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave5.add(new MackerelSpawnData(1.3f, RIGHT_SPAWN_X, LEFT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave5.add(new MackerelSpawnData(3f, LEFT_SPAWN_X, RIGHT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave5.add(new MackerelSpawnData(4.2f, RIGHT_SPAWN_X, LEFT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave5.add(new MackerelSpawnData(5.3f, LEFT_SPAWN_X, RIGHT_SPAWN_X, 1.1f, OrdinaryFish::parabolicMotion));
//        wave5.add(new MackerelSpawnData(7f, RIGHT_SPAWN_X, LEFT_SPAWN_X, 1.1f, OrdinaryFish::parabolicMotion));
//        easyWaves.add(wave5);
//
//        Wave wave6 = new Wave(8.5f);
//        wave6.add(new CrabSpawnData(0f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave6.add(new MackerelSpawnData(1.0f, RIGHT_SPAWN_X, LEFT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave6.add(new CrabSpawnData(2f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave6.add(new MackerelSpawnData(3.5f, LEFT_SPAWN_X, RIGHT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave6.add(new CrabSpawnData(5f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave6.add(new MackerelSpawnData(6f, RIGHT_SPAWN_X, LEFT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave6.add(new CrabSpawnData(8.5f, RIGHT_SPAWN_X, Crab::normalMovement));
//        easyWaves.add(wave6);
//
//        Wave wave7 = new Wave(6.2f);
//        wave7.add(new CrabSpawnData(0f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave7.add(new CrabSpawnData(1f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave7.add(new CrabSpawnData(1.7f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave7.add(new CrabSpawnData(2.4f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave7.add(new CrabSpawnData(2.6f, RIGHT_SPAWN_X, 0, 1.3f, Crab::normalMovement));
//        wave7.add(new CrabSpawnData(3.5f, LEFT_SPAWN_X, 0, 1.2f, Crab::normalMovement));
//        wave7.add(new CrabSpawnData(4.5f, RIGHT_SPAWN_X, 0, 1.2f, Crab::normalMovement));
//        wave7.add(new CrabSpawnData(6f, LEFT_SPAWN_X, 0, 1.4f, Crab::normalMovement));
//        wave7.add(new CrabSpawnData(6.2f, RIGHT_SPAWN_X, 0, 1.4f, Crab::normalMovement));
//        easyWaves.add(wave7);
//
//        Wave wave8 = new Wave(8.5f);
//        wave8.add(new MackerelSpawnData(0f, LEFT_SPAWN_X, RIGHT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave8.add(new MackerelSpawnData(1.3f, RIGHT_SPAWN_X, LEFT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave8.add(new MackerelSpawnData(2.7f, LEFT_SPAWN_X, RIGHT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave8.add(new MackerelSpawnData(4f, RIGHT_SPAWN_X, LEFT_SPAWN_X, 1f, OrdinaryFish::parabolicMotion));
//        wave8.add(new CrabSpawnData(4f, LEFT_SPAWN_X, Crab::normalMovement));
//        wave8.add(new CrabSpawnData(5.5f, RIGHT_SPAWN_X, Crab::normalMovement));
//        wave8.add(new CrabSpawnData(6.5f, LEFT_SPAWN_X, 0, 1.2f, Crab::normalMovement));
//        wave8.add(new CrabSpawnData(8f, RIGHT_SPAWN_X, 0, 1.2f, Crab::normalMovement));
//        wave8.add(new CrabSpawnData(8.5f, LEFT_SPAWN_X, 0, 1.3f, Crab::normalMovement));
//        easyWaves.add(wave8);
//
//        waveData.put(0, easyWaves);
//    }

public static void generateWaves() {
//TODO: make every coordinate value explicit floats? Or use offsets only?

    ArrayList<Wave> easyWaves = loadWavesFromFile("waves_easy_ver2.json");
    //ArrayList<Wave> easyWaves = loadWavesFromFile("waves_easy_test.json"); //this is only a small test file
    waveData.put(0, easyWaves);

    ArrayList<Wave> mediumWaves = loadWavesFromFile("waves_medium.json");
    //ArrayList<Wave> mediumWaves = loadWavesFromFile("waves_medium.json"); //this is only a small test file
    waveData.put(1, mediumWaves);

    ArrayList<Wave> hardWaves = loadWavesFromFile("waves_hard.json");
    //ArrayList<Wave> hardWaves = loadWavesFromFile("waves_hard_test.json"); //this is a test file filled with sharks and jellyfish
    waveData.put(2, hardWaves);

    }

    private static ArrayList<Wave> loadWavesFromFile(String filePath) {
        ArrayList<Wave> wavesList = new ArrayList<>();

        FileHandle file = Gdx.files.internal(filePath);

        JsonReader reader = new JsonReader();
        JsonValue waves = reader.parse(file);

        for (JsonValue waveJson : waves) {

            float duration = waveJson.getFloat("duration");
            Wave wave = new Wave(duration);

            JsonValue spawns = waveJson.get("spawns");

            for (JsonValue spawn : spawns) {

                String type = spawn.getString("type");
                float time = spawn.getFloat("time");
                float speedMultiplier = spawn.getFloat("speedMultiplier", 1f);

                switch (type) {
                    case "Crab":
                        float crabX = resolveConstant(spawn.getString("x"));
                        float crabY = spawn.getFloat("y", GameConstants.WATER_LEVEL);

                        wave.add(new CrabSpawnData(time, crabX, crabY, speedMultiplier, Crab::normalMovement));
                        break;

                    case "Turtle":
                        float turtleX = resolveConstant(spawn.getString("x"));
                        float turtleY = spawn.getFloat("y", GameConstants.WATER_LEVEL);

                        wave.add(new TurtleSpawnData(time, turtleX, turtleY, speedMultiplier, Turtle::normalMovement));
                        break;

                    case "Mackerel":
                        float startX = resolveConstant(spawn.getString("startX"));
                        startX /= spawn.getFloat("startXDivide", 1f);
                        startX += spawn.getFloat("startXOffset", 0f);

                        float targetX = resolveConstant(spawn.getString("targetX"));
                        targetX /= spawn.getFloat("targetXDivide", 1f);
                        targetX += spawn.getFloat("targetXOffset", 0f);

                        wave.add(new MackerelSpawnData(
                            time,
                            startX,
                            targetX,
                            speedMultiplier,
                            OrdinaryFish::parabolicMotion
                        ));
                        break;

                    case "OceanSunfish":
                        float sunfishX = resolveConstant(spawn.getString("x"));
                        float sunfishY = resolveConstant(spawn.getString("y"));
                        sunfishY /= spawn.getFloat("yDivide", 1f);
                        sunfishY += spawn.getFloat("yOffset", 0f);

                        wave.add(new OceanSunfishSpawnData(
                            time,
                            sunfishX,
                            sunfishY,
                            speedMultiplier,
                            OceanSunfish::normalMovement
                        ));
                        break;

                    case "Shark":
                        String value = spawn.getString("movingLeft");
                        boolean flag = Boolean.parseBoolean(value);
                        float sharkX = resolveConstant(spawn.getString("x"));

                        wave.add(new SharkSpawnData(
                            time,
                            sharkX,
                            flag,
                            speedMultiplier,
                            Shark::swim
                        ));
                        break;

                    case "Jellyfish":
                        float jellyX = resolveConstant(spawn.getString("x"));
                        float jellyY = spawn.getFloat("y");

                        wave.add(new JellyfishSpawnData(
                            time,
                            jellyX,
                            jellyY,
                            speedMultiplier,
                            JellyFish::jellyFishLeftToRightMovement
                        ));
                        break;

                    case "Marlin":
                        float marlinX = resolveConstant(spawn.getString("x"));
                        float marlinY = spawn.getFloat("y", GameConstants.WATER_LEVEL);

                        wave.add(new MarlinSpawnData(
                            time,
                            marlinX,
                            marlinY,
                            speedMultiplier,
                            Marlin::normalMovement
                        ));
                        break;

                    default:
                        System.out.println("ERRRRORR: Unknown spawn type: " + type);
                        break;
                }
            }

            wavesList.add(wave);
        }

        return wavesList;
    }

    private static float resolveConstant(String value) {

        switch (value) {
            case "LEFT_SPAWN_X":
                return LEFT_SPAWN_X;
            case "RIGHT_SPAWN_X":
                return RIGHT_SPAWN_X;
            case "GAME_WIDTH":
                return GameConstants.Game_Width;
            case "SCREEN_HEIGHT":
                return GameConstants.Screen_Height;
            default:
                return Float.parseFloat(value);
        }
    }

    // Converts current round to difficulty
    // TODO: Consider moving to a static helper class?
    private static int getDifficultyForRound(int currentWave){
        // If current wave is 5 or less, then it is an easy wave.
//        if (currentWave <= 5) {
//            return 0;
//        }
        if (currentWave < GameConstants.NUMBER_OF_EASY_WAVES){
            return 0;
        }else if (currentWave < GameConstants.NUMBER_OF_EASY_WAVES + GameConstants.NUMBER_OF_MEDIUM_WAVES){
            return 1;
        }
        return 2;
    }

    // If the hard pool gets exhausted we just reload from file. might cause lag spike but not likely
    public static void generateEndlessWaves(int startIndex, int count){
        ArrayList<Wave> hardPool = waveData.get(2);
        if (hardPool == null || hardPool.size() < count){
            hardPool = loadWavesFromFile("waves_hard.json");
            waveData.put(2, hardPool);
        }
        for (int i = 0; i < count; i++){
            int waveIndex = MathUtils.random(hardPool.size() - 1);
            activeWaveList.put(startIndex + i, hardPool.remove(waveIndex));
        }
    }

    // Used exclusively by the CreatureSpawner to generate the current wave
    public static Wave getWave(int waveId){
        return activeWaveList.get(waveId);
    }

    public void populateEasyWaves(){

    }
}
