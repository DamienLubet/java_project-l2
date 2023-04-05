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

public class Bee extends GameObject implements Movable{

    private Direction direction;
    private boolean moveRequested = true;
    private int lives;

    public int getLives() {
        return lives;
    }

    public void setLives() { this.lives  -= 1; }

    public Bee(Game game, Position position) {
        super(game, position);
        this.direction = Direction.DOWN;
        this.lives = 1;
    }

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

    public void update(long now) {
        if (moveRequested) {
            Direction newDirection;
            do {
                // Générer un nombre aléatoire entre 0 et 3 inclusivement
                int random = (int) (Math.random() * 4);
                // Modifier la direction de l'abeille en fonction du nombre aléatoire
                switch (random) {
                    case 0:
                        newDirection = Direction.UP;
                        break;
                    case 1:
                        newDirection = Direction.DOWN;
                        break;
                    case 2:
                        newDirection = Direction.LEFT;
                        break;
                    case 3:
                        newDirection = Direction.RIGHT;
                        break;
                    default:
                        newDirection = direction; // Utiliser la direction courante en cas d'erreur
                        break;
                }
            } while (!canMove(newDirection)); // Répéter jusqu'à ce qu'une direction valide soit choisie
            direction = newDirection;
            doMove(direction);
        }
        moveRequested = true;
    }



    @Override
    public void doMove(Direction direction) {
        // This method is called only if the move is possible, do not check again
        Position nextPos = direction.nextPosition(getPosition());
        Decor next = game.world().getGrid().get(nextPos);
        setPosition(nextPos);
        if (next != null)
            next.takenBy2(this);
    }



    @Override
    public String toString() {
        return "Bee";
    }


}
