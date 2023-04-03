package fr.ubx.poo.ugarden.game;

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
    private final Bee bee;

    //private final ArrayList<Bee> bees;

    private boolean switchLevelRequested = false;
    private int switchLevel;

    public Game(World world, Configuration configuration, Position playerPosition, Position beePosition) {
        this.configuration = configuration;
        this.world = world;
        player = new Player(this, playerPosition);
        bee = new Bee(this,beePosition);
        //bees = new ArrayList<>();
       // bees.add(new Bee(this, beePosition));
    }


    public Player getPlayer() {
        return this.player;
    }

    public Bee getBee() {return this.bee;}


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
