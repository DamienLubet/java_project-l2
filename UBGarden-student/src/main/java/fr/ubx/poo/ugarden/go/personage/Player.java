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
    private boolean moveRequested = true;
    private int energy;
    private Timer timeEnergy;
    private int lives;
    private int diseaselevel;
    private Timer timeDisease;
    private Timer timeInvincibility;
    private boolean invincible = false;
    private int nbKey;
    private boolean gameWin = false;

    public void setInvincibilitytoTrue(){ this.invincible = true;}
    public boolean isInvincible() {
        return invincible;
    }

    public int getLives() {
        return lives;
    }
    public void setLives(int l) { this.lives += l; }
    public int getEnergy() { return energy;}
    public int getDiseaselevel() {return diseaselevel;}
    public int getNbKey() {return nbKey;}
    public boolean getGameWin(){ return gameWin;}

    public Direction getDirection() {
        return direction;
    }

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
        if (next instanceof Tree || next instanceof Flowers){
            return false;
        }
        if(next instanceof Door && !((Door) next).getOpened()){
            if(this.nbKey >= 1){
                this.nbKey--;
                ((Door) next).setOpenedToTrue();
                Level level = (Level) game.world().getGrid();
                level.mapLevel().set(this.getPosition().x(), this.getPosition().y(), MapEntity.DoorNextOpened);
            }
            return false;
            }
        if(this.energy - this.diseaselevel * next.energyConsumptionWalk() < 0){
            return false;
        }
        this.energy = this.energy - this.diseaselevel * next.energyConsumptionWalk();
        return true;
    }

    private boolean prevLevel() {
        Decor door = game.world().getGrid().get(getPosition());
        if (door instanceof Door) {
            Level level = (Level) game.world().getGrid();
            MapEntity entity = level.mapLevel().get(this.getPosition().x(), this.getPosition().y());
            if (entity == MapEntity.DoorPrevOpened) {
                setModified(true);
                return true;
            }
        }
        return false;
    }

    private boolean nextLevel() {
        Decor door = game.world().getGrid().get(getPosition());
        if (door instanceof Door) {
            Level level = (Level) game.world().getGrid();
            MapEntity entity = level.mapLevel().get(this.getPosition().x(), this.getPosition().y());
            if (entity == MapEntity.DoorNextClosed) {
                setModified(true);
                return true;
            }
        }
        return false;
    }

    public void update(long now) {

        if (moveRequested) {
            if (canMove(direction)) {
                doMove(direction);
                timeEnergy = null;
            }
            if(prevLevel()){
                game.requestSwitchLevel(game.world().currentLevel()-1);
            }
            if(nextLevel()){
                game.requestSwitchLevel(game.world().currentLevel()+1);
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

    public Player(Game game, Position position) {
        super(game, position);
        this.direction = Direction.DOWN;
        this.lives = game.configuration().playerLives();
        this.energy = game.configuration().playerEnergy();
        this.diseaselevel = 1;
        this.nbKey = 0;
    }

    @Override
    public void take(Heart heart) {
        setLives(1);
        if(this.getLives() > game.configuration().playerLives()){
            this.lives = game.configuration().playerLives();
        }
        heart.remove();
    }

    public void take(Princesse princesse) {
        gameWin = true;
    }

    public void take(Apple apple) {
        this.energy = energy + game.configuration().energyBoost();
        if (this.energy > game.configuration().playerEnergy()){
            this.energy = game.configuration().playerEnergy();
        }
        apple.remove();

    }

    public void take(PoisonedApple poisonedApple) {
        diseaselevel++;
        poisonedApple.remove();
        timeDisease = null;
    }

    public void take(Key key) {
        nbKey++;
        key.remove();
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

    @Override
    public String toString() {
        return "Player";
    }


}
