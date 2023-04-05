/*
 * Copyright (c) 2020. Laurent Réveillère
 */

package fr.ubx.poo.ugarden.go.personage;

import fr.ubx.poo.ugarden.engine.Timer;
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

public class Bee extends GameObject implements Movable{

    private Direction direction;
    private Timer timeMove;
    private int lives;

    public int getLives() {
        return lives;
    }

    public void setLives(int l) { this.lives  += l; }

    public Bee(Game game, Position position) {
        super(game, position);
        this.direction = Direction.DOWN;
        this.lives = 1;
    }

    public Direction getDirection() {
        return direction;
    }


    @Override
    public final boolean canMove(Direction direction) {
        // TO UPDATE
        Position nextPos = direction.nextPosition(getPosition());
        if (nextPos.x() < 0 || nextPos.x() >= game.world().getGrid().width()){
            return false;
        }
        if (nextPos.y() < 0 || nextPos.y() >= game.world().getGrid().height()){
            return false;
        }
        Decor next = game.world().getGrid().get(nextPos);
        if (next instanceof Tree){
            return false;
        }
        return true;
    }

    @Override
    public void doMove(Direction direction) {
        // This method is called only if the move is possible, do not check again
        Position nextPos = direction.nextPosition(getPosition());
        setPosition(nextPos);
    }

    public void update(long now) {
    if(timeMove == null)
        timeMove = new Timer(game.configuration().beeMoveFrequency());
        timeMove.start();
        timeMove.update(now);
        if(!timeMove.isRunning()){
            if (canMove(direction)) {
                doMove(direction);
            } else {
                Direction newDirection = Direction.random();
                if (canMove(newDirection)) {
                    direction = newDirection;
                    doMove(direction);
                }
            }
        }
    }


    @Override
    public void remove() {
        super.remove();

    }
    @Override
    public String toString() {
        return "Bee";
    }


}
