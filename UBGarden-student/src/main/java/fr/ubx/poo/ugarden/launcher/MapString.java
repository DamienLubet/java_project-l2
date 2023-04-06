package fr.ubx.poo.ugarden.launcher;


import fr.ubx.poo.ugarden.game.Game;

import java.io.IOException;
import java.io.Reader;
import java.util.Properties;

public class MapString implements MapRepo {

    final char EOL = 'x';

    @Override
    public MapLevel load(String string) {
        int width;
        int height = 0;
        int size = string.length();
        for (int c = 0; c < size; c++) {
            if (string.charAt(c) == 'x') {
                height++; // nombre de lignes (width)
            }
        }
        width = (string.length() - height) / height;   // nombre de colonnes (height)
        int k = 0;
        MapLevel mapLevel = new MapLevel(width, height);
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                MapEntity t = MapEntity.fromCode(string.charAt(k));
                if (t == null) {
                    throw new MapException("Invalid character at position (\" + i + \",\" + j + \")");
                }
                mapLevel.set(i, j, t);
                k++;
            }
            k++;
        }
        if (k == string.lastIndexOf(string)) {
            throw new MapException("Missing EOL at the end of the string");
        }
        return mapLevel;

    }


}
