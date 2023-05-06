package fr.ubx.poo.ugarden.launcher;

public class MapRepoString implements MapRepo {
    @Override
    public MapLevel load(String name){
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
}
