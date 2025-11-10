/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author eduar
 */

public class HombreLobo extends Piezas {
    
    private boolean especialActivo = false;
    

    public HombreLobo(int posX, int posY, char color){
        super("Hombre Lobo", posX, posY, color, 5, 4, 2);
    }

    public boolean isEspecialActivo() {
        return especialActivo;
    }

    public void activarEspecial() {
        especialActivo = true;
    }

    public void desactivarEspecial() {
        especialActivo = false;
    }

    @Override
    public boolean puedeMover(int nuevaX, int nuevaY, Piezas[][] tablero) {
        int dx = Math.abs(nuevaX - posX);
        int dy = Math.abs(nuevaY - posY);

        if (dx == 0 && dy == 0) return false;
        if (nuevaX < 0 || nuevaX >= tablero[0].length ||
            nuevaY < 0 || nuevaY >= tablero.length) return false;
        if (tablero[nuevaY][nuevaX] != null) return false;

        int limite = especialActivo ? 2 : 1; 

        if (dx <= limite && dy <= limite) {
          
            if (especialActivo) desactivarEspecial();
            return true;
        }

        return false;
    }

    @Override
    public boolean ejecutarEspecial(Piezas[][] tablero) {
        
        activarEspecial();
        return true;
    }
}