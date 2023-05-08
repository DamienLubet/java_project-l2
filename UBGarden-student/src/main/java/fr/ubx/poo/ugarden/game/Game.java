package fr.ubx.poo.ugarden.game;

import fr.ubx.poo.ugarden.go.decor.Decor;
import fr.ubx.poo.ugarden.go.personage.Bee;
import fr.ubx.poo.ugarden.go.personage.Player;

import java.util.ArrayList;
import java.util.List;


public class Game {

    private final Configuration configuration;
    public Configuration configuration() {
        return configuration;
    }

    private final World world;
    private final Player player;
    private final ArrayList bees;

    private boolean switchLevelRequested = false;
    private int switchLevel;

    public Game(World world, Configuration configuration, Position playerPosition, List<Position> beesPositions) {
        this.configuration = configuration;
        this.world = world;
        player = new Player(this, playerPosition);
        bees = new ArrayList<>();
        for (Position pos : beesPositions) {
            bees.add(new Bee(this, pos));
        }
    }

    //GETTER
    public Player getPlayer() {return this.player;}
    public ArrayList<Bee> getBeeList() {
        return bees;
    }

    //Setter
    public void setBeeList() {
        bees.clear();
        Level level = (Level) this.world().getGrid();
        for (Position pos : level.mapLevel().getBeesPositions(this.world().currentLevel())) {
            bees.add(new Bee(this, pos));
        }
    }


    public World world() {
        return world;
    }

    public boolean isSwitchLevelRequested() {
        return switchLevelRequested;
    }

    public int getSwitchLevel() {
        return switchLevel;
    }

    public void requestSwitchLevel(int level) {
        this.switchLevel = level;
        switchLevelRequested = true;

    }

    public void clearSwitchLevel() {
        switchLevelRequested = false;
    }



}
