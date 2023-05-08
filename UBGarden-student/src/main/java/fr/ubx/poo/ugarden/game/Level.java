package fr.ubx.poo.ugarden.game;

import fr.ubx.poo.ugarden.go.bonus.*;
import fr.ubx.poo.ugarden.go.decor.ground.Carrots;
import fr.ubx.poo.ugarden.go.decor.Flowers;
import fr.ubx.poo.ugarden.go.decor.ground.Grass;
import fr.ubx.poo.ugarden.go.decor.*;
import fr.ubx.poo.ugarden.go.decor.ground.Land;
import fr.ubx.poo.ugarden.go.personage.Bee;
import fr.ubx.poo.ugarden.launcher.MapEntity;
import fr.ubx.poo.ugarden.launcher.MapLevel;

import java.util.*;

public class Level implements Map {

    private final int level;
    private final int width;

    private final int height;
    private final Game game;
    private final MapLevel entities;

    private final java.util.Map<Position, Decor> decors = new HashMap<>();

    public Level(Game game, int level, MapLevel entities) {
        this.game = game;
        this.level = level;
        this.entities = entities;
        this.width = entities.width();
        this.height = entities.height();
        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j++) {
                Position position = new Position(level, i, j);
                MapEntity mapEntity = entities.get(i, j);
                switch (mapEntity) {
                    case Bee:

                    case Grass:
                        decors.put(position, new Grass(position));
                        break;
                    case Tree:
                        decors.put(position, new Tree(position));
                        break;
                    case Heart: {
                        Decor grass = new Grass(position);
                        grass.setBonus(new Heart(position, grass));
                        decors.put(position, grass);
                        break;
                    }
                    case Princess: {
                        Decor grass = new Grass(position);
                        grass.setBonus(new Princesse(position, grass));
                        decors.put(position, grass);
                        break;
                    }
                    case Apple: {
                        Decor grass = new Grass(position);
                        grass.setBonus(new Apple(position, grass));
                        decors.put(position, grass);
                        break;
                    }
                    case Flowers: {
                        decors.put(position, new Flowers(position));
                        break;
                    }
                    case Land: {
                        decors.put(position, new Land(position));
                        break;
                    }
                    case PoisonedApple: {
                        Decor grass = new Grass(position);
                        grass.setBonus(new PoisonedApple(position, grass));
                        decors.put(position, grass);
                        break;
                    }
                    case Carrots: {
                        decors.put(position, new Carrots(position));
                        break;
                    }
                    case DoorNextClosed:{
                        Door doorClose = new Door(position);
                        decors.put(position, doorClose);
                        if (doorClose.getOpened()){
                            entities.set(i, j, MapEntity.DoorNextOpened);
                        }
                        break;}
                    case DoorNextOpened:
                    case DoorPrevOpened: {
                        Door doorOpened = new Door(position);
                        doorOpened.setOpenedToTrue();
                        decors.put(position, doorOpened);
                        break;
                    }
                    case Key: {
                        Decor grass = new Grass(position);
                        grass.setBonus(new Key(position, grass));
                        decors.put(position, grass);
                        break;
                    }
                    default:
                        throw new RuntimeException("EntityCode " + mapEntity.name() + " not processed");
                }
            }
    }

    @Override
    public int width() {
        return this.width;
    }

    @Override
    public int height() {
        return this.height;
    }

    public Decor get(Position position) {
        return decors.get(position);
    }

    @Override
    public void remove(Position position) {
        decors.remove(position);
    }

    public Collection<Decor> values() {
        return decors.values();
    }


    @Override
    public boolean inside(Position position) {
        return position.level() == level && position.x() >= 0 && position.x() < width && position.y() >= 0 && position.y() < height;
    }

    @Override
    public void set(Position position, Decor decor) {
        if (!inside(position))
            throw new IllegalArgumentException("Illegal Position");
        if (decor != null)
            decors.put(position, decor);
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public MapLevel mapLevel() {
        return entities;
    }

    public Position doorToReach() {
        for (int i = 0; i < this.width; i++)
            for (int j = 0; j < this.height; j++) {
                Position position = new Position(level, i, j);
                Position playerPosition = game.getPlayer().getPosition();
                MapEntity mapEntity = entities.get(i, j);
                if(playerPosition.level() < position.level() && mapEntity == MapEntity.DoorPrevOpened){
                    return position;
                }
                else if(playerPosition.level() > position.level() && mapEntity == MapEntity.DoorNextOpened){
                    return position;
                }
            }
        return null;
    }
}
