/*
 * Copyright (c) 2020. Laurent Réveillère
 */

package fr.ubx.poo.ugarden.go;


import fr.ubx.poo.ugarden.go.personage.Bee;
import fr.ubx.poo.ugarden.go.personage.Player;

public interface Takeable {
    default void takenBy(Player player) {}

    default void takenBy2(Bee bee) {}
}
