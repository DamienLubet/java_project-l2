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

        List<Position> beePositions = mapLevel.getBeesPositions();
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
            System.out.println(properties);
            int numberOfLevels = Integer.parseInt(properties.getProperty("levels"));
            List<MapLevel> mapLevels = new ArrayList<>();
            boolean compression = Boolean.parseBoolean(properties.getProperty("compression"));
            MapLevel level;
            for (int i = 1; i <= numberOfLevels; i++) {
                if (!compression) {
                    level = loadString(properties.getProperty("level" + Integer.toString(i)));
                    mapLevels.add(level);
                } else {
                    level = loadRLE(properties.getProperty("level" + Integer.toString(i)));
                    mapLevels.add(level);
                }
            }
                WorldLevels world = new WorldLevels(numberOfLevels);
                Position playerPosition = mapLevels.get(0).getPlayerPosition();
                List<Position> beePositions = mapLevels.get(0).getBeesPositions();
                Configuration configuration = getConfiguration(properties);
                game = new Game(world, configuration, playerPosition, beePositions);
            mapLevels.forEach(mapLevel -> {
                int levelNumber = mapLevels.indexOf(mapLevel) + 1;
                Level level2 = new Level(game, levelNumber, mapLevel);
                world.put(levelNumber, level2);
            });

            } catch(IOException e){
                throw new RuntimeException(e);
            } catch(NumberFormatException e){
                throw new RuntimeException(e);
            }
        return game;
    }


    public MapLevel loadString(String name){
        int width;
        int height =0;
        int size = name.length();
        for(int c = 0; c<size;c++){
            if(name.charAt(c) == 'x'){
                height++; // nombre de lignes (width)
            }
        }
        width = (name.length() -height) / height;   // nombre de colonnes (height)
        int k = 0;
        MapLevel grid = new MapLevel(width, height);
        for(int i = 0;i<height;i++){
            for(int j = 0;j<width;j++){
                MapEntity t = MapEntity.fromCode(name.charAt(k));
                if(t == null){
                    throw new MapException("Invalid character at position (" + i + "," + j + ")");
                }
                grid.set(j,i,t);
                k++;
            }
            k++;
        }
        if(k == name.lastIndexOf(name)){  // dernier indice  // pas sur hein
            throw new MapException("Missing EOL at the end of the string");
        }
        return grid;
    }

    public MapLevel loadRLE(String string){
        String[] interString = string.split("x"); // Split le string dans interString[] en enlevant les x
        int height = interString.length;
        // Décompresse chaque partie splitée de interString, puis l'ajoute dans decompressedString en rajoutant un x ensuite
        StringBuilder decompressedString = new StringBuilder();
        for (int i = 0; i < height; i++) {
            String s = interString[i];
            int tempWidth = s.length(); //Prends la taille de la ligne actuelle
            for (int j = 0; j < tempWidth; j++) {
                char c = s.charAt(j);
                if (Character.isDigit(c)) { // Test si c est un chiffre
                    int count = Character.getNumericValue(c);
                    char prevChar = decompressedString.charAt(decompressedString.length() - 1);
                    decompressedString.append(String.valueOf(prevChar).repeat(Math.max(0, count - 1))); // Ajoute le character précédent le chiffre autant de fois que le chiffre le demande
                } else {
                    decompressedString.append(c);
                }
            }
            if (i < height - 1) { //Ajout de x en fin de ligne
                decompressedString.append('x');
            }
        }
        decompressedString.append('x'); // Ajout de x à la fin du string
        String str = decompressedString.toString();
        MapLevel level = loadString(str);
        return level;
    }
}
