package fr.ubx.poo.ugarden.go;

import fr.ubx.poo.ugarden.go.bonus.*;

public interface TakeVisitor {
    default void take(Heart heart) {}
    default void take(PoisonedApple poisonedApple) {}
    default void take(Apple apple) {}
    default void take(Key key) {}
    default void take(Princesse princesse) {}


}
