package fr.ubx.poo.ugarden.go.decor;

import fr.ubx.poo.ugarden.game.Position;

public class Door extends Decor{
    private boolean isOpened = false;
    public Door(Position position) {
        super(position);
    }

    public void setOpenedToTrue(){
        this.isOpened = true;
        this.setModified(true);
    }
    public boolean getOpened() { return this.isOpened;}

}
