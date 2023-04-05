/*
 * Copyright (c) 2020. Laurent Réveillère
 */

package fr.ubx.poo.ugarden.go.personage;

import fr.ubx.poo.ugarden.game.Direction;
import fr.ubx.poo.ugarden.game.Game;
import fr.ubx.poo.ugarden.game.Position;
import fr.ubx.poo.ugarden.go.GameObject;
import fr.ubx.poo.ugarden.go.Movable;
import fr.ubx.poo.ugarden.go.TakeVisitor;
import fr.ubx.poo.ugarden.go.WalkVisitor;
import fr.ubx.poo.ugarden.go.decor.Decor;
import fr.ubx.poo.ugarden.go.bonus.*;
import fr.ubx.poo.ugarden.go.decor.Flowers;
import fr.ubx.poo.ugarden.go.decor.Tree;

public class Player extends GameObject implements Movable, TakeVisitor, WalkVisitor {

    private Direction direction;
    private boolean moveRequested = true;
    private int energy;
    private int lives;
    private int diseaselevel;

    private int nbKey;
    public int getLives() {
        return lives;
    }
    public void setLives(int l) { this.lives += l; }
    public int getEnergy() { return energy;}
    public int getDiseaselevel() {return diseaselevel;}
    public int getNbKey() {return nbKey;}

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

    public boolean gameWin(){
        Position pos = this.getPosition();
        Decor next = game.world().getGrid().get(pos);
        if (next != null) {
            Bonus bonus = next.getBonus();
            if (bonus != null) {
                if (bonus instanceof Princesse) {
                    return true;
                }
            }
        }
        return false;
    }
    @Override
    public final boolean canMove(Direction direction) {
        // TO UPDATE
        // Vérifications so that the player can't go out of the grid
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
        if(this.energy - next.energyConsumptionWalk() < 0){
            return false;
        }
        this.energy = this.energy - next.energyConsumptionWalk();
        return true;
    }

    public void update(long now) {
        if (moveRequested) {
            if (canMove(direction)) {
                doMove(direction);
            }
        }
        moveRequested = false;
    }

    public Player(Game game, Position position) {
        super(game, position);
        this.direction = Direction.DOWN;
        this.lives = game.configuration().playerLives();
        this.energy = game.configuration().playerEnergy();
        this.diseaselevel = 0;
        this.nbKey = 0;
    }

    @Override
    public void take(Heart heart) {
        setLives(1);
    System.out.println("I am taking the heart, I should do something ...");
    }

    public void take(Princesse princesse) {
        System.out.println("I am saving the princess, I should do something ...");
    }

    public void take(Apple apple) {
        System.out.println("I am eating an apple, I recover 50 energy ...");
    }

    public void take(PoisonedApple poisonedApple) {
        diseaselevel++;
        System.out.println("I am eating a poisoned apple, I should do something ...");
    }

    public void take(Key key) {
        nbKey++;
        System.out.println("I am taking the key, I can open the door ...");
    }
    //public void kill(Bee bee){
       // if(this.getPosition() == bee.getPosition()){
       //     bee.takenBy(this);
       // }
   // }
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
