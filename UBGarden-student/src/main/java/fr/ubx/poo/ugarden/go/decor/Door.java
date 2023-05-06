package fr.ubx.poo.ugarden.go.decor;

import fr.ubx.poo.ugarden.game.Level;
import fr.ubx.poo.ugarden.game.Position;
import fr.ubx.poo.ugarden.go.personage.Player;
import fr.ubx.poo.ugarden.launcher.MapEntity;

public class Door extends Decor{
    private boolean isOpened = false;
    public Door(Position position) {
        super(position);
    }

    @Override
    public boolean walkableBy(Player player) {
        if(isOpened){
            return true;
        }
        return false;
    }

    public void setOpenedToTrue(){
        this.isOpened = true;
        this.setModified(true);
    }
    public boolean getOpened() { return this.isOpened;}



}
