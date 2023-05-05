package fr.ubx.poo.ugarden.view;

import fr.ubx.poo.ugarden.game.Direction;
import fr.ubx.poo.ugarden.go.GameObject;
import fr.ubx.poo.ugarden.go.decor.Door;
import fr.ubx.poo.ugarden.go.personage.Bee;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

public class SpriteDoor extends Sprite{
    public SpriteDoor(Pane layer, GameObject gameObject) {

        super(layer, null, gameObject);
        updateImage();
    }

    @Override
    public void updateImage() {
        Door door = (Door) getGameObject();
        Image image = getImage();
        if(door.getOpened()) {
            setImage(image);
        }else{
            setImage(image);
        }
    }

    private Image getImage() {
        Door door = (Door) getGameObject();
        if(door.getOpened()){
            return ImageResourceFactory.getInstance().get(ImageResource.DOOR_OPENED);
        }
        return ImageResourceFactory.getInstance().get(ImageResource.DOOR_CLOSED);
    }
}
