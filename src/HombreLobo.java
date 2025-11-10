/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */

public class HombreLobo extends Piezas {
    
    public HombreLobo(int posX, int posY, char color){
        super("Hombre Lobo", posX,posY, color, 5,4,2);
    }   
     // Se puede mover hasta 2 casillas vacias en cualquier direccion
    @Override
    public boolean puedeMover(int nuevaX, int nuevaY, Piezas[][] tablero) {
        int dx = Math.abs(nuevaX - posX);
        int dy = Math.abs(nuevaY - posY);

        if (dx == 0 && dy == 0) {
            return false;
        }

        if (dx <= 2 && dy <= 2) {
            if (nuevaX >= 0 && nuevaX < tablero[0].length &&
                nuevaY >= 0 && nuevaY < tablero.length &&
                tablero[nuevaY][nuevaX] == null) {
                return true;
            }
        }

        return false;
    }

    // Su especial es el movimiento
    @Override
    public boolean ejecutarEspecial(Piezas[][] tablero) {
        System.out.println("El Hombre Lobo usa su movimiento especial (hasta 2 casillas).");
        return false;
    }
    
}