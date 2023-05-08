/*
 * Copyright (c) 2020. Laurent Réveillère
 */

package fr.ubx.poo.ugarden.go.personage;

import fr.ubx.poo.ugarden.engine.Timer;
import fr.ubx.poo.ugarden.game.*;
import fr.ubx.poo.ugarden.go.GameObject;
import fr.ubx.poo.ugarden.go.Movable;
import fr.ubx.poo.ugarden.go.TakeVisitor;
import fr.ubx.poo.ugarden.go.WalkVisitor;
import fr.ubx.poo.ugarden.go.decor.Decor;
import fr.ubx.poo.ugarden.go.bonus.*;
import fr.ubx.poo.ugarden.go.decor.Door;
import fr.ubx.poo.ugarden.go.decor.Flowers;
import fr.ubx.poo.ugarden.go.decor.Tree;
import fr.ubx.poo.ugarden.launcher.MapEntity;

public class Player extends GameObject implements Movable, TakeVisitor, WalkVisitor {
    private Direction direction;
    private boolean moveRequested = false;
    private int energy;

    private int lives;
    private int diseaselevel;
    private int nbKey;
    private Timer timeEnergy;
    private Timer timeDisease;
    private Timer timeInvincibility;
    private boolean invincible = false;

    private boolean gameWin = false;


    public Player(Game game, Position position) {
        super(game, position);
        this.direction = Direction.DOWN;
        this.lives = game.configuration().playerLives();
        this.energy = game.configuration().playerEnergy();
        this.diseaselevel = 1;
        this.nbKey = 0;
    }



    //Movable function
    public void requestMove(Direction direction) {
        if (direction != this.direction) {
            this.direction = direction;
            setModified(true);
        }
        moveRequested = true;
    }
    @Override
    public final boolean canMove(Direction direction) {
        Position nextPos = direction.nextPosition(getPosition());
        if (nextPos.x() < 0 || nextPos.x() >= game.world().getGrid().width()){
            return false;
        }
        if (nextPos.y() < 0 || nextPos.y() >= game.world().getGrid().height()){
            return false;
        }
        Decor next = game.world().getGrid().get(nextPos);
        if(next instanceof Door && canWalkOn((Door) next)){
            openDoor((Door) next);
        }
        if (!next.walkableBy(this)){
            return false;
        }
        if(this.energy - this.diseaselevel * next.energyConsumptionWalk() < 0){
            return false;
        }
        this.energy = this.energy - this.diseaselevel * next.energyConsumptionWalk();
        return true;
    }

    @Override
    public void doMove(Direction direction) {
        // This method is called only if the move is possible, do not check again
        Position nextPos = direction.nextPosition(getPosition());
        Decor next = game.world().getGrid().get(nextPos);
        setPosition(nextPos);
        if (next != null)
            next.takenBy(this);
    }

    public void openDoor(Door door){
        if(this.nbKey >= 1){
            this.nbKey--;
            door.setOpenedToTrue();
            Level level = (Level) game.world().getGrid();
            level.mapLevel().set(door.getPosition().x(), door.getPosition().y(), MapEntity.DoorNextOpened);
        }
    }
    //Go to the nextLevel when the Player reach a Door
    private void reachDoor() {
        Decor door = game.world().getGrid().get(getPosition());
        if (door instanceof Door) {
            Level level = (Level) game.world().getGrid();
            MapEntity entity = level.mapLevel().get(this.getPosition().x(), this.getPosition().y());
            if (entity == MapEntity.DoorPrevOpened) {
                game.requestSwitchLevel(game.world().currentLevel() -1);
            }
            else{
                game.requestSwitchLevel(game.world().currentLevel() + 1);
            }
        }
    }

    public void update(long now) {
        if (moveRequested) {
            if (canMove(direction)) {
                doMove(direction);
                timeEnergy = null;
                reachDoor();
            }
        }else{
            if(timeEnergy == null)
                timeEnergy = new Timer(game.configuration().energyRecoverDuration());
                timeEnergy.start();
                timeEnergy.update(now);
                if (!timeEnergy.isRunning()) {
                    if (this.energy < game.configuration().playerEnergy()) {
                        this.energy++;
                    }
                }
            if(diseaselevel != 1){
                if(timeDisease == null)
                    timeDisease = new Timer(game.configuration().diseaseDuration());
                    timeDisease.start();
                    timeDisease.update(now);
                    if(!timeDisease.isRunning()){
                        this.diseaselevel--;
                    }
            }
            if(isInvincible()){
                if(timeInvincibility == null)
                    timeInvincibility = new Timer(game.configuration().playerInvincibilityDuration());
                    timeInvincibility.start();
                    timeInvincibility.update(now);
                    if(!timeInvincibility.isRunning()){
                        this.setModified(true);
                        this.invincible = false;
                        timeInvincibility = null;
                    }
            }
        }
        moveRequested = false;
    }

    //TakeVisitor
    @Override
    public void take(Heart heart) {
        setLives(1);
        if(this.getLives() > game.configuration().playerLives()){
            this.lives = game.configuration().playerLives();
        }
        heart.remove();
    }

    @Override
    public void take(Princesse princesse) {
        gameWin = true;
    }

    @Override
    public void take(Apple apple) {
        this.energy = energy + game.configuration().energyBoost();
        if (this.energy > game.configuration().playerEnergy()){
            this.energy = game.configuration().playerEnergy();
        }
        apple.remove();
    }

    @Override
    public void take(PoisonedApple poisonedApple) {
        diseaselevel++;
        poisonedApple.remove();
        timeDisease = null;
    }

    @Override
    public void take(Key key) {
        nbKey++;
        key.remove();
    }


    //WalkVisitor Function
    @Override
    public boolean canWalkOn(Door door){
        return door.getOpened();
    }

    //GETTER
    public Direction getDirection() { return direction; }
    public boolean isInvincible() { return invincible; }
    public int getLives() { return lives; }
    public int getEnergy() { return energy;}
    public int getDiseaselevel() {return diseaselevel;}
    public int getNbKey() {return nbKey;}
    public boolean getGameWin(){ return gameWin;}

    //Setter
    public void setInvincibilityToTrue(){ this.invincible = true;}
    public void setLives(int l) { this.lives += l; }

    @Override
    public String toString() {
        return "Player";
    }


}
