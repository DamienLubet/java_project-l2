package fr.ubx.poo.ugarden.launcher;

import fr.ubx.poo.ugarden.game.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class GameLauncher {

    private static class LoadSingleton {
        static final GameLauncher INSTANCE = new GameLauncher();
    }

    private GameLauncher() {
    }

    public static GameLauncher getInstance() {
        return LoadSingleton.INSTANCE;
    }

    private int integerProperty(Properties properties, String name, int defaultValue) {
        return Integer.parseInt(properties.getProperty(name, Integer.toString(defaultValue)));
    }

    private boolean booleanProperty(Properties properties, String name, boolean defaultValue) {
        return Boolean.parseBoolean(properties.getProperty(name, Boolean.toString(defaultValue)));
    }

    private Configuration getConfiguration(Properties properties) {

        // Load parameters
        int playerLives = integerProperty(properties, "playerLives", 5);
        int playerInvincibilityDuration = integerProperty(properties, "playerInvincibilityDuration", 4);
        int beeMoveFrequency = integerProperty(properties, "beeMoveFrequency", 1);
        int playerEnergy = integerProperty(properties, "playerEnergy", 100);
        int energyBoost = integerProperty(properties, "energyBoost", 50);
        int energyRecoverDuration = integerProperty(properties, "energyRecoverDuration", 5);
        int diseaseDuration = integerProperty(properties, "diseaseDuration", 5);

        return new Configuration(playerLives, playerEnergy, energyBoost, playerInvincibilityDuration, beeMoveFrequency, energyRecoverDuration, diseaseDuration);
    }

    public Game load() {
        Properties emptyConfig = new Properties();
        MapLevel mapLevel = new MapLevelDefault();
        Position playerPosition = mapLevel.getPlayerPosition();
        if (playerPosition == null)
            throw new RuntimeException("Player not found");
        List<Position> beePositions = mapLevel.getBeesPositions(1);
        if (beePositions == null)
            throw new RuntimeException("Bee not found");
        Configuration configuration = getConfiguration(emptyConfig);
        WorldLevels world = new WorldLevels(1);
        Game game = new Game(world, configuration, playerPosition, beePositions);
        Map level = new Level(game, 1, mapLevel);
        world.put(1, level);
        return game;
    }

    public Game loadFromFile(File in) throws IOException {
        Properties properties = new Properties();
        Reader reader = null;
        Game game;
        try {
            reader = new FileReader(in);
            properties.load(reader);
            int numberOfLevels = Integer.parseInt(properties.getProperty("levels"));
            List<MapLevel> mapLevels = new ArrayList<>();
            boolean compression = Boolean.parseBoolean(properties.getProperty("compression"));
            MapLevel map;
            for (int i = 1; i <= numberOfLevels; i++) {
                if (!compression) {
                    MapRepoString mapRepoString = new MapRepoString();
                    map = mapRepoString.load(properties.getProperty("level" + Integer.toString(i)));
                    mapLevels.add(map);
                } else {
                    MapRepoRLE mapRepoRLE = new MapRepoRLE();
                    map = mapRepoRLE.load(properties.getProperty("level" + Integer.toString(i)));
                    mapLevels.add(map);
                }
            }
                WorldLevels world = new WorldLevels(numberOfLevels);
                Position playerPosition = mapLevels.get(0).getPlayerPosition();
                List<Position> beePositions = mapLevels.get(0).getBeesPositions(1);
                Configuration configuration = getConfiguration(properties);
                game = new Game(world, configuration, playerPosition, beePositions);
            //Set level of the game
            mapLevels.forEach(mapLevel -> {
                int levelNumber = mapLevels.indexOf(mapLevel) + 1;
                Level level = new Level(game, levelNumber, mapLevel);
                world.put(levelNumber, level);
            });
            } catch(IOException e){
                throw new RuntimeException(e);
            } catch(NumberFormatException e){
                throw new RuntimeException(e);
            }
        return game;
    }
}
