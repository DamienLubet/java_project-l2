package fr.ubx.poo.ugarden.go;


import fr.ubx.poo.ugarden.go.decor.Door;

public interface WalkVisitor {
    default boolean canWalkOn(Door door) { return false; }
}
