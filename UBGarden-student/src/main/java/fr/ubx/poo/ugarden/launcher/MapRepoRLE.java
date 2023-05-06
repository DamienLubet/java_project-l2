package fr.ubx.poo.ugarden.launcher;

public class MapRepoRLE implements MapRepo{
    @Override
    public MapLevel load(String string){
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
        MapRepoString mapRepoString= new MapRepoString();
        MapLevel level = mapRepoString.load(str);
        return level;
    }
}
