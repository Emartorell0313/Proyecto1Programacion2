/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */

public final class Zombie extends Piezas {
    
    public Zombie (int posX, int posY, char color) {
        // ataque 1, vida 1, sin escudo
        super("Zombie", posX, posY, color, 1, 1, 0);
    }

    // No se mueve
    @Override
    public boolean puedeMover(int nuevaX, int nuevaY, Piezas[][] tablero) {
        return false;
    }

    // No tiene especial propio (lo usa la Muerte)
    @Override
    public boolean ejecutarEspecial(Piezas[][] tablero) {
        return false;
    }
    
}